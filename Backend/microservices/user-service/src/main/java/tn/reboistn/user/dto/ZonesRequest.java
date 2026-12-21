package tn.reboistn.user.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ZonesRequest(@NotNull(message = "La liste des zones est obligatoire") List<String> gouvernorats) {
}
