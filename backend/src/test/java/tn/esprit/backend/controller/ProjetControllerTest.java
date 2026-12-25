package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import tn.esprit.backend.dto.request.*;
import tn.esprit.backend.dto.response.ProjetResponseDTO;
import tn.esprit.backend.exception.ResourceNotFoundException;
import tn.esprit.backend.service.IProjetService;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProjetControllerTest {

    private final IProjetService service =
            mock(IProjetService.class);

    private final ProjetResponseDTO response =
            new ProjetResponseDTO(1L, "Test");

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(
                new ProjetController(service)).build();
    }

    @Test
    void shouldAdd() throws Exception {
        var request = new ProjetRequestDTO("Test");

        when(service.addProjet(request)).thenReturn(response);

        mvc.perform(post("/projet/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"sujet":"Test"}
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sujet").value("Test"))
                .andExpect(jsonPath("$.projetsDetailles").doesNotExist());

        verify(service).addProjet(request);
    }

    @Test
    void shouldUpdate() throws Exception {
        var request =
                new ProjetUpdateDTO(1L, "Test");

        when(service.updateProjet(request)).thenReturn(response);

        mvc.perform(put("/projet/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"id":1,"sujet":"Test"}
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(service).updateProjet(request);
    }

    @Test
    void shouldDelete() throws Exception {
        mvc.perform(delete("/projet/delete/1"))
                .andExpect(status().isOk());

        verify(service).deleteProjet(1L);
    }

    @Test
    void shouldFindById() throws Exception {
        when(service.getProjetById(1L)).thenReturn(response);

        mvc.perform(get("/projet/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void shouldReturn404() throws Exception {
        when(service.getProjetById(99L))
                .thenThrow(new ResourceNotFoundException(
                        "Projet", 99L));

        mvc.perform(get("/projet/get/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldFindAll() throws Exception {
        when(service.getAllProjets())
                .thenReturn(List.of(response));

        mvc.perform(get("/projet/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void shouldReturnEmptyList() throws Exception {
        when(service.getAllProjets()).thenReturn(List.of());

        mvc.perform(get("/projet/all"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void shouldRejectBlankSubject() throws Exception {
        mvc.perform(post("/projet/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"sujet":" "}
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldRejectMissingUpdateId() throws Exception {
        mvc.perform(put("/projet/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"sujet":"Test"}
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldRejectNegativeUpdateId() throws Exception {
        mvc.perform(put("/projet/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"id":-1,"sujet":"Test"}
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldRejectInvalidId() throws Exception {
        mvc.perform(get("/projet/get/invalid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldRejectMalformedJson() throws Exception {
        mvc.perform(post("/projet/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{invalid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }
}
