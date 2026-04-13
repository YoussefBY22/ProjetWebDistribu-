================================================================================
🐰 GUIDE DE CONFIGURATION ET TEST RABBITMQ
================================================================================

Ce guide explique comment configurer RabbitMQ et tester la communication
asynchrone entre MSEvent (producteur) et EquipementMicroservice (consommateur).

Date : 31 Mars 2026
Destiné à : Étudiants en Microservices


================================================================================
PARTIE 1 — INSTALLATION DE RABBITMQ
================================================================================

📋 PRÉREQUIS
═══════════

1. Windows 10/11 (ce guide est pour Windows)
2. Administration access (pour installer Erlang et RabbitMQ)
3. Espace disque : ~500 MB


✅ ÉTAPE 1 : Installer Erlang (obligatoire pour RabbitMQ)
═══════════════════════════════════════════════════════════

RabbitMQ est écrit en Erlang, donc Erlang doit être installé en premier.

1. Allez sur : https://www.erlang.org/downloads
2. Téléchargez : OTP 26.2 (ou plus récent) pour Windows
3. Lancez l'installer (.exe)
4. Cliquez Next/Accept jusqu'à Installation
5. Choisissez destination : C:\Program Files\erl-26.2\ (par défaut)
6. Cliquez Finish
7. Vérifiez l'installation : 
   - Ouvrez CMD/PowerShell
   - Tapez : erl
   - La shell Erlang doit démarrer
   - Tapez : halt(). pour quitter
   - ✅ Si OK


✅ ÉTAPE 2 : Installer RabbitMQ
═════════════════════════════════

1. Allez sur : https://www.rabbitmq.com/download.html
2. Téléchargez : RabbitMQ Server (dernière version) pour Windows
3. Choisissez format .exe
4. Lancez l'installer
5. Cliquez Next/Accept jusqu'à Installation
6. Destination suggérée : C:\Program Files\RabbitMQ Server\ ✅ Leave default
7. Cliquez Finish
8. RabbitMQ Server ne démarre PAS automatiquement sur Windows
   - Vous devez le démarrer manuellement


✅ ÉTAPE 3 : Activer le Management Plugin
═════════════════════════════════════════════

Le Management Plugin permet d'accéder à l'interface web (port 15672).

1. Ouvrez CMD en tant qu'Admin (Run as Administrator)
2. Allez au dossier RabbitMQ :
   cd C:\Program Files\RabbitMQ Server\rabbitmq_server-3.12.x\sbin
3. Activez le plugin :
   rabbitmq-plugins enable rabbitmq_management
4. Vous devez voir : "The following plugins have been configured..."
5. ✅ OK : Management Plugin activé


================================================================================
PARTIE 2 — DÉMARRER RABBITMQ
================================================================================

⚠️ IMPORTANT : RabbitMQ DOIT être démarré AVANT les microservices !


🚀 Option A : Démarrer RabbitMQ comme Service
═════════════════════════════════════════════════

1. Ouvrez Services (services.msc)
2. Cherchez "RabbitMQ"
3. Si vous le voyez : Cliquez droit → Start
4. Status doit devenir "Running"
5. Vérifiez : 
   - Ouvrez navigateur : http://localhost:15672
   - Login : guest (username) / guest (password)
   - Vous devez voir le dashboard RabbitMQ
   - ✅ Si vous voyez "Connections: 0, Channels: 0", RabbitMQ fonctionne


🚀 Option B : Démarrer RabbitMQ en ligne de commade (Console Window visible)
═════════════════════════════════════════════════════════════════════════════════

1. Ouvrez PowerShell ou CMD
2. Allez au dossier RabbitMQ :
   cd C:\Program Files\RabbitMQ Server\rabbitmq_server-3.12.x\sbin
3. Lancez RabbitMQ :
   .\rabbitmq-server.bat
4. Vous verrez des logs : "Ready to accept connections"
5. NE FERMEZ PAS cette fenêtre
6. Ouvrez une NOUVELLE fenêtre pour les autres commandes
7. Vérifiez : http://localhost:15672 (credentials: guest/guest)


COMMANDES RabbitMQ UTILES
═════════════════════════════

# Vérifier le statut :
rabbitmqctl status

# Arrêter RabbitMQ (quand lancé en tant que service) :
rabbitmqctl stop

# Voir les queues existantes :
rabbitmqctl list_queues

# Voir les exchanges :
rabbitmqctl list_exchanges

# Voir les bindings :
rabbitmqctl list_bindings

# Reset RabbitMQ (supprime toutes les queues, données) :
rabbitmqctl reset


================================================================================
PARTIE 3 — ARCHITECTURE DE L'APPLICATION
================================================================================

Avant de tester, comprenez le flow :

                              ┌─────────────────┐
                              │  RabbitMQ       │
                              │ (Port 5672)     │
                              │ (Port 15672 UI) │
                              └────────┬────────┘
                                       │
                    ┌──────────────────┼──────────────────┐
                    │                  │                  │
          ┌─────────▼────────┐  ┌──────▼──────┐   ┌──────▼────────┐
          │    MSEvent       │  │  Exchange   │   │  Equipement   │
          │  (Port 8090)     │  │  "event-ex" │   │  (Port 8081)  │
          │  PRODUCTEUR      │  │             │   │  CONSOMMATEUR │
          └────────┬─────────┘  └──────┬──────┘   └──────┬────────┘
                   │                   │                  │
         Creates   │                   │              Listens to
         Event → publishes message     │              "equipment-"
                   │     with routing  │              "event-queue"
                   │     key           │                  │
                   │     "event.equi"  │                  │
                   └───────────────────┼──────────────────┘
                                       │
                          RabbitMQ Routes to Queue:
                          "equipement-event-queue"


COMPOSANTS CLÉS
═══════════════

1. **Exchange** = Point d'entrée des messages du producteur
   - La producteur envoie VERS l'exchange, pas vers la queue
   - Nom : "event-exchange"
   - Type : DirectExchange

2. **Queue** = Stockage des messages en attente
   - Déclarée par le consommateur (meilleure pratique)
   - Nom : "equipement-event-queue"
   - Les messages y attendent d'être consommés

3. **Binding** = Lien entre Queue et Exchange
   - Routing Key : "event.equipement.*"
   - Les messages avec cette routing key vont à cette queue

4. **Message** = EventMessageDTO (JSON sérialisé)
   - Contient : eventId, eventName, actionType, timestamps, etc.


================================================================================
PARTIE 4 — VÉRIFIER LA CONFIGURATION AVANT DE TESTER
================================================================================

✅ Checklist d'avant-test
═════════════════════════════

Avant de démarrer les microservices, vérifiez :

□ 1. RabbitMQ est en cours d'exécution
   - http://localhost:15672 doit s'ouvrir
   - Login : guest/guest

□ 2. MySQL est en cours d'exécution
   - Databases "msevent" et "microservice_Equipement" existent

□ 3. Eureka Server est prêt à démarrer
   - Pas de changements de ligne de commande nécessaires

□ 4. Java 17+ est correctement installé
   - PowerShell : java -version doit afficher Java 17+
   - Sinon, configurer JAVA_HOME

□ 5. Maven wrapper fonctionne
   - cd "projet web distribué" && .\mvnw.cmd --version

□ 6. Dépendances téléchargées
   - Premier build prend 5-10 minutes
   - Après : builds plus rapides


================================================================================
PARTIE 5 — ORDRE DE DÉMARRAGE (CRITIQUE!)
================================================================================

⚠️ ORDRE IMPORTANT : Les microservices doivent démarrer dans cet ordre !

┌─────────────────────────────────────────────────────────────────────┐
│  TERMINAL 1 - [RabbitMQ] ✅ Démarrez EN PREMIER                     │
├─────────────────────────────────────────────────────────────────────┤
│  cd C:\Program Files\RabbitMQ Server\rabbitmq_server-3.12.x\sbin    │
│  .\rabbitmq-server.bat                                              │
│                                                                     │
│  ✅ Cherchez le message : "Ready to accept connections"             │
│  LAISSEZ CETTE FENÊTRE OUVERTE                                      │
└─────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────┐
│  TERMINAL 2 - [Eureka Server]                                       │
├─────────────────────────────────────────────────────────────────────┤
│  cd "C:\Users\youss\Desktop\Matière Microservice\Projet Web Distrib │
│      ué\DemoEureka"                                                 │
│  .\mvnw.cmd spring-boot:run                                         │
│                                                                     │
│  ✅ Cherchez : "Started EurekaServerApplication"                    │
│  ✅ Port : 8761                                                     │
│  Vérifiez : http://localhost:8761                                   │
└─────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────┐
│  TERMINAL 3 - [EquipementMicroservice] ✅ Consommateur (2e)          │
├─────────────────────────────────────────────────────────────────────┤
│  cd "C:\Users\youss\Desktop\Matière Microservice\Projet Web Distrib │
│      ué\EquipementMicroservice"                                     │
│  .\mvnw.cmd spring-boot:run                                         │
│                                                                     │
│  ✅ Cherchez : "Started EquipementMicroserviceApplication"          │
│  ✅ Cherchez aussi log RabbitMQ : "listeners: 1"                    │
│  ✅ Port : 8081                                                     │
│  La queue "equipement-event-queue" DOIT être créée ici             │
└─────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────┐
│  TERMINAL 4 - [MSEvent]  ✅ Producteur (dernière)                   │
├─────────────────────────────────────────────────────────────────────┤
│  cd "C:\Users\youss\Desktop\Matière Microservice\Projet Web Distrib │
│      ué\projet web distribué"                                       │
│  .\mvnw.cmd spring-boot:run                                         │
│                                                                     │
│  ✅ Cherchez : "Started MsEventApplication"                         │
│  ✅ Port : 8090                                                     │
│  Vous devez voir : RabbitTemplate initialisé                        │
└─────────────────────────────────────────────────────────────────────┘


⏱ TIMING
═════════

Après avoir lancé tous les services :
1. Attendez ~10 secondes (initialisation Spring Boot)
2. Vérifiez les logs de chaque service
3. Vérifiez Eureka : http://localhost:8761
   - "Im Standalone Mode"
   - Vous devez voir les 2 services enregistrés
4. Vérifiez RabbitMQ : http://localhost:15672
   - Queues : doit afficher "equipement-event-queue"
   - Exchanges : doit afficher "event-exchange"


================================================================================
PARTIE 6 — TESTER LA COMMUNICATION RABBITMQ
================================================================================

🧪 TEST 1 : Voir les Queues dans RabbitMQ
═════════════════════════════════════════════

1. Allez sur http://localhost:15672
2. Login : guest / guest
3. Cliquez "Queues and Streams"
4. Vous devez voir : "equipement-event-queue" (créée par EquipementMicroservice)
5. ✅ Si vous la voyez, le consommateur démarre correctement


🧪 TEST 2 : Voir les Exchanges dans RabbitMQ
═══════════════════════════════════════════════

1. Allez sur http://localhost:15672
2. Login : guest / guest
3. Cliquez "Exchanges"
4. Vous devez voir : "event-exchange" (créée par MSEvent)
5. ✅ Si vous la voyez, le producteur démarre correctement


🧪 TEST 3 : Voir le Binding
═════════════════════════════

1. Allez sur http://localhost:15672
2. Login : guest / guest
3. Cliquez "Exchanges"
4. Cliquez "event-exchange"
5. Cherchez "Bindings" à la fin de la page
6. Vous devez voir : To queue "equipement-event-queue" with routing key "event.equipement.*"
7. ✅ Si vous la voyez, le Binding est correct


🧪 TEST 4 : Créer un événement (et déclencher RabbitMQ)
═════════════════════════════════════════════════════════

Utilisez Postman pour créer un événement :

URL : POST http://localhost:8090/events
Content-Type : application/json

Body :
{
  "name": "Conférence RabbitMQ",
  "description": "Test de communication asynchrone",
  "startDate": "2026-04-01",
  "endDate": "2026-04-02",
  "location": "Amphithéâtre A",
  "maxParticipants": 100,
  "status": "UPCOMING"
}

Response attendue : 201 Created (+ event JSON)


🧪 TEST 5 : Vérifier le Message RabbitMQ
═════════════════════════════════════════════

Après TEST 4 :

# Dans le Terminal 3 (EquipementMicroservice), cherchez les logs :
✅ "📨 [RabbitMQ] Message reçu !"
✅ "Event ID: 1"
✅ "Event Name: Conférence RabbitMQ"
✅ "Action: CREATED"
✅ "🎉 [EventCreated] Processing event creation: Conférence RabbitMQ"

Si vous voyez ces logs → ✅ RabbitMQ fonctionne !


🧪 TEST 6 : Voir les Messages dans RabbitMQ UI
═════════════════════════════════════════════════

Avant de créer l'événement :

1. Allez sur http://localhost:15672
2. Cliquez "Queues and Streams"
3. Cliquez sur "equipement-event-queue"
4. La page affichera tout message actuellement dans la queue

Après test 4 :

Si un message apparaît BRIÈVEMENT :
- C'est normal : EquipementMicroservice l'a consommé immédiatement
- C'est l'objectif : consumer traite et supprime le message

Si la queue reste vide :
- C'est AUSSI normal : consumer devrait consommer rapidement


🧪 TEST 7 : Tester UPDATE d'événement
═══════════════════════════════════════

URL : PUT http://localhost:8090/events/1
Content-Type : application/json

Body :
{
  "name": "Conférence RabbitMQ v2",
  "description": "Mise à jour avec RabbitMQ",
  "startDate": "2026-04-03",
  "endDate": "2026-04-04",
  "location": "Amphithéâtre B",
  "maxParticipants": 150,
  "status": "UPCOMING"
}

Vérifiez les logs sur Terminal 3 :
✅ "🔄 [EventUpdated] Processing event update: Conférence RabbitMQ v2"


🧪 TEST 8 : Tester DELETE d'événement
═══════════════════════════════════════

URL : DELETE http://localhost:8090/events/1

Vérifiez les logs sur Terminal 3 :
✅ "🗑️ [EventDeleted] Processing event deletion: Conférence RabbitMQ v2"


================================================================================
PARTIE 7 — DIAGNOSTIQUE / TROUBLESHOOTING
================================================================================

❌ PROBLÈME 1 : "Connection refused: no further information"
═══════════════════════════════════════════════════════════

Cause : RabbitMQ n'est pas en cours d'exécution ou port fermé

Solution :
1. Ouvrez Terminal et vérifiez si RabbitMQ fonctionne
2. Vérifiez que le port 5672 est accessible
3. Redémarrez RabbitMQ
4. Redémarrez les microservices (Equipement EN PREMIER, puis Event)


❌ PROBLÈME 2 : Queue "equipement-event-queue" ne s'affiche pas dans RabbitMQ UI
═══════════════════════════════════════════════════════════════════════════════

Cause : EquipementMicroservice n'a pas démarré

Solution :
1. Vérifiez que Terminal 3 fonctionne
2. Cherchez les erreurs dans les logs
3. Réduarrez l'application


❌ PROBLÈME 3 : Message créé mais pas reçu par EquipementMicroservice
═══════════════════════════════════════════════════════════════════════

Cause : Consumer n'écoute pas la queue

Solution :
1. Vérifiez les logs de Terminal 3 pour voir si @RabbitListener s'initialise
2. Cherchez : "Error creating bean 'eventMessageListener'"
3. Redémarrez Equipement, puis Event


❌ PROBLÈME 4 : "Erreur lors du traitement du message RabbitMQ"
════════════════════════════════════════════════════════════════

Cause : Erreur dans EventMessageListener.handleEventMessage()

Solution :
1. Lisez la trace d'erreur complète dans les logs
2. Vérifiez que les champs d'EventMessageDTO matchent
3. Vérifiez que la logique métier (à TODO) est correcte


❌ PROBLÈME 5 : Maven compilation error
═════════════════════════════════════════════

Si vous voyez : "Unable to find a match for the specified package"

Solution :
1. Supprimez .m2 : rm -R ~/.m2/repository
2. Relancez : .\mvnw.cmd clean install
3. Attendez le téléchargement des dépendances (5-10 min)


================================================================================
PARTIE 8 — SCHÉMA FINAL DE L'APPLICATION
================================================================================

Configuration finale attendue après tous les tests :

┌────────────────────────────────────────────────────────────────────────┐
│  EUREKA SERVER (Port 8761)                                             │
├────────────────────────────────────────────────────────────────────────┤
│  ✅ EquipementMicroservice (Port 8081)                                  │
│  ✅ MSEvent (Port 8090)                                                │
└────────────────────────────────────────────────────────────────────────┘
                              │
                              ↓
┌────────────────────────────────────────────────────────────────────────┐
│  MYSQL (Port 3306)                                                     │
├────────────────────────────────────────────────────────────────────────┤
│  ✅ msevent database (gestion des événements)                          │
│  ✅ microservice_Equipement database (gestion des équipements)         │
└────────────────────────────────────────────────────────────────────────┘
                              │
                              ↓
┌────────────────────────────────────────────────────────────────────────┐
│  RABBITMQ (Port 5672 AMQP, 15672 Management UI)                        │
├────────────────────────────────────────────────────────────────────────┤
│  Exchange : "event-exchange" (DirectExchange)                          │
│  Queue : "equipement-event-queue"                                      │
│  Binding : "event.equipement.*" → equipement-event-queue               │
└────────────────────────────────────────────────────────────────────────┘


Communication Flow après Configuration :

1. User → POST /events
   ↓
2. MSEvent (Event Service)
   - Crée l'entité Event en DB
   - Appelle publishEventMessage(event, "CREATED")
   ↓
3. RabbitTemplate → Sérialize EventMessageDTO → JSON
   ↓
4. RabbitMQ Exchange ("event-exchange")
   - Reçoit RoutingKey "event.equipement.notification"
   - Cherche les Bindings
   ↓
5. RabbitMQ Binding
   - Trouve : Pattern "event.equipement.*" matches
   - Route vers Queue "equipement-event-queue"
   ↓
6. RabbitMQ Queue
   - Stocke le message (temporaire)
   ↓
7. EquipementMicroservice EventMessageListener
   - @RabbitListener reçoit le message
   - handleEventMessage(EventMessageDTO) s'exécute
   - Switch sur actionType → handleEventCreated()
   ↓
8. Application continue
   - Logs affichent succès
   - Message supprimé de la queue


================================================================================
✅ RÉSUMÉ - VOUS ÊTES PRÊT À TESTER !
================================================================================

Checklist finale avant de commencer :

✅ RabbitMQ installé et configuré
✅ Erlang installé
✅ Management Plugin activé
✅ MySQL disponible
✅ Java 17+ configuré
✅ Eureka Server prêt
✅ Code compilé sans erreurs
✅ RabbitMQProducerConfig en place
✅ RabbitMQConsumerConfig en place
✅ EventMessageListener écoutant
✅ Ordre de démarrage compris (RabbitMQ → Eureka → Equipement → Event)

Prochaines étapes :
1. Démarrez RabbitMQ
2. Démarrez Eureka Server
3. Démarrez EquipementMicroservice
4. Démarrez MSEvent
5. Testez avec Postman

Bonne chance ! 🚀

================================================================================
