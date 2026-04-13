package tn.esprit.reclamation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.esprit.reclamation.domain.ReclamationPriority;

public record ReclamationRequest(
        @NotBlank @Size(max = 120) String title,
        @NotBlank @Size(max = 1200) String description,
        @NotNull Long clientId,
        ReclamationPriority priority
) {
}
