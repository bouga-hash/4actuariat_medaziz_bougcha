package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;

import tn.esprit.backend.dto.request.*;
import tn.esprit.backend.dto.response.EntrepriseResponseDTO;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.exception.ResourceNotFoundException;
import tn.esprit.backend.repository.EntrepriseRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EntrepriseServiceImplTest {

    private final EntrepriseRepository repository =
            mock(EntrepriseRepository.class);

    private final EntrepriseServiceImpl service =
            new EntrepriseServiceImpl(repository);

    private final Entreprise entity = Entreprise.builder()
            .id(1L)
            .nom("Test")
            .adresse("Tunis")
            .build();

    @Test
    void shouldAddEntreprise() {
        when(repository.save(any(Entreprise.class)))
                .thenAnswer(invocation -> {
                    Entreprise saved = invocation.getArgument(0);
                    assertNull(saved.getId());
                    saved.setId(1L);
                    return saved;
                });

        var result = service.addEntreprise(
                new EntrepriseRequestDTO("Test", "Tunis"));

        assertEquals(
                new EntrepriseResponseDTO(1L, "Test", "Tunis"),
                result);
    }

    @Test
    void shouldUpdateEntreprise() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(entity));

        when(repository.save(entity)).thenReturn(entity);

        var result = service.updateEntreprise(
                new EntrepriseUpdateDTO(1L, "Nouveau", "Sousse"));

        assertEquals("Nouveau", result.nom());
        assertEquals("Sousse", result.adresse());
        assertEquals(1L, result.id());
        verify(repository).save(entity);
    }

    @Test
    void shouldRejectMissingUpdate() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.updateEntreprise(
                        new EntrepriseUpdateDTO(
                                99L, "Test", "Tunis")));

        verify(repository, never()).save(any());
    }

    @Test
    void shouldDeleteEntreprise() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(entity));

        service.deleteEntreprise(1L);

        verify(repository).delete(entity);
    }

    @Test
    void shouldRejectMissingDelete() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.deleteEntreprise(99L));

        verify(repository, never()).delete(any());
    }

    @Test
    void shouldFindEntreprise() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(entity));

        assertEquals(
                new EntrepriseResponseDTO(1L, "Test", "Tunis"),
                service.getEntrepriseById(1L));
    }

    @Test
    void shouldRejectMissingEntreprise() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.getEntrepriseById(99L));
    }

    @Test
    void shouldFindAllEntreprises() {
        when(repository.findAll()).thenReturn(List.of(entity));

        assertEquals(
                List.of(new EntrepriseResponseDTO(
                        1L, "Test", "Tunis")),
                service.getAllEntreprises());
    }

    @Test
    void shouldReturnEmptyList() {
        when(repository.findAll()).thenReturn(List.of());

        assertTrue(service.getAllEntreprises().isEmpty());
    }

    @Test
    void shouldPropagateRepositoryFailure() {
        when(repository.save(any(Entreprise.class)))
                .thenThrow(new IllegalStateException("Database error"));

        assertThrows(IllegalStateException.class,
                () -> service.addEntreprise(
                        new EntrepriseRequestDTO("Test", "Tunis")));
    }
}
