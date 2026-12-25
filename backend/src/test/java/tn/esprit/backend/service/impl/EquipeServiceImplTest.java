package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import tn.esprit.backend.dto.request.EquipeRequestDTO;
import tn.esprit.backend.dto.request.EquipeUpdateDTO;
import tn.esprit.backend.dto.response.EquipeResponseDTO;
import tn.esprit.backend.entity.*;
import tn.esprit.backend.exception.ResourceNotFoundException;
import tn.esprit.backend.repository.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EquipeServiceImplTest {

    private final EquipeRepository repository =
            mock(EquipeRepository.class);

    private final EntrepriseRepository entrepriseRepository =
            mock(EntrepriseRepository.class);

    private final ProjetRepository projetRepository =
            mock(ProjetRepository.class);

    private final EquipeServiceImpl service =
            new EquipeServiceImpl(
                    repository, entrepriseRepository, projetRepository);

    private final Entreprise entreprise = Entreprise.builder()
            .id(2L).nom("Entreprise Test").adresse("Tunis").build();

    private final Projet projet = Projet.builder()
            .id(3L).sujet("DevOps").build();

    private final Equipe entity = Equipe.builder()
            .id(1L).nom("Equipe Test").specialite("IT").build();

    @BeforeEach
    void setUp() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(entity));

        when(entrepriseRepository.findById(2L))
                .thenReturn(Optional.of(entreprise));

        when(projetRepository.findById(3L))
                .thenReturn(Optional.of(projet));

        when(repository.save(any(Equipe.class)))
                .thenAnswer(invocation -> {
                    Equipe saved = invocation.getArgument(0);
                    if (saved.getId() == null) {
                        saved.setId(1L);
                    }
                    return saved;
                });
    }

    @Test
    void shouldAddWithoutEntreprise() {
        var result = service.addEquipe(
                new EquipeRequestDTO("Equipe Test", "IT", null));

        assertEquals(1L, result.id());
        assertEquals("Equipe Test", result.nom());
        assertNull(result.entreprise());
    }

    @Test
    void shouldAddWithEntreprise() {
        var result = service.addEquipe(new EquipeRequestDTO(
                "Equipe Test", "IT",
                new EquipeRequestDTO.EntrepriseReference(2L)));

        assertEquals(2L, result.entreprise().id());
        assertEquals("Entreprise Test", result.entreprise().nom());
    }

    @Test
    void shouldRejectMissingEntrepriseOnAdd() {
        assertThrows(ResourceNotFoundException.class,
                () -> service.addEquipe(new EquipeRequestDTO(
                        "Test", "IT",
                        new EquipeRequestDTO.EntrepriseReference(99L))));

        verify(repository, never()).save(any());
    }

    @Test
    void shouldUpdateWithoutLosingRelations() {
        entity.setEntreprise(entreprise);
        entity.getProjets().add(projet);

        var result = service.updateEquipe(
                new EquipeUpdateDTO(1L, "Nouveau", "Cloud", null));

        assertEquals("Nouveau", result.nom());
        assertEquals("Cloud", result.specialite());
        assertEquals(2L, result.entreprise().id());
        assertTrue(entity.getProjets().contains(projet));
    }

    @Test
    void shouldUpdateEntreprise() {
        var result = service.updateEquipe(new EquipeUpdateDTO(
                1L, "Nouveau", "Cloud",
                new EquipeRequestDTO.EntrepriseReference(2L)));

        assertEquals(2L, result.entreprise().id());
    }

    @Test
    void shouldRejectMissingEquipeOnUpdate() {
        assertThrows(ResourceNotFoundException.class,
                () -> service.updateEquipe(
                        new EquipeUpdateDTO(99L, "Test", "IT", null)));

        verify(repository, never()).save(any());
    }

    @Test
    void shouldRejectMissingEntrepriseOnUpdate() {
        assertThrows(ResourceNotFoundException.class,
                () -> service.updateEquipe(new EquipeUpdateDTO(
                        1L, "Test", "IT",
                        new EquipeRequestDTO.EntrepriseReference(99L))));

        verify(repository, never()).save(any());
    }

    @Test
    void shouldDelete() {
        service.deleteEquipe(1L);
        verify(repository).delete(entity);
    }

    @Test
    void shouldRejectMissingDelete() {
        assertThrows(ResourceNotFoundException.class,
                () -> service.deleteEquipe(99L));

        verify(repository, never()).delete(any());
    }

    @Test
    void shouldFindById() {
        assertEquals(
                new EquipeResponseDTO(1L, "Equipe Test", "IT", null),
                service.getEquipeById(1L));
    }

    @Test
    void shouldRejectMissingEquipe() {
        assertThrows(ResourceNotFoundException.class,
                () -> service.getEquipeById(99L));
    }

    @Test
    void shouldFindAll() {
        when(repository.findAll()).thenReturn(List.of(entity));

        assertEquals(1, service.getAllEquipes().size());
    }

    @Test
    void shouldReturnEmptyList() {
        when(repository.findAll()).thenReturn(List.of());

        assertTrue(service.getAllEquipes().isEmpty());
    }

    @Test
    void shouldFindByEntreprise() {
        when(repository.findByEntrepriseId(2L))
                .thenReturn(List.of(entity));

        assertEquals(1, service.getEquipesByEntreprise(2L).size());
    }

    @Test
    void shouldRejectMissingEntrepriseOnSearch() {
        assertThrows(ResourceNotFoundException.class,
                () -> service.getEquipesByEntreprise(99L));

        verify(repository, never()).findByEntrepriseId(anyLong());
    }

    @Test
    void shouldAssignEntreprise() {
        var result = service.assignEquipeToEntreprise(1L, 2L);

        assertEquals(2L, result.entreprise().id());
        assertSame(entreprise, entity.getEntreprise());
    }

    @Test
    void shouldRejectMissingEntrepriseOnAssignment() {
        assertThrows(ResourceNotFoundException.class,
                () -> service.assignEquipeToEntreprise(1L, 99L));

        verify(repository, never()).save(any());
    }

    @Test
    void shouldRejectMissingEquipeOnAssignment() {
        assertThrows(ResourceNotFoundException.class,
                () -> service.assignEquipeToEntreprise(99L, 2L));

        verify(repository, never()).save(any());
    }

    @Test
    void shouldAssignProjet() {
        var result = service.assignEquipeToProjet(1L, 3L);

        assertEquals(1L, result.id());
        assertTrue(entity.getProjets().contains(projet));
        verify(repository).save(entity);
    }

    @Test
    void shouldNotDuplicateProjet() {
        entity.getProjets().add(projet);

        service.assignEquipeToProjet(1L, 3L);

        assertEquals(1, entity.getProjets().size());
        verify(repository, never()).save(any());
    }

    @Test
    void shouldAssignDifferentProjet() {
        entity.getProjets().add(
                Projet.builder().id(4L).sujet("Autre").build());

        service.assignEquipeToProjet(1L, 3L);

        assertEquals(2, entity.getProjets().size());
    }

    @Test
    void shouldRejectMissingProjet() {
        assertThrows(ResourceNotFoundException.class,
                () -> service.assignEquipeToProjet(1L, 99L));

        verify(repository, never()).save(any());
    }

    @Test
    void shouldRejectMissingEquipeOnProjetAssignment() {
        assertThrows(ResourceNotFoundException.class,
                () -> service.assignEquipeToProjet(99L, 3L));

        verify(repository, never()).save(any());
    }

    @Test
    void shouldPropagateRepositoryFailure() {
        when(repository.save(any(Equipe.class)))
                .thenThrow(new IllegalStateException("Database error"));

        assertThrows(IllegalStateException.class,
                () -> service.addEquipe(
                        new EquipeRequestDTO("Test", "IT", null)));
    }
}
