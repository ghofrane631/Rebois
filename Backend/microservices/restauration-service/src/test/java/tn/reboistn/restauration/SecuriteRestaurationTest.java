package tn.reboistn.restauration;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** 401 sans jeton, 403 avec un mauvais rôle, accès accordé avec le bon rôle. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecuriteRestaurationTest {

    @Autowired MockMvc mvc;
    @MockBean RabbitTemplate rabbitTemplate;

    @Test
    void sansJeton401() throws Exception {
        mvc.perform(get("/api/restauration/zones")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "BENEVOLE")
    void benevoleNeValidePasUneEvaluation403() throws Exception {
        mvc.perform(post("/api/restauration/zones/1/evaluation").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "BENEVOLE")
    void toutUtilisateurAuthentifiePeutConsulterLesZones() throws Exception {
        mvc.perform(get("/api/restauration/zones")).andExpect(status().isOk());
    }
}
