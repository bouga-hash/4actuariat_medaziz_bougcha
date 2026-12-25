package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IProjetService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProjetControllerTest {

    private final IProjetService service =
            mock(IProjetService.class);

    private final Projet entity = new Projet();

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        entity.setId(1L);
        entity.setSujet("Test");
        mvc = MockMvcBuilders.standaloneSetup(
                new ProjetController(service)).build();
    }

    @Test
    void shouldAdd() throws Exception {
        when(service.addProjet(any(Projet.class)))
                .thenReturn(entity);

        mvc.perform(post("/projet/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"sujet\":\"Test\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sujet").value("Test"));

        ArgumentCaptor<Projet> captor =
                ArgumentCaptor.forClass(Projet.class);

        verify(service).addProjet(captor.capture());
        assertEquals("Test", captor.getValue().getSujet());
    }

    @Test
    void shouldUpdate() throws Exception {
        when(service.updateProjet(any(Projet.class)))
                .thenReturn(entity);

        mvc.perform(put("/projet/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":1,\"sujet\":\"Test\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        ArgumentCaptor<Projet> captor =
                ArgumentCaptor.forClass(Projet.class);

        verify(service).updateProjet(captor.capture());
        assertEquals(1L, captor.getValue().getId());
    }

    @Test
    void shouldDelete() throws Exception {
        mvc.perform(delete("/projet/delete/1"))
                .andExpect(status().isOk());

        verify(service).deleteProjet(1L);
    }

    @Test
    void shouldFindById() throws Exception {
        when(service.getProjetById(1L)).thenReturn(entity);

        mvc.perform(get("/projet/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(service).getProjetById(1L);
    }

    @Test
    void shouldFindAll() throws Exception {
        when(service.getAllProjets())
                .thenReturn(List.of(entity));

        mvc.perform(get("/projet/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        verify(service).getAllProjets();
    }

    @Test
    void shouldReturnEmptyList() throws Exception {
        when(service.getAllProjets()).thenReturn(List.of());

        mvc.perform(get("/projet/all"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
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
