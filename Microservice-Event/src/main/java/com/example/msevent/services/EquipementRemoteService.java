package com.example.msevent.services;

import com.example.msevent.client.EquipementClient;
import com.example.msevent.dto.EquipementDTO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service pour gérer la communication avec le microservice EquipementMicroservice.
 *
 * Ce service utilise OpenFeign (EquipementClient) pour faire des appels synchrones
 * au microservice Equipement.
 *
 * Exemple d'utilisation dans EventService :
 *     EquipementDTO equipement = equipementRemoteService.getEquipementById(1L);
 */
@Service
public class EquipementRemoteService {

    private final EquipementClient equipementClient;

    public EquipementRemoteService(EquipementClient equipementClient) {
        this.equipementClient = equipementClient;
    }

    /**
     * Récupère tous les équipements disponibles du microservice EquipementMicroservice.
     *
     * @return Liste de tous les équipements
     */
    public List<EquipementDTO> getAllEquipements() {
        return equipementClient.getAllEquipements();
    }

    /**
     * Récupère un équipement spécifique par son ID.
     *
     * @param id l'ID de l'équipement
     * @return l'équipement si trouvé, sinon null
     */
    public EquipementDTO getEquipementById(Long id) {
        try {
            return equipementClient.getEquipementById(id);
        } catch (Exception e) {
            System.err.println("Erreur lors de la récupération de l'équipement " + id);
            return null;
        }
    }

    /**
     * Vérifie si un équipement est disponible (quantité > 0).
     *
     * @param id l'ID de l'équipement
     * @return true si l'équipement est disponible
     */
    public boolean isEquipementAvailable(Long id) {
        EquipementDTO equipement = getEquipementById(id);
        return equipement != null && equipement.getQuantite() > 0;
    }
}