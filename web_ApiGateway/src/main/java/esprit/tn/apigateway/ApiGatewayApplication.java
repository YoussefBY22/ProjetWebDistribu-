package esprit.tn.apigateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;


@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
    @Bean
    public RouteLocator gatewayroutes(RouteLocatorBuilder builder) {
        return builder.routes()
                //microservice infrastructure
                .route("idroute1infrastructure",r->r.path("/api/infrastructures/**")
                        .uri("lb://microservice-infrastructure"))
                // uploaded infrastructure images
                .route("idroute1infrastructureuploads", r -> r.path("/uploads/**")
                    .uri("lb://microservice-infrastructure"))
                // microservice equipement
                .route("idroute2equipement", r -> r.path("/api/equipements/**")
                        .filters(f -> f
                            .dedupeResponseHeader("Access-Control-Allow-Origin", "RETAIN_FIRST")
                            .dedupeResponseHeader("Access-Control-Allow-Credentials", "RETAIN_FIRST"))
                        .uri("lb://EquipementMicroservice"))
                //microservice infrastructure
                .route("idroute1salle",r->r.path("/api/salle/**")
                        .uri("lb://microservice-salle"))
                // microservice reclamation
                .route("idroute3reclamation", r -> r.path("/api/reclamations/**")
                    .uri("lb://reclamation-service"))
                // microservice event
                .route("idroute4event", r -> r.path("/events/**")
                    .filters(f -> f
                        .dedupeResponseHeader("Access-Control-Allow-Origin", "RETAIN_FIRST")
                        .dedupeResponseHeader("Access-Control-Allow-Credentials", "RETAIN_FIRST"))
                    .uri("lb://MSEvent"))
                // microservice reservation
                .route("idroute5reservation", r -> r.path("/api/reservations/**")
                    .filters(f -> f
                        .dedupeResponseHeader("Access-Control-Allow-Origin", "RETAIN_FIRST")
                        .dedupeResponseHeader("Access-Control-Allow-Credentials", "RETAIN_FIRST"))
                    .uri("lb://reservation-micro"))
                .build();
    }

    /// CROS CONFIG
    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.addAllowedOrigin("http://localhost:4200");
        config.addAllowedMethod("*");
        config.addAllowedHeader("*");
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return new CorsWebFilter(source);
    }

}
