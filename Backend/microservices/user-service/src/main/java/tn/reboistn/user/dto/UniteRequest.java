package tn.reboistn.user.dto;

import jakarta.validation.constraints.NotBlank;

public record UniteRequest(
        @NotBlank(message = "Le nom est obligatoire") String nom,
        @NotBlank(message = "Le gouvernorat est obligatoire") String gouvernorat,
        String type) {
}
