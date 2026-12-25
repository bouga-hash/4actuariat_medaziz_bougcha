package tn.esprit.backend.mapper;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;

class MapperTest {

    @Test
    void shouldHandleNullEntreprise() {
        assertNull(EntrepriseMapper.toDTO(null));
    }

    @Test
    void shouldHandleNullEquipe() {
        assertNull(EquipeMapper.toDTO(null));
    }

    @Test
    void shouldHandleNullProjet() {
        assertNull(ProjetMapper.toDTO(null));
    }

    @Test
    void shouldHandleNullProjetDetaille() {
        assertNull(ProjetDetailleMapper.toDTO(null));
    }
}
