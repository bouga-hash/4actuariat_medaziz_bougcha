package tn.esprit.backend.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ProjetRequestDTO(
    @NotBlank String sujet
) {}
