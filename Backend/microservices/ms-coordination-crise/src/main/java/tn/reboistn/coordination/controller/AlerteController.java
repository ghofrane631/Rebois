package tn.reboistn.coordination.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import tn.reboistn.coordination.entity.AlerteEmise;
import tn.reboistn.coordination.entity.Escalade;
import tn.reboistn.coordination.service.AlerteService;

import java.util.List;

@RestController
@RequestMapping("/api/alertes")
@RequiredArgsConstructor
@Tag(name = "Alertes", description = "Alertes reçues, accusé de réception et escalades")
public class AlerteController {

    private final AlerteService alerteService;

    /**
     * L'utilisateur est celui du jeton Keycloak : le "sub" est son keycloakId, le meme identifiant
     * que celui enregistre sur ses alertes (user-service et evenement UtilisateurCree).
     */
    @GetMapping("/me")
    @Operation(summary = "Mes alertes", description = "200, 401 sans jeton")
    public List<AlerteEmise> mesAlertes(@AuthenticationPrincipal Jwt jwt,
                                        @RequestParam(required = false) Boolean lue) {
        return alerteService.mesAlertes(jwt.getSubject(), lue);
    }

    @PatchMapping("/{id}/lue")
    @Operation(summary = "Accuser réception", description = "200, 404, 409 déjà lue")
    public AlerteEmise marquerLue(@PathVariable Long id) {
        return alerteService.marquerLue(id);
    }

    @GetMapping("/{id}/escalades")
    @Operation(summary = "Escalades d'une alerte", description = "200, 404")
    public List<Escalade> escalades(@PathVariable Long id) {
        return alerteService.escalades(id);
    }
}
