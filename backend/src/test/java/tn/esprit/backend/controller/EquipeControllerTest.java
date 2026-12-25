package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class EquipeControllerTest {

    private final IEquipeService service =
            mock(IEquipeService.class);

    private final Equipe entity = new Equipe();

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        entity.setId(1L);
        entity.setNom("Test");
        mvc = MockMvcBuilders.standaloneSetup(
                new EquipeController(service)).build();
    }

    @Test
    void shouldAdd() throws Exception {
        when(service.addEquipe(any(Equipe.class)))
                .thenReturn(entity);

        mvc.perform(post("/equipe/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nom\":\"Test\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Test"));

        ArgumentCaptor<Equipe> captor =
                ArgumentCaptor.forClass(Equipe.class);

        verify(service).addEquipe(captor.capture());
        assertEquals("Test", captor.getValue().getNom());
    }

    @Test
    void shouldUpdate() throws Exception {
        when(service.updateEquipe(any(Equipe.class)))
                .thenReturn(entity);

        mvc.perform(put("/equipe/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":1,\"nom\":\"Test\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        ArgumentCaptor<Equipe> captor =
                ArgumentCaptor.forClass(Equipe.class);

        verify(service).updateEquipe(captor.capture());
        assertEquals(1L, captor.getValue().getId());
    }

    @Test
    void shouldDelete() throws Exception {
        mvc.perform(delete("/equipe/delete/1"))
                .andExpect(status().isOk());

        verify(service).deleteEquipe(1L);
    }

    @Test
    void shouldFindById() throws Exception {
        when(service.getEquipeById(1L)).thenReturn(entity);

        mvc.perform(get("/equipe/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(service).getEquipeById(1L);
    }

    @Test
    void shouldFindAll() throws Exception {
        when(service.getAllEquipes())
                .thenReturn(List.of(entity));

        mvc.perform(get("/equipe/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        verify(service).getAllEquipes();
    }

    @Test
    void shouldReturnEmptyList() throws Exception {
        when(service.getAllEquipes()).thenReturn(List.of());

        mvc.perform(get("/equipe/all"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void shouldRejectInvalidId() throws Exception {
        mvc.perform(get("/equipe/get/invalid"))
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
    void shouldFindByEntreprise() throws Exception {
        when(service.getEquipesByEntreprise(2L))
                .thenReturn(List.of(entity));

        mvc.perform(get("/equipe/by-entreprise/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        verify(service).getEquipesByEntreprise(2L);
    }

    @Test
    void shouldAssignEntreprise() throws Exception {
        when(service.assignEquipeToEntreprise(1L, 2L))
                .thenReturn(entity);

        mvc.perform(put("/equipe/assign-entreprise/1/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(service).assignEquipeToEntreprise(1L, 2L);
    }

    @Test
    void shouldAssignProjet() throws Exception {
        when(service.assignEquipeToProjet(1L, 2L))
                .thenReturn(entity);

        mvc.perform(put("/equipe/assign-projet/1/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(service).assignEquipeToProjet(1L, 2L);
    }

}
