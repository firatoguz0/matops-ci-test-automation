package com.yazilimtasarim.backend.agent.kontrol;

import com.yazilimtasarim.backend.agent.kontrol.Karar.Sonuc;
import java.util.Optional;

/** AI-04.1: Uygulama 500 veya üstü döndü. */
class SunucuHatasi implements SonucKontrolu {
    @Override
    public Optional<Karar> bak(Deneme deneme) {
        if (deneme.donen() < 500) return Optional.empty();
        return Optional.of(new Karar(Sonuc.KESIN_HATA, "Uygulama " + deneme.donen() + " hatası verdi"));
    }
}
