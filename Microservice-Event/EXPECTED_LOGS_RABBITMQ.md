================================================================================
📊 EXPECTED LOGS - À QUOI S'ATTENDRE LORS DES TESTS
================================================================================

Ce fichier montre exactement les logs attendus lors de chaque test
pour vous aider à diagnostiquer rapidement les problèmes.


================================================================================
ÉTAPE 1 : DÉMARRAGE DES SERVICES
================================================================================

TERMINAL 1 - DemoEureka
═══════════════════════

...
INFO 6920 --- [main] o.s.b.w.e.tomcat.TomcatWebServer      : Tomcat started on port(s): 8761
INFO 6920 --- [main] c.n.e.EurekaServerInitializerConfiguration : Started Eureka Server
INFO 6920 --- [main] tn.esprit.demoeureka.DemoEurekaApplication : Started DemoEurekaApplication

=== SUCCÈS : Vous voyez "Started DemoEurekaApplication" ===


TERMINAL 2 - EquipementMicroservice
════════════════════════════════════

...
INFO 8944 --- [main] o.s.d.r.c.RepositoryConfigurationDelegate : Bootstrapping Spring Data JPA repositories in DEFAULT mode.
INFO 8944 --- [main] o.s.d.r.c.RepositoryConfigurationDelegate : Finished Spring Data JPA repository scanning in 123 ms
INFO 8944 --- [main] o.s.b.w.e.tomcat.TomcatWebServer : Tomcat started on port(s): 8081
INFO 8944 --- [main] c.e.m.EquipementMicroserviceApplication : Started EquipementMicroserviceApplication

=== SUCCÈS : Vous voyez "Started EquipementMicroserviceApplication" ===

Important : La queue "equipement-event-queue" est CRÉÉE ici (pas de log visible pour ça)


TERMINAL 3 - MSEvent
═══════════════════

...
INFO 9156 --- [main] o.s.d.r.c.RepositoryConfigurationDelegate : Bootstrapping Spring Data JPA repositories in DEFAULT mode.
INFO 9156 --- [main] o.s.d.r.c.RepositoryConfigurationDelegate : Finished Spring Data JPA repository scanning in 98 ms
INFO 9156 --- [main] o.s.b.w.e.tomcat.TomcatWebServer : Tomcat started on port(s): 8090
INFO 9156 --- [main] c.e.m.MsEventApplication : Started MsEventApplication

=== SUCCÈS : Vous voyez "Started MsEventApplication" ===
=== À partir d'ici, les services sont prêts à communiquer ===


================================================================================
ÉTAPE 2 : TEST 6.3 - CRÉER UN ÉVÉNEMENT
================================================================================

Postman :

POST http://localhost:8090/events
Content-Type: application/json

{
  "name": "Conférence RabbitMQ",
  "description": "Apprenez les microservices asynchrones",
  "image": "conference.jpg",
  "maxParticipants": 100,
  "startDate": "2026-04-15",
  "endDate": "2026-04-15",
  "location": "Salle A - Esprit",
  "rating": 4.5,
  "status": "PLANNED"
}


TERMINAL 3 - RESPONSES (MSEvent)
═════════════════════════════════

INFO 9156 --- [nio-8090-exec-1] c.e.m.EventRestAPI : POST /events reçu
INFO 9156 --- [nio-8090-exec-1] c.e.m.EventService : Création d'un événement : Conférence RabbitMQ
INFO 9156 --- [nio-8090-exec-1] c.e.m.EventService : ✉️ Message RabbitMQ publié avec succès
INFO 9156 --- [nio-8090-exec-1] c.e.m.EventService :    Action: CREATED
INFO 9156 --- [nio-8090-exec-1] c.e.m.EventService :    Event ID: 1
INFO 9156 --- [nio-8090-exec-1] c.e.m.EventService :    Event: Conférence RabbitMQ
✓ Status 201 Created (ou 200 OK)
✓ Response Body contient l'événement avec ID 1


TERMINAL 2 - RECEPTION (EquipementMicroservice)
════════════════════════════════════════════════

INFO 8944 --- [org.springframework.amqp.rabbit.RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : ═══════════════════════════════════════
INFO 8944 --- [org.springframework.amqp.rabbit.RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : 📨 Message RabbitMQ reçu
INFO 8944 --- [org.springframework.amqp.rabbit.RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : Event ID: 1
INFO 8944 --- [org.springframework.amqp.rabbit.RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : Event Nom: Conférence RabbitMQ
INFO 8944 --- [org.springframework.amqp.rabbit.RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : Action: CREATED
INFO 8944 --- [org.springframework.amqp.rabbit.RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : Localisation: Salle A - Esprit
INFO 8944 --- [org.springframework.amqp.rabbit.RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : Participants: 100
INFO 8944 --- [org.springframework.amqp.rabbit.RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : Date Début: 2026-04-15
INFO 8944 --- [org.springframework.amqp.rabbit.RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : Date Fin: 2026-04-15
INFO 8944 --- [org.springframework.amqp.rabbit.RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : Statut Événement: PLANNED
INFO 8944 --- [org.springframework.amqp.rabbit.RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : Timestamp: 1743462945123
INFO 8944 --- [org.springframework.amqp.rabbit.RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : Détails: Événement created via RabbitMQ
INFO 8944 --- [org.springframework.amqp.rabbit.RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : ═══════════════════════════════════════
INFO 8944 --- [org.springframework.amqp.rabbit.RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : 📌 Événement créé : Conférence RabbitMQ (ID: 1)
INFO 8944 --- [org.springframework.amqp.rabbit.RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener :    → L'événement sera actif de 2026-04-15 à 2026-04-15
INFO 8944 --- [org.springframework.amqp.rabbit.RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener :    → Lieu : Salle A - Esprit
INFO 8944 --- [org.springframework.amqp.rabbit.RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener :    → Participants attendus : 100
INFO 8944 --- [org.springframework.amqp.rabbit.RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : ✓ Message traité avec succès

=== SUCCÈS TOTAL ===
✓ Terminal 3 publie
✓ Terminal 2 reçoit
✓ Message entièrement traité


================================================================================
ÉTAPE 3 : TEST 6.4 - MODIFIER UN ÉVÉNEMENT
================================================================================

Postman :

PUT http://localhost:8090/events/1
Content-Type: application/json

{
  "name": "Conférence RabbitMQ PREMIUM",
  "maxParticipants": 200,
  "location": "Salle VIP - Esprit"
}


TERMINAL 3 - LOGS (MSEvent)
════════════════════════════

INFO 9156 --- [nio-8090-exec-2] c.e.m.EventRestAPI : PUT /events/1 reçu
INFO 9156 --- [nio-8090-exec-2] c.e.m.EventService : Modification d'un événement (ID: 1)
INFO 9156 --- [nio-8090-exec-2] c.e.m.EventService : ✉️ Message RabbitMQ publié avec succès
INFO 9156 --- [nio-8090-exec-2] c.e.m.EventService :    Action: UPDATED
INFO 9156 --- [nio-8090-exec-2] c.e.m.EventService :    Event ID: 1
INFO 9156 --- [nio-8090-exec-2] c.e.m.EventService :    Event: Conférence RabbitMQ PREMIUM
✓ Status 200 OK
✓ Response Body avec les champs mis à jour


TERMINAL 2 - LOGS (EquipementMicroservice)
═══════════════════════════════════════════

INFO 8944 --- [org.springframework...RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : ═══════════════════════════════════════
INFO 8944 --- [org.springframework...RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : 📨 Message RabbitMQ reçu
INFO 8944 --- [org.springframework...RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : Event ID: 1
INFO 8944 --- [org.springframework...RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : Event Nom: Conférence RabbitMQ PREMIUM
INFO 8944 --- [org.springframework...RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : Action: UPDATED
INFO 8944 --- [org.springframework...RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : Localisation: Salle VIP - Esprit
INFO 8944 --- [org.springframework...RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : Participants: 200
INFO 8944 --- [org.springframework...RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : ═══════════════════════════════════════
INFO 8944 --- [org.springframework...RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : 🔄 Événement mis à jour : Conférence RabbitMQ PREMIUM (ID: 1)
INFO 8944 --- [org.springframework...RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener :    → Nouvelles dates : 2026-04-15 à 2026-04-15
INFO 8944 --- [org.springframework...RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener :    → Nouveau nombre de participants : 200
INFO 8944 --- [org.springframework...RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : ✓ Message traité avec succès

=== SUCCÈS : Action UPDATED bien traitée ===


================================================================================
ÉTAPE 4 : TEST 6.5 - SUPPRIMER UN ÉVÉNEMENT
================================================================================

Postman :

DELETE http://localhost:8090/events/1
(No body needed)


TERMINAL 3 - LOGS (MSEvent)
════════════════════════════

INFO 9156 --- [nio-8090-exec-3] c.e.m.EventRestAPI : DELETE /events/1 reçu
INFO 9156 --- [nio-8090-exec-3] c.e.m.EventService : Suppression d'un événement (ID: 1)
INFO 9156 --- [nio-8090-exec-3] c.e.m.EventService : ✉️ Message RabbitMQ publié avec succès
INFO 9156 --- [nio-8090-exec-3] c.e.m.EventService :    Action: DELETED
INFO 9156 --- [nio-8090-exec-3] c.e.m.EventService :    Event ID: 1
INFO 9156 --- [nio-8090-exec-3] c.e.m.EventService :    Event: Conférence RabbitMQ PREMIUM
✓ Status 200 OK


TERMINAL 2 - LOGS (EquipementMicroservice)
═══════════════════════════════════════════

INFO 8944 --- [org.springframework...RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : ═══════════════════════════════════════
INFO 8944 --- [org.springframework...RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : 📨 Message RabbitMQ reçu
INFO 8944 --- [org.springframework...RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : Event ID: 1
INFO 8944 --- [org.springframework...RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : Event Nom: Conférence RabbitMQ PREMIUM
INFO 8944 --- [org.springframework...RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : Action: DELETED
INFO 8944 --- [org.springframework...RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : ═══════════════════════════════════════
INFO 8944 --- [org.springframework...RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : 🗑️  Événement supprimé : Conférence RabbitMQ PREMIUM (ID: 1)
INFO 8944 --- [org.springframework...RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener :    → Les équipements réservés sont maintenant libérés
INFO 8944 --- [org.springframework...RabbitListenerContainer#0] c.e.m.e.l.EventMessageListener : ✓ Message traité avec succès

=== SUCCÈS : Action DELETED bien traitée ===


================================================================================
PATTERN À RECONNAÎTRE - SUCCÈS COMPLET
================================================================================

Si vous voyez ce pattern, TOUT EST CORRECT :

[Terminal 3 - MSEvent]
✉️ Message RabbitMQ publié avec succès
   Action: CREATED (or UPDATED or DELETED)
   Event ID: N

                    ↓ (message envoyé via RabbitMQ)

[Terminal 2 - EquipementMicroservice]
📨 Message RabbitMQ reçu
Event Nom: [Something]
Action: CREATED (or UPDATED or DELETED)
[Détails du message déplié]
✓ Message traité avec succès

=== ARCHITECTURE ASYNCHRONE FONCTIONNE PARFAITEMENT ===


================================================================================
PROBLÈMES COURANTS ET LEURS LOGS
================================================================================

PROBLÈME 1 : "rabbitTemplate is null"
─────────────────────────────────

Log dans Terminal 3 :
⚠️ RabbitTemplate n'est pas disponible. Message non envoyé.

Cause : RabbitMQ n'est pas accessible ou pas installé
Solution :
  1. Vérifier que RabbitMQ est démarré
  2. Vérifier http://localhost:15672 accessible
  3. Redémarrer Terminal 3 (MSEvent)


PROBLÈME 2 : Aucun log dans Terminal 2 après POST
───────────────────────────────────────────────────

Log dans Terminal 3 :
✉️ Message RabbitMQ publié avec succès

Mais RIEN dans Terminal 2

Cause probable : Terminal 2 n'a pas démarré (queue n'existe pas)
Solution :
  1. Arrêter Terminal 3
  2. Vérifier Terminal 2 a "Started EquipementMicroserviceApplication"
  3. Redémarrer Terminal 3

Alternative : Queue existe mais listener ne démarre pas
  • Vérifier que EventMessageListener.java existe
  • Vérifier que la classe a @Service
  • Vérifier que la méthode a @RabbitListener(queues = "equipement-event-queue")


PROBLÈME 3 : Jackson erreur
───────────────────────────

Log dans Terminal 2 :
Cannot deserialize value of type `com.esprit.microservice.equipement.dto.EventMessageDTO`
from String value...

Cause : EventMessageDTO structure différente pour l'endpoint/consommateur
Solution :
  1. S'assurer EventMessageDTO dans MSEvent ≈ EventMessageDTO dans Equipement
  2. Effectuer copy-paste pour synchro parfaite
  3. Redémarrer Terminal 2 et 3


PROBLÈME 4 : "Connection refused" en démarrage
──────────────────────────────────────────────

Log :
. s.a.r.c.CachingConnectionFactory : Attempting to connect to: localhost:5672
. s.a.r.c.CachingConnectionFactory : Error in initialization: java.net.ConnectException: Connection refused

Cause : RabbitMQ n'est pas en cours d'exécution
Solution (Windows) :
  1. Ouvrir Services (services.msc)
  2. Chercher "RabbitMQ"
  3. Si "Stopped" → clic droit "Start"
  4. Redémarrer les services Java


================================================================================
CHECKLIST VISUELLE RAPIDE
================================================================================

✅ Si tu vois ça : "✓ Message traité avec succès" → TOUT VA BIEN
❌ Si tu vois ça : "Connection refused" → RabbitMQ n'est pas lancé
❌ Si tu vois ça : "⚠️ RabbitTemplate is null" → RabbitMQ encore indisponible
❌ Si Terminal 2 est silencieux → Il n'a pas démarré avant Terminal 3
✅ Si Terminal 3 dit "Action: CREATED" et Terminal 2 dit "CREATED" → SUCCÈS
