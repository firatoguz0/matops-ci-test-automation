package com.yazilimtasarim.backend.agent.kontrol;

import com.yazilimtasarim.backend.agent.YetkiTablosu;
import com.yazilimtasarim.backend.agent.kontrol.Karar.Sonuc;
import java.util.Optional;

/** AI-04.2: 06'daki tabloya göre yetkisiz kişinin isteği kabul edildi. */
class YetkiAsimi implements SonucKontrolu {
    private final YetkiTablosu tablo;

    YetkiAsimi(YetkiTablosu tablo) { this.tablo = tablo; }

    @Override
    public Optional<Karar> bak(Deneme deneme) {
        var s = deneme.senaryo();
        boolean kabulEdildi = deneme.donen() < 300;
        if (!kabulEdildi || tablo.yetkiliMi(s.kisi(), s.yontem(), s.yol(), s.durum())) return Optional.empty();
        return Optional.of(new Karar(Sonuc.KESIN_HATA, "Yetkisi olmayan " + s.kisi() + " isteği kabul edildi"));
    }
}
