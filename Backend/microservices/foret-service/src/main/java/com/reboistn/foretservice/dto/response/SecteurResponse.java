package com.reboistn.foretservice.dto.response;

import com.reboistn.foretservice.entity.EtatSecteur;

/** Secteur tel que le voient les autres services (Signalement, Risque, Restauration). */
public record SecteurResponse(Long id, String code, String nom, Double latitude, Double longitude, Double rayonM,
                              String vegetation, EtatSecteur etat, Long foretId, String gouvernorat) {
}
