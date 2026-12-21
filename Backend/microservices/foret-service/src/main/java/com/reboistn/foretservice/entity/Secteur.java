package com.reboistn.foretservice.entity;

import jakarta.persistence.*;
import lombok.*;

/** Secteur d'une forêt : un point GPS et un rayon, repéré par un code unique (ex. ZAG-03). */
@Entity
@Table(name = "secteurs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Secteur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Column(name = "rayon_m", nullable = false)
    private Double rayonM;

    /** Végétation d'origine : utilisée par Restauration pour choisir quoi replanter. */
    private String vegetation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private EtatSecteur etat = EtatSecteur.INTACT;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "foret_id", nullable = false)
    private ZoneForestiere foret;
}
