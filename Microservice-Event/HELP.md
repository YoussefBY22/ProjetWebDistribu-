# 📚 GUIDE COMPLET - Microservice de Gestion des Événements (MSEvent)

Bienvenue ! Ce document vous explique **clairement** et **simplement** le projet que vous venez de créer.

---

## 🎯 Qu'est-ce que ce projet ?

Ce projet est un **microservice** (une petite application spécialisée) qui gère les **événements**.

Un événement peut être :
- Une conférence
- Un workshop
- Une réunion
- Un meetup
- Etc.

Ce microservice permet de :
✅ Créer des événements  
✅ Modifier des événements  
✅ Supprimer des événements  
✅ Consulter des événements  
✅ Lister tous les événements  
✅ Rechercher des événements  
✅ Voir les statistiques  
✅ Gérer les participants  

---

## 📁 Structure du projet

```
projet web distribué/
├── pom.xml                              ← Configuration Maven (les dépendances)
├── src/
│   ├── main/
│   │   ├── java/com/example/msevent/
│   │   │   ├── Event.java              ← L'objet événement
│   │   │   ├── EventRepository.java    ← Accès à la base de données
│   │   │   ├── EventService.java       ← La logique métier
│   │   │   ├── IEventService.java      ← L'interface du service
│   │   │   ├── EventRestAPI.java       ← Les endpoints (URLs)
│   │   │   ├── EventStatisticsDTO.java ← Objet pour les statistiques
│   │   │   └── MsEventApplication.java ← Point d'entrée du microservice
│   │   └── resources/
│   │       └── application.properties  ← Configuration (port, base de données, Eureka)
│   └── test/
│       └── java/com/example/msevent/
│           └── MsEventApplicationTests.java
└── endpoint Postman                     ← Documentation des tests à faire
```

---

## 🔧 Explication de chaque fichier

### 1️⃣ **Event.java** - L'objet événement

C'est la **représentation d'un événement** en base de données.

**Attributs d'un événement :**
- `id` : numéro unique de l'événement
- `name` : nom de l'événement
- `description` : description détaillée
- `image` : URL de l'image
- `maxParticipants` : nombre maximum de participants
- `startDate` : date/heure de début
- `endDate` : date/heure de fin
- `rating` : note (0-5)
- `location` : lieu où se déroule l'événement
- `status` : state de l'événement (UPCOMING, ONGOING, FINISHED, CANCELLED)
- `currentParticipants` : nombre actuel de participants
- `createdAt` : date de création
- `updatedAt` : date de dernière modification

**Validations dans Event.java :**
- Le nom doit avoir entre 3-100 caractères
- La description doit avoir entre 10-500 caractères
- Le nombre de participants doit être positif
- La note doit être entre 0 et 5
- Tous les champs obligatoires doivent être remplis

### 2️⃣ **EventRepository.java** - Accès à la base de données

Cette classe communique avec la **base de données H2**.

**Méthodes disponibles :**
- `save()` : ajouter/modifier un événement
- `findById()` : récupérer un événement par son ID
- `findAll()` : récupérer tous les événements
- `deleteById()` : supprimer un événement
- `searchByText()` : recherche intelligente
- `findByStatus()` : récupérer les événements avec un status
- `findByStartDateAfter()` : événements après une date
- `countByStatus()` : compter les événements d'un status

### 3️⃣ **IEventService.java** - Interface du service

Définit **les règles** que le service doit respecter.

C'est comme un **contrat** : si vous dites que vous implémentez l'interface, vous DEVEZ implémenter toutes les méthodes.

### 4️⃣ **EventService.java** - La logique métier

C'est ici que se trouve **TOUTE la logique** du microservice.

**Exemple :**
- Quand on crée un événement, on vérifie que startDate < endDate
- Quand on modifie, on met à jour l'`updatedAt` automatiquement
- Quand on ajoute un participant, on vérifie que l'événement n'est pas complet
- Etc.

**le Service utilise le Repository pour accéder à la base de données.**

### 5️⃣ **EventStatisticsDTO.java** - Les statistiques

**DTO = Data Transfer Object**

C'est un objet simple que le microservice retourne pour les statistiques :
- `totalEvents` : nombre total d'événements
- `upcomingEvents` : événements à venir
- `ongoingEvents` : événements en cours
- `finishedEvents` : événements terminés
- `cancelledEvents` : événements annulés
- `averageParticipants` : moyenne de participants
- `averageRating` : note moyenne

### 6️⃣ **EventRestAPI.java** - Les endpoints (URLs)

C'est ici que se trouvent **TOUS les endpoints** (les URLs) que vous allez tester avec Postman.

**Exemple :**
```java
@GetMapping("/hello")
public ResponseEntity<String> sayHello() {
    return ResponseEntity.ok("Bienvenue au microservice MSEvent!");
}
```

Cela crée un endpoint :
- **Méthode :** GET
- **URL :** http://localhost:8090/events/hello
- **Réponse :** "Bienvenue au microservice MSEvent!"

**Codes d'état HTTP :**
- `200 OK` : succès
- `201 CREATED` : création réussie
- `204 NO CONTENT` : succès sans contenu
- `400 BAD REQUEST` : erreur dans les données
- `404 NOT FOUND` : ressource non trouvée

### 7️⃣ **MsEventApplication.java** - Point d'entrée

C'est la classe qui démarre le microservice.

Au démarrage, elle :
1. Lance l'application Spring Boot
2. Initialise la base de données
3. Crée 3 événements d'exemple
4. S'enregistre auprès d'Eureka Server

### 8️⃣ **application.properties** - Configuration

**Informations importantes :**

```properties
server.port=8090                           # Le microservice écoute sur le port 8090
spring.application.name=MSEvent            # NOM du microservice (registré sur Eureka)
spring.datasource.url=jdbc:h2:mem:eventDB  # Base de données H2 en mémoire
eureka.client.service-url.defaultZone=...  # URL du serveur Eureka
```

---

## 🚀 Comment lancer le projet ?

### Étape 1️⃣ : Lancer Eureka Server

```bash
# Allez dans le dossier DemoEureka
cd DemoEureka

# Lancez Eureka Server
mvn spring-boot:run

# OU utilisez Maven directement:
./mvnw spring-boot:run
```

**Vérification :** Allez sur http://localhost:8761
- Vous devez voir le dashboard Eureka

### Étape 2️⃣ : Lancer le microservice MSEvent

```bash
# Allez dans le dossier "projet web distribué"
cd "projet web distribué"

# Lancez le microservice
mvn spring-boot:run

# OU :
./mvnw spring-boot:run
```

**Vérification dans la console :**
- Vous devez voir : "✓ Événements d'exemple créés avec succès"
- Vous devez voir le message : "Bienvenue au microservice MSEvent!"

### Étape 3️⃣ : Lancer l'API Gateway

```bash
# Allez dans le dossier demoApiGateway
cd demoApiGateway

# Lancez l'API Gateway
mvn spring-boot:run
```

---

## 🧪 Comment tester les endpoints ?

### Avec Postman :

1. **Ouvrez Postman**
2. **Créez une nouvelle requête**
3. Copiez une URL du fichier `endpoint Postman`
4. Collez-la dans Postman
5. Cliquez sur **SEND**

### Exemple simple :

1. **Méthode :** GET
2. **URL :** http://localhost:8090/events/hello
3. **Cliquez SEND**
4. **Réponse :** "Bienvenue au microservice MSEvent!"

---

## 📌 Fichier "endpoint Postman"

**C'est LE fichier à consulter pour tester l'API !**

Il contient :
- ✅ Tous les endpoints
- ✅ Les méthodes HTTP (GET, POST, PUT, DELETE)
- ✅ Les URLs exactes
- ✅ Les exemples de JSON à envoyer
- ✅ Les réponses attendues
- ✅ Les explications simples

**Chemin :** `projet web distribué/endpoint Postman`

---

## 🔗 Architecture générale

```
┌─────────────────────────────────────────────────────────┐
│                   Client (Postman)                      │
└────────────────────┬────────────────────────────────────┘
                     │
       ┌─────────────▼──────────────┐
       │    API Gateway (Port 8080)  │
       │   (Routeur de requêtes)    │
       └────────────┬────────────────┘
                    │
       ┌────────────▼──────────────┐
       │  Eureka Server (Port 8761) │
       │ (Répertoire des services) │
       └────────────┬──────────────┘
                    │
       ┌────────────▼──────────────────┐
       │  MSEvent (Port 8090)           │
       │  Microservice d'événements     │
       │  - EventRestAPI                │
       │  - EventService                │
       │  - EventRepository             │
       │  - Base H2                     │
       └───────────────────────────────┘
```

**Flux d'une requête :**

1. Vous envoyez une requête à l'**API Gateway** (port 8080)
2. L'**API Gateway** interroge **Eureka Server** pour trouver le microservice
3. L'**API Gateway** route la requête vers le **MSEvent** (port 8090)
4. Le **MSEvent** traite la requête et retourne une réponse
5. La réponse revient à travers l'**API Gateway** jusqu'à vous

---

## ⚠️ Points importants

### 1. Ordre de démarrage

**TOUJOURS dans cet ordre :**
1. **Eureka Server** (8761) - en premier ❌ NE PAS OUBLIER
2. **MSEvent** (8090)
3. **API Gateway** (8080)

Si vous lancez MSEvent avant Eureka Server, il ne pourra pas s'enregistrer !

### 2. Ports

- **Eureka Server :** 8761
- **MSEvent :** 8090
- **API Gateway :** 8080

### 3. H2 Console

Vous pouvez visualiser la base de données ici :
http://localhost:8090/h2

- **JDBC URL :** jdbc:h2:mem:eventDB
- **Username :** admin
- **Password :** (laisser vide)

### 4. Logs utiles

Pour déboguer, regardez la console du terminal :
```
✓ Événements d'exemple créés avec succès
INFO - Registering application MSEvent with eureka with status UP
```

---

## 🐛 Résolution de problèmes

### Problème : "Connection refused" ou erreur de port

**Solution :** Vérifiez que le bon service écoute sur le port :
```bash
# Windows PowerShell
netstat -ano | findstr :8090
```

### Problème : "Eureka Server not available"

**Solution :** Lancez Eureka Server AVANT MSEvent

### Problème : "H2 console not accessible"

**Solution :** Vérifiez que spring.h2.console.enabled=true dans application.properties

### Problème : "Event not found" lors de récupération

**Solution :** Vérifiez que l'ID existe. Faites d'abord :
```
GET http://localhost:8090/events
```

---

## 📚 Pour aller plus loin

**Vous avez maintenant :**
✅ Un CRUD complet (Create, Read, Update, Delete)
✅ Une recherche intelligente
✅ Des statistiques
✅ De la validation
✅ Une intégration Eureka
✅ Une documentation Postman

**Prochaines étapes possibles :**
- Ajouter l'authentification
- Ajouter les logs
- Faire des tests unitaires complets
- Ajouter un frontend
- Ajouter des notifications
- Mettre en cache les résultats

---

## ✅ Checklist de démarrage

Avant de commencer vos tests :

- [ ] Eureka Server est lancé (http://localhost:8761)
- [ ] MSEvent est lancé (http://localhost:8090)
- [ ] API Gateway est lancé (http://localhost:8080)
- [ ] Postman est ouvert
- [ ] J'ai lu le fichier "endpoint Postman"
- [ ] J'ai tester au moins 3 endpoints

---

## 💡 Conseils

1. **Commencez simple :** Testez d'abord GET /events/hello
2. **Lisez les erreurs :** La console affiche les erreurs clairement
3. **Utilisez Postman :** C'est le meilleur outil pour tester une API
4. **Regardez H2 :** Pour vérifier que les données sont vraiment sauvegardées
5. **Un endpoint à la fois :** Une fois maîtrisé, passez au suivant

---

**Bon développement ! 🎉**
