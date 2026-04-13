# MSEvent - Microservice de Gestion des Événements

## 📋 Description

MSEvent est un **microservice Spring Boot** qui gère les événements dans une architecture distribuée avec **Eureka Server** et **API Gateway**.

Ce microservice fournit un **CRUD complet** pour les événements avec :
- ✅ Création, lecture, modification, suppression d'événements
- ✅ Recherche intelligente
- ✅ Statistiques
- ✅ Gestion des participants
- ✅ Validation complète
- ✅ Intégration Eureka

---

## 🏗️ Architecture

```
MSEvent (Port 8090)
├── EndPoints REST (/events/*)
├── Service Business Logic
├── Repository (H2 Database)
└── Eureka Client (Découverte de services)
```

---

## 🛠️ Technologies

- **Java 17**
- **Spring Boot 4.0.2**
- **Spring Cloud 2025.1.0**
- **H2 Database** (in-memory)
- **Eureka Client** (Service Discovery)
- **Maven** (Build & Dependency Management)

---

## 📦 Prérequis

- Java 17+ installé
- Maven 3.6+ installé
- **Eureka Server lancé** sur le port 8761
- Postman (pour tester les endpoints)

---

## 🚀 Démarrage rapide

### 1. Lancer Eureka Server (OBLIGATOIRE en premier)

```bash
cd ../DemoEureka
mvn spring-boot:run
```

Vérifiez : http://localhost:8761

### 2. Lancer MSEvent

```bash
mvn spring-boot:run
```

Vous devez voir en console :
```
✓ Événements d'exemple créés avec succès
Application started on http://localhost:8090
```

### 3. Vérifier que le microservice répond

```bash
# Dans Postman ou curl
GET http://localhost:8090/events/hello
```

Réponse : `"Bienvenue au microservice MSEvent!"`

---

## 🧪 Tests des Endpoints

### Utiliser Postman

1. Ouvrez Postman
2. Consultez le fichier **`endpoint Postman`** pour les URLs exactes
3. Testez les endpoints un par un

### Exemple simple

```bash
# Lister tous les événements
curl -X GET http://localhost:8090/events

# Créer un événement
curl -X POST http://localhost:8090/events/create \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Conférence DevOps",
    "description": "Une conférence sur les pratiques DevOps modernes et l'automation",
    "maxParticipants": 80,
    "startDate": "2024-04-15T09:00:00",
    "endDate": "2024-04-15T12:00:00",
    "location": "Salle A"
  }'
```

---

## 📂 Structure du projet

```
projet web distribué/
├── pom.xml
├── HELP.md (Guide complet)
├── README.md (Ce fichier)
├── endpoint Postman (Documentation des tests)
└── src/
    ├── main/
    │   ├── java/com/example/msevent/
    │   │   ├── Event.java
    │   │   ├── EventRepository.java
    │   │   ├── IEventService.java
    │   │   ├── EventService.java
    │   │   ├── EventStatisticsDTO.java
    │   │   ├── EventRestAPI.java
    │   │   └── MsEventApplication.java
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/com/example/msevent/
            └── MsEventApplicationTests.java
```

---

## 📊 Endpoints principaux

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| GET | `/events/hello` | Vérifier que le service répond |
| GET | `/events` | Lister tous les événements |
| GET | `/events/{id}` | Récupérer un événement |
| POST | `/events/create` | Créer un événement |
| PUT | `/events/{id}` | Modifier un événement |
| DELETE | `/events/{id}` | Supprimer un événement |
| GET | `/events/search/by-text?searchText=...` | Recherche intelligente |
| GET | `/events/stats/all` | Statistiques |
| GET | `/events/filter/status?status=UPCOMING` | Filtrer par status |
| PUT | `/events/{id}/add-participant` | Ajouter un participant |
| PUT | `/events/{id}/remove-participant` | Retirer un participant |

**Pour la liste complète des endpoints avec exemples, voir le fichier `endpoint Postman`**

---

## 🔧 Configuration

### application.properties

```properties
# Port du microservice
server.port=8090

# Nom de l'application (pour Eureka)
spring.application.name=MSEvent

# Configuration H2
spring.h2.console.enabled=true
spring.datasource.url=jdbc:h2:mem:eventDB

# Configuration Eureka
eureka.client.register-with-eureka=true
eureka.client.service-url.defaultZone=http://localhost:8761/eureka
```

---

## 💾 Base de données H2

### Accéder à la console H2

http://localhost:8090/h2

**Identifiants :**
- **JDBC URL :** jdbc:h2:mem:eventDB
- **Username :** admin
- **Password :** (laisser vide)

### Requêtes SQL utiles

```sql
-- Voir tous les événements
SELECT * FROM EVENT;

-- Compter les événements
SELECT COUNT(*) FROM EVENT;

-- Voir les événements par status
SELECT * FROM EVENT WHERE STATUS = 'UPCOMING';

-- Voir la structure de la table
DESCRIBE EVENT;
```

---

## 🔍 Attributs d'un événement

```json
{
  "id": 1,
  "name": "Conférence Spring Boot",
  "description": "Une conférence sur les meilleures pratiques Spring Boot",
  "image": "https://example.com/image.jpg",
  "maxParticipants": 100,
  "startDate": "2024-04-15T09:00:00",
  "endDate": "2024-04-15T12:00:00",
  "location": "Salle A",
  "rating": 4.5,
  "status": "UPCOMING",
  "createdAt": "2024-04-01T10:00:00",
  "updatedAt": "2024-04-01T10:00:00",
  "currentParticipants": 45
}
```

---

## ✅ Validations

Le microservice valide **automatiquement** les données :

- ✓ Le nom doit faire entre 3-100 caractères
- ✓ La description doit faire entre 10-500 caractères
- ✓ Le nombre de participants doit être positif
- ✓ La note doit être entre 0 et 5
- ✓ startDate debe être avant endDate
- ✓ Les champs obligatoires ne peuvent pas être vides

---

## 🐛 Résolution de problèmes

### Erreur : "Connection refused" (port 8090)

Vérifiez que le service MSEvent est bien lancé :
```bash
mvn spring-boot:run
```

### Erreur : "Eureka Server not available"

Lancez Eureka Server AVANT MSEvent :
```bash
cd ../DemoEureka
mvn spring-boot:run
```

### Erreur : "Event not found"

Vérifiez l'ID de l'événement. Listez d'abord les événements :
```bash
GET http://localhost:8090/events
```

### Les données disparaissent au redémarrage

C'est normal ! H2 est une base **en mémoire**. Au redémarrage, les données sont réinitialisées. Pour persister, utilisez une vraie base de données comme PostgreSQL.

---

## 📝 Logs et Débogage

### Voir les logs SQL

Les logs SQL sont activés par défaut dans `application.properties` :
```properties
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

### Voir les logs Eureka

Cherchez dans la console :
```
Registering application MSEvent with eureka with status UP
InstanceRegistry: Registered instance MSEvent
```

---

## 🔄 Intégration avec l'API Gateway

Pour accéder au microservice via l'API Gateway :

**Direct :** http://localhost:8090/events/...  
**Via API Gateway :** http://localhost:8080/events/...

L'API Gateway découvre automatiquement MSEvent via Eureka.

---

## 📚 Documentation

- **HELP.md** : Guide complet pour les débutants
- **endpoint Postman** : Documentation de tous les endpoints avec exemples
- **Code source** : Bien commenté en français pour la compréhension

---

## 🎓 Concepts importants

### Entity (Event.java)
Représente un événement en base de données avec validation.

### Repository (EventRepository)
Communique avec la base de données via JPA.

### Service (EventService)
Contient la logique métier (validation, calculs, etc.).

### RestAPI (EventRestAPI)
Expose les endpoints HTTP/REST pour les clients.

### DTO (EventStatisticsDTO)
Objet de transfert de données pour les réponses.

---

## 🚀 Prochaines étapes

Une fois le microservice maîtrisé, vous pourrez :

1. **Créer d'autres microservices** en suivant la même structure
2. **Ajouter l'authentification** avec JWT
3. **Faire des tests unitaires** complets
4. **Ajouter des logs** avec SLF4J
5. **Mettre en cache** les résultats
6. **Créer un frontend** qui consomme cette API

---

## ✨ Résumé

Ce microservice vous enseigne :
- ✅ Comment créer une application Spring Boot
- ✅ Comment intégrer Eureka Server
- ✅ Comment créer une API REST
- ✅ Comment faire de la validation
- ✅ Comment structure un microservice proprement
- ✅ Comment tester avec Postman

---

## 📞 Besoin d'aide ?

1. Consultez **HELP.md** pour un guide complet
2. Consultez **endpoint Postman** pour les exemples
3. Vérifiez la console pour les logs d'erreur
4. Utilisez la console H2 pour déboguer la base de données

---

**Bon développement ! 🎉**
Firstcommit
