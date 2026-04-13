package com.esprit.microservice.equipementmicroservice.controllers;

import com.esprit.microservice.equipementmicroservice.entites.Equipement;
import com.esprit.microservice.equipementmicroservice.entites.Etat;
import com.esprit.microservice.equipementmicroservice.services.EquipementService;
import lombok.AllArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/equipements")
@AllArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class EquipementController {

    private final EquipementService equipementService;
    private final Path uploadRoot = Paths.get("uploads", "equipements");

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Equipement addEquipement(
            @RequestParam String nom,
            @RequestParam String type,
            @RequestParam String description,
            @RequestParam Integer quantite,
            @RequestParam Etat etat,
            @RequestParam String dateAjout,
            @RequestParam(required = false) MultipartFile image
    ) throws IOException {

        Equipement equipement = new Equipement();
        equipement.setNom(nom);
        equipement.setType(type);
        equipement.setDescription(description);
        equipement.setQuantite(quantite);
        equipement.setEtat(etat);
        equipement.setDateAjout(LocalDate.parse(dateAjout));

        if (image != null && !image.isEmpty()) {
            Files.createDirectories(uploadRoot);

            String originalFilename = StringUtils.cleanPath(image.getOriginalFilename());
            String filename = UUID.randomUUID() + "-" + originalFilename;

            Path target = uploadRoot.resolve(filename);
            Files.copy(image.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            equipement.setImageUrl("/api/equipements/images/" + filename);
        }

        return equipementService.addEquipement(equipement);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Equipement updateEquipementMultipart(
            @PathVariable Long id,
            @RequestParam String nom,
            @RequestParam String type,
            @RequestParam String description,
            @RequestParam Integer quantite,
            @RequestParam Etat etat,
            @RequestParam String dateAjout,
            @RequestParam(required = false) MultipartFile image
    ) throws IOException {

        Equipement equipement = equipementService.getEquipementById(id);

        equipement.setNom(nom);
        equipement.setType(type);
        equipement.setDescription(description);
        equipement.setQuantite(quantite);
        equipement.setEtat(etat);
        equipement.setDateAjout(LocalDate.parse(dateAjout));

        if (image != null && !image.isEmpty()) {
            Files.createDirectories(uploadRoot);

            String originalFilename = StringUtils.cleanPath(image.getOriginalFilename());
            String filename = UUID.randomUUID() + "-" + originalFilename;

            Path target = uploadRoot.resolve(filename);
            Files.copy(image.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            equipement.setImageUrl("/api/equipements/images/" + filename);
        }

        return equipementService.updateEquipement(id, equipement);
    }

    @PutMapping("/{id}")
    public Equipement updateEquipementJson(
            @PathVariable Long id,
            @RequestBody Equipement equipement) {

        return equipementService.updateEquipement(id, equipement);
    }

    @DeleteMapping("/{id}")
    public void deleteEquipement(@PathVariable Long id) {
        equipementService.deleteEquipement(id);
    }

    @GetMapping("/{id}")
    public Equipement getEquipementById(@PathVariable Long id) {
        return equipementService.getEquipementById(id);
    }

    @GetMapping
    public List<Equipement> getAllEquipements() {
        return equipementService.getAllEquipements();
    }

    @GetMapping("/images/{filename:.+}")
    public ResponseEntity<Resource> getImage(@PathVariable String filename) throws IOException {
        Path file = uploadRoot.resolve(filename);

        if (!Files.exists(file)) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new UrlResource(file.toUri());
        String contentType = Files.probeContentType(file);

        if (contentType == null) {
            contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .body(resource);
    }

    @GetMapping("/{id}/disponible")
    public ResponseEntity<Boolean> isDisponible(@PathVariable Long id) {
        return ResponseEntity.ok(equipementService.isDisponible(id));
    }

    @GetMapping("/disponibles")
    public ResponseEntity<List<Equipement>> getEquipementsDisponibles() {
        return ResponseEntity.ok(equipementService.getEquipementsDisponibles());
    }

    @PutMapping("/{id}/etat")
    public ResponseEntity<Equipement> changerEtat(@PathVariable Long id,
                                                  @RequestParam Etat etat) {
        return ResponseEntity.ok(equipementService.changerEtat(id, etat));
    }

    @PutMapping("/{id}/decrementer")
    public ResponseEntity<Equipement> decrementerQuantite(@PathVariable Long id,
                                                          @RequestParam int quantite) {
        return ResponseEntity.ok(equipementService.decrementerQuantite(id, quantite));
    }

    @PutMapping("/{id}/incrementer")
    public ResponseEntity<Equipement> incrementerQuantite(@PathVariable Long id,
                                                          @RequestParam int quantite) {
        return ResponseEntity.ok(equipementService.incrementerQuantite(id, quantite));
    }



}