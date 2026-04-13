package esprit.tn.microservice_infrastructure.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import esprit.tn.microservice_infrastructure.DTO.*;

import esprit.tn.microservice_infrastructure.entites.Infrastructure;
import esprit.tn.microservice_infrastructure.services.IServiceInfrastructure;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/infrastructures")
//@CrossOrigin(origins = "*") // Autorise les requêtes depuis n'importe quel frontend
public class InfrastructureController {

    @Autowired
    private IServiceInfrastructure infrastructureService;
    @Autowired
    private ObjectMapper objectMapper;


    // ==================== CRUD ====================

    // 1. Ajouter une infrastructure
    // POST http://localhost:8080/api/infrastructures
//    @PostMapping
//    public ResponseEntity<Infrastructure> createInfrastructure(@RequestBody Infrastructure infrastructure) {
//        Infrastructure createdInfra = infrastructureService.addInfrastructure(infrastructure);
//        return new ResponseEntity<>(createdInfra, HttpStatus.CREATED);
//    }

    // 2. Récupérer toutes les infrastructures
    // GET http://localhost:8080/api/infrastructures
    @GetMapping
    public List<Infrastructure> getAllInfrastructures() {
        return infrastructureService.getAllInfrastructures();
    }

    // 3. Récupérer une infrastructure par ID
    // GET http://localhost:8080/api/infrastructures/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Infrastructure> getInfrastructureById(@PathVariable Long id) {
        Infrastructure infra = infrastructureService.getInfrastructureById(id);
        if (infra != null) {
            return ResponseEntity.ok(infra);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Infrastructure> update(
            @PathVariable Long id,
            @RequestPart("data") String dataJson, // Le JSON contenant les champs texte + les images existantes
            @RequestPart(value = "files", required = false) List<MultipartFile> files // Les NOUVELLES images
    ) {
        try {
            // 1. Conversion du JSON String en DTO
            InfrastructureDto dto = objectMapper.readValue(dataJson, InfrastructureDto.class);

            // 2. Appel du service de modification
            Infrastructure updatedInfra = infrastructureService.modifierAvecImages(id, dto, files);

            return ResponseEntity.ok(updatedInfra);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build(); // Ou return ResponseEntity.status(500).body(null);
        }
    }

    // 5. Supprimer une infrastructure
    // DELETE http://localhost:8080/api/infrastructures/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInfrastructure(@PathVariable Long id) {
        infrastructureService.deleteInfrastructure(id);
        return ResponseEntity.noContent().build();
    }

    // ==================== RECHERCHE & FILTRES ====================

    // 6. Rechercher par nom (contient le texte)
    // GET http://localhost:8080/api/infrastructures/search?name=gym
    @GetMapping("/search")
    public List<Infrastructure> searchByName(@RequestParam String name) {
        return infrastructureService.searchByName(name);
    }

    // 7. Filtrer par Ville
    // GET http://localhost:8080/api/infrastructures/filter/city?city=Paris
    @GetMapping("/filter/city")
    public List<Infrastructure> filterByCity(@RequestParam String city) {
        return infrastructureService.filterByCity(city);
    }

    // 8. Filtrer par Code Postal
    // GET http://localhost:8080/api/infrastructures/filter/postalCode?code=75000
    @GetMapping("/filter/postalCode")
    public List<Infrastructure> filterByPostalCode(@RequestParam String code) {
        return infrastructureService.filterByPostalCode(code);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Infrastructure> create(
            @RequestPart("data") String dataJson, // <--- On reçoit une String !
            @RequestPart(value = "files", required = false) List<MultipartFile> files
    ) {
        try {
            // On convertit manuellement la String en DTO
            InfrastructureDto dto = objectMapper.readValue(dataJson, InfrastructureDto.class);

            Infrastructure savedInfra = infrastructureService.creerAvecImages(dto, files);
            return ResponseEntity.ok(savedInfra);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }
//communcation with salle syncorne :
@GetMapping("/{id}/salles")
@Operation(
        summary = "Lister les salles d'une infrastructure",
        description = "Récupère la liste complète des salles rattachées à un ID d'infrastructure via OpenFeign"
)
public ResponseEntity<InfrastructureWithSalles> getInfraWithSalles(@PathVariable Long id) {
    return ResponseEntity.ok(infrastructureService.getInfraWithSalles(id));
}

    @PostMapping("/{infraId}/salles")
    public ResponseEntity<SalleDto> affecterSalleAInfrastructure(
            @PathVariable Long infraId,
            @RequestBody SalleCreateDto salleDto) {

        return ResponseEntity.ok(
                infrastructureService.affecterSalleAInfrastructure(infraId, salleDto)
        );
    }
}