package com.esprit.microservice.equipementmicroservice.services;

import com.esprit.microservice.equipementmicroservice.entites.Equipement;
import com.esprit.microservice.equipementmicroservice.entites.Etat;

import java.util.List;

public interface EquipementService {
    Equipement addEquipement(Equipement equipement);
    List<Equipement> getAllEquipements();
    Equipement getEquipementById(Long id);
    Equipement updateEquipement(Long id, Equipement equipement);
    void deleteEquipement(Long id);
    boolean isDisponible(Long id);
    List<Equipement> getEquipementsDisponibles();
    Equipement changerEtat(Long id, Etat nouvelEtat);
    Equipement decrementerQuantite(Long id, int quantite);
    Equipement incrementerQuantite(Long id, int quantite);

}
