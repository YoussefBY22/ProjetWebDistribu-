package com.esprit.microservice.equipementmicroservice.entites;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Equipement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEquipement;
    private String nom;
    private String type;
    private String description;
    private Integer quantite;
    @Enumerated(EnumType.STRING)
    private Etat etat;
    private LocalDate dateAjout;
    private String imageUrl;
}