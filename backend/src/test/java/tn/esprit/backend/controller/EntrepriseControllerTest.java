package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class EntrepriseControllerTest {

    private final IEntrepriseService service =
            mock(IEntrepriseService.class);

    private final Entreprise entity = new Entreprise();

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        entity.setId(1L);
        entity.setNom("Test");
        mvc = MockMvcBuilders.standaloneSetup(
                new EntrepriseController(service)).build();
    }

    @Test
    void shouldAdd() throws Exception {
        when(service.addEntreprise(any(Entreprise.class)))
                .thenReturn(entity);

        mvc.perform(post("/entreprise/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nom\":\"Test\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Test"));

        ArgumentCaptor<Entreprise> captor =
                ArgumentCaptor.forClass(Entreprise.class);

        verify(service).addEntreprise(captor.capture());
        assertEquals("Test", captor.getValue().getNom());
    }

    @Test
    void shouldUpdate() throws Exception {
        when(service.updateEntreprise(any(Entreprise.class)))
                .thenReturn(entity);

        mvc.perform(put("/entreprise/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":1,\"nom\":\"Test\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        ArgumentCaptor<Entreprise> captor =
                ArgumentCaptor.forClass(Entreprise.class);

        verify(service).updateEntreprise(captor.capture());
        assertEquals(1L, captor.getValue().getId());
    }

    @Test
    void shouldDelete() throws Exception {
        mvc.perform(delete("/entreprise/delete/1"))
                .andExpect(status().isOk());

        verify(service).deleteEntreprise(1L);
    }

    @Test
    void shouldFindById() throws Exception {
        when(service.getEntrepriseById(1L)).thenReturn(entity);

        mvc.perform(get("/entreprise/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(service).getEntrepriseById(1L);
    }

    @Test
    void shouldFindAll() throws Exception {
        when(service.getAllEntreprises())
                .thenReturn(List.of(entity));

        mvc.perform(get("/entreprise/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        verify(service).getAllEntreprises();
    }

    @Test
    void shouldReturnEmptyList() throws Exception {
        when(service.getAllEntreprises()).thenReturn(List.of());

        mvc.perform(get("/entreprise/all"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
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
