package tn.reboistn.user;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class UserServiceApiTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @MockBean RabbitTemplate rabbitTemplate;

    private RequestPostProcessor compte(String sub, String email, String... roles) {
        return jwt().jwt(j -> j.subject(sub).claim("email", email).claim("realm_access", Map.of("roles", List.of(roles))))
                .authorities(java.util.Arrays.stream(roles)
                        .map(r -> (org.springframework.security.core.GrantedAuthority) new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_" + r)).toArray(org.springframework.security.core.GrantedAuthority[]::new));
    }

    @Test
    void creerMonProfil201PuisConflit409() throws Exception {
        String body = "{\"nom\":\"Amel\",\"gouvernorats\":[\"Zaghouan\",\"Béja\"]}";
        mvc.perform(post("/api/users/me").with(compte("kc-1", "amel@ffw.tn", "GARDE"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("GARDE"))
                .andExpect(jsonPath("$.gouvernorats.length()").value(2));
        verify(rabbitTemplate).convertAndSend(eq("ffw.events"), eq("utilisateur.cree"), any(Object.class));

        mvc.perform(post("/api/users/me").with(compte("kc-1", "amel@ffw.tn", "GARDE"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void emailDejaUtiliseParUnAutreCompte409() throws Exception {
        String body = "{\"nom\":\"X\",\"gouvernorats\":[]}";
        mvc.perform(post("/api/users/me").with(compte("kc-2", "dup@ffw.tn", "BENEVOLE"))
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated());
        mvc.perform(post("/api/users/me").with(compte("kc-3", "dup@ffw.tn", "BENEVOLE"))
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isConflict());
    }

    @Test
    void nomVide400() throws Exception {
        mvc.perform(post("/api/users/me").with(compte("kc-4", "n@ffw.tn", "GARDE"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nom\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void sansToken401() throws Exception {
        mvc.perform(get("/api/users/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void profilInexistant404() throws Exception {
        mvc.perform(get("/api/users/me").with(compte("kc-inconnu", "i@ffw.tn", "GARDE")))
                .andExpect(status().isNotFound());
    }

    @Test
    void listerLesUtilisateursEstInterditAuBenevole403() throws Exception {
        mvc.perform(get("/api/users").param("gouvernorat", "Zaghouan").with(compte("kc-5", "b@ffw.tn", "BENEVOLE")))
                .andExpect(status().isForbidden());
    }

    @Test
    void zonesPuisRechercheParGouvernorat() throws Exception {
        mvc.perform(post("/api/users/me").with(compte("kc-6", "z@ffw.tn", "PROTECTION_CIVILE"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"nom\":\"Zied\",\"gouvernorats\":[\"Siliana\"]}"))
                .andExpect(status().isCreated());
        mvc.perform(put("/api/users/me/zones").with(compte("kc-6", "z@ffw.tn", "PROTECTION_CIVILE"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"gouvernorats\":[\"Kasserine\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gouvernorats[0]").value("Kasserine"));

        String json = mvc.perform(get("/api/users").param("gouvernorat", "Kasserine").param("role", "PROTECTION_CIVILE")
                        .with(compte("kc-7", "g@ffw.tn", "GARDE")))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode liste = mapper.readTree(json);
        org.assertj.core.api.Assertions.assertThat(liste).hasSize(1);
        org.assertj.core.api.Assertions.assertThat(liste.get(0).get("keycloakId").asText()).isEqualTo("kc-6");
    }

    @Test
    void creerUneUniteReserveeALAdminPuisAffecter() throws Exception {
        String unite = "{\"nom\":\"Caserne Zaghouan\",\"gouvernorat\":\"Zaghouan\",\"type\":\"CASERNE\"}";
        mvc.perform(post("/api/unites").with(compte("kc-8", "a@ffw.tn", "GARDE"))
                .contentType(MediaType.APPLICATION_JSON).content(unite)).andExpect(status().isForbidden());

        String cree = mvc.perform(post("/api/unites").with(compte("kc-9", "adm@ffw.tn", "ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content(unite))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long uniteId = mapper.readTree(cree).get("id").asLong();

        mvc.perform(post("/api/unites").with(compte("kc-9", "adm@ffw.tn", "ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content(unite)).andExpect(status().isConflict());

        String profil = mvc.perform(post("/api/users/me").with(compte("kc-10", "p@ffw.tn", "GARDE"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nom\":\"Pierre\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long userId = mapper.readTree(profil).get("id").asLong();

        mvc.perform(patch("/api/users/" + userId + "/unite").with(compte("kc-9", "adm@ffw.tn", "ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"uniteId\":" + uniteId + "}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.uniteId").value(uniteId));
        mvc.perform(patch("/api/users/" + userId + "/unite").with(compte("kc-9", "adm@ffw.tn", "ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"uniteId\":99999}"))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/unites/" + uniteId).with(compte("kc-8", "a@ffw.tn", "GARDE")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nom").value("Caserne Zaghouan"));
    }
}
