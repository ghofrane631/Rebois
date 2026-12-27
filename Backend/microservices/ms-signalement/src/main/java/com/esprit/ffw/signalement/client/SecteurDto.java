package com.esprit.ffw.signalement.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Secteur renvoyé par Forêt (GET /api/secteurs/localiser). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SecteurDto(Long id, String code, String gouvernorat) {}
