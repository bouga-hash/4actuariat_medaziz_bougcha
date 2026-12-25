package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.*;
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
            new EquipeServiceImpl(repository, entrepriseRepository, projetRepository);

    private final Equipe entity = new Equipe();

    @Test
    void shouldAdd() {
        when(repository.save(entity)).thenReturn(entity);
        assertSame(entity, service.addEquipe(entity));
        verify(repository).save(entity);
    }

    @Test
    void shouldUpdate() {
        when(repository.save(entity)).thenReturn(entity);
        assertSame(entity, service.updateEquipe(entity));
        verify(repository).save(entity);
    }

    @Test
    void shouldDelete() {
        service.deleteEquipe(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void shouldFindById() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(entity));
        assertSame(entity, service.getEquipeById(1L));
    }

    @Test
    void shouldReturnNullWhenMissing() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());
        assertNull(service.getEquipeById(99L));
    }

    @Test
    void shouldFindAll() {
        when(repository.findAll()).thenReturn(List.of(entity));
        assertEquals(List.of(entity), service.getAllEquipes());
    }

    @Test
    void shouldReturnEmptyList() {
        when(repository.findAll()).thenReturn(List.of());
        assertTrue(service.getAllEquipes().isEmpty());
    }

    @Test
    void shouldPropagateRepositoryFailure() {
        when(repository.save(entity))
                .thenThrow(new IllegalStateException("Database error"));

        assertThrows(IllegalStateException.class,
                () -> service.addEquipe(entity));
    }

    
    @Test
    void shouldFindByEntreprise() {
        when(repository.findByEntrepriseId(2L))
                .thenReturn(List.of(entity));
        assertEquals(List.of(entity),
                service.getEquipesByEntreprise(2L));
        verify(repository).findByEntrepriseId(2L);
    }

    @Test
    void shouldAssignEntreprise() {
        Entreprise entreprise = new Entreprise();
        when(repository.findById(1L))
                .thenReturn(Optional.of(entity));
        when(entrepriseRepository.findById(2L))
                .thenReturn(Optional.of(entreprise));
        when(repository.save(entity)).thenReturn(entity);

        assertSame(entity,
                service.assignEquipeToEntreprise(1L, 2L));
        assertSame(entreprise, entity.getEntreprise());
        verify(repository).save(entity);
    }

    @Test
    void shouldAssignProjet() {
        Projet projet = new Projet();
        when(repository.findById(1L))
                .thenReturn(Optional.of(entity));
        when(projetRepository.findById(2L))
                .thenReturn(Optional.of(projet));
        when(repository.save(entity)).thenReturn(entity);

        assertSame(entity,
                service.assignEquipeToProjet(1L, 2L));
        assertTrue(entity.getProjets().contains(projet));
        verify(repository).save(entity);
    }

    @Test
    void shouldFailWhenEquipeMissing() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(NullPointerException.class,
                () -> service.assignEquipeToEntreprise(99L, 2L));
        verify(repository, never()).save(any());
    }

    @Test
    void shouldFailAssignProjetWhenEquipeMissing() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(NullPointerException.class,
                () -> service.assignEquipeToProjet(99L, 2L));
        verify(repository, never()).save(any());
    }

}
