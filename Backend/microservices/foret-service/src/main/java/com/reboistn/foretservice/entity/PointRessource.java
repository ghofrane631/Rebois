package com.reboistn.foretservice.entity;

import jakarta.persistence.*;
import lombok.*;

/** Tour de guet ou point d'eau d'un secteur. */
@Entity
@Table(name = "points_ressource")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PointRessource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypePoint type;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "secteur_id", nullable = false)
    private Secteur secteur;
}
