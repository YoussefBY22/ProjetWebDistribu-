package tn.esprit.reclamation.dto;

import tn.esprit.reclamation.domain.Reclamation;

import java.time.Instant;

public record ReclamationResponse(
        Long id,
        String title,
        String description,
        String status,
        String priority,
        Long clientId,
        Long salleId,
        String assignedAgent,
        Instant createdAt,
        Instant updatedAt
) {
    public static ReclamationResponse fromEntity(Reclamation reclamation) {
        return new ReclamationResponse(
                reclamation.getId(),
                reclamation.getTitle(),
                reclamation.getDescription(),
                reclamation.getStatus().name(),
                reclamation.getPriority().name(),
                reclamation.getClientId(),
                reclamation.getSalleId(),
                reclamation.getAssignedAgent(),
                reclamation.getCreatedAt(),
                reclamation.getUpdatedAt()
        );
    }
}
