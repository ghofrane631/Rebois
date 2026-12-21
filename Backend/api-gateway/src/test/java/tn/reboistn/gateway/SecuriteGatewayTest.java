package tn.reboistn.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.reactive.server.WebTestClient;

/** La Gateway refuse toute requête /api sans JWT valide, avant même de choisir un microservice. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class SecuriteGatewayTest {

    @Autowired
    WebTestClient client;

    @Test
    void sansJetonRenvoie401() {
        client.get().uri("/api/signalements").exchange().expectStatus().isUnauthorized();
    }

    @Test
    void jetonInvalideRenvoie401() {
        client.get().uri("/api/signalements").header("Authorization", "Bearer pas.un.jwt")
                .exchange().expectStatus().isUnauthorized();
    }

    @Test
    void lAdminSansJetonEstRefuse() {
        client.post().uri("/api/risque/releves").exchange().expectStatus().isUnauthorized();
    }

    @Test
    void laSanteDuServiceResteAccessible() {
        client.get().uri("/actuator/health").exchange().expectStatus().isOk();
    }
}
