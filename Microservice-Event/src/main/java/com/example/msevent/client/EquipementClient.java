package com.example.msevent.client;

import com.example.msevent.dto.EquipementDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Client OpenFeign pour communiquer avec le microservice EquipementMicroservice.
 *
 * @FeignClient :
 * - name : "EquipementMicroservice" = le nom du service enregistré dans Eureka
 * - url : pas d'URL fixe, Eureka résout le nom du service automatiquement
 *
 * Cette interface définit les endpoints disponibles du microservice Equipement
 * que le microservice Event peut consommer.
 *
 * OpenFeign génère automatiquement une implémentation de ce client au runtime.
 */
@FeignClient(name = "EquipementMicroservice")
public interface EquipementClient {

    /**
     * Récupère tous les équipements disponibles.
     *
     * @return Liste de tous les équipements
     */
    @GetMapping("/api/equipements")
    List<EquipementDTO> getAllEquipements();

    /**
     * Récupère un équipement par son ID.
     *
     * @param id l'ID de l'équipement
     * @return l'équipement correspondant
     */
    @GetMapping("/api/equipements/{id}")
    EquipementDTO getEquipementById(@PathVariable Long id);

    /**
     * Vérifie la disponibilité d'une image d'équipement.
     * (Endpoint optionnel pour valider que les images sont accessibles)
     *
     * @param filename le nom du fichier d'image
     * @return la ressource image
     */
    @GetMapping("/api/equipements/images/{filename:.+}")
    byte[] getEquipementImage(@PathVariable String filename);
}
