package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReclamationDto {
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
