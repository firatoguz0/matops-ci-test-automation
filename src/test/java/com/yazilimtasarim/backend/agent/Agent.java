package com.yazilimtasarim.backend.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.yazilimtasarim.backend.agent.SenaryoAyiklama.Gecersiz;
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

/** docs/11'deki akış: onaylı ve yapay zekânın yazdığı senaryoları dene, karar ver, yorumlat, takip senaryolarını dene, raporla. */
public class Agent {
    private static final int EN_COK_TAKIP = 5;
    private static final Set<String> BU_BILGISAYAR = Set.of("localhost", "127.0.0.1");

    private final ApiIstemcisi api;
    private final YapayZeka yapayZeka;
    private final UygulamaLogu log;
    private final Kaynaklar kaynaklar = new Kaynaklar();
    private final YetkiTablosu tablo = YetkiTablosu.oku();
    private final SenaryoAyiklama ayiklama = new SenaryoAyiklama(tablo);
    private final KararVerici kararVerici = new KararVerici(tablo);

    /** Uygulama logu verilmez, 500 hatasının nedeni yalnız dönen koddan yorumlanır. */
    public Agent(String adres, YapayZeka yapayZeka) { this(adres, yapayZeka, new UygulamaLogu(null)); }

    /** AI-03.1: Yanlış adres verilirse canlı siteye tek istek bile gitmez. */
    public Agent(String adres, YapayZeka yapayZeka, UygulamaLogu log) {
        String sunucu = URI.create(adres).getHost();
        if (sunucu == null || !BU_BILGISAYAR.contains(sunucu)) {
            throw new IllegalArgumentException("Agent yalnız localhost'ta çalışır, verilen adres: " + adres);
        }
        api = new ApiIstemcisi(adres);
        this.yapayZeka = yapayZeka;
        this.log = log;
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
            if (yapayZekaYazdi(rapor, durumlar)) analizEt(rapor, durumlar);
        } catch (IllegalStateException | AssertionError e) {
            rapor.durdur(e.getMessage());
        }
        return rapor;
    }

    /** AI-07.2: Yapay zekâ cevap vermezse yeni senaryo olmaz, aşama onaylılarla sürer. */
    private boolean yapayZekaYazdi(Rapor rapor, HazirDurumlar durumlar) {
        try {
            var cevap = yapayZeka.sor(kaynaklar.senaryoIstegi(), SenaryoSemasi.olustur());
            var ayiklanan = ayiklama.ayikla(cevap.icerik().path("senaryolar"));
            rapor.yapayZekaYazdi(cevap, ayiklanan.gecersizler());
            for (var senaryo : ayiklanan.gecerliler()) rapor.ekle(dene(durumlar, senaryo, Tur.YAPAY_ZEKA));
            return true;
        } catch (YapayZeka.Hata e) {
            rapor.yapayZekaYok(e.getMessage());
            return false;
        }
    }

    /** AI-08: Yapay zekâ sonuçları yorumlar ve takip senaryolarını seçer. Tur bir kez döner. */
    private void analizEt(Rapor rapor, HazirDurumlar durumlar) {
        try {
            var cevap = yapayZeka.sor(kaynaklar.analizIstegi(rapor.sonuclar()), SenaryoSemasi.analiz());
            rapor.analizYazdi(Analiz.oku(cevap));
            for (var senaryo : takipler(rapor, cevap.icerik().path("takipler"))) rapor.ekle(dene(durumlar, senaryo, Tur.TAKIP));
            if (rapor.sonuclar().stream().noneMatch(SenaryoSonucu::takipBulgusu)) return;
            rapor.analizYazdi(Analiz.oku(yapayZeka.sor(kaynaklar.bulguIstegi(rapor.sonuclar()), SenaryoSemasi.bulgu())));
        } catch (YapayZeka.Hata e) {
            rapor.analizYok(e.getMessage());
        }
    }

    /** AI-08.1: İlk 5 aday, ilk turla aynı ayıklamadan geçer. */
    private List<Senaryo> takipler(Rapor rapor, JsonNode adaylar) {
        var ilkler = JsonNodeFactory.instance.arrayNode();
        for (var aday : adaylar) {
            if (ilkler.size() < EN_COK_TAKIP) ilkler.add(aday);
            else rapor.gecersizEkle(List.of(new Gecersiz(aday.path("ad").asText(), "en çok " + EN_COK_TAKIP + " takip senaryosu denenir")));
        }
        var ayiklanan = ayiklama.ayikla(ilkler);
        rapor.gecersizEkle(ayiklanan.gecersizler());
        return ayiklanan.gecerliler();
    }

    /** AI-03.2: Hazır durumu kurulamayan veya yanıt almayan senaryo kesin hatadır, diğerleri yine denenir. */
    private SenaryoSonucu dene(HazirDurumlar durumlar, Senaryo senaryo, Tur tur) {
        try {
            var hazir = durumlar.kur(senaryo.durum());
            var yanit = hazir.gonder(senaryo.kisi(), senaryo.yontem(), senaryo.yol(), senaryo.govde());
            var karar = kararVerici.ver(new Deneme(senaryo, tur == Tur.ONAYLI, yanit.kod()));
            String hata = yanit.kod() < 500 ? "" : log.hata(senaryo.yontem(), hazir.gercekYol(senaryo.yol()).split("\\?")[0]);
            return new SenaryoSonucu(senaryo, tur, yanit.kod(), yanit.mesaj(), karar, hata);
        } catch (IllegalStateException | AssertionError e) {
            return new SenaryoSonucu(senaryo, tur, null, "", new Karar(Sonuc.KESIN_HATA, "Senaryo denenemedi: " + e.getMessage()));
        }
    }
}
