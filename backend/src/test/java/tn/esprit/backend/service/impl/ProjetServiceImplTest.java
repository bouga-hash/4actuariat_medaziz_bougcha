package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.*;
import tn.esprit.backend.repository.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProjetServiceImplTest {

    private final ProjetRepository repository =
            mock(ProjetRepository.class);

    

    private final ProjetServiceImpl service =
            new ProjetServiceImpl(repository);

    private final Projet entity = new Projet();

    @Test
    void shouldAdd() {
        when(repository.save(entity)).thenReturn(entity);
        assertSame(entity, service.addProjet(entity));
        verify(repository).save(entity);
    }

    @Test
    void shouldUpdate() {
        when(repository.save(entity)).thenReturn(entity);
        assertSame(entity, service.updateProjet(entity));
        verify(repository).save(entity);
    }

    @Test
    void shouldDelete() {
        service.deleteProjet(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void shouldFindById() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(entity));
        assertSame(entity, service.getProjetById(1L));
    }

    @Test
    void shouldReturnNullWhenMissing() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());
        assertNull(service.getProjetById(99L));
    }

    @Test
    void shouldFindAll() {
        when(repository.findAll()).thenReturn(List.of(entity));
        assertEquals(List.of(entity), service.getAllProjets());
    }

    @Test
    void shouldReturnEmptyList() {
        when(repository.findAll()).thenReturn(List.of());
        assertTrue(service.getAllProjets().isEmpty());
    }

    @Test
    void shouldPropagateRepositoryFailure() {
        when(repository.save(entity))
                .thenThrow(new IllegalStateException("Database error"));

        assertThrows(IllegalStateException.class,
                () -> service.addProjet(entity));
    }

    
}
