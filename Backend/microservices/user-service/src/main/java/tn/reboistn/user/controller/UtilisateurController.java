package tn.reboistn.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.reboistn.user.dto.*;
import tn.reboistn.user.service.UtilisateurService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Utilisateurs", description = "Profils liés aux comptes Keycloak, zones d'intervention et unités")
public class UtilisateurController {

    private final UtilisateurService service;

    @PostMapping("/users/me")
    @Operation(summary = "Créer mon profil (identité et rôle pris dans le JWT)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Profil créé"),
            @ApiResponse(responseCode = "400", description = "Requête invalide"),
            @ApiResponse(responseCode = "409", description = "Profil ou e-mail déjà existant")
    })
    public ResponseEntity<UtilisateurResponse> creer(@AuthenticationPrincipal Jwt jwt,
                                                     @Valid @RequestBody CreerProfilRequest request) {
        UtilisateurResponse cree = service.creerMonProfil(jwt, request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath().path("/api/users/me").build().toUri();
        return ResponseEntity.created(location).body(cree);
    }

    @GetMapping("/users/me")
    @Operation(summary = "Consulter mon profil")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mon profil"),
            @ApiResponse(responseCode = "401", description = "Non authentifié"),
            @ApiResponse(responseCode = "404", description = "Profil non créé")
    })
    public UtilisateurResponse monProfil(@AuthenticationPrincipal Jwt jwt) {
        return service.monProfil(jwt);
    }

    @PutMapping("/users/me/zones")
    @Operation(summary = "Modifier mes zones d'intervention")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Zones mises à jour"),
            @ApiResponse(responseCode = "400", description = "Requête invalide"),
            @ApiResponse(responseCode = "404", description = "Profil non créé")
    })
    public UtilisateurResponse modifierZones(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ZonesRequest request) {
        return service.modifierMesZones(jwt, request);
    }

    @GetMapping("/users")
    @Operation(summary = "Utilisateurs d'une zone, éventuellement par rôle")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des utilisateurs"),
            @ApiResponse(responseCode = "400", description = "Rôle inconnu")
    })
    public List<UtilisateurResponse> rechercher(@RequestParam(required = false) String gouvernorat,
                                                @RequestParam(required = false) String role) {
        return service.rechercher(gouvernorat, role);
    }

    @PatchMapping("/users/{id}/unite")
    @Operation(summary = "Affecter un utilisateur à une unité")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Utilisateur affecté"),
            @ApiResponse(responseCode = "404", description = "Utilisateur ou unité introuvable")
    })
    public UtilisateurResponse affecter(@PathVariable Long id, @Valid @RequestBody AffectationRequest request) {
        return service.affecterUnite(id, request.uniteId());
    }

    @PostMapping("/unites")
    @Operation(summary = "Créer une unité")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Unité créée"),
            @ApiResponse(responseCode = "400", description = "Requête invalide"),
            @ApiResponse(responseCode = "409", description = "Nom déjà utilisé")
    })
    public ResponseEntity<UniteResponse> creerUnite(@Valid @RequestBody UniteRequest request) {
        UniteResponse cree = service.creerUnite(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(cree.id()).toUri();
        return ResponseEntity.created(location).body(cree);
    }

    @GetMapping("/unites/{id}")
    @Operation(summary = "Détail d'une unité")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Unité"),
            @ApiResponse(responseCode = "404", description = "Unité introuvable")
    })
    public UniteResponse unite(@PathVariable Long id) {
        return service.unite(id);
    }
}
