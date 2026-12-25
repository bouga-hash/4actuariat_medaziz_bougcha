package tn.esprit.backend.mapper;

import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.dto.request.*;
import tn.esprit.backend.dto.response.*;

public final class ProjetDetailleMapper {

    private ProjetDetailleMapper() {}

    public static ProjetDetaille toEntity(
            ProjetDetailleRequestDTO dto) {
        return ProjetDetaille.builder()
            .description(dto.description())
            .technologie(dto.technologie())
            .coutProvisoire(dto.coutProvisoire())
            .dateDebut(dto.dateDebut())
            .build();
    }

    public static ProjetDetaille updateEntity(
            ProjetDetaille entity,
            ProjetDetailleUpdateDTO dto) {
        entity.setDescription(dto.description());
        entity.setTechnologie(dto.technologie());
        entity.setCoutProvisoire(dto.coutProvisoire());
        entity.setDateDebut(dto.dateDebut());
        return entity;
    }

    public static ProjetDetailleResponseDTO toDTO(
            ProjetDetaille entity) {
        if (entity == null) return null;

        return new ProjetDetailleResponseDTO(
            entity.getId(),
            entity.getDescription(),
            entity.getTechnologie(),
            entity.getCoutProvisoire(),
            entity.getDateDebut()
        );
    }
}
