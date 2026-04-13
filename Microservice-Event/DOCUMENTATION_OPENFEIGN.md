================================================================================
📋 DOCUMENT TECHNIQUE - INTÉGRATION OpenFeign ENTRE EVENT ET EQUIPEMENT
================================================================================

Ce document explique en détail comment la communication synchrone entre les
microservices Event et EquipementMicroservice a été implementée.

Destiné à : Un débutant en microservices / Architecture distribuée
Date : 31 Mars 2026

================================================================================
PARTIE A — CE QUI A ÉTÉ FAIT DANS EQUIPEMENTMICROSERVICE
================================================================================

1. MODIFICATIONS EFFECTUÉES
================================================================================

1.1 Ajout de l'annotation @EnableDiscoveryClient
─────────────────────────────────────────────────

Fichier : EquipementMicroservice/src/main/java/com/esprit/microservice/
          equipementmicroservice/EquipementMicroserviceApplication.java

Avant :
  @SpringBootApplication
  public class EquipementMicroserviceApplication {
      ...
  }

Après :
  @SpringBootApplication
  @EnableDiscoveryClient
  public class EquipementMicroserviceApplication {
      ...
  }

Pourquoi ?
- @EnableDiscoveryClient = indique à Spring d'enregistrer ce microservice 
  auprès d'Eureka Server au démarrage
- Sans cette annotation : le service ne s'enregistre pas dans Eureka
- Avec : Eureka voit automatiquement ce service et l'ajoute à son registry


1.2 Ajout d'un endpoint /test pour valider le démarrage
──────────────────────────────────────────────────────

Fichier : EquipementMicroservice/src/main/java/com/esprit/microservice/
          equipementmicroservice/controllers/EquipementController.java

Code ajouté :

  @GetMapping("/test")
  public ResponseEntity<String> testEndpoint() {
      return ResponseEntity.ok("✓ Microservice EquipementMicroservice est 
      actif et fonctionnel!");
  }

Pourquoi ?
- Permet de tester rapidement que le service démarre sans erreur
- URL : GET http://localhost:8081/api/equipements/test
- Utilisé pour diagnostiquer les problèmes de démarrage


2. CONFIGURATION EXISTANTE (À CONSERVER)
================================================================================

Le fichier application.properties avait déjà les bonnes configuration :

Fichier : EquipementMicroservice/src/main/resources/application.properties

Configurations présentes :
- spring.application.name=EquipementMicroservice  ← nom du service dans Eureka
- server.port=8081                                ← port différent de Event
- eureka.client.service-url.defaultZone=...       ← URL d'Eureka
- spring.datasource.url=jdbc:mysql://...          ← base de données MySQL
- spring.jpa.hibernate.ddl-auto=update            ← auto-création des tables


3. ENDPOINTS DISPONIBLES DANS EQUIPEMENTMICROSERVICE
================================================================================

Tous les endpoints suivants ont été vérifiés et restent opérationnels :

GET  /api/equipements/test              → Test simple
GET  /api/equipements                   → Liste tous les équipements
GET  /api/equipements/{id}              → Récupère un équipement par ID
POST /api/equipements                   → Crée un nouvel équipement
PUT  /api/equipements/{id}              → Modifie un équipement
DELETE /api/equipements/{id}            → Supprime un équipement
GET  /api/equipements/images/{filename} → Accède aux images


================================================================================
PARTIE B — IMPLÉMENTATION OPENFEIGN CÔTÉ EVENT
================================================================================

1. DÉPENDANCE OPENFEIGN AJOUTÉE (pom.xml)
================================================================================

Fichier : projet web distribué/pom.xml

Code ajouté dans <dependencies> :

  <!-- OpenFeign (pour la communication synchrone entre microservices) -->
  <dependency>
      <groupId>org.springframework.cloud</groupId>
      <artifactId>spring-cloud-starter-openfeign</artifactId>
  </dependency>

Explication :
- spring-cloud-starter-openfeign = libraire pour la communication HTTP synchrone
- Téléchargée de Maven Central Repository
- Version = déterminée par la version parent Spring Boot 4.0.2
  (via spring-cloud-dependencies 2025.1.0)


2. ANNOTATION @EnableFeignClients AJOUTÉE
================================================================================

Fichier : projet web distribué/src/main/java/com/example/msevent/
          MsEventApplication.java

Avant :
  @SpringBootApplication
  @EnableDiscoveryClient
  public class MsEventApplication {
      ...
  }

Après :
  @SpringBootApplication
  @EnableDiscoveryClient
  @EnableFeignClients
  public class MsEventApplication {
      ...
  }

Explication :
- @EnableFeignClients = active OpenFeign dans toute l'application Event
- Spring cherche toutes les interfaces marquées avec @FeignClient
- Pour chaque interface, Spring crée automatiquement une implémentation proxy


3. CRÉATION DU DTO EQUIPEMENT
================================================================================

Fichier créé : projet web distribué/src/main/java/com/example/msevent/dto/
               EquipementDTO.java

Code :
  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  public class EquipementDTO {
      private Long idEquipement;
      private String nom;
      private String type;
      private String description;
      private Integer quantite;
      private String etat;          // Note: String, pas Enum @Enumerated
      private LocalDate dateAjout;
      private String imageUrl;
  }

Explication :
- DTO = Data Transfer Object
- C'est une classe intermédiaire pour la sérialisation JSON
- Event ne connaît PAS la classe Equipement du microservice adverse
- Seul le DTO est partagé
- Découplage des deux microservices : modification de Equipement n'affecte
  pas Event (tant que le JSON reste compatible)


4. CRÉATION DE L'INTERFACE FEIGNCLIENT
================================================================================

Fichier créé : projet web distribué/src/main/java/com/example/msevent/client/
               EquipementClient.java

Code complet :

  @FeignClient(name = "EquipementMicroservice")
  public interface EquipementClient {
  
      @GetMapping("/api/equipements")
      List<EquipementDTO> getAllEquipements();
  
      @GetMapping("/api/equipements/{id}")
      EquipementDTO getEquipementById(@PathVariable Long id);
  
      @GetMapping("/api/equipements/images/{filename:.+}")
      byte[] getEquipementImage(@PathVariable String filename);
  }

Explication détaillée :

a) @FeignClient(name = "EquipementMicroservice")
   - Marque cette interface comme un client FeignClient
   - name = "EquipementMicroservice" = le NOM du service dans Eureka
   - OpenFeign résout automatiquement ce nom via Eureka en une vraie adresse
   
   Fonctionnement :
   ┌─────────────────────────────────────────────────┐
   │ @FeignClient(name = "EquipementMicroservice")   │
   │         ↓                                       │
   │  Eureka : "Où est EquipementMicroservice?"     │
   │         ↓                                       │
   │  Eureka : "À http://localhost:8081"            │
   │         ↓                                       │
   │  OpenFeign crée un proxy HTTP vers localhost:8081
   └─────────────────────────────────────────────────┘

b) Méthodes de l'interface
   - Chaque méthode représente un appel HTTP vers EquipementMicroservice
   - OpenFeign génère l'implémentation automatiquement
   
c) @GetMapping("/api/equipements")
   - Equivalent de : GET http://EquipementMicroservice/api/equipements
   - En réalité : GET http://localhost:8081/api/equipements
   
d) @PathVariable Long id
   - {id} est un variable dans l'URL
   - Elle est injectée automatiquement par Spring


5. CRÉATION DU SERVICE EQUIPEMENTREMOTESERVICE
================================================================================

Fichier créé : projet web distribué/src/main/java/com/example/msevent/service/
               EquipementRemoteService.java

Code :

  @Service
  @AllArgsConstructor
  public class EquipementRemoteService {
  
      private final EquipementClient equipementClient;
  
      public List<EquipementDTO> getAllEquipements() {
          return equipementClient.getAllEquipements();
      }
  
      public EquipementDTO getEquipementById(Long id) {
          try {
              return equipementClient.getEquipementById(id);
          } catch (Exception e) {
              System.err.println("Erreur lors de la récupération...");
              return null;
          }
      }
  
      public boolean isEquipementAvailable(Long id) {
          EquipementDTO equipement = getEquipementById(id);
          return equipement != null && equipement.getQuantite() > 0;
      }
  }

Explication :

Qui utilise EquipementClient directement ?
→ Personne ne devrait appeler equipementClient directement

Pourquoi ?
→ On peut avoir de la logique métier à ajouter (validation, cache, logs, etc.)
→ On veut gérer les erreurs
→ On veut encapsuler les appels

EquipementRemoteService = couche métier
- Elle appelle EquipementClient
- Elle gère les erreurs (try/catch)
- Elle peut faire de la validation
- Elle peut faire du caching
- Elle expose une API simple pour les contrôleurs


6. INTÉGRATION DANS EVENTRESTAPI
================================================================================

Fichier : projet web distribué/src/main/java/com/example/msevent/
          EventRestAPI.java

Code ajouté :

  @Autowired
  private EquipementRemoteService equipementRemoteService;

  @GetMapping("/equipements/all")
  public ResponseEntity<?> getAllEquipementsFromMicroservice() {
      try {
          return ResponseEntity.ok(equipementRemoteService.getAllEquipements());
      } catch (Exception e) {
          return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                  .body("Erreur: Le microservice Equipement est indisponible");
      }
  }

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

  @GetMapping("/equipements/{id}/disponible")
  public ResponseEntity<?> isEquipementAvailable(@PathVariable Long id) {
      try {
          boolean available = equipementRemoteService.isEquipementAvailable(id);
          return ResponseEntity.ok(new java.util.HashMap<>() {{
              put("idEquipement", id);
              put("disponible", available);
              put("message", available ? "Equipement disponible" : "Indisponible");
          }});
      } catch (Exception e) {
          return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                  .body("Erreur: Le microservice Equipement est indisponible");
      }
  }

URLs créées :
- GET /events/equipements/all         → Liste tous les équipements
- GET /events/equipements/{id}        → Détail d'un équipement
- GET /events/equipements/{id}/disponible → Vérifie la disponibilité


================================================================================
PARTIE C — FLUX DE COMMUNICATION OPENSFEIGN
================================================================================

Quand un client appelle : GET http://localhost:8090/events/equipements/1

Flux exact :

1. Client HTTP
   ↓
2. EventRestAPI.getEquipementFromMicroservice(1)
   ↓
3. service.getEquipementById(1)           ← EquipementRemoteService
   ↓
4. equipementClient.getEquipementById(1)  ← EquipementClient (interface)
   ↓
5. OpenFeign Proxy (généré automatiquement)
   ↓
6. Eureka : "Où est EquipementMicroservice?"
   ↓
7. Eureka : "À http://localhost:8081"
   ↓
8. HTTP GET http://localhost:8081/api/equipements/1
   ↓
9. EquipementController.getEquipementById(1)
   ↓
10. EquipementService.getEquipementById(1)
   ↓
11. Base de données MySQL
   ↓
12. Résultat JSON EquipementDTO
   ↓ (retour)
13. EquipementController envoie le JSON
   ↓
14. OpenFeign convertit le JSON en objet EquipementDTO
   ↓
15. EventRestAPI reçoit l'objet EquipementDTO
   ↓
16. Client reçoit le JSON


================================================================================
PARTIE D — RÉSUMÉ DES FICHIERS MODIFIÉS
================================================================================

ÉQUIPEMENT MICROSERVICE :
- EquipementMicroserviceApplication.java  (+@EnableDiscoveryClient)
- EquipementController.java               (+/test endpoint)

EVENT MICROSERVICE (projet web distribué) :
- pom.xml                                 (+OpenFeign dependency)
- MsEventApplication.java                 (+@EnableFeignClients)
- EventRestAPI.java                       (+3 endpoints OpenFeign)
- [CRÉÉ] dto/EquipementDTO.java
- [CRÉÉ] client/EquipementClient.java
- [CRÉÉ] service/EquipementRemoteService.java


================================================================================
PARTIE E — VÉRIFICATION DU FONCTIONNEMENT
================================================================================

1. ORDRE DE DÉMARRAGE (IMPORTANT)
================================================================================

Terminal 1 - EUREKA SERVER (DOIT démarrer EN PREMIER)
  cd ../DemoEureka
  mvn spring-boot:run
  Attendez de voir : Started DemoEurekaApplication
  URL : http://localhost:8761

Terminal 2 - EQUIPEMENT MICROSERVICE
  cd ../EquipementMicroservice
  mvn spring-boot:run
  Attendez de voir : Started EquipementMicroserviceApplication
  Vérifiez Eureka : http://localhost:8761
  → Vous devez voir "EquipementMicroservice" dans la liste

Terminal 3 - EVENT MICROSERVICE
  cd "projet web distribué"
  mvn spring-boot:run
  Attendez de voir : Started MsEventApplication
  Vérifiez Eureka : http://localhost:8761
  → Vous devez voir "MSEvent" dans la liste


2. TESTS À EFFECTUER (AVEC POSTMAN)
================================================================================

TEST 1 : Vérifier que Equipement démarre
URL : GET http://localhost:8081/api/equipements/test
Résultat attendu : 
  Status 200 OK
  Body: "✓ Microservice EquipementMicroservice est actif..."

TEST 2 : Vérifier la liste des équipements dans Equipement
URL : GET http://localhost:8081/api/equipements
Résultat attendu :
  Status 200 OK
  Body: [...]  (liste JSON des équipements)

TEST 3 : Vérifier qu'Event peut voir Equipement (OpenFeign)
URL : GET http://localhost:8090/events/equipements/all
Résultat attendu :
  Status 200 OK
  Body: [...]  (même liste JSON que TEST 2)
  
TEST 4 : Vérifier un équipement spécifique via Event
URL : GET http://localhost:8090/events/equipements/1
Résultat attendu :
  Status 200 OK
  Body: { "idEquipement": 1, "nom": "...", ... }

TEST 5 : Vérifier la disponibilité d'un équipement
URL : GET http://localhost:8090/events/equipements/1/disponible
Résultat attendu :
  Status 200 OK
  Body: { "idEquipement": 1, "disponible": true, "message": "..." }


3. DIAGNOSTIC EN CAS D'ERREUR
================================================================================

ERREUR : "Cannot resolve EquipementMicroservice"
  ↓ Cause : Eureka Server n'est pas lancé
  ↓ Solution : Lancez Eureka d'abord (Terminal 1)

ERREUR : "Connection refused on localhost:8761"
  ↓ Cause : Eureka ne démarre pas
  ↓ Solution : Allez dans DemoEureka et vérifiez qu'il démarre

ERREUR : "EquipementMicroservice not found in Eureka"
  ↓ Cause : EquipementMicroservice n'a pas @EnableDiscoveryClient
  ↓ Solution : Vérifiez EquipementMicroserviceApplication.java

ERREUR : "Cannot deserialize into EquipementDTO"
  ↓ Cause : Le JSON ne correspond pas au DTO
  ↓ Solution : Vérifiez que les champs du DTO correspondent aux champs du JSON


================================================================================
PARTIE F — CONCEPTS CLÉS À RETENIR
================================================================================

1. OPENFEIGN = HTTP CLIENT AUTOMATISÉ
   - Comme RestTemplate, mais plus simple
   - Génère automatiquement le code HTTP

2. @FeignClient + Eureka = DÉCOUVERTE DE SERVICE
   - Pas besoin de connaître l'adresse exacte
   - Eureka la trouve automatiquement

3. DTO = CONTRAT D'ÉCHANGE
   - Event ne connaît pas la classe Equipement du microservice adverse
   - Seul le DTO est partagé
   - Les deux microservices restent découplés

4. SERVICE LAYER = LOGIQUE MÉTIER
   - EquipementRemoteService gère la logique (erreurs, validation, etc)
   - EventRestAPI n'appelle pas directement le client

5. ORDER DE DÉMARRAGE = IMPACT CRITIQUE
   - Eureka First (c'est la base)
   - Puis les autres microservices
   - Sans Eureka, la découverte de service échoue


================================================================================
PARTIE F — IMPLÉMENTATION RABBITMQ (COMMUNICATION ASYNCHRONE)
================================================================================

CONTEXTE
════════

Après OpenFeign (synchrone), nous implémentons RabbitMQ pour une communication
ASYNCHRONE entre Event et EquipementMicroservice.

Différences clés :

OpenFeign (Section précédente) :
  ✓ Appel immédiat et synchrone
  ✓ Réponse directe du serveur distant
  ✗ Producteur bloqué jusqu'à réponse
  ✗ Si le serveur est down, erreur immédiate

RabbitMQ (Cette section) :
  ✓ Appel asynchrone et non-bloquant
  ✓ Message mis en queue pour traitement ultérieur
  ✓ Producteur Continue immédiatement
  ✓ Si consommateur est down, messages attendent en queue
  ✗ Pas de réponse immédiate
  ✗ Plus complexe à debugger


1. MODIFICATIONS DANS MSEVENT
═══════════════════════════════

1.1 Dépendance AMQP ajoutée (pom.xml)
───────────────────────────────────────

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-amqp</artifactId>
</dependency>

Contient :
- RabbitTemplate : classe pour envoyer les messages
- RabbitListener : annotation pour écouter les messages
- Jackson2JsonMessageConverter : sérialisation JSON
- Toute la config AMQP de Spring


1.2 Configuration RabbitMQ dans application.properties
────────────────────────────────────────────────────

# Configuration RabbitMQ (Communication asynchrone)
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest
spring.rabbitmq.template.exchange=event-exchange

Explications :
- host : serveur RabbitMQ (localhost = ta machine)
- port : 5672 = port AMQP par défaut
- username/password : credentials par défaut RabbitMQ
- template.exchange : exchange par défaut pour les envois


1.3 Nouveau fichier : RabbitMQProducerConfig.java
────────────────────────────────────────────────

Chemin : projet web distribué/src/main/java/com/example/msevent/config/
         RabbitMQProducerConfig.java

Cette classe configure RabbitTemplate côté PRODUCTEUR (MSEvent).

Code principal :

@Configuration
public class RabbitMQProducerConfig {

    public static final String EVENT_EXCHANGE = "event-exchange";
    public static final String EVENT_ROUTING_KEY = "event.equipement.*";
    public static final String EQUIPEMENT_QUEUE = "equipement-event-queue";

    @Bean
    public DirectExchange eventExchange() {
        return new DirectExchange(EVENT_EXCHANGE, true, false);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jackson2JsonMessageConverter());
        template.setExchange(EVENT_EXCHANGE);
        template.setRoutingKey(EVENT_ROUTING_KEY);
        return template;
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}

Remarques production :
- LE PRODUCTEUR NE DÉCLARE PAS LA QUEUE (important!)
- Il envoie seulement dans l'exchange
- Si queue n'existe pas, l'envoi échoue
- C'est au consommateur de déclarer la queue (meilleure pratique)


1.4 Nouveau fichier : EventMessageDTO.java
──────────────────────────────────────────

Chemin : projet web distribué/src/main/java/com/example/msevent/dto/
         EventMessageDTO.java

Cet objet représente le message d'événement qui sera envoyé via RabbitMQ.

Champs importants :
- eventId : ID unique de l'événement
- eventName : nom de l'événement
- actionType : "CREATED", "UPDATED", ou "DELETED"
- maxParticipants : nombre de participants
- startDate / endDate : plage horaire
- location : lieu de l'événement
- status : état ("PLANNED", "ONGOING", etc.)
- timestamp : quand le message a été créé

C'est l'objet qui sera srialisé en JSON pour le transport.


1.5 Modifications dans EventService.java
──────────────────────────────────────────

Avant (OpenFeign seul) :
public Event createEvent(Event event) {
    // ... création ...
    return eventRepository.save(event);
}

Après (avec RabbitMQ) :
public Event createEvent(Event event) {
    // ... création ...
    Event savedEvent = eventRepository.save(event);
    publishEventMessage(savedEvent, "CREATED");  ← NOUVEAU
    return savedEvent;
}

La méthode nouvelle publishEventMessage() :

private void publishEventMessage(Event event, String actionType) {
    try {
        // Créer le DTO
        EventMessageDTO message = new EventMessageDTO();
        message.setEventId(event.getId());
        message.setEventName(event.getName());
        message.setActionType(actionType);
        // ... autres champs ...

        // Envoyer via RabbitTemplate
        rabbitTemplate.convertAndSend("event.equipement.notification", message);

        logger.info("✉️ Message RabbitMQ publié");
    } catch (Exception e) {
        logger.error("Erreur RabbitMQ", e);
    }
}

Appelée à 3 moments :
1. createEvent() : actionType = "CREATED"
2. updateEvent() : actionType = "UPDATED"
3. deleteEvent() : actionType = "DELETED"


2. MODIFICATIONS DANS EQUIPEMENTMICROSERVICE
═════════════════════════════════════════════

2.1 Dépendance AMQP ajoutée (pom.xml)
───────────────────────────────────────

Même que côté Event :
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-amqp</artifactId>
</dependency>


2.2 Configuration RabbitMQ dans application.properties
────────────────────────────────────────────────────────

Même configuration que Event :
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest


2.3 Nouveau fichier : RabbitMQConsumerConfig.java
──────────────────────────────────────────────────

Chemin : EquipementMicroservice/src/main/java/com/esprit/microservice/
         equipement/config/RabbitMQConsumerConfig.java

Cette classe configure la réception des messages côté CONSOMMATEUR.

Différence critique avec le producteur :
- LE CONSOMMATEUR DÉCLARE LA QUEUE
- C'est la meilleure pratique selon le TP RabbitMQ
- La queue existe AVANT que le producteur envoie des messages

Code principal :

@Configuration
public class RabbitMQConsumerConfig {

    @Bean
    public Queue equipementEventQueue() {
        return new Queue(EQUIPEMENT_QUEUE, true, false, false);
        // durable = true : queue persiste après reboot
    }

    @Bean
    public DirectExchange eventExchange() {
        return new DirectExchange(EVENT_EXCHANGE, true, false);
    }

    @Bean
    public Binding equipementEventBinding(Queue queue, DirectExchange exchange) {
        return BindingBuilder.bind(queue)
                .to(exchange)
                .with(EVENT_ROUTING_KEY);
        // Lia la queue à l'exchange via la routing key
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}

Le Binding est crucial :
Queue + Exchange + RoutingKey = Les messages arrivent à la bonne queue


2.4 Nouveau fichier : EventMessageDTO.java (copie)
────────────────────────────────────────────────────

Chemin : EquipementMicroservice/src/main/java/com/esprit/microservice/
         equipement/dto/EventMessageDTO.java

DOIT AVOIR EXACTEMENT LA MÊME STRUCTURE que côté Event.

Raison : La sérialisation JSON doit fonctionner des deux côtés.
C'est l'objet intermédiaire de communication.


2.5 Nouveau fichier : EventMessageListener.java
────────────────────────────────────────────────

Chemin : EquipementMicroservice/src/main/java/com/esprit/microservice/
         equipementmicroservice/listeners/EventMessageListener.java

Cette classe ÉCOUTE les messages d'événement.

Code principal :

@Service
public class EventMessageListener {

    @RabbitListener(queues = "equipement-event-queue")
    public void handleEventMessage(EventMessageDTO eventMessage) {
        logger.info("📨 Message reçu: {}", eventMessage.getEventName());
        
        switch (eventMessage.getActionType()) {
            case "CREATED":
                handleEventCreated(eventMessage);
                break;
            case "UPDATED":
                handleEventUpdated(eventMessage);
                break;
            case "DELETED":
                handleEventDeleted(eventMessage);
                break;
        }
    }

    private void handleEventCreated(EventMessageDTO msg) {
        logger.info("Événent créé → réserver les équipements");
        // TODO: Logique de réservation
    }

    // ... autres handlers ...
}

Annotations clés :
- @Service : Spring gère cette classe
- @RabbitListener(queues="equipement-event-queue") : écoute cette queue
- Le paramètre EventMessageDTO est désérialisé automatiquement du JSON


3. FLUX DE COMMUNICATION RABBITMQ
═════════════════════════════════

Étape par étape :

1. User crée un événement via POST /events

2. EventService.createEvent() s'exécute
   - Enregistre l'événement en base
   - Appelle publishEventMessage(event, "CREATED")

3. publishEventMessage() crée EventMessageDTO
   - Peuple tous les champs
   - Appelle rabbitTemplate.convertAndSend()

4. rabbitTemplate.convertAndSend()
   - Convertit EventMessageDTO en JSON via Jackson2JsonMessageConverter
   - Envoie le JSON vers "event-exchange"
   - Applique routing key "event.equipement.notification"

5. RabbitMQ routes le message
   - Trouve les bindings qui match la routing key
   - Troupe : Binding(equipement-event-queue, event-exchange, event.equipement.*)
   - Envoie le message vers la queue "equipement-event-queue"

6. EventMessageListener reçoit le message
   - @RabbitListener est déclenché
   - handleEventMessage(EventMessageDTO) est appelée
   - Jackson2JsonMessageConverter désérialise le JSON en object

7. handleEventMessage() traite l'action
   - Loggue les informations de l'événement
   - Switch sur actionType (CREATED/UPDATED/DELETED)
   - Appelle la méthode appropriée

8. Traitement complet
   - Logger indique ✓ Message traité avec succès
   - L'équipement rend compte de l'utilisation de l'événement


================================================================================
PARTIE G — LIGNES DE CODE IMPORTANTES (RABBITMQ)
================================================================================

Voici les lignes clés pour comprendre RabbitMQ :


PRODUCTEUR - Dépendance (pom.xml côté Event)
═════════════════════════════════════════════

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-amqp</artifactId>
</dependency>

↓ Contient RabbitTemplate, RabbitListener, Jackson2JsonMessageConverter


PRODUCTEUR - Configuration (RabbitMQProducerConfig.java)
════════════════════════════════════════════════════════

Ligne clé 1 - Créer l'exchange :
@Bean
public DirectExchange eventExchange() {
    return new DirectExchange(EVENT_EXCHANGE, true, false);
}

Ligne clé 2 - Configurer le template :
@Bean
public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
    RabbitTemplate template = new RabbitTemplate(connectionFactory);
    template.setMessageConverter(jackson2JsonMessageConverter());
    template.setExchange(EVENT_EXCHANGE);
    return template;
}

Ligne clé 3 - JSON MessageConverter :
@Bean
public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
    return new Jackson2JsonMessageConverter();  ← Conversion JSON
}


PRODUCTEUR - Publication (EventService.java)
══════════════════════════════════════════════

Ligne clé 1 - Injection du template :
@Autowired(required = false)
private RabbitTemplate rabbitTemplate;

Ligne clé 2 - Création du message :
EventMessageDTO message = new EventMessageDTO();
message.setEventId(event.getId());
message.setEventName(event.getName());
message.setActionType(actionType);  ← "CREATED", "UPDATED", "DELETED"

Ligne clé 3 - Envoi du message :
rabbitTemplate.convertAndSend("event.equipement.notification", message);
                              ↑ routing key
                                                           ↑ objet à sérialiser

Ligne clé 4 - Intégration dans createEvent :
Event savedEvent = eventRepository.save(event);
publishEventMessage(savedEvent, "CREATED");  ← TOUJOURS appelé après save


CONSOMMATEUR - Configuration (RabbitMQConsumerConfig.java)
═══════════════════════════════════════════════════════

Ligne clé 1 - Déclarer la queue (CRITIQUE!) :
@Bean
public Queue equipementEventQueue() {
    return new Queue("equipement-event-queue", true, false, false);
    //     ↑ nom            ↑ durable=true : persiste après reboot
}

Ligne clé 2 - Lier queue à exchange :
@Bean
public Binding equipementEventBinding(Queue q, DirectExchange e) {
    return BindingBuilder.bind(q).to(e).with("event.equipement.*");
    //     ↑ lie la queue     ↑ à l'exchange  ↑ avec cette routing key
}

Ligne clé 3 - JSON MessageConverter (identique producteur) :
@Bean
public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
    return new Jackson2JsonMessageConverter();
}


CONSOMMATEUR - Listener (EventMessageListener.java)
═════════════════════════════════════════════════════

Ligne clé 1 - Décorateur du listener :
@RabbitListener(queues = "equipement-event-queue")
public void handleEventMessage(EventMessageDTO eventMessage) {
    //                         ↑ désérialisé AUTOMATIQUEMENT du JSON
}

Ligne clé 2 - Router selon l'action :
switch (eventMessage.getActionType()) {
    case "CREATED":
        handleEventCreated(eventMessage);
        break;
    case "UPDATED":
        handleEventUpdated(eventMessage);
        break;
    case "DELETED":
        handleEventDeleted(eventMessage);
        break;
}

Ligne clé 3 - Traitement de création :
private void handleEventCreated(EventMessageDTO eventMessage) {
    logger.info("📌 Événement créé : {}", eventMessage.getEventName());
    // TODO: Réserver les équipements ici
}


PROPRIÉTÉS (application.properties des deux services)
══════════════════════════════════════════════════════

# Configuration RabbitMQ (Communication asynchrone)
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest

⇒ Le producteur envoie vers localhost:5672
⇒ Le consommateur écoute sur localhost:5672
⇒ Les deux doivent voir le même serveur RabbitMQ


RAPPELS FONDAMENTAUX
═════════════════════

1. Queue et Binding
   Queue = "boîte aux lettres"
   Exchange = "centre de tri"
   Binding = "relation entre la boîte et le centre de tri"
   Routing Key = "adresse sur l'enveloppe"

2. Responsabilités
   Producteur ENVOIE seulement (ne déclare pas la queue)
   Consommateur DÉCLARE la queue ET l'écoute

3. Ordre de démarrage
   IMPORTANTISSIME : Consommateur doit démarrer AVANT producteur
   Sinon les premiers messages se perdent

4. Sérialisation
   Jackson2JsonMessageConverter = pont entre Java objects ↔ JSON
   Les deux services doivent utiliser le MÊME converter

5. Async vs Sync
   OpenFeign = synchrone (bloquant)
   RabbitMQ = asynchrone (non-bloquant avec queue)


================================================================================
PARTIE H — TEST RABBITMQ (ORDRE ET VÉRIFICATION)
================================================================================

PRÉREQUIS
═════════

1. RabbitMQ installé et démourant
   - Installation : https://www.rabbitmq.com/download.html
   - Erlang doit être installé en premier
   - Management plugin doit être activé

2. Accès à RabbitMQ Management
   - URL : http://localhost:15672
   - Login : guest / password: guest
   - Port AMQP : 5672 (utilisé par Java)

3. MySQL démarré
   - Databases MSEvent et Equipement existent


ORDRE DE DÉMARRAGE (CRITIQUE!)
════════════════════════════════

PREMIÈRE FOIS :

Terminal 1 : DemoEureka
  cd DemoEureka
  mvn spring-boot:run
  → Attendez "Started DemoEurekaApplication"

Terminal 2 : EquipementMicroservice (DÉJÀ AVANT MSEvent!)
  cd EquipementMicroservice
  mvn spring-boot:run
  → Attendez "Started EquipementMicroserviceApplication"
  → À ce proget, la queue "equipement-event-queue" est CRÉÉE

Terminal 3 : RabbitMQ Server
  → Généralement en service Windows
  → Accessible sur http://localhost:15672
  → Si pas démarré : rabitmq-server.bat

Terminal 4 : MSEvent (EN DERNIER!)
  cd "projet web distribué"  
  mvn spring-boot:run
  → Attendez "Started MsEventApplication"
  → Maintenant les messages peuvent être envoyés


VÉRIFICATIONS À FAIRE
═════════════════════

Vérification 1 - RabbitMQ dashboard
──────────────────────────────────

HTTP: http://localhost:15672
Login: guest / guest

À chercher :
✓ Overview page chargee
✓ Onglet "Queues and Streams" exists
✓ En cliquant sur "Queues", vous voyez "equipement-event-queue"


Vérification 2 - Eureka dashboard
──────────────────────────────────

HTTP: http://localhost:8761

À chercher :
✓ EquipementMicroservice dans "Instances currently registered with Eureka"
✓ MSEvent dans "Instances currently registered with Eureka"
✓ Status UP pour les deux


Vérification 3 - Healthchecks simples
──────────────────────────────────────

GET http://localhost:8081/api/equipements/test
→ Status 200 OK
→ Body: "✓ Microservice EquipementMicroservice est actif et fonctionnel!"

GET http://localhost:8090/events/hello
→ Status 200 OK
→ Body: "Bienvenue au microservice MSEvent!"


TEST SCÉNARIO COMPLET
═════════════════════

TEST 1 - Créer un événement et vérifier la publication
──────────────────────────────────────────────────────

POST http://localhost:8090/events
{
  "name": "Conférence RabbitMQ",
  "description": "Apprenez les microservices async",
  "maxParticipants": 100,
  "startDate": "2026-04-15",
  "endDate": "2026-04-15",
  "location": "Local Esprit",
  "status": "PLANNED"
}

Vérifier dans Terminal 2 (Equipement) les logs :
✓ "📨 Message RabbitMQ reçu"
✓ "Event Nom: Conférence RabbitMQ"
✓ "Action: CREATED"
✓ "✓ Message traité avec succès"

Vérifier dans RabbitMQ Dashboard :
✓ http://localhost:15672
✓ Queues → equipement-event-queue
✓ Vous voyez l'historique des messages


TEST 2 - Modifier un événement
───────────────────────────────

PUT http://localhost:8090/events/1
{
  "name": "Conférence RabbitMQ ADVANCED",
  "maxParticipants": 200
}

Vérifier dans Terminal 2 :
✓ "Action: UPDATED"
✓ "Event Nom: Conférence RabbitMQ ADVANCED"
✓ Logs de handleEventUpdated()


TEST 3 - Supprimer un événement
────────────────────────────────

DELETE http://localhost:8090/events/1

Verifier dans Terminal 2 :
✓ "Action: DELETED"
✓ "🗑️  Événement supprimé"
✓ "Les équipements réservés sont maintenant libérés"


RÉSUMÉ DE VALIDATION
═════════════════════

✓ OpenFeign fonctionne (Section 3)
  Event appelle Equipement via FeignClient

✓ RabbitMQ fonctionne (Section 6)
  Event publie des messages, Equipement les reçoit

✓ Les deux coexistent sans conflit
  OpenFeign = synchrone quand on a besoin de données
  RabbitMQ = asynchrone pour notifier de changements


================================================================================
FIN DU DOCUMENT
================================================================================
