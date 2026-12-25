package tn.esprit.backend.dto.request;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record ProjetDetailleUpdateDTO(
    @NotNull @Positive Long id,
    String description,
    String technologie,
    @PositiveOrZero Double coutProvisoire,
    LocalDate dateDebut
) {}
