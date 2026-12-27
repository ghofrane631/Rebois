package com.reboistn.foretservice.controller;

import com.reboistn.foretservice.dto.request.PointRequest;
import com.reboistn.foretservice.dto.request.SecteurRequest;
import com.reboistn.foretservice.dto.response.FeuxSecteurResponse;
import com.reboistn.foretservice.dto.response.PointResponse;
import com.reboistn.foretservice.dto.response.SecteurResponse;
import com.reboistn.foretservice.dto.response.VegetationResponse;
import com.reboistn.foretservice.entity.EtatSecteur;
import com.reboistn.foretservice.service.FeuxSecteurService;
import com.reboistn.foretservice.service.SecteurService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/secteurs")
@RequiredArgsConstructor
@Tag(name = "Secteurs", description = "Secteurs d'une forêt : localisation GPS, état, points de ressource")
public class SecteurController {

    private final SecteurService secteurService;
    private final FeuxSecteurService feuxSecteurService;

    @PostMapping
    @Operation(summary = "Créer un secteur")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Secteur créé"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Forêt introuvable"),
            @ApiResponse(responseCode = "409", description = "Code déjà utilisé")
    })
    public ResponseEntity<SecteurResponse> creer(@Valid @RequestBody SecteurRequest request) {
        SecteurResponse cree = secteurService.creer(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(cree.id()).toUri();
        return ResponseEntity.created(location).body(cree);
    }

    @GetMapping
    @Operation(summary = "Lister les secteurs, éventuellement par état")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des secteurs"),
            @ApiResponse(responseCode = "400", description = "État inconnu")
    })
    public List<SecteurResponse> lister(@RequestParam(required = false) EtatSecteur etat) {
        return secteurService.lister(etat);
    }

    @GetMapping("/localiser")
    @Operation(summary = "Secteur d'une position GPS")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Secteur trouvé"),
            @ApiResponse(responseCode = "404", description = "Aucun secteur à cette position")
    })
    public SecteurResponse localiser(@RequestParam double lat, @RequestParam double lng) {
        return secteurService.localiser(lat, lng);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Détail d'un secteur")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Secteur trouvé"),
            @ApiResponse(responseCode = "404", description = "Secteur introuvable")
    })
    public SecteurResponse trouver(@PathVariable Long id) {
        return secteurService.trouver(id);
    }

    @GetMapping("/{id}/vegetation")
    @Operation(summary = "Végétation d'origine d'un secteur (utilisée par Restauration)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Végétation"),
            @ApiResponse(responseCode = "404", description = "Secteur introuvable")
    })
    public VegetationResponse vegetation(@PathVariable Long id) {
        return secteurService.vegetation(id);
    }

    @GetMapping("/{id}/feux")
    @Operation(summary = "Feux en cours dans un secteur (lus dans Signalement avec OpenFeign)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Feux confirmés en cours"),
            @ApiResponse(responseCode = "404", description = "Secteur introuvable"),
            @ApiResponse(responseCode = "503", description = "Service Signalement indisponible")
    })
    public FeuxSecteurResponse feux(@PathVariable Long id) {
        return feuxSecteurService.feuxEnCours(id);
    }

    @GetMapping("/{id}/points")
    @Operation(summary = "Tours de guet et points d'eau d'un secteur")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Points du secteur"),
            @ApiResponse(responseCode = "404", description = "Secteur introuvable")
    })
    public List<PointResponse> points(@PathVariable Long id) {
        return secteurService.points(id);
    }

    @PostMapping("/{id}/points")
    @Operation(summary = "Ajouter une tour de guet ou un point d'eau")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Point créé"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Secteur introuvable")
    })
    public ResponseEntity<PointResponse> ajouterPoint(@PathVariable Long id, @Valid @RequestBody PointRequest request) {
        PointResponse cree = secteurService.ajouterPoint(id, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().build().toUri();
        return ResponseEntity.created(location).body(cree);
    }
}
