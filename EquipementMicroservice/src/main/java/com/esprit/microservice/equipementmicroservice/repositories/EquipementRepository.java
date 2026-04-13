package com.esprit.microservice.equipementmicroservice.repositories;

import com.esprit.microservice.equipementmicroservice.entites.Equipement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EquipementRepository extends JpaRepository<Equipement, Long> {
}
