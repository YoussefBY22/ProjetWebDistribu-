package com.example.msevent.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

/**
 * DTO pour représenter un Equipement du microservice EquipementMicroservice.
 * Ce DTO est utilisé pour la communication synchrone via OpenFeign.
 *
 * Il permet à Event de ne pas dépendre directement de la classe Equipement
 * du microservice EquipementMicroservice.
 */
public class EquipementDTO {
    private Long idEquipement;
    private String nom;
    private String type;
    private String description;
    private Integer quantite;
    private String etat;
    private LocalDate dateAjout;
    private String imageUrl;

    public EquipementDTO() {}

    public EquipementDTO(Long idEquipement, String nom, String type, String description, Integer quantite, String etat, LocalDate dateAjout, String imageUrl) {
        this.idEquipement = idEquipement;
        this.nom = nom;
        this.type = type;
        this.description = description;
        this.quantite = quantite;
        this.etat = etat;
        this.dateAjout = dateAjout;
        this.imageUrl = imageUrl;
    }

    public Long getIdEquipement() { return idEquipement; }
    public void setIdEquipement(Long idEquipement) { this.idEquipement = idEquipement; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getQuantite() { return quantite; }
    public void setQuantite(Integer quantite) { this.quantite = quantite; }
    public String getEtat() { return etat; }
    public void setEtat(String etat) { this.etat = etat; }
    public LocalDate getDateAjout() { return dateAjout; }
    public void setDateAjout(LocalDate dateAjout) { this.dateAjout = dateAjout; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
