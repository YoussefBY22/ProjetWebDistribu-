package com.example.demo.services;

import com.example.demo.clients.EquipementClient;
import com.example.demo.entities.Category;
import com.example.demo.entities.EquipementDTO;
import com.example.demo.entities.EquipementStatusEvent;
import com.example.demo.entities.Salle;
import com.example.demo.entities.SalleCreatedEvent;
import com.example.demo.messaging.SalleEventProducer;
import com.example.demo.repositories.SalleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SalleService implements ISalleService {
    @Autowired
    private SalleRepository salleRepository;
    @Autowired
    private EquipementClient equipementClient;
    @Autowired
    private SalleEventProducer salleEventProducer;

    @Override
    public Salle create(Salle salle) {
        Salle savedSalle = salleRepository.save(salle);

        SalleCreatedEvent event = new SalleCreatedEvent(
                savedSalle.getId(),
                savedSalle.getInfrastructureId(),
                savedSalle.getName(),
                "SALLE_CREATED"
        );

        try {
            salleEventProducer.publishSalleCreated(event);
            System.out.println("Event SALLE_CREATED envoyé avec succès");
        } catch (Exception e) {
            System.err.println("Erreur lors de l'envoi RabbitMQ : " + e.getMessage());
            e.printStackTrace();
        }

        return savedSalle;
    }

    @Override
    public List<Salle> getAll() {
        return salleRepository.findAll();
    }

    @Override
    public List<Salle> getByInfrastructureId(Long infraId) {
        return salleRepository.findByInfrastructureId(infraId);
    }

    @Override
    public Salle getById(Long id) {
        return salleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Salle not found"));
    }

    @Override
    public Salle update(Long id, Salle salle) {
        Salle existing = salleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Salle not found"));
        existing.setName(salle.getName());
        existing.setDescription(salle.getDescription());
        existing.setLocation(salle.getLocation());
        existing.setCategory(salle.getCategory());
        existing.setSurface(salle.getSurface());
        existing.setCapacity(salle.getCapacity());
        existing.setPrice(salle.getPrice());

        return salleRepository.save(existing);
    }

    @Override
    public void delete(Long id) {
        salleRepository.deleteById(id);
    }

    @Override
    public List<Salle> searchByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return getAll();
        }
        return salleRepository.findByNameContainingIgnoreCase(name.trim());
    }

    @Override
    public List<Salle> filterByCategory(Category category) {
        if (category == null) {
            return getAll();
        }
        return salleRepository.findByCategory(category);
    }

    @Override
    public List<Salle> filterByCapacityRange(Integer minCapacity, Integer maxCapacity) {
        if (minCapacity == null && maxCapacity == null) {
            return getAll();
        }
        if (minCapacity == null) minCapacity = 0;
        if (maxCapacity == null) maxCapacity = Integer.MAX_VALUE;
        return salleRepository.findByCapacityBetween(minCapacity, maxCapacity);
    }

    @Override
    public List<Salle> filterByLocation(String location) {
        if (location == null || location.trim().isEmpty()) {
            return getAll();
        }
        return salleRepository.findByLocationContainingIgnoreCase(location.trim());
    }

    @Override
    public List<Salle> searchAndFilter(String name, Category category, Integer minCapacity, Integer maxCapacity, String location) {
        return salleRepository.findSallesWithFilters(
                (name != null && !name.trim().isEmpty()) ? name.trim() : null,
                category,
                minCapacity,
                maxCapacity,
                (location != null && !location.trim().isEmpty()) ? location.trim() : null
        );
    }

    @Override
    public Salle assignInfrastructure(Long salleId, Long infrastructureId) {
        Salle salle = salleRepository.findById(salleId)
                .orElseThrow(() -> new RuntimeException("Salle not found"));

        salle.setInfrastructureId(infrastructureId);
        return salleRepository.save(salle);
    }

    public Salle affecterEquipementASalle(Long salleId, Long equipementId) {
        Salle salle = salleRepository.findById(salleId)
                .orElseThrow(() -> new RuntimeException("Salle non trouvée"));

        Boolean disponible = equipementClient.isDisponible(equipementId);
        if (disponible == null || !disponible) {
            throw new RuntimeException("Equipement non disponible");
        }

        salle.getEquipementIds().add(equipementId);
        return salleRepository.save(salle);
    }

    public List<EquipementDTO> getEquipementsDeSalle(Long salleId) {
        Salle salle = salleRepository.findById(salleId)
                .orElseThrow(() -> new RuntimeException("Salle non trouvée"));

        return salle.getEquipementIds()
                .stream()
                .map(equipementClient::getEquipementById)
                .toList();
    }

    @Override
    public void handleEquipementStatus(EquipementStatusEvent event) {
        if ("PANNE".equals(event.getEtat()) || "MAINTENANCE".equals(event.getEtat())) {
            List<Salle> salles = salleRepository.findAll();

            for (Salle salle : salles) {
                if (salle.getEquipementIds().contains(event.getIdEquipement())) {
                    salle.getEquipementIds().remove(event.getIdEquipement());
                    salleRepository.save(salle);
                }
            }
        }
    }

    @Override
    public void retirerEquipement(Long salleId, Long equipementId) {
        Salle salle = salleRepository.findById(salleId)
                .orElseThrow(() -> new RuntimeException("Salle non trouvée"));

        salle.getEquipementIds().remove(equipementId);
        salleRepository.save(salle);
    }

}

