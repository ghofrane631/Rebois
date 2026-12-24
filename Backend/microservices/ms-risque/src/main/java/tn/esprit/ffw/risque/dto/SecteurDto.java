package tn.esprit.ffw.risque.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Secteur renvoyé par le service Forêt (GET /api/secteurs/{id}). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SecteurDto(Long id, String code, String nom, String gouvernorat, Double latitude, Double longitude) { }
