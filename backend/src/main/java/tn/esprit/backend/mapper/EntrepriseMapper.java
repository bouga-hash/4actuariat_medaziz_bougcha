package tn.esprit.backend.mapper;

import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.dto.request.*;
import tn.esprit.backend.dto.response.*;

public final class EntrepriseMapper {

    private EntrepriseMapper() {}

    public static Entreprise toEntity(EntrepriseRequestDTO dto) {
        return Entreprise.builder()
            .nom(dto.nom())
            .adresse(dto.adresse())
            .build();
    }

    public static Entreprise updateEntity(
            Entreprise entity, EntrepriseUpdateDTO dto) {
        entity.setNom(dto.nom());
        entity.setAdresse(dto.adresse());
        return entity;
    }

    public static EntrepriseResponseDTO toDTO(Entreprise entity) {
        if (entity == null) return null;

        return new EntrepriseResponseDTO(
            entity.getId(),
            entity.getNom(),
            entity.getAdresse()
        );
    }
}
