package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProjetDetailleControllerTest {

    private final IProjetDetailleService service =
            mock(IProjetDetailleService.class);

    private final ProjetDetaille entity = new ProjetDetaille();

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        entity.setId(1L);
        entity.setDescription("Test");
        mvc = MockMvcBuilders.standaloneSetup(
                new ProjetDetailleController(service)).build();
    }

    @Test
    void shouldAdd() throws Exception {
        when(service.addProjetDetaille(any(ProjetDetaille.class)))
                .thenReturn(entity);

        mvc.perform(post("/projet-detaille/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"description\":\"Test\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.description").value("Test"));

        ArgumentCaptor<ProjetDetaille> captor =
                ArgumentCaptor.forClass(ProjetDetaille.class);

        verify(service).addProjetDetaille(captor.capture());
        assertEquals("Test", captor.getValue().getDescription());
    }

    @Test
    void shouldUpdate() throws Exception {
        when(service.updateProjetDetaille(any(ProjetDetaille.class)))
                .thenReturn(entity);

        mvc.perform(put("/projet-detaille/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":1,\"description\":\"Test\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        ArgumentCaptor<ProjetDetaille> captor =
                ArgumentCaptor.forClass(ProjetDetaille.class);

        verify(service).updateProjetDetaille(captor.capture());
        assertEquals(1L, captor.getValue().getId());
    }

    @Test
    void shouldDelete() throws Exception {
        mvc.perform(delete("/projet-detaille/delete/1"))
                .andExpect(status().isOk());

        verify(service).deleteProjetDetaille(1L);
    }

    @Test
    void shouldFindById() throws Exception {
        when(service.getProjetDetailleById(1L)).thenReturn(entity);

        mvc.perform(get("/projet-detaille/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(service).getProjetDetailleById(1L);
    }

    @Test
    void shouldFindAll() throws Exception {
        when(service.getAllProjetsDetailles())
                .thenReturn(List.of(entity));

        mvc.perform(get("/projet-detaille/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        verify(service).getAllProjetsDetailles();
    }

    @Test
    void shouldReturnEmptyList() throws Exception {
        when(service.getAllProjetsDetailles()).thenReturn(List.of());

        mvc.perform(get("/projet-detaille/all"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void shouldRejectInvalidId() throws Exception {
        mvc.perform(get("/projet-detaille/get/invalid"))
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
    void shouldFindByProjet() throws Exception {
        when(service.getProjetDetaillesByProjet(2L))
                .thenReturn(List.of(entity));

        mvc.perform(get("/projet-detaille/by-projet/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        verify(service).getProjetDetaillesByProjet(2L);
    }

    @Test
    void shouldAssignProjet() throws Exception {
        when(service.assignProjetDetailleToProjet(1L, 2L))
                .thenReturn(entity);

        mvc.perform(put("/projet-detaille/assign-projet/1/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(service).assignProjetDetailleToProjet(1L, 2L);
    }

}
