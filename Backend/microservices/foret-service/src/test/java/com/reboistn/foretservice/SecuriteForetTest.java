package com.reboistn.foretservice;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** 401 sans jeton, 403 avec un mauvais rôle, accès accordé avec le bon rôle, contrat de localisation. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:foretsec;MODE=PostgreSQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "eureka.client.enabled=false",
        "spring.rabbitmq.listener.simple.auto-startup=false",
        "spring.cloud.config.enabled=false",
        "foret.donnees-demo=true",
        "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:9/certs"
})
@AutoConfigureMockMvc
class SecuriteForetTest {

    @Autowired MockMvc mvc;
    @MockBean RabbitTemplate rabbitTemplate;

    @Test
    void sansJeton401() throws Exception {
        mvc.perform(get("/api/secteurs/1")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "GARDE")
    void gardeNePeutPasCreerUneForet403() throws Exception {
        mvc.perform(post("/api/forets").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "BENEVOLE")
    void benevoleNePeutPasCreerUnSecteur403() throws Exception {
        mvc.perform(post("/api/secteurs").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "GARDE")
    void gardeCreeUnSecteurInvalide400() throws Exception {
        mvc.perform(post("/api/secteurs").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "BENEVOLE")
    void localiserUnePositionDeLaForetDeZaghouan() throws Exception {
        mvc.perform(get("/api/secteurs/localiser").param("lat", "36.42").param("lng", "10.08"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("ZAG-03"))
                .andExpect(jsonPath("$.gouvernorat").value("Zaghouan"));
    }

    @Test
    @WithMockUser(roles = "BENEVOLE")
    void positionHorsDesSecteurs404() throws Exception {
        mvc.perform(get("/api/secteurs/localiser").param("lat", "30.0").param("lng", "5.0"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "BENEVOLE")
    void forrestsParGouvernorat() throws Exception {
        mvc.perform(get("/api/forets").param("gouvernorat", "Zaghouan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Forêt de Zaghouan"));
    }
}
