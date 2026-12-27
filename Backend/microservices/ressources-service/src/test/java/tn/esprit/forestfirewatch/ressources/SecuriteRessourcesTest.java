package tn.esprit.forestfirewatch.ressources;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** 401 sans jeton, 403 avec un mauvais rôle, accès accordé avec le bon rôle. */
@SpringBootTest
@AutoConfigureMockMvc
class SecuriteRessourcesTest {

    @Autowired MockMvc mvc;

    @Test
    void sansJeton401() throws Exception {
        mvc.perform(get("/api/ressources")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "GARDE")
    void gardeNePeutPasReserver403() throws Exception {
        mvc.perform(post("/api/ressources/reservations").contentType(MediaType.APPLICATION_JSON)
                .content("{\"incidentId\":5,\"type\":\"CAMION_CITERNE\",\"nombre\":1,\"lat\":36.4,\"lng\":10.1}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "PROTECTION_CIVILE")
    void protectionCivileNePeutPasRecenserUnMoyen403() throws Exception {
        mvc.perform(post("/api/ressources").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "BENEVOLE")
    void toutUtilisateurAuthentifiePeutConsulterLesMoyens() throws Exception {
        mvc.perform(get("/api/ressources")).andExpect(status().isOk());
    }
}
