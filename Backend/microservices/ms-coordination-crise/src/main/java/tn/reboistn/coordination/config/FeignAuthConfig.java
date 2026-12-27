package tn.reboistn.coordination.config;

import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.Map;

/**
 * Jeton envoyé dans chaque appel OpenFeign :
 *  - requête d'un utilisateur : son propre JWT est propagé ;
 *  - déclenchement par un événement RabbitMQ ou le planificateur (aucun utilisateur) : jeton de service
 *    obtenu auprès de Keycloak (client ffw-services, grant client_credentials), mis en cache jusqu'à expiration.
 */
@Configuration
public class FeignAuthConfig {

    private final RestTemplate http = new RestTemplate();
    private final String tokenUrl;
    private final String clientId;
    private final String clientSecret;

    private volatile String jetonService;
    private volatile Instant expiration = Instant.EPOCH;

    public FeignAuthConfig(@Value("${keycloak.token-url}") String tokenUrl,
                           @Value("${keycloak.client-id}") String clientId,
                           @Value("${keycloak.client-secret}") String clientSecret) {
        this.tokenUrl = tokenUrl;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    @Bean
    RequestInterceptor jetonDesAppelsFeign() {
        return template -> {
            var auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth instanceof JwtAuthenticationToken jwt) {
                template.header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt.getToken().getTokenValue());
                return;
            }
            String jeton = jetonDeService();
            if (jeton != null) {
                template.header(HttpHeaders.AUTHORIZATION, "Bearer " + jeton);
            }
        };
    }

    synchronized String jetonDeService() {
        if (jetonService != null && Instant.now().isBefore(expiration)) {
            return jetonService;
        }
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("grant_type", "client_credentials");
            form.add("client_id", clientId);
            form.add("client_secret", clientSecret);
            @SuppressWarnings("unchecked")
            Map<String, Object> reponse = http.postForObject(tokenUrl, new HttpEntity<>(form, headers), Map.class);
            if (reponse == null || reponse.get("access_token") == null) {
                return null;
            }
            long dureeS = reponse.get("expires_in") instanceof Number n ? n.longValue() : 60;
            jetonService = (String) reponse.get("access_token");
            expiration = Instant.now().plusSeconds(Math.max(dureeS - 30, 10));   // marge avant expiration
            return jetonService;
        } catch (Exception e) {
            // Keycloak injoignable : l'appel part sans jeton et recevra 401 (le repli prévu s'applique)
            return null;
        }
    }
}
