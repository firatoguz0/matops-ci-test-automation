package com.yazilimtasarim.backend.agent;

import com.yazilimtasarim.backend.app.models.auth.Role;

/** docs/06'daki dokuz kişi. Rol tek başına yetmez, kişinin o turnuvayla ilişkisi de önemlidir. */
public enum Kisi {
    SAHIP(Role.ORGANIZATOR),
    BASKA_ORGANIZATOR(Role.ORGANIZATOR),
    BAS_HAKEM(Role.BAS_HAKEM),
    BASKA_BAS_HAKEM(Role.BAS_HAKEM),
    MASA_HAKEMI(Role.MASA_HAKEMI),
    BASKA_MASA_HAKEMI(Role.MASA_HAKEMI),
    OYUNCU(Role.OYUNCU),
    BASKA_OYUNCU(Role.OYUNCU),
    GIRISSIZ(null);

    private final Role rol;

    Kisi(Role rol) { this.rol = rol; }

    /** GIRISSIZ'in hesabı olmadığı için rolü de yoktur. */
    Role rol() { return rol; }
}
