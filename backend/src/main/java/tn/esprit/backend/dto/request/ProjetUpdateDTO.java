package tn.esprit.backend.dto.request;

import jakarta.validation.constraints.*;

public record ProjetUpdateDTO(
    @NotNull @Positive Long id,
    @NotBlank String sujet
) {}
