package tn.reboistn.coordination;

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
class SecuriteCoordinationTest {

    @Autowired MockMvc mvc;
    @MockBean RabbitTemplate rabbitTemplate;

    @Test
    void sansJeton401() throws Exception {
        mvc.perform(get("/api/incidents/1")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "BENEVOLE")
    void benevoleNePeutPasConsulterLesIncidents403() throws Exception {
        mvc.perform(get("/api/incidents/1")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "GARDE")
    void gardeNePeutPasReserverDesMoyens403() throws Exception {
        mvc.perform(post("/api/incidents/1/moyens").contentType(MediaType.APPLICATION_JSON)
                .content("{\"type\":\"CAMION_CITERNE\",\"nombre\":1}")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "GARDE")
    void gardePeutConsulterUnIncident404SiInconnu() throws Exception {
        mvc.perform(get("/api/incidents/99999")).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "PROTECTION_CIVILE")
    void seulUnAdminModifieLesReglesDEscalade403() throws Exception {
        mvc.perform(put("/api/regles-escalade/1").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }
}
