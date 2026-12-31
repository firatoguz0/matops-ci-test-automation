package com.yazilimtasarim.backend.agent.kontrol;

import com.yazilimtasarim.backend.agent.kontrol.Karar.Sonuc;
import java.util.Optional;

/** AI-04.4: Onaylı senaryoyu insan inceledi, fark uygulamanın hatasıdır. */
class OnayliFark implements SonucKontrolu {
    @Override
    public Optional<Karar> bak(Deneme deneme) {
        if (!deneme.onayli() || deneme.beklenenDondu()) return Optional.empty();
        return Optional.of(new Karar(Sonuc.KESIN_HATA, "Onaylı senaryoda beklenen kod dönmedi"));
    }
}
