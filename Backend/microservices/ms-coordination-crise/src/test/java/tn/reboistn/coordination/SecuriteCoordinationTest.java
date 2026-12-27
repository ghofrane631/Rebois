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
import tn.reboistn.coordination.entity.AlerteEmise;
import tn.reboistn.coordination.entity.TypeAlerte;
import tn.reboistn.coordination.repository.AlerteEmiseRepository;

import java.time.LocalDateTime;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** 401 sans jeton, 403 avec un mauvais rôle, accès accordé avec le bon rôle. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecuriteCoordinationTest {

    @Autowired MockMvc mvc;
    @Autowired AlerteEmiseRepository alerteRepository;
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

    @Test
    void mesAlertesSansJeton401() throws Exception {
        mvc.perform(get("/api/alertes/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void mesAlertesNeRenvoieQueLesAlertesDuJeton() throws Exception {
        alerteRepository.save(alerte("kc-moi"));
        alerteRepository.save(alerte("kc-autre"));

        // l'en-tete X-User-Id n'est plus pris en compte : seul le "sub" du jeton compte
        mvc.perform(get("/api/alertes/me").header("X-User-Id", "kc-autre")
                        .with(jwt().jwt(j -> j.subject("kc-moi"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].userId").value("kc-moi"));
    }

    private AlerteEmise alerte(String userId) {
        AlerteEmise a = new AlerteEmise();
        a.setUserId(userId);
        a.setType(TypeAlerte.VIGILANCE);
        a.setEmiseLe(LocalDateTime.now());
        return a;
    }
}
