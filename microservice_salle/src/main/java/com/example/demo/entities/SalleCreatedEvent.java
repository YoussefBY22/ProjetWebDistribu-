package com.example.demo.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SalleCreatedEvent {
    private Long salleId;
    private Long infrastructureId;
    private String salleName;
    private String action;
}
