package com.example.demo.services;

import com.example.demo.entities.Category;
import com.example.demo.entities.EquipementStatusEvent;
import com.example.demo.entities.Salle;

import java.util.List;

public interface ISalleService {
    Salle create(Salle salle);

    List<Salle> getAll();

    List<Salle> getByInfrastructureId(Long infraId);

    Salle getById(Long id);

    Salle update(Long id, Salle salle);

    void delete(Long id);

    List<Salle> searchByName(String name);

    List<Salle> filterByCategory(Category category);

    List<Salle> filterByCapacityRange(Integer minCapacity, Integer maxCapacity);

    List<Salle> filterByLocation(String location);

    List<Salle> searchAndFilter(String name, Category category, Integer minCapacity, Integer maxCapacity, String location);

    Salle assignInfrastructure(Long salleId, Long infrastructureId);

    void handleEquipementStatus(EquipementStatusEvent event);

    void retirerEquipement(Long salleId, Long equipementId);
}
