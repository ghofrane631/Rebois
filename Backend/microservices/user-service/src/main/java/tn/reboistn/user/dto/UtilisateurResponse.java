package tn.reboistn.user.dto;

import tn.reboistn.user.entity.Role;

import java.util.List;

public record UtilisateurResponse(Long id, String keycloakId, String email, String nom, Role role,
                                  Long uniteId, List<String> gouvernorats) {
}
