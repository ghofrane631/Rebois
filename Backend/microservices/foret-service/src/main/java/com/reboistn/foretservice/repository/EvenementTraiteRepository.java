package com.reboistn.foretservice.repository;

import com.reboistn.foretservice.entity.EvenementTraite;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EvenementTraiteRepository extends JpaRepository<EvenementTraite, Long> {
    boolean existsByEventIdAndType(String eventId, String type);
}
