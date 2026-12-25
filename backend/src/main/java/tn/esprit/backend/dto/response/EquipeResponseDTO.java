package tn.esprit.backend.dto.response;

public record EquipeResponseDTO(
    Long id,
    String nom,
    String specialite,
    EntrepriseResponseDTO entreprise
) {}
