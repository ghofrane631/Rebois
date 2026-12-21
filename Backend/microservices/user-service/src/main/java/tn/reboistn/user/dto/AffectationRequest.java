package tn.reboistn.user.dto;

import jakarta.validation.constraints.NotNull;

public record AffectationRequest(@NotNull(message = "L'unité est obligatoire") Long uniteId) {
}
