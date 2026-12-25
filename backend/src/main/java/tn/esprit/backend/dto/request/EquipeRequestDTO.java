package tn.esprit.backend.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record EquipeRequestDTO(
    @NotBlank String nom,
    String specialite,
    @Valid EntrepriseReference entreprise
) {
    public record EntrepriseReference(
        @NotNull @Positive Long id
    ) {}
}
