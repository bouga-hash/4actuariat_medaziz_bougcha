package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import tn.esprit.backend.dto.request.*;
import tn.esprit.backend.dto.response.ProjetDetailleResponseDTO;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.exception.ResourceNotFoundException;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProjetDetailleServiceImplTest {

    private final ProjetDetailleRepository repository =
            mock(ProjetDetailleRepository.class);

    private final ProjetRepository projetRepository =
            mock(ProjetRepository.class);

    private final ProjetDetailleServiceImpl service =
            new ProjetDetailleServiceImpl(repository, projetRepository);

    private final LocalDate date = LocalDate.of(2026, 12, 25);

    private final Projet projet = Projet.builder()
            .id(2L)
            .sujet("DevOps")
            .build();

    private final ProjetDetaille entity = ProjetDetaille.builder()
            .id(1L)
            .description("Pipeline CI/CD")
            .technologie("Jenkins")
            .coutProvisoire(1000.0)
            .dateDebut(date)
            .build();

    @BeforeEach
    void setUp() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(entity));

        when(projetRepository.findById(2L))
                .thenReturn(Optional.of(projet));

        when(repository.save(any(ProjetDetaille.class)))
                .thenAnswer(invocation -> {
                    ProjetDetaille saved = invocation.getArgument(0);

                    if (saved.getId() == null) {
                        saved.setId(1L);
                    }

                    return saved;
                });
    }

    @Test
    void shouldAdd() {
        var result = service.addProjetDetaille(
                new ProjetDetailleRequestDTO(
                        "Pipeline CI/CD", "Jenkins", 1000.0, date));

        assertEquals(
                new ProjetDetailleResponseDTO(
                        1L, "Pipeline CI/CD", "Jenkins", 1000.0, date),
                result);
    }

    @Test
    void shouldUpdateAndPreserveProjet() {
        entity.setProjet(projet);

        var result = service.updateProjetDetaille(
                new ProjetDetailleUpdateDTO(
                        1L, "Monitoring", "Grafana",
                        2000.0, date.plusDays(1)));

        assertEquals(1L, result.id());
        assertEquals("Monitoring", result.description());
        assertEquals("Grafana", result.technologie());
        assertEquals(2000.0, result.coutProvisoire());
        assertEquals(date.plusDays(1), result.dateDebut());
        assertSame(projet, entity.getProjet());

        verify(repository).save(entity);
    }

    @Test
    void shouldRejectMissingUpdate() {
        assertThrows(ResourceNotFoundException.class,
                () -> service.updateProjetDetaille(
                        new ProjetDetailleUpdateDTO(
                                99L, "Test", "Docker", 0.0, date)));

        verify(repository, never()).save(any());
    }

    @Test
    void shouldDelete() {
        service.deleteProjetDetaille(1L);
        verify(repository).delete(entity);
    }

    @Test
    void shouldRejectMissingDelete() {
        assertThrows(ResourceNotFoundException.class,
                () -> service.deleteProjetDetaille(99L));

        verify(repository, never()).delete(any());
    }

    @Test
    void shouldFindById() {
        assertEquals(
                new ProjetDetailleResponseDTO(
                        1L, "Pipeline CI/CD", "Jenkins", 1000.0, date),
                service.getProjetDetailleById(1L));
    }

    @Test
    void shouldRejectMissingEntity() {
        assertThrows(ResourceNotFoundException.class,
                () -> service.getProjetDetailleById(99L));
    }

    @Test
    void shouldFindAll() {
        when(repository.findAll()).thenReturn(List.of(entity));

        assertEquals(1, service.getAllProjetsDetailles().size());
        assertEquals(1L, service.getAllProjetsDetailles().get(0).id());
    }

    @Test
    void shouldReturnEmptyList() {
        when(repository.findAll()).thenReturn(List.of());

        assertTrue(service.getAllProjetsDetailles().isEmpty());
    }

    @Test
    void shouldFindByProjet() {
        when(repository.findByProjetId(2L))
                .thenReturn(List.of(entity));

        assertEquals(1, service.getProjetDetaillesByProjet(2L).size());
    }

    @Test
    void shouldReturnEmptyProjetList() {
        when(repository.findByProjetId(2L)).thenReturn(List.of());

        assertTrue(service.getProjetDetaillesByProjet(2L).isEmpty());
    }

    @Test
    void shouldRejectMissingProjetOnSearch() {
        assertThrows(ResourceNotFoundException.class,
                () -> service.getProjetDetaillesByProjet(99L));

        verify(repository, never()).findByProjetId(anyLong());
    }

    @Test
    void shouldAssignProjet() {
        var result = service.assignProjetDetailleToProjet(1L, 2L);

        assertEquals(1L, result.id());
        assertSame(projet, entity.getProjet());

        verify(repository).save(entity);
    }

    @Test
    void shouldRejectMissingProjetOnAssignment() {
        assertThrows(ResourceNotFoundException.class,
                () -> service.assignProjetDetailleToProjet(1L, 99L));

        verify(repository, never()).save(any());
    }

    @Test
    void shouldRejectMissingDetailOnAssignment() {
        assertThrows(ResourceNotFoundException.class,
                () -> service.assignProjetDetailleToProjet(99L, 2L));

        verify(repository, never()).save(any());
    }

    @Test
    void shouldPropagateRepositoryFailure() {
        when(repository.save(any(ProjetDetaille.class)))
                .thenThrow(new IllegalStateException("Database error"));

        assertThrows(IllegalStateException.class,
                () -> service.addProjetDetaille(
                        new ProjetDetailleRequestDTO(
                                "Test", "Docker", 0.0, date)));
    }
}
