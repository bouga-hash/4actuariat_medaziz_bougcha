package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;

import tn.esprit.backend.dto.request.*;
import tn.esprit.backend.dto.response.ProjetResponseDTO;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.exception.ResourceNotFoundException;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProjetServiceImplTest {

    private final ProjetRepository repository =
            mock(ProjetRepository.class);

    private final ProjetServiceImpl service =
            new ProjetServiceImpl(repository);

    private final Projet entity = Projet.builder()
            .id(1L)
            .sujet("Test")

            .build();

    @Test
    void shouldAddProjet() {
        when(repository.save(any(Projet.class)))
                .thenAnswer(invocation -> {
                    Projet saved = invocation.getArgument(0);
                    assertNull(saved.getId());
                    saved.setId(1L);
                    return saved;
                });

        var result = service.addProjet(
                new ProjetRequestDTO("Test"));

        assertEquals(
                new ProjetResponseDTO(1L, "Test"),
                result);
    }

    @Test
    void shouldUpdateProjet() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(entity));

        when(repository.save(entity)).thenReturn(entity);

        var result = service.updateProjet(
                new ProjetUpdateDTO(1L, "Nouveau"));

        assertEquals("Nouveau", result.sujet());

        assertEquals(1L, result.id());
        verify(repository).save(entity);
    }

    @Test
    void shouldRejectMissingUpdate() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.updateProjet(
                        new ProjetUpdateDTO(
                                99L, "Test")));

        verify(repository, never()).save(any());
    }

    @Test
    void shouldDeleteProjet() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(entity));

        service.deleteProjet(1L);

        verify(repository).delete(entity);
    }

    @Test
    void shouldRejectMissingDelete() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.deleteProjet(99L));

        verify(repository, never()).delete(any());
    }

    @Test
    void shouldFindProjet() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(entity));

        assertEquals(
                new ProjetResponseDTO(1L, "Test"),
                service.getProjetById(1L));
    }

    @Test
    void shouldRejectMissingProjet() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.getProjetById(99L));
    }

    @Test
    void shouldFindAllProjets() {
        when(repository.findAll()).thenReturn(List.of(entity));

        assertEquals(
                List.of(new ProjetResponseDTO(
                        1L, "Test")),
                service.getAllProjets());
    }

    @Test
    void shouldReturnEmptyList() {
        when(repository.findAll()).thenReturn(List.of());

        assertTrue(service.getAllProjets().isEmpty());
    }

    @Test
    void shouldPropagateRepositoryFailure() {
        when(repository.save(any(Projet.class)))
                .thenThrow(new IllegalStateException("Database error"));

        assertThrows(IllegalStateException.class,
                () -> service.addProjet(
                        new ProjetRequestDTO("Test")));
    }
}
