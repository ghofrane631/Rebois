package tn.reboistn.user.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Gouvernorat dans lequel un utilisateur intervient ; unique par utilisateur. */
@Entity
@Table(name = "zones_intervention",
        uniqueConstraints = @UniqueConstraint(name = "uk_zone_utilisateur", columnNames = {"utilisateur_id", "gouvernorat"}))
@Getter
@Setter
@NoArgsConstructor
public class ZoneIntervention {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String gouvernorat;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    public ZoneIntervention(Utilisateur utilisateur, String gouvernorat) {
        this.utilisateur = utilisateur;
        this.gouvernorat = gouvernorat;
    }
}
