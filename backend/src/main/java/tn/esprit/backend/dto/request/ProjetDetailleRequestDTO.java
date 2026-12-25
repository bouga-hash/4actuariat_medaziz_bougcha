package tn.esprit.backend.dto.request;

import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDate;

public record ProjetDetailleRequestDTO(
    String description,
    String technologie,
    @PositiveOrZero Double coutProvisoire,
    LocalDate dateDebut
) {}
