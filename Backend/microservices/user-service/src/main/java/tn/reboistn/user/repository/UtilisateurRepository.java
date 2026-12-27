package tn.reboistn.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.reboistn.user.entity.Role;
import tn.reboistn.user.entity.Utilisateur;

import java.util.List;
import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByKeycloakId(String keycloakId);

    boolean existsByKeycloakId(String keycloakId);

    boolean existsByEmail(String email);

    @Query("""
            SELECT DISTINCT u FROM Utilisateur u LEFT JOIN u.zones z
            WHERE (:gouvernorat IS NULL OR z.gouvernorat = :gouvernorat)
              AND (:role IS NULL OR u.role = :role)
            ORDER BY u.id
            """)
    List<Utilisateur> rechercher(@Param("gouvernorat") String gouvernorat, @Param("role") Role role);
}
