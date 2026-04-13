package com.example.msevent;

import com.example.msevent.entites.Event;
import com.example.msevent.repositories.EventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import java.time.LocalDateTime;

/**
 * MsEventApplication - Classe principale du microservice
 *
 * @SpringBootApplication : indique à Spring que c'est une application Spring Boot
 * @EnableDiscoveryClient : permet au microservice de s'enregistrer auprès d'Eureka Server
 * @EnableFeignClients : active OpenFeign pour la communication synchrone avec d'autres microservices
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class MsEventApplication {

	public static void main(String[] args) {
		SpringApplication.run(MsEventApplication.class, args);
	}

	@Autowired
	EventRepository eventRepository;

	/**
	 * ApplicationRunner permet d'exécuter du code au démarrage de l'application.
	 * Ici, on initialise la base de données avec quelques événements d'exemple.
	 */
	@Bean
	ApplicationRunner init() {
		return (args) -> {
			// Vérifier si la base est vide
			if (eventRepository.count() == 0) {
				// Créer des événements d'exemple
				Event event1 = new Event(
					"Conférence Spring Boot",
					"Une conférence passionnante sur les meilleures pratiques Spring Boot",
					"https://example.com/image1.jpg",
					100,
					LocalDateTime.now().plusDays(7),
					LocalDateTime.now().plusDays(7).plusHours(2),
					"Salle A - ESPRIT"
				);
				event1.setRating(4.5);
				event1.setCurrentParticipants(45);

				Event event2 = new Event(
					"Workshop Microservices",
					"Découvrez comment construire une architecture microservices avec Spring Cloud",
					"https://example.com/image2.jpg",
					50,
					LocalDateTime.now().plusDays(14),
					LocalDateTime.now().plusDays(14).plusHours(3),
					"Salle B - ESPRIT"
				);
				event2.setRating(4.8);
				event2.setCurrentParticipants(38);

				Event event3 = new Event(
					"Meetup Java Tunis",
					"Rencontrez la communauté Java locale et discutez des dernières technologies",
					"https://example.com/image3.jpg",
					150,
					LocalDateTime.now().plusDays(21),
					LocalDateTime.now().plusDays(21).plusHours(2),
					"Centre Urbain Nord"
				);
				event3.setRating(4.2);
				event3.setCurrentParticipants(89);

				// Sauvegarder les événements
				eventRepository.save(event1);
				eventRepository.save(event2);
				eventRepository.save(event3);

				System.out.println("✓ Événements d'exemple créés avec succès");
			}

			// Afficher tous les événements de la base
			System.out.println("\n========== ÉVÉNEMENTS CHARGÉS ==========");
			eventRepository.findAll().forEach(System.out::println);
			System.out.println("========================================\n");
		};
	}
}
