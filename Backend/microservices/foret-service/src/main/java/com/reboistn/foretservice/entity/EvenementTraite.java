package com.reboistn.foretservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Un événement déjà traité (clé : eventId + consommateur) : un doublon est ignoré. */
@Entity
@Table(name = "evenements_traites", uniqueConstraints = @UniqueConstraint(columnNames = {"event_id", "type"}))
@Getter
@Setter
@NoArgsConstructor
public class EvenementTraite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false)
    private String eventId;

    @Column(nullable = false)
    private String type;

    private LocalDateTime traiteLe = LocalDateTime.now();

    public EvenementTraite(String eventId, String type) {
        this.eventId = eventId;
        this.type = type;
    }
}
