package tn.esprit.reclamation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReclamationMessageDto {
    private Long id;
    private String title;
    private String description;
    private String status;
    private String priority;
    private Long clientId;
    private Long salleId;
    private String assignedAgent;
    private Instant createdAt;
    private Instant updatedAt;
}