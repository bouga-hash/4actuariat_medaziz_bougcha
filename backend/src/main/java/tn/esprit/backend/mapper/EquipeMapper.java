package tn.esprit.backend.mapper;

import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.dto.request.*;
import tn.esprit.backend.dto.response.*;

public final class EquipeMapper {

    private EquipeMapper() {}

    public static Equipe toEntity(
            EquipeRequestDTO dto, Entreprise entreprise) {
        return Equipe.builder()
            .nom(dto.nom())
            .specialite(dto.specialite())
            .entreprise(entreprise)
            .build();
    }

    public static Equipe updateEntity(
            Equipe entity,
            EquipeUpdateDTO dto,
            Entreprise entreprise) {
        entity.setNom(dto.nom());
        entity.setSpecialite(dto.specialite());
        entity.setEntreprise(entreprise);
        return entity;
    }

    public static EquipeResponseDTO toDTO(Equipe entity) {
        if (entity == null) return null;

        return new EquipeResponseDTO(
            entity.getId(),
            entity.getNom(),
            entity.getSpecialite(),
            EntrepriseMapper.toDTO(entity.getEntreprise())
        );
    }
}
