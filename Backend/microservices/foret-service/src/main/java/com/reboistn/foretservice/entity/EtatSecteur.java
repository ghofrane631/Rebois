package com.reboistn.foretservice.entity;

/** Cycle de vie d'un secteur : INTACT, puis BRULE après un incendie, puis de nouveau INTACT une fois restauré. */
public enum EtatSecteur {
    INTACT,
    BRULE,
    EN_RESTAURATION
}
