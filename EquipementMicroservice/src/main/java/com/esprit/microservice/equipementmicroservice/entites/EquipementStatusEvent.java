package com.esprit.microservice.equipementmicroservice.entites;


import java.io.Serializable;

public class EquipementStatusEvent implements Serializable {
    private Long idEquipement;
    private String etat;

    public EquipementStatusEvent() {
    }

    public EquipementStatusEvent(Long idEquipement, String etat) {
        this.idEquipement = idEquipement;
        this.etat = etat;
    }

    public Long getIdEquipement() {
        return idEquipement;
    }

    public void setIdEquipement(Long idEquipement) {
        this.idEquipement = idEquipement;
    }

    public String getEtat() {
        return etat;
    }

    public void setEtat(String etat) {
        this.etat = etat;
    }
}