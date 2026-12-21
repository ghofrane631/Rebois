package com.reboistn.foretservice.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Création d'une forêt : une zone forestière dont le type est imposé à FORET. */
public record ForetRequest(
        @NotBlank(message = "Le nom est obligatoire") String nom,
        @NotNull(message = "La superficie est obligatoire")
        @DecimalMin(value = "0.01", message = "La superficie doit être supérieure à 0") Double superficieHa,
        String description,
        String geometrieWkt,
        @NotNull(message = "La délégation est obligatoire") Long delegationId) {
}
