package tn.esprit.backend.dto.request;

import jakarta.validation.constraints.NotBlank;

public record EntrepriseRequestDTO(
    @NotBlank String nom,
    String adresse
) {}
