package tn.esprit.backend.mapper;

import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.dto.request.*;
import tn.esprit.backend.dto.response.*;

public final class ProjetMapper {

    private ProjetMapper() {}

    public static Projet toEntity(ProjetRequestDTO dto) {
        return Projet.builder()
            .sujet(dto.sujet())
            .build();
    }

    public static Projet updateEntity(
            Projet entity, ProjetUpdateDTO dto) {
        entity.setSujet(dto.sujet());
        return entity;
    }

    public static ProjetResponseDTO toDTO(Projet entity) {
        if (entity == null) return null;

        return new ProjetResponseDTO(
            entity.getId(),
            entity.getSujet()
        );
    }
}
