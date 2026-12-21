package tn.reboistn.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * Premier point de contrôle de la sécurité : le JWT Keycloak (signature, expiration) est vérifié ici.
 * Sans jeton valide, la requête reçoit 401 et n'atteint jamais un microservice.
 * Le rôle est ensuite relu dans chaque service (403 si le rôle ne convient pas).
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    SecurityWebFilterChain chaine(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(a -> a
                        .pathMatchers(HttpMethod.OPTIONS).permitAll()   // pré-requêtes CORS
                        .pathMatchers("/actuator/health/**", "/actuator/info").permitAll()
                        // Swagger regroupé : la page et les documentations des services sont publiques ;
                        // les appels "Try it out" vers /api/** exigent toujours le jeton (bouton Authorize)
                        .pathMatchers("/swagger-ui.html", "/swagger-ui/**", "/webjars/**",
                                "/v3/api-docs/**", "/docs/**").permitAll()
                        .anyExchange().authenticated())
                .oauth2ResourceServer(o -> o.jwt(j -> { }))
                .build();
    }
}
