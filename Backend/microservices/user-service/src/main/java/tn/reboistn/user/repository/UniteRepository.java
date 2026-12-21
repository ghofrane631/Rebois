package tn.reboistn.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.reboistn.user.entity.Unite;

public interface UniteRepository extends JpaRepository<Unite, Long> {
    boolean existsByNom(String nom);
}
