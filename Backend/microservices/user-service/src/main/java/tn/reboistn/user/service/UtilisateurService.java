package tn.reboistn.user.service;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.reboistn.user.dto.*;
import tn.reboistn.user.entity.*;
import tn.reboistn.user.exception.ApiException;
import tn.reboistn.user.messaging.Evenements;
import tn.reboistn.user.repository.UniteRepository;
import tn.reboistn.user.repository.UtilisateurRepository;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UtilisateurService {

    /** Ordre de priorité quand un compte porte plusieurs rôles. */
    private static final List<Role> PRIORITE = List.of(Role.ADMIN, Role.PROTECTION_CIVILE, Role.GARDE, Role.BENEVOLE);

    private final UtilisateurRepository utilisateurRepository;
    private final UniteRepository uniteRepository;
    private final ApplicationEventPublisher publisher;

    @Transactional
    public UtilisateurResponse creerMonProfil(Jwt jwt, CreerProfilRequest request) {
        String keycloakId = jwt.getSubject();
        String email = request.email() != null && !request.email().isBlank() ? request.email() : jwt.getClaimAsString("email");
        if (email == null || email.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "L'e-mail est absent du jeton et de la requête");
        }
        Role role = roleDuJeton(jwt);
        if (utilisateurRepository.existsByKeycloakId(keycloakId)) {
            throw new ApiException(HttpStatus.CONFLICT, "Un profil existe déjà pour ce compte");
        }
        if (utilisateurRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Cet e-mail est déjà utilisé");
        }
        Utilisateur u = new Utilisateur();
        u.setKeycloakId(keycloakId);
        u.setEmail(email);
        u.setNom(request.nom());
        u.setRole(role);
        remplacerZones(u, request.gouvernorats() == null ? List.of() : request.gouvernorats());
        Utilisateur saved = utilisateurRepository.save(u);

        List<String> zones = gouvernorats(saved);
        publisher.publishEvent(new Evenements.UtilisateurCree(UUID.randomUUID().toString(), keycloakId,
                role.name(), zones.isEmpty() ? null : zones.get(0), zones));
        return versReponse(saved);
    }

    @Transactional(readOnly = true)
    public UtilisateurResponse monProfil(Jwt jwt) {
        return versReponse(parKeycloakId(jwt.getSubject()));
    }

    @Transactional
    public UtilisateurResponse modifierMesZones(Jwt jwt, ZonesRequest request) {
        Utilisateur u = parKeycloakId(jwt.getSubject());
        remplacerZones(u, request.gouvernorats());
        return versReponse(utilisateurRepository.save(u));
    }

    @Transactional(readOnly = true)
    public List<UtilisateurResponse> rechercher(String gouvernorat, String role) {
        Role r = null;
        if (role != null && !role.isBlank()) {
            try {
                r = Role.valueOf(role.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Rôle inconnu : " + role);
            }
        }
        String g = gouvernorat == null || gouvernorat.isBlank() ? null : gouvernorat.trim();
        return utilisateurRepository.rechercher(g, r).stream().map(this::versReponse).toList();
    }

    @Transactional
    public UtilisateurResponse affecterUnite(Long userId, Long uniteId) {
        Utilisateur u = utilisateurRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Utilisateur introuvable : " + userId));
        Unite unite = uniteRepository.findById(uniteId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Unité introuvable : " + uniteId));
        u.setUnite(unite);
        return versReponse(utilisateurRepository.save(u));
    }

    @Transactional
    public UniteResponse creerUnite(UniteRequest request) {
        if (uniteRepository.existsByNom(request.nom())) {
            throw new ApiException(HttpStatus.CONFLICT, "Une unité nommée '" + request.nom() + "' existe déjà");
        }
        Unite unite = new Unite();
        unite.setNom(request.nom());
        unite.setGouvernorat(request.gouvernorat());
        unite.setType(request.type());
        return versUnite(uniteRepository.save(unite));
    }

    @Transactional(readOnly = true)
    public UniteResponse unite(Long id) {
        return versUnite(uniteRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Unité introuvable : " + id)));
    }

    // ---------- utilitaires

    private Utilisateur parKeycloakId(String keycloakId) {
        return utilisateurRepository.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Aucun profil pour ce compte : créez-le avec POST /api/users/me"));
    }

    private void remplacerZones(Utilisateur u, Collection<String> gouvernorats) {
        LinkedHashSet<String> uniques = new LinkedHashSet<>();
        gouvernorats.forEach(g -> {
            if (g == null || g.isBlank()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Un gouvernorat est vide");
            }
            uniques.add(g.trim());
        });
        u.getZones().clear();
        uniques.forEach(g -> u.getZones().add(new ZoneIntervention(u, g)));
    }

    static Role roleDuJeton(Jwt jwt) {
        Object realm = jwt.getClaims().get("realm_access");
        if (realm instanceof Map<?, ?> m && m.get("roles") instanceof Collection<?> roles) {
            for (Role r : PRIORITE) {
                if (roles.contains(r.name())) {
                    return r;
                }
            }
        }
        throw new ApiException(HttpStatus.BAD_REQUEST, "Le jeton ne porte aucun des rôles GARDE, BENEVOLE, PROTECTION_CIVILE, ADMIN");
    }

    private List<String> gouvernorats(Utilisateur u) {
        return u.getZones().stream().map(ZoneIntervention::getGouvernorat).toList();
    }

    private UtilisateurResponse versReponse(Utilisateur u) {
        return new UtilisateurResponse(u.getId(), u.getKeycloakId(), u.getEmail(), u.getNom(), u.getRole(),
                u.getUnite() == null ? null : u.getUnite().getId(), gouvernorats(u));
    }

    private UniteResponse versUnite(Unite u) {
        return new UniteResponse(u.getId(), u.getNom(), u.getGouvernorat(), u.getType());
    }
}
