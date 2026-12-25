package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import tn.esprit.backend.dto.request.*;
import tn.esprit.backend.dto.response.EntrepriseResponseDTO;
import tn.esprit.backend.exception.ResourceNotFoundException;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class EntrepriseControllerTest {

    private final IEntrepriseService service =
            mock(IEntrepriseService.class);

    private final EntrepriseResponseDTO response =
            new EntrepriseResponseDTO(1L, "Test", "Tunis");

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(
                new EntrepriseController(service)).build();
    }

    @Test
    void shouldAdd() throws Exception {
        var request = new EntrepriseRequestDTO("Test", "Tunis");

        when(service.addEntreprise(request)).thenReturn(response);

        mvc.perform(post("/entreprise/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nom":"Test","adresse":"Tunis"}
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Test"))
                .andExpect(jsonPath("$.equipes").doesNotExist());

        verify(service).addEntreprise(request);
    }

    @Test
    void shouldUpdate() throws Exception {
        var request =
                new EntrepriseUpdateDTO(1L, "Test", "Tunis");

        when(service.updateEntreprise(request)).thenReturn(response);

        mvc.perform(put("/entreprise/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"id":1,"nom":"Test","adresse":"Tunis"}
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(service).updateEntreprise(request);
    }

    @Test
    void shouldDelete() throws Exception {
        mvc.perform(delete("/entreprise/delete/1"))
                .andExpect(status().isOk());

        verify(service).deleteEntreprise(1L);
    }

    @Test
    void shouldFindById() throws Exception {
        when(service.getEntrepriseById(1L)).thenReturn(response);

        mvc.perform(get("/entreprise/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void shouldReturn404() throws Exception {
        when(service.getEntrepriseById(99L))
                .thenThrow(new ResourceNotFoundException(
                        "Entreprise", 99L));

        mvc.perform(get("/entreprise/get/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldFindAll() throws Exception {
        when(service.getAllEntreprises())
                .thenReturn(List.of(response));

        mvc.perform(get("/entreprise/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void shouldReturnEmptyList() throws Exception {
        when(service.getAllEntreprises()).thenReturn(List.of());

        mvc.perform(get("/entreprise/all"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void shouldRejectBlankName() throws Exception {
        mvc.perform(post("/entreprise/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nom":" ","adresse":"Tunis"}
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldRejectMissingUpdateId() throws Exception {
        mvc.perform(put("/entreprise/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nom":"Test","adresse":"Tunis"}
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldRejectNegativeUpdateId() throws Exception {
        mvc.perform(put("/entreprise/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"id":-1,"nom":"Test"}
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldRejectInvalidId() throws Exception {
        mvc.perform(get("/entreprise/get/invalid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldRejectMalformedJson() throws Exception {
        mvc.perform(post("/entreprise/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{invalid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }
}
