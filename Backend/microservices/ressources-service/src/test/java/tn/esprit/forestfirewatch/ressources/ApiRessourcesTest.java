package tn.esprit.forestfirewatch.ressources;

import feign.FeignException;
import feign.Request;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.forestfirewatch.ressources.client.UserClient;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Codes de réponse du contrat d'API : 201, 400, 404, 503. L'appel Feign à User est simulé. */
@SpringBootTest
@AutoConfigureMockMvc
@org.springframework.security.test.context.support.WithMockUser(roles = {"ADMIN", "PROTECTION_CIVILE"})
class ApiRessourcesTest {

    @Autowired MockMvc mvc;
    @MockBean UserClient userClient;

    @Test
    void recenserUnMoyen201() throws Exception {
        when(userClient.unite(2L)).thenReturn(new UserClient.UniteDto(2L, "Caserne de Jendouba", "Jendouba"));

        mvc.perform(post("/api/ressources").contentType(MediaType.APPLICATION_JSON).content("""
                        {"type":"HELICOPTERE","uniteId":2,"gouvernorat":"Jendouba","latitude":36.50,"longitude":8.78}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("DISPONIBLE"));

        verify(userClient).unite(2L);
    }

    @Test
    void caserneInconnue404() throws Exception {
        when(userClient.unite(999L)).thenThrow(new FeignException.NotFound("404", requete(), null, Map.of()));

        recenserDansLaCaserne999()
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("CASERNE_INCONNUE"));
    }

    @Test
    void userEnPanne503() throws Exception {
        when(userClient.unite(999L)).thenThrow(new FeignException.ServiceUnavailable("503", requete(), null, Map.of()));

        recenserDansLaCaserne999()
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.error").value("USER_INDISPONIBLE"));
    }

    private org.springframework.test.web.servlet.ResultActions recenserDansLaCaserne999() throws Exception {
        return mvc.perform(post("/api/ressources").contentType(MediaType.APPLICATION_JSON).content("""
                {"type":"HELICOPTERE","uniteId":999,"gouvernorat":"Jendouba","latitude":36.50,"longitude":8.78}
                """));
    }

    private static Request requete() {
        return Request.create(Request.HttpMethod.GET, "/api/unites/999", Map.of(), null, StandardCharsets.UTF_8, null);
    }

    @Test
    void requeteInvalide400() throws Exception {
        mvc.perform(post("/api/ressources/reservations").contentType(MediaType.APPLICATION_JSON).content("""
                        {"incidentId":5,"type":"CAMION_CITERNE","nombre":0,"lat":36.42,"lng":10.08}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("REQUETE_INVALIDE"));
    }

    @Test
    void moyenInconnu404() throws Exception {
        mvc.perform(get("/api/ressources/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("RESSOURCE_INCONNUE"));
    }
}
