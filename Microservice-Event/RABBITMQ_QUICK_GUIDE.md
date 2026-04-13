================================================================================
❌ 5 ERREURS À ÉVITER - RABBITMQ
================================================================================

1. ERREUR : Démarrer MSEvent avant EquipementMicroservice

   ❌ MAUVAIS :
   Terminal 1 : Eureka
   Terminal 2 : MSEvent        ← MAUVAIS! Queue n'existe pas encore
   Terminal 3 : Equipement     ← Trop tard, les messages sont perdus

   ✅ BON :
   Terminal 1 : Eureka
   Terminal 2 : EquipementMicroservice  ← Crée la queue EN PREMIER
   Terminal 3 : MSEvent                 ← Peut envoyer maintenant


2. ERREUR : Producteur déclare la queue

   ❌ MAUVAIS (RabbitMQProducerConfig) :
   @Bean
   public Queue equipementEventQueue() {
       return new Queue("equipement-event-queue", true, false, false);
   }
   ← LE PRODUCTEUR NE DOIT PAS FAIRE ÇA

   ✅ BON :
   Only consumer declares the queue.
   Producteur : envoie seulement vers l'exchange
   Consommateur : déclare la queue ET l'écoute


3. ERREUR : DTOs différents entre producteur et consommateur

   ❌ MAUVAIS :
   MSEvent/EventMessageDTO.java : a les champs [A, B, C]
   EquipementMicroservice/EventMessageDTO.java : a les champs [A, B, D]
   ← Jackson2JsonMessageConverter ne peut pas désérialiser

   ✅ BON :
   Les deux DTOs DOIVENT être IDENTIQUES
   Copy-paste le DTO d'un côté à l'autre


4. ERREUR : Oublier Jackson2JsonMessageConverter

   ❌ MAUVAIS (RabbitMQProducerConfig) :
   @Bean
   public RabbitTemplate rabbitTemplate(...) {
       RabbitTemplate template = new RabbitTemplate(...);
       // template.setMessageConverter(...);  ← MISSING!
       return template;
   }

   ✅ BON :
   @Bean
   public RabbitTemplate rabbitTemplate(...) {
       RabbitTemplate template = new RabbitTemplate(...);
       template.setMessageConverter(jackson2JsonMessageConverter());
       return template;
   }


5. ERREUR : Oublier @RabbitListener

   ❌ MAUVAIS (EventMessageListener.java) :
   @Service
   public class EventMessageListener {
       public void handleEventMessage(EventMessageDTO msg) {
           // Méthode jamais appelée!
       }
   }

   ✅ BON :
   @Service
   public class EventMessageListener {
       @RabbitListener(queues = "equipement-event-queue")
       public void handleEventMessage(EventMessageDTO msg) {
           // Maintenant appelée quand message arrive
       }
   }


================================================================================
🎯 4 VÉRIFICATIONS RAPIDES AVANT DE TESTER
================================================================================

1. Terminal 2 démarre AVANT Terminal 3 ?
   Terminal 2 (Equipement) affiche : "Started EquipementMicroserviceApplication"
   [PAUSE 2-3 secondes]
   Terminal 3 (MSEvent) : "Started MsEventApplication"

2. Les 3 microservices sont verts dans Eureka ?
   http://localhost:8761 → Status UP pour tous

3. Queue existe dans RabbitMQ Dashboard ?
   http://localhost:15672 → Queues → "equipement-event-queue" visible

4. Quand tu crées un événement, Terminal 2 affiche les logs ?
   POST /events → Terminal 2 doit afficher "📨 Message RabbitMQ reçu"


================================================================================
🔎 DIAGNOSTIC RAPIDE DES ERREURS
================================================================================

Symptôme : "Connection refused" ou "rabbitTemplate is null"
Cause probable : RabbitMQ n'est pas en cours d'exécution
Solution : Vérifier http://localhost:15672


Symptôme : Événement créé mais pas de log dans Terminal 2
Cause probable : Queue n'existe pas (Terminal 2 n'a pas démarré)
Solution : Relancer Terminal 2 (EquipementMicroservice) PUIS Terminal 3


Symptôme : "org.springframework.amqp not found" Erreur de compilation
Cause probable : Dépendance spring-boot-starter-amqp manquante
Solution : Ajouter à pom.xml et mvn clean install


Symptôme : Jackson erreur "Cannot deserialize..."
Cause probable : DTO structure différente entre les 2 services
Solution : S'assurer que Equipement/EventMessageDTO.java = Event/EventMessageDTO.java


================================================================================
✅ RÉSUMÉ EN 30 SECONDES
================================================================================

RabbitMQ = Queue de messages asynchrones

Producer (MSEvent) :
  • Utilise RabbitTemplate
  • Envoie EventMessageDTO
  • Utilise routing key "event.equipement.*"

Consumer (EquipementMicroservice) :
  • Déclare Queue
  • @RabbitListener sur handleEventMessage()
  • EventMessageDTO est désérialisé automatiquement

Ordre : Eureka → Equipement (consumer) → MSEvent (producer)

Test : POST /events → logs dans Terminal 2 indiquent succès
