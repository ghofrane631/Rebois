package tn.reboistn.coordination.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.reboistn.coordination.entity.Incident;
import tn.reboistn.coordination.entity.StatutIncident;

import java.util.List;

public interface IncidentRepository extends JpaRepository<Incident, Long> {

    List<Incident> findByStatut(StatutIncident statut);

    boolean existsBySignalementId(String signalementId);
}
