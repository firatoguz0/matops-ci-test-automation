package com.yazilimtasarim.backend.agent.kontrol;

import java.util.Optional;

/** Strategy: her kontrol tek bir kurala bakar. Kendisini ilgilendirmeyen denemede boş döner. */
public interface SonucKontrolu {
    Optional<Karar> bak(Deneme deneme);
}
