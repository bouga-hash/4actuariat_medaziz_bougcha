package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import tn.esprit.backend.dto.request.*;
import tn.esprit.backend.dto.response.*;
import tn.esprit.backend.exception.ResourceNotFoundException;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class EquipeControllerTest {

    private final IEquipeService service =
            mock(IEquipeService.class);

    private final EquipeResponseDTO response =
            new EquipeResponseDTO(
                    1L, "Test", "IT",
                    new EntrepriseResponseDTO(2L, "Entreprise", "Tunis"));

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(
                new EquipeController(service)).build();
    }

    @Test
    void shouldAdd() throws Exception {
        var dto = new EquipeRequestDTO("Test", "IT",
                new EquipeRequestDTO.EntrepriseReference(2L));

        when(service.addEquipe(dto)).thenReturn(response);

        mvc.perform(post("/equipe/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nom":"Test","specialite":"IT","entreprise":{"id":2}}
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.entreprise.id").value(2))
                .andExpect(jsonPath("$.projets").doesNotExist());

        verify(service).addEquipe(dto);
    }

    @Test
    void shouldUpdate() throws Exception {
        var dto = new EquipeUpdateDTO(1L, "Test", "IT", null);

        when(service.updateEquipe(dto)).thenReturn(response);

        mvc.perform(put("/equipe/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"id":1,"nom":"Test","specialite":"IT"}
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(service).updateEquipe(dto);
    }

    @Test
    void shouldDelete() throws Exception {
        mvc.perform(delete("/equipe/delete/1"))
                .andExpect(status().isOk());

        verify(service).deleteEquipe(1L);
    }

    @Test
    void shouldFindById() throws Exception {
        when(service.getEquipeById(1L)).thenReturn(response);

        mvc.perform(get("/equipe/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Test"));
    }

    @Test
    void shouldReturn404() throws Exception {
        when(service.getEquipeById(99L))
                .thenThrow(new ResourceNotFoundException("Equipe", 99L));

        mvc.perform(get("/equipe/get/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldFindAll() throws Exception {
        when(service.getAllEquipes()).thenReturn(List.of(response));

        mvc.perform(get("/equipe/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void shouldReturnEmptyList() throws Exception {
        when(service.getAllEquipes()).thenReturn(List.of());

        mvc.perform(get("/equipe/all"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void shouldFindByEntreprise() throws Exception {
        when(service.getEquipesByEntreprise(2L))
                .thenReturn(List.of(response));

        mvc.perform(get("/equipe/by-entreprise/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void shouldAssignEntreprise() throws Exception {
        when(service.assignEquipeToEntreprise(1L, 2L))
                .thenReturn(response);

        mvc.perform(put("/equipe/assign-entreprise/1/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.entreprise.id").value(2));
    }

    @Test
    void shouldAssignProjet() throws Exception {
        when(service.assignEquipeToProjet(1L, 3L))
                .thenReturn(response);

        mvc.perform(put("/equipe/assign-projet/1/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void shouldRejectBlankName() throws Exception {
        mvc.perform(post("/equipe/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nom":" "}
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldRejectMissingUpdateId() throws Exception {
        mvc.perform(put("/equipe/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nom":"Test"}
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldRejectNegativeUpdateId() throws Exception {
        mvc.perform(put("/equipe/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"id":-1,"nom":"Test"}
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldRejectInvalidEntrepriseId() throws Exception {
        mvc.perform(post("/equipe/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nom":"Test","entreprise":{"id":-1}}
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldRejectMissingEntrepriseId() throws Exception {
        mvc.perform(post("/equipe/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nom":"Test","entreprise":{}}
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldRejectMalformedJson() throws Exception {
        mvc.perform(post("/equipe/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{invalid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldRejectInvalidPathId() throws Exception {
        mvc.perform(get("/equipe/get/invalid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldReturn404ForMissingProjet() throws Exception {
        when(service.assignEquipeToProjet(1L, 99L))
                .thenThrow(new ResourceNotFoundException("Projet", 99L));

        mvc.perform(put("/equipe/assign-projet/1/99"))
                .andExpect(status().isNotFound());
    }
}
