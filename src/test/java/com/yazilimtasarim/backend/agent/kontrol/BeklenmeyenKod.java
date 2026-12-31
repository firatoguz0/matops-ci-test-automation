package com.yazilimtasarim.backend.agent.kontrol;

import com.yazilimtasarim.backend.agent.kontrol.Karar.Sonuc;
import java.util.Optional;

/** AI-04.3: Beklenen kodu yapay zekâ yanlış yazmış olabilir, bu yüzden insan inceler. */
class BeklenmeyenKod implements SonucKontrolu {
    @Override
    public Optional<Karar> bak(Deneme deneme) {
        if (deneme.beklenenDondu()) return Optional.empty();
        return Optional.of(new Karar(Sonuc.INCELENMELI, "Dönen kod, yapay zekânın beklediğinden farklı"));
    }
}
