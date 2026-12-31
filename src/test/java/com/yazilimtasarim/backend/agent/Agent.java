package com.yazilimtasarim.backend.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yazilimtasarim.backend.agent.SenaryoSonucu.Tur;
import com.yazilimtasarim.backend.agent.kontrol.Deneme;
import com.yazilimtasarim.backend.agent.kontrol.Karar;
import com.yazilimtasarim.backend.agent.kontrol.Karar.Sonuc;
import com.yazilimtasarim.backend.agent.kontrol.KararVerici;
import com.yazilimtasarim.backend.agent.yapayzeka.YapayZeka;
import com.yazilimtasarim.backend.destek.ApiIstemcisi;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Set;

/** docs/11'deki akış: onaylı senaryoları dene, yapay zekâdan yenilerini iste, ayıkla, dene, karar ver, raporla. */
public class Agent {
    private static final Set<String> BU_BILGISAYAR = Set.of("localhost", "127.0.0.1");

    private final ApiIstemcisi api;
    private final YapayZeka yapayZeka;
    private final YetkiTablosu tablo = YetkiTablosu.oku();
    private final SenaryoAyiklama ayiklama = new SenaryoAyiklama(tablo);
    private final KararVerici kararVerici = new KararVerici(tablo);

    /** AI-03.1: Yanlış adres verilirse canlı siteye tek istek bile gitmez. */
    public Agent(String adres, YapayZeka yapayZeka) {
        String sunucu = URI.create(adres).getHost();
        if (sunucu == null || !BU_BILGISAYAR.contains(sunucu)) {
            throw new IllegalArgumentException("Agent yalnız localhost'ta çalışır, verilen adres: " + adres);
        }
        api = new ApiIstemcisi(adres);
        this.yapayZeka = yapayZeka;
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
            for (var senaryo : onaylilar.gecerliler()) rapor.ekle(dene(durumlar, senaryo, Tur.ONAYLI));
            for (var senaryo : yeniSenaryolar(rapor)) rapor.ekle(dene(durumlar, senaryo, Tur.YAPAY_ZEKA));
        } catch (IllegalStateException | AssertionError e) {
            rapor.durdur(e.getMessage());
        }
        return rapor;
    }

    /** AI-07.2: Yapay zekâ cevap vermezse yeni senaryo olmaz, aşama onaylılarla sürer. */
    private List<Senaryo> yeniSenaryolar(Rapor rapor) {
        try {
            var cevap = yapayZeka.sor(new Kaynaklar().senaryoIstegi(), SenaryoSemasi.olustur());
            var ayiklanan = ayiklama.ayikla(cevap.icerik().path("senaryolar"));
            rapor.yapayZekaYazdi(cevap.model(), ayiklanan.gecersizler());
            return ayiklanan.gecerliler();
        } catch (YapayZeka.Hata e) {
            rapor.yapayZekaYok(e.getMessage());
            return List.of();
        }
    }

    /** AI-03.2: Hazır durumu kurulamayan veya yanıt almayan senaryo kesin hatadır, diğerleri yine denenir. */
    private SenaryoSonucu dene(HazirDurumlar durumlar, Senaryo senaryo, Tur tur) {
        try {
            var yanit = durumlar.kur(senaryo.durum())
                    .gonder(senaryo.kisi(), senaryo.yontem(), senaryo.yol(), senaryo.govde());
            var karar = kararVerici.ver(new Deneme(senaryo, tur == Tur.ONAYLI, yanit.kod()));
            return new SenaryoSonucu(senaryo, tur, yanit.kod(), yanit.mesaj(), karar);
        } catch (IllegalStateException | AssertionError e) {
            return new SenaryoSonucu(senaryo, tur, null, "", new Karar(Sonuc.KESIN_HATA, "Senaryo denenemedi: " + e.getMessage()));
        }
    }
}
