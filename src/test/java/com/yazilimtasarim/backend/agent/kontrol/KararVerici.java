package com.yazilimtasarim.backend.agent.kontrol;

import com.yazilimtasarim.backend.agent.YetkiTablosu;
import com.yazilimtasarim.backend.agent.kontrol.Karar.Sonuc;
import java.util.List;
import java.util.Optional;

/** Kontrolleri docs/11'deki sırayla uygular, ilk uyan geçerlidir. Hiçbiri uymazsa senaryo geçmiştir. */
public class KararVerici {
    private final List<SonucKontrolu> kontroller;

    public KararVerici(YetkiTablosu tablo) {
        kontroller = List.of(new SunucuHatasi(), new YetkiAsimi(tablo), new OnayliFark(), new BeklenmeyenKod());
    }

    public Karar ver(Deneme deneme) {
        return kontroller.stream().map(kontrol -> kontrol.bak(deneme)).flatMap(Optional::stream).findFirst()
                .orElseGet(() -> new Karar(Sonuc.GECTI, "Beklenen kod döndü"));
    }
}
