package com.reboistn.foretservice.repository;

import com.reboistn.foretservice.entity.EtatSecteur;
import com.reboistn.foretservice.entity.Secteur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SecteurRepository extends JpaRepository<Secteur, Long> {
    boolean existsByCode(String code);
    List<Secteur> findByEtat(EtatSecteur etat);
}
