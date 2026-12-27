package tn.esprit.forestfirewatch.ressources.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;

/**
 * Deuxième point de contrôle de la sécurité : la Gateway a déjà vérifié le JWT, ce service relit le rôle
 * (realm_access.roles de Keycloak devient ROLE_GARDE, ROLE_ADMIN...). Mauvais rôle : 403 ; pas de jeton : 401.
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain chain(HttpSecurity http) throws Exception {
        http.csrf(c -> c.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/actuator/health/**", "/actuator/info", "/actuator/metrics/**").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/api-docs/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/ressources", "/api/ressources/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/ressources").hasRole("ADMIN")
                        .requestMatchers("/api/ressources/reservations", "/api/ressources/reservations/**").hasAnyRole("PROTECTION_CIVILE", "ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/ressources/*/statut").hasAnyRole("PROTECTION_CIVILE", "ADMIN")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(o -> o.jwt(j -> j.jwtAuthenticationConverter(keycloakConverter())));
        return http.build();
    }

    private JwtAuthenticationConverter keycloakConverter() {
        JwtAuthenticationConverter c = new JwtAuthenticationConverter();
        c.setJwtGrantedAuthoritiesConverter((Jwt jwt) -> {
            Collection<GrantedAuthority> out = new ArrayList<>();
            Object realm = jwt.getClaims().get("realm_access");
            if (realm instanceof Map<?, ?> m && m.get("roles") instanceof Collection<?> roles) {
                roles.forEach(r -> out.add(new SimpleGrantedAuthority("ROLE_" + r)));
            }
            return out;
        });
        c.setPrincipalClaimName("preferred_username");
        return c;
    }
}
