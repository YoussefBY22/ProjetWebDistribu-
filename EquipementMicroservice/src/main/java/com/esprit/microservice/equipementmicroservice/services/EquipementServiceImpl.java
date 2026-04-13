package com.esprit.microservice.equipementmicroservice.services;

import com.esprit.microservice.equipementmicroservice.entites.Equipement;
import com.esprit.microservice.equipementmicroservice.entites.EquipementStatusEvent;
import com.esprit.microservice.equipementmicroservice.entites.Etat;
import com.esprit.microservice.equipementmicroservice.messaging.EquipementProducer;
import com.esprit.microservice.equipementmicroservice.repositories.EquipementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EquipementServiceImpl implements EquipementService {

    @Autowired
    private EquipementRepository equipementRepository;
    @Autowired
    private  EquipementProducer equipementProducer;

    @Override
    public Equipement addEquipement(Equipement equipement) {
        return equipementRepository.save(equipement);
    }

    @Override
    public List<Equipement> getAllEquipements() {
        return equipementRepository.findAll();
    }

    @Override
    public Equipement getEquipementById(Long id) {
        return equipementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Equipement non trouvé"));
    }

    @Override
    public Equipement updateEquipement(Long id, Equipement equipement) {
        Equipement existing = getEquipementById(id);
        existing.setNom(equipement.getNom());
        existing.setType(equipement.getType());
        existing.setDescription(equipement.getDescription());
        existing.setQuantite(equipement.getQuantite());
        existing.setEtat(equipement.getEtat());
        existing.setDateAjout(equipement.getDateAjout());
        existing.setImageUrl(equipement.getImageUrl());
        return equipementRepository.save(existing);
    }

    @Override
    public void deleteEquipement(Long id) {
        equipementRepository.deleteById(id);
    }

    @Override
    public boolean isDisponible(Long id) {
        Equipement equipement = getEquipementById(id);
        return equipement.getEtat() == Etat.DISPONIBLE && equipement.getQuantite() != null && equipement.getQuantite() > 0;
    }

    @Override
    public List<Equipement> getEquipementsDisponibles() {
        return equipementRepository.findAll()
                .stream()
                .filter(e -> e.getEtat() == Etat.DISPONIBLE && e.getQuantite() != null && e.getQuantite() > 0)
                .toList();
    }

    @Override
    public Equipement changerEtat(Long id, Etat nouvelEtat) {
        Equipement equipement = getEquipementById(id);
        equipement.setEtat(nouvelEtat);

        if (nouvelEtat == Etat.PANNE || nouvelEtat == Etat.MAINTENANCE) {
            equipement.setQuantite(0);
        }

        Equipement saved = equipementRepository.save(equipement);

        EquipementStatusEvent event = new EquipementStatusEvent(
                saved.getIdEquipement(),
                saved.getEtat().name()
        );

        equipementProducer.sendEquipementStatus(event);

        return saved;
    }

    @Override
    public Equipement decrementerQuantite(Long id, int quantite) {

        Equipement equipement = getEquipementById(id);

        if (quantite <= 0)
            throw new RuntimeException("La quantité à retirer doit être positive");

        if (equipement.getQuantite() < quantite)
            throw new RuntimeException("Quantité insuffisante");

        Etat ancienEtat = equipement.getEtat();

        equipement.setQuantite(equipement.getQuantite() - quantite);

        if (equipement.getQuantite() == 0) {
            equipement.setEtat(Etat.MAINTENANCE);
        }

        Equipement saved = equipementRepository.save(equipement);

        if (!ancienEtat.equals(saved.getEtat())) {
            EquipementStatusEvent event =
                    new EquipementStatusEvent(
                            saved.getIdEquipement(),
                            saved.getEtat().name()
                    );

            equipementProducer.sendEquipementStatus(event);
        }

        return saved;
    }

    @Override
    public Equipement incrementerQuantite(Long id, int quantite) {
        Equipement equipement = getEquipementById(id);

        if (quantite <= 0) {
            throw new RuntimeException("La quantité à ajouter doit être positive");
        }

        equipement.setQuantite(equipement.getQuantite() + quantite);

        if (equipement.getQuantite() > 0 && equipement.getEtat() != Etat.DISPONIBLE) {
            equipement.setEtat(Etat.DISPONIBLE);
        }

        return equipementRepository.save(equipement);
    }


}
