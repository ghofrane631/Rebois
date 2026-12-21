package tn.reboistn.restauration.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Documentation Swagger du service.
 * Serveur "/" : les requêtes "Try it out" partent vers la même adresse que la page Swagger,
 * donc vers la Gateway (http://localhost:8080/swagger-ui.html) ou vers le service lui-même.
 * Bouton "Authorize" : coller le jeton Keycloak (sans le mot Bearer).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI documentationApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Forest Fire Watch — API Restauration")
                        .version("1.0.0")
                        .description("Zones sinistrées, évaluation des dégâts, plans de restauration et suivi de la repousse."))
                .servers(List.of(new Server().url("/").description("Même adresse que cette page (Gateway ou service)")))
                .components(new Components().addSecuritySchemes("bearerAuth", new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")
                        .description("Jeton Keycloak du realm forest-fire-watch")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
