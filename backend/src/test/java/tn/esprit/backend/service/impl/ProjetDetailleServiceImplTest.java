package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.*;
import tn.esprit.backend.repository.*;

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

    private final ProjetDetaille entity = new ProjetDetaille();

    @Test
    void shouldAdd() {
        when(repository.save(entity)).thenReturn(entity);
        assertSame(entity, service.addProjetDetaille(entity));
        verify(repository).save(entity);
    }

    @Test
    void shouldUpdate() {
        when(repository.save(entity)).thenReturn(entity);
        assertSame(entity, service.updateProjetDetaille(entity));
        verify(repository).save(entity);
    }

    @Test
    void shouldDelete() {
        service.deleteProjetDetaille(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void shouldFindById() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(entity));
        assertSame(entity, service.getProjetDetailleById(1L));
    }

    @Test
    void shouldReturnNullWhenMissing() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());
        assertNull(service.getProjetDetailleById(99L));
    }

    @Test
    void shouldFindAll() {
        when(repository.findAll()).thenReturn(List.of(entity));
        assertEquals(List.of(entity), service.getAllProjetsDetailles());
    }

    @Test
    void shouldReturnEmptyList() {
        when(repository.findAll()).thenReturn(List.of());
        assertTrue(service.getAllProjetsDetailles().isEmpty());
    }

    @Test
    void shouldPropagateRepositoryFailure() {
        when(repository.save(entity))
                .thenThrow(new IllegalStateException("Database error"));

        assertThrows(IllegalStateException.class,
                () -> service.addProjetDetaille(entity));
    }

    
    @Test
    void shouldFindByProjet() {
        when(repository.findByProjetId(2L))
                .thenReturn(List.of(entity));

        assertEquals(List.of(entity),
                service.getProjetDetaillesByProjet(2L));
        verify(repository).findByProjetId(2L);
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
                service.assignProjetDetailleToProjet(1L, 2L));
        assertSame(projet, entity.getProjet());
        verify(repository).save(entity);
    }

    @Test
    void shouldFailWhenDetailMissing() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(NullPointerException.class,
                () -> service.assignProjetDetailleToProjet(99L, 2L));
        verify(repository, never()).save(any());
    }

}
