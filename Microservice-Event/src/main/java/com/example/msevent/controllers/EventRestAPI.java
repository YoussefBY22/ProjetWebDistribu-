package com.example.msevent.controllers;

import com.example.msevent.dto.EventStatisticsDTO;
import com.example.msevent.dto.InfrastructureAvailabilityDTO;
import com.example.msevent.dto.InfrastructureDTO;
import com.example.msevent.entites.Event;
import com.example.msevent.services.IEventService;
import com.example.msevent.services.EquipementRemoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;

/**
 * RestAPI Controller pour les événements.
 * C'est ici que se trouvent tous les endpoints (les URLs) que le client va appeler.
 *
 * @RestController indique à Spring que c'est un API REST.
 * @RequestMapping("/events") définit que tous les endpoints commencent par /events
 * @RefreshScope permet que les propriétés @Value soient rechargées dynamiquement
 */
@RestController
@RequestMapping("/events")
@RefreshScope
@CrossOrigin(origins = "http://localhost:4200")
public class EventRestAPI {

    @Autowired
    private IEventService eventService;

    /**
     * Propriété injectée depuis le Config Server.
     * Contient le message de bienvenue personnalisé pour ce microservice.
     * Source: http://localhost:8888/msevent.properties
     * Propriété: welcome.message
     */
    @Value("${welcome.message}")
    private String welcomeMessage;

    // ==================== INFORMATIONS ====================

    /**
     * Endpoint simple pour vérifier que le microservice est actif
     * URL: GET http://localhost:8090/events/hello
     */
    @GetMapping("/hello")
    public ResponseEntity<String> sayHello() {
        return ResponseEntity.ok("Bienvenue au microservice MSEvent!");
    }

    /**
     * Endpoint pour récupérer le message de bienvenue du Config Server.
     * URL: GET /events/welcome
     * Retourne: Le message de bienvenue configuré centralement
     * Cet endpoint prouve que la configuration est bien injectée depuis le Config Server.
     */
    @GetMapping("/welcome")
    public ResponseEntity<String> welcome() {
        return ResponseEntity.ok(welcomeMessage);
    }

    // ==================== CRUD - CREATE ====================

    /**
     * Créer un nouvel événement
     * URL: POST http://localhost:8090/events/create
     * Body: JSON de l'événement
     * Retourne: 201 CREATED avec l'événement créé
     */
    @PostMapping("/create")
    public ResponseEntity<Event> createEvent(@Valid @RequestBody Event event) {
        try {
            Event createdEvent = eventService.createEvent(event);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdEvent);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    // ==================== CRUD - READ ====================

    /**
     * Récupérer tous les événements
     * URL: GET http://localhost:8090/events
     * Retourne: 200 OK avec la liste de tous les événements
     */
    @GetMapping
    public ResponseEntity<List<Event>> getAllEvents() {
        List<Event> events = eventService.getAllEvents();
        if (events.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(events);
    }

    /**
     * Récupérer un événement par son ID
     * URL: GET http://localhost:8090/events/{id}
     * Paramètre: {id} - l'ID de l'événement
     * Retourne: 200 OK avec l'événement, ou 404 NOT FOUND
     */
    @GetMapping("/{id}")
    public ResponseEntity<Event> getEventById(@PathVariable Long id) {
        Optional<Event> event = eventService.getEventById(id);
        return event.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{eventId}/assign-infrastructure/{infrastructureId}")
    public ResponseEntity<?> assignInfrastructure(@PathVariable Long eventId, @PathVariable Long infrastructureId) {
        try {
            return ResponseEntity.ok(eventService.assignInfrastructure(eventId, infrastructureId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Erreur lors de l'affectation de l'infrastructure");
        }
    }

    @DeleteMapping("/{eventId}/infrastructure")
    public ResponseEntity<?> removeInfrastructureAssignment(@PathVariable Long eventId) {
        try {
            return ResponseEntity.ok(eventService.removeInfrastructureAssignment(eventId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // ==================== CRUD - UPDATE ====================

    /**
     * Modifier un événement
     * URL: PUT http://localhost:8090/events/{id}
     * Paramètre: {id} - l'ID de l'événement
     * Body: JSON avec les nouveaux champs
     * Retourne: 200 OK avec l'événement modifié, ou 404 NOT FOUND
     */
    @PutMapping("/{id}")
    public ResponseEntity<Event> updateEvent(@PathVariable Long id, @Valid @RequestBody Event event) {
        try {
            Event updatedEvent = eventService.updateEvent(id, event);
            return ResponseEntity.ok(updatedEvent);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ==================== CRUD - DELETE ====================

    /**
     * Supprimer un événement
     * URL: DELETE http://localhost:8090/events/{id}
     * Paramètre: {id} - l'ID de l'événement
     * Retourne: 204 NO CONTENT ou 404 NOT FOUND
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
        try {
            eventService.deleteEvent(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ==================== RECHERCHE INTELLIGENTE ====================

    /**
     * Rechercher des événements avec un texte
     * URL: GET http://localhost:8090/events/search?searchText=votre_texte
     * Paramètre: searchText - le texte à rechercher
     * Retourne: 200 OK avec les événements trouvés
     */
    @GetMapping("/search/by-text")
    public ResponseEntity<List<Event>> searchEvents(
            @RequestParam(name = "searchText", required = false) String searchText) {
        List<Event> events = eventService.searchEvents(searchText);
        if (events.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(events);
    }

    // ==================== STATISTIQUES ====================

    /**
     * Récupérer les statistiques sur les événements
     * URL: GET http://localhost:8090/events/stats
     * Retourne: 200 OK avec les statistiques
     */
    @GetMapping("/stats/all")
    public ResponseEntity<EventStatisticsDTO> getStatistics() {
        EventStatisticsDTO stats = eventService.getStatistics();
        return ResponseEntity.ok(stats);
    }

    // ==================== FILTRER PAR STATUS ====================

    /**
     * Récupérer les événements avec un status spécifique
     * URL: GET http://localhost:8090/events/filter/status?status=UPCOMING
     * Paramètre: status - UPCOMING, ONGOING, FINISHED, CANCELLED
     * Retourne: 200 OK avec les événements du status donné
     */
    @GetMapping("/filter/status")
    public ResponseEntity<List<Event>> getEventsByStatus(
            @RequestParam(name = "status") String status) {
        List<Event> events = eventService.getEventsByStatus(status);
        if (events.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(events);
    }

    // ==================== GESTION DES PARTICIPANTS ====================

    /**
     * Ajouter un participant à un événement
     * URL: PUT http://localhost:8090/events/{id}/add-participant
     * Paramètre: {id} - l'ID de l'événement
     * Retourne: 200 OK avec l'événement modifié
     */
    @PutMapping("/{id}/add-participant")
    public ResponseEntity<Event> addParticipant(@PathVariable Long id) {
        try {
            Event event = eventService.addParticipant(id);
            return ResponseEntity.ok(event);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Retirer un participant d'un événement
     * URL: PUT http://localhost:8090/events/{id}/remove-participant
     * Paramètre: {id} - l'ID de l'événement
     * Retourne: 200 OK avec l'événement modifié
     */
    @PutMapping("/{id}/remove-participant")
    public ResponseEntity<Event> removeParticipant(@PathVariable Long id) {
        try {
            Event event = eventService.removeParticipant(id);
            return ResponseEntity.ok(event);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ==================== INTÉGRATION OpenFeign - EQUIPEMENT ====================

    @Autowired
    private EquipementRemoteService equipementRemoteService;

    /**
     * Endpoint pour récupérer la liste de tous les équipements disponibles
     * du microservice EquipementMicroservice via OpenFeign.
     *
     * URL: GET http://localhost:8090/events/equipements/all
     * Retourne: Liste de tous les équipements
     */
    @GetMapping("/equipements/all")
    public ResponseEntity<?> getAllEquipementsFromMicroservice() {
        try {
            return ResponseEntity.ok(equipementRemoteService.getAllEquipements());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Erreur: Le microservice Equipement est indisponible - " + e.getMessage());
        }
    }

    /**
     * Endpoint pour récupérer un seul équipement par son ID
     * du microservice EquipementMicroservice via OpenFeign.
     *
     * URL: GET http://localhost:8090/events/equipements/{id}
     * @param id l'ID de l'équipement
     * Retourne: L'équipement correspondant
     */
    @GetMapping("/equipements/{id}")
    public ResponseEntity<?> getEquipementFromMicroservice(@PathVariable Long id) {
        try {
            var equipement = equipementRemoteService.getEquipementById(id);
            if (equipement == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(equipement);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Erreur: Le microservice Equipement est indisponible");
        }
    }

    /**
     * Endpoint pour vérifier la disponibilité d'un équipement (synchrone OpenFeign).
     * Cet endpoint teste la communication entre Event et EquipementMicroservice.
     *
     * URL: GET http://localhost:8090/events/equipements/{id}/disponible
     * @param id l'ID de l'équipement
     * Retourne: true si l'équipement est disponible, false sinon
     */
    @GetMapping("/equipements/{id}/disponible")
    public ResponseEntity<?> isEquipementAvailable(@PathVariable Long id) {
        try {
            boolean available = equipementRemoteService.isEquipementAvailable(id);
            return ResponseEntity.ok(new java.util.HashMap<String, Object>() {{
                put("idEquipement", id);
                put("disponible", available);
                put("message", available ? "Equipement disponible" : "Equipement indisponible");
            }});
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Erreur: Le microservice Equipement est indisponible");
        }
    }

    @GetMapping("/infrastructures/all")
    public ResponseEntity<?> getAllInfrastructures() {
        try {
            List<InfrastructureDTO> infrastructures = eventService.getAllInfrastructures();
            return ResponseEntity.ok(infrastructures);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Erreur: Le microservice Infrastructure est indisponible - " + e.getMessage());
        }
    }

    @GetMapping("/infrastructures/{id}")
    public ResponseEntity<?> getInfrastructureById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(eventService.getInfrastructureById(id));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Erreur: Le microservice Infrastructure est indisponible");
        }
    }

    @GetMapping("/{eventId}/infrastructures/availability")
    public ResponseEntity<?> getInfrastructuresAvailability(@PathVariable Long eventId) {
        try {
            List<InfrastructureAvailabilityDTO> availability = eventService.getInfrastructureAvailabilityForEvent(eventId);
            return ResponseEntity.ok(availability);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Erreur: Le microservice Infrastructure est indisponible");
        }
    }
}
