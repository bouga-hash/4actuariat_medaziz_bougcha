package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import tn.esprit.backend.dto.request.*;
import tn.esprit.backend.dto.response.ProjetDetailleResponseDTO;
import tn.esprit.backend.exception.ResourceNotFoundException;
import tn.esprit.backend.service.IProjetDetailleService;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProjetDetailleControllerTest {

    private final IProjetDetailleService service =
            mock(IProjetDetailleService.class);

    private final LocalDate date = LocalDate.of(2026, 12, 25);

    private final ProjetDetailleResponseDTO response =
            new ProjetDetailleResponseDTO(
                    1L, "Pipeline", "Jenkins", 1000.0, date);

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(
                new ProjetDetailleController(service)).build();
    }

    @Test
    void shouldAdd() throws Exception {
        var dto = new ProjetDetailleRequestDTO(
                "Pipeline", "Jenkins", 1000.0, date);

        when(service.addProjetDetaille(dto)).thenReturn(response);

        mvc.perform(post("/projet-detaille/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "description":"Pipeline",
                      "technologie":"Jenkins",
                      "coutProvisoire":1000.0,
                      "dateDebut":"2026-12-25"
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.coutProvisoire").value(1000.0))
                .andExpect(jsonPath("$.projet").doesNotExist());

        verify(service).addProjetDetaille(dto);
    }

    @Test
    void shouldUpdate() throws Exception {
        var dto = new ProjetDetailleUpdateDTO(
                1L, "Pipeline", "Jenkins", 1000.0, date);

        when(service.updateProjetDetaille(dto)).thenReturn(response);

        mvc.perform(put("/projet-detaille/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "id":1,
                      "description":"Pipeline",
                      "technologie":"Jenkins",
                      "coutProvisoire":1000.0,
                      "dateDebut":"2026-12-25"
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(service).updateProjetDetaille(dto);
    }

    @Test
    void shouldDelete() throws Exception {
        mvc.perform(delete("/projet-detaille/delete/1"))
                .andExpect(status().isOk());

        verify(service).deleteProjetDetaille(1L);
    }

    @Test
    void shouldFindById() throws Exception {
        when(service.getProjetDetailleById(1L)).thenReturn(response);

        mvc.perform(get("/projet-detaille/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.technologie").value("Jenkins"));
    }

    @Test
    void shouldReturn404() throws Exception {
        when(service.getProjetDetailleById(99L))
                .thenThrow(new ResourceNotFoundException(
                        "ProjetDetaille", 99L));

        mvc.perform(get("/projet-detaille/get/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldFindAll() throws Exception {
        when(service.getAllProjetsDetailles())
                .thenReturn(List.of(response));

        mvc.perform(get("/projet-detaille/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void shouldReturnEmptyList() throws Exception {
        when(service.getAllProjetsDetailles()).thenReturn(List.of());

        mvc.perform(get("/projet-detaille/all"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void shouldFindByProjet() throws Exception {
        when(service.getProjetDetaillesByProjet(2L))
                .thenReturn(List.of(response));

        mvc.perform(get("/projet-detaille/by-projet/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void shouldAssignProjet() throws Exception {
        when(service.assignProjetDetailleToProjet(1L, 2L))
                .thenReturn(response);

        mvc.perform(put("/projet-detaille/assign-projet/1/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void shouldRejectNegativeCost() throws Exception {
        mvc.perform(post("/projet-detaille/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"description":"Test","coutProvisoire":-100}
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldRejectNegativeUpdateCost() throws Exception {
        mvc.perform(put("/projet-detaille/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"id":1,"coutProvisoire":-100}
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldAcceptZeroCost() throws Exception {
        var dto = new ProjetDetailleRequestDTO(
                "Test", null, 0.0, null);

        when(service.addProjetDetaille(dto))
                .thenReturn(new ProjetDetailleResponseDTO(
                        1L, "Test", null, 0.0, null));

        mvc.perform(post("/projet-detaille/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"description":"Test","coutProvisoire":0}
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coutProvisoire").value(0.0));

        verify(service).addProjetDetaille(dto);
    }

    @Test
    void shouldRejectMissingId() throws Exception {
        mvc.perform(put("/projet-detaille/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"description":"Test"}
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldRejectNegativeId() throws Exception {
        mvc.perform(put("/projet-detaille/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"id":-1,"description":"Test"}
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldRejectInvalidDate() throws Exception {
        mvc.perform(post("/projet-detaille/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"dateDebut":"invalid"}
                    """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldRejectMalformedJson() throws Exception {
        mvc.perform(post("/projet-detaille/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{invalid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldRejectInvalidPathId() throws Exception {
        mvc.perform(get("/projet-detaille/get/invalid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldReturn404ForMissingProjet() throws Exception {
        when(service.assignProjetDetailleToProjet(1L, 99L))
                .thenThrow(new ResourceNotFoundException("Projet", 99L));

        mvc.perform(put("/projet-detaille/assign-projet/1/99"))
                .andExpect(status().isNotFound());
    }
}
