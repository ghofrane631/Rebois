package com.reboistn.foretservice.repository;

import com.reboistn.foretservice.entity.PointRessource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PointRessourceRepository extends JpaRepository<PointRessource, Long> {
    List<PointRessource> findBySecteurId(Long secteurId);
}
