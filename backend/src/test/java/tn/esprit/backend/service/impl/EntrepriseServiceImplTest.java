package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EntrepriseServiceImplTest {

    private EntrepriseRepository repository;
    private EntrepriseServiceImpl service;
    private Entreprise entreprise;

    @BeforeEach
    void setUp() {
        repository = mock(EntrepriseRepository.class);
        service = new EntrepriseServiceImpl(repository);
        entreprise = mock(Entreprise.class);
    }

    @Test
    void shouldAddEntreprise() {
        when(repository.save(entreprise)).thenReturn(entreprise);
        assertSame(entreprise, service.addEntreprise(entreprise));
        verify(repository).save(entreprise);
    }

    @Test
    void shouldUpdateEntreprise() {
        when(repository.save(entreprise)).thenReturn(entreprise);
        assertSame(entreprise, service.updateEntreprise(entreprise));
        verify(repository).save(entreprise);
    }

    @Test
    void shouldDeleteEntreprise() {
        service.deleteEntreprise(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void shouldFindEntrepriseById() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(entreprise));

        assertSame(entreprise, service.getEntrepriseById(1L));
    }

    @Test
    void shouldReturnNullWhenNotFound() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertNull(service.getEntrepriseById(99L));
    }

    @Test
    void shouldReturnAllEntreprises() {
        List<Entreprise> expected = List.of(entreprise);
        when(repository.findAll()).thenReturn(expected);

        assertEquals(expected, service.getAllEntreprises());
    }
}
