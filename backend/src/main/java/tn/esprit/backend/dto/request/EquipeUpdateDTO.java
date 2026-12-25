package tn.esprit.backend.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record EquipeUpdateDTO(
    @NotNull @Positive Long id,
    @NotBlank String nom,
    String specialite,
    @Valid EquipeRequestDTO.EntrepriseReference entreprise
) {}
