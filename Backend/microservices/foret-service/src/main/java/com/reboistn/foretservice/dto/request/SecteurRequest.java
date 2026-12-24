package com.reboistn.foretservice.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SecteurRequest(
        @NotBlank(message = "Le code est obligatoire") String code,
        @NotBlank(message = "Le nom est obligatoire") String nom,
        @NotNull(message = "La latitude est obligatoire")
        @DecimalMin(value = "-90", message = "Latitude invalide") @DecimalMax(value = "90", message = "Latitude invalide") Double latitude,
        @NotNull(message = "La longitude est obligatoire")
        @DecimalMin(value = "-180", message = "Longitude invalide") @DecimalMax(value = "180", message = "Longitude invalide") Double longitude,
        @NotNull(message = "Le rayon est obligatoire")
        @DecimalMin(value = "1", message = "Le rayon doit être supérieur à 0") Double rayonM,
        String vegetation,
        @NotNull(message = "La forêt est obligatoire") Long foretId) {
}
