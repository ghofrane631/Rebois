package tn.reboistn.user.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Unité d'intervention (caserne, brigade) rattachée à un gouvernorat. */
@Entity
@Table(name = "unites")
@Getter
@Setter
@NoArgsConstructor
public class Unite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nom;

    @Column(nullable = false)
    private String gouvernorat;

    private String type;
}
