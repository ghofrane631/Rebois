package tn.reboistn.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

/** Création de mon profil : l'identité (sub) et le rôle viennent du JWT, pas du corps. */
public record CreerProfilRequest(
        @NotBlank(message = "Le nom est obligatoire") String nom,
        @Email(message = "E-mail invalide") String email,
        List<@NotBlank(message = "Gouvernorat vide") String> gouvernorats) {
}
