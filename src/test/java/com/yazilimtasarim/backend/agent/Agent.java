package com.yazilimtasarim.backend.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yazilimtasarim.backend.agent.kontrol.Deneme;
import com.yazilimtasarim.backend.agent.kontrol.Karar;
import com.yazilimtasarim.backend.agent.kontrol.Karar.Sonuc;
import com.yazilimtasarim.backend.agent.kontrol.KararVerici;
import com.yazilimtasarim.backend.destek.ApiIstemcisi;
import java.io.IOException;
import java.net.URI;
import java.util.Set;

/** docs/11'deki akış: senaryoları ayıkla, çalışan uygulamada dene, karar ver, raporla. */
public class Agent {
    private static final Set<String> BU_BILGISAYAR = Set.of("localhost", "127.0.0.1");

    private final ApiIstemcisi api;
    private final YetkiTablosu tablo = YetkiTablosu.oku();
    private final SenaryoAyiklama ayiklama = new SenaryoAyiklama(tablo);
    private final KararVerici kararVerici = new KararVerici(tablo);

    /** AI-03.1: Yanlış adres verilirse canlı siteye tek istek bile gitmez. */
    public Agent(String adres) {
        String sunucu = URI.create(adres).getHost();
        if (sunucu == null || !BU_BILGISAYAR.contains(sunucu)) {
            throw new IllegalArgumentException("Agent yalnız localhost'ta çalışır, verilen adres: " + adres);
        }
        api = new ApiIstemcisi(adres);
    }

    /** İnsanın onayladığı senaryolar. Agent bu listeyi değiştirmez. */
    public static JsonNode onayliListe() {
        try (var dosya = Agent.class.getResourceAsStream("/agent/onayli-senaryolar.json")) {
            return new ObjectMapper().readTree(dosya);
        } catch (IOException e) {
            throw new IllegalStateException("Onaylı senaryolar okunamadı", e);
        }
    }

    public Rapor calistir() {
        var rapor = new Rapor();
        var onaylilar = ayiklama.ayikla(onayliListe());
        if (!onaylilar.gecersizler().isEmpty()) {
            rapor.durdur("onaylı listede geçersiz senaryo var: " + onaylilar.gecersizler());
            return rapor;
        }
        try {
            api.basarili("GET", "/durum", null, null);
            var durumlar = new HazirDurumlar(api);
            for (var senaryo : onaylilar.gecerliler()) rapor.ekle(dene(durumlar, senaryo, true));
        } catch (IllegalStateException | AssertionError e) {
            rapor.durdur(e.getMessage());
        }
        return rapor;
    }

    /** AI-03.2: Hazır durumu kurulamayan veya yanıt almayan senaryo kesin hatadır, diğerleri yine denenir. */
    private SenaryoSonucu dene(HazirDurumlar durumlar, Senaryo senaryo, boolean onayli) {
        try {
            var yanit = durumlar.kur(senaryo.durum())
                    .gonder(senaryo.kisi(), senaryo.yontem(), senaryo.yol(), senaryo.govde());
            return new SenaryoSonucu(senaryo, yanit.kod(), kararVerici.ver(new Deneme(senaryo, onayli, yanit.kod())));
        } catch (IllegalStateException | AssertionError e) {
            return new SenaryoSonucu(senaryo, null, new Karar(Sonuc.KESIN_HATA, "Senaryo denenemedi: " + e.getMessage()));
        }
    }
}
