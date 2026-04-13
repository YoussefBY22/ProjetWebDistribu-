package com.example.demo.clients;


import com.example.demo.entities.EquipementDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "EquipementMicroservice")
public interface EquipementClient {

    @GetMapping("/api/equipements/{id}")
    EquipementDTO getEquipementById(@PathVariable("id") Long id);

    @GetMapping("/api/equipements/{id}/disponible")
    Boolean isDisponible(@PathVariable("id") Long id);

    @GetMapping("/api/equipements/disponibles")
    List<EquipementDTO> getEquipementsDisponibles();
}