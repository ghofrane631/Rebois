package com.reboistn.foretservice.dto.request;

import com.reboistn.foretservice.entity.TypePoint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PointRequest(
        @NotNull(message = "Le type est obligatoire") TypePoint type,
        @NotBlank(message = "Le nom est obligatoire") String nom,
        @NotNull(message = "La latitude est obligatoire") Double latitude,
        @NotNull(message = "La longitude est obligatoire") Double longitude) {
}
