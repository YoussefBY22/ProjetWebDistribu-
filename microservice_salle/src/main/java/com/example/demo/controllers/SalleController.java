package com.example.demo.controllers;

import com.example.demo.dto.ReclamationDto;
import com.example.demo.entities.Category;
import com.example.demo.entities.EquipementDTO;
import com.example.demo.entities.Salle;
import com.example.demo.entities.SalleCreateDto;
import com.example.demo.services.ISalleService;
import com.example.demo.services.SalleReclamationService;
import com.example.demo.services.SalleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/salle")
public class SalleController {
    @Autowired
    private ISalleService service;
    @Autowired
    private SalleService salleService;
    @Autowired
    private SalleReclamationService salleReclamationService;


    @PostMapping("/addSalle")
    public Salle create(@RequestBody Salle salle){
        return service.create(salle);
    }

    @GetMapping("/getAllSalle")
    public List<Salle> getAll(){
        return service.getAll();
    }

    @GetMapping("/getSalleById/{id}")
    public Salle getById(@PathVariable Long id){
        return service.getById(id);
    }

    @PutMapping("/updateSalle/{id}")
    public Salle update(@PathVariable Long id, @RequestBody Salle salle){
        return service.update(id, salle);
    }
    @DeleteMapping("/deleteSalle/{id}")
    public void delete(@PathVariable Long id){
        service.delete(id);
    }

    @GetMapping("/search")
    public List<Salle> searchByName(@RequestParam(required = false) String name) {
        return service.searchByName(name);
    }

    @GetMapping("/filter/category")
    public List<Salle> filterByCategory(@RequestParam Category category) {
        return service.filterByCategory(category);
    }

    @GetMapping("/filter/capacity")
    public List<Salle> filterByCapacity(@RequestParam(required = false) Integer minCapacity,
                                        @RequestParam(required = false) Integer maxCapacity) {
        return service.filterByCapacityRange(minCapacity, maxCapacity);
    }

    @GetMapping("/filter/location")
    public List<Salle> filterByLocation(@RequestParam String location) {
        return service.filterByLocation(location);
    }

    @GetMapping("/search-filter")
    public List<Salle> searchAndFilter(@RequestParam(required = false) String name,
                                       @RequestParam(required = false) Category category,
                                       @RequestParam(required = false) Integer minCapacity,
                                       @RequestParam(required = false) Integer maxCapacity,
                                       @RequestParam(required = false) String location) {
        return service.searchAndFilter(name, category, minCapacity, maxCapacity, location);
    }

    @PostMapping("/{salleId}/equipements/{equipementId}")
    public ResponseEntity<Salle> affecterEquipementASalle(@PathVariable Long salleId,
                                                          @PathVariable Long equipementId) {
        return ResponseEntity.ok(salleService.affecterEquipementASalle(salleId, equipementId));
    }

    @GetMapping("/{salleId}/equipements")
    public ResponseEntity<List<EquipementDTO>> getEquipementsDeSalle(@PathVariable Long salleId) {
        return ResponseEntity.ok(salleService.getEquipementsDeSalle(salleId));
    }

    @DeleteMapping("/{salleId}/equipements/{equipementId}")
    public ResponseEntity<?> retirerEquipement(@PathVariable Long salleId, @PathVariable Long equipementId) {
        salleService.retirerEquipement(salleId, equipementId);
        return ResponseEntity.ok().build();
    }

    // communication with infra :
    @GetMapping("/byInfrastructure/{infraId}")
    public List<Salle> getSallesByInfrastructure(@PathVariable Long infraId) {
        return service.getByInfrastructureId(infraId);
    }
    @PostMapping("/infrastructure/{infraId}")
    public Salle createSalleForInfrastructure(@PathVariable Long infraId,
                                              @RequestBody SalleCreateDto dto) {
        if (dto.getId() != null) {
            return service.assignInfrastructure(dto.getId(), infraId);
        }

        Salle salle = new Salle();
        salle.setName(dto.getName());
        salle.setDescription(dto.getDescription());
        salle.setLocation(dto.getLocation());
        salle.setCategory(dto.getCategory());
        salle.setSurface(dto.getSurface());
        salle.setCapacity(dto.getCapacity());
        salle.setPrice(dto.getPrice());
        salle.setInfrastructureId(infraId);

        return service.create(salle);
    }

    @GetMapping("/{salleId}/reclamations/feign")
    public ResponseEntity<List<ReclamationDto>> getReclamationsUsingFeign(@PathVariable Long salleId) {
        List<ReclamationDto> reclamations = salleReclamationService.getReclamationsForSalleUsingFeign(salleId);
        return ResponseEntity.ok(reclamations);
    }

    @PostMapping("/{salleId}/reclamations/feign")
    public ResponseEntity<ReclamationDto> createReclamationUsingFeign(
            @PathVariable Long salleId,
            @RequestBody ReclamationDto reclamation) {
        reclamation.setSalleId(salleId);
        ReclamationDto created = salleReclamationService.createReclamationUsingFeign(reclamation);
        return ResponseEntity.ok(created);
    }

    @PostMapping("/{salleId}/reclamations/rabbitmq")
    public ResponseEntity<String> createReclamationUsingRabbitMQ(
            @PathVariable Long salleId,
            @RequestBody ReclamationDto reclamation) {
        reclamation.setSalleId(salleId);
        salleReclamationService.createReclamationUsingRabbitMQ(reclamation);
        return ResponseEntity.ok("Reclamation sent via RabbitMQ successfully");
    }

    @PostMapping("/{salleId}/request-info/rabbitmq")
    public ResponseEntity<String> requestSalleInfoUsingRabbitMQ(
            @PathVariable Long salleId,
            @RequestParam String message) {
        salleReclamationService.requestSalleInformationUsingRabbitMQ(salleId, message);
        return ResponseEntity.ok("Salle information request sent via RabbitMQ successfully");
    }
}

