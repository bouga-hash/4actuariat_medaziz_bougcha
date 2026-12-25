package tn.esprit.backend.dto.request;

import jakarta.validation.constraints.*;

public record EntrepriseUpdateDTO(
    @NotNull @Positive Long id,
    @NotBlank String nom,
    String adresse
) {}
