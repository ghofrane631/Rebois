package com.reboistn.foretservice.controller;

import com.reboistn.foretservice.dto.request.ForetRequest;
import com.reboistn.foretservice.dto.request.ZoneForestiereRequest;
import com.reboistn.foretservice.dto.response.ZoneForestiereResponse;
import com.reboistn.foretservice.entity.TypeZone;
import com.reboistn.foretservice.mapper.ZoneForestiereMapper;
import com.reboistn.foretservice.repository.ZoneForestiereRepository;
import com.reboistn.foretservice.service.ZoneForestiereService;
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

/** Les forêts sont les zones forestières de type FORET : cette route est la vue « forêts » du README. */
@RestController
@RequestMapping("/api/forets")
@RequiredArgsConstructor
@Tag(name = "Forêts", description = "Forêts (zones de type FORET), filtrables par gouvernorat")
public class ForetController {

    private final ZoneForestiereRepository zoneRepository;
    private final ZoneForestiereService zoneService;
    private final ZoneForestiereMapper mapper;

    @GetMapping
    @Operation(summary = "Lister les forêts")
    @ApiResponse(responseCode = "200", description = "Forêts actives")
    @org.springframework.transaction.annotation.Transactional(readOnly = true)   // open-in-view désactivé : lecture des relations paresseuses
    public List<ZoneForestiereResponse> lister(@RequestParam(required = false) String gouvernorat) {
        return zoneRepository.findForets(gouvernorat).stream().map(mapper::toResponse).toList();
    }

    @PostMapping
    @Operation(summary = "Créer une forêt")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Forêt créée"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Délégation introuvable"),
            @ApiResponse(responseCode = "409", description = "Nom déjà utilisé")
    })
    public ResponseEntity<ZoneForestiereResponse> creer(@Valid @RequestBody ForetRequest request) {
        ZoneForestiereRequest zone = new ZoneForestiereRequest();
        zone.setNom(request.nom());
        zone.setType(TypeZone.FORET);
        zone.setSuperficieHa(request.superficieHa());
        zone.setDescription(request.description());
        zone.setGeometrieWkt(request.geometrieWkt());
        zone.setDelegationId(request.delegationId());
        ZoneForestiereResponse cree = zoneService.create(zone);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(cree.getId()).toUri();
        return ResponseEntity.created(location).body(cree);
    }
}
