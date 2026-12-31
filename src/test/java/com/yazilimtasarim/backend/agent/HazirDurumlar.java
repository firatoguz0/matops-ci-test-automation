package com.yazilimtasarim.backend.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.ApiIstemcisi;
import com.yazilimtasarim.backend.destek.ApiIstemcisi.Hesap;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import com.yazilimtasarim.backend.destek.TestVerisi;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * docs/11'deki hazır durumları kurar. Hesaplar bir kez açılır ve paylaşılır, çünkü şifre özeti hesaplamak yavaştır.
 * Turnuva her çağrıda yenidir: bir senaryonun yaptığı değişiklik sonrakini etkilemez.
 */
public class HazirDurumlar {
    private static final long OLMAYAN_NUMARA = 99_999_999;

    private final ApiIstemcisi api;
    private final Map<Kisi, Hesap> hesaplar = new EnumMap<>(Kisi.class);
    private final List<Hesap> oyuncular = new ArrayList<>();
    private final Hesap basvuran;

    public HazirDurumlar(ApiIstemcisi api) {
        this.api = api;
        hesaplar.put(Kisi.SAHIP, hesapAc(Role.ORGANIZATOR, null));
        hesaplar.put(Kisi.BASKA_ORGANIZATOR, hesapAc(Role.ORGANIZATOR, null));
        hesaplar.put(Kisi.BAS_HAKEM, hesapAc(Role.BAS_HAKEM, null));
        hesaplar.put(Kisi.BASKA_BAS_HAKEM, hesapAc(Role.BAS_HAKEM, null));
        hesaplar.put(Kisi.MASA_HAKEMI, hesapAc(Role.MASA_HAKEMI, null));
        hesaplar.put(Kisi.BASKA_MASA_HAKEMI, hesapAc(Role.MASA_HAKEMI, null));
        for (int elo : List.of(1800, 1700, 1600, 1500)) oyuncular.add(hesapAc(Role.OYUNCU, elo));
        hesaplar.put(Kisi.OYUNCU, oyuncular.get(0));
        hesaplar.put(Kisi.BASKA_OYUNCU, hesapAc(Role.OYUNCU, 1500));
        basvuran = hesapAc(Role.OYUNCU, 1400);
    }

    public HazirDurum kur(Durum durum) {
        var hazirlik = new Hazirlik(durum == Durum.BAY_VAR ? 3 : 4);
        switch (durum) {
            case TASLAK -> { }
            case ILK_TUR, BAY_VAR -> hazirlik.ilkTur();
            case SONUC_GIRILDI -> hazirlik.sonuclar();
            case IKINCI_TUR -> hazirlik.ikinciTur();
            case ITIRAZ_ACIK -> hazirlik.itiraz();
            case ITIRAZ_ILETILDI -> hazirlik.iletilenItiraz();
            case BITTI -> hazirlik.bitis();
        }
        return new HazirDurum(api, hesaplar, hazirlik.numaralar);
    }

    private Hesap hesapAc(Role rol, Integer elo) {
        var kayit = TestVerisi.kayit("Agent " + rol, rol, elo);
        long id = api.basarili("POST", "/kayit", null, kayit).get("id").asLong();
        var giris = api.girisYap(kayit.get("email").toString(), kayit.get("sifre").toString());
        return new Hesap(id, giris.govde().get("token").asText());
    }

    /** Tek bir turnuvayı adım adım ilerletir. Her adım, kendinden önceki adımı da yapar. */
    private class Hazirlik {
        private final Map<String, Long> numaralar = new HashMap<>();
        private final HazirTurnuva turnuva;
        private final Hesap masaHakemi = hesaplar.get(Kisi.MASA_HAKEMI);

        Hazirlik(int oyuncuSayisi) {
            var kurulum = HazirTurnuva.kurulum(api).organizator(hesaplar.get(Kisi.SAHIP))
                    .basHakem(hesaplar.get(Kisi.BAS_HAKEM)).masaHakemi(masaHakemi);
            oyuncular.stream().limit(oyuncuSayisi).forEach(kurulum::oyuncu);
            turnuva = kurulum.kur();
            var basvuru = api.basarili("POST", turnuva.yol() + "/kayitlar", basvuran, null);
            numaralar.put("{turnuva}", turnuva.id());
            numaralar.put("{basvuru}", basvuru.get("id").asLong());
            numaralar.put("{basHakem}", hesaplar.get(Kisi.BAS_HAKEM).id());
            numaralar.put("{masaHakemi}", masaHakemi.id());
            numaralar.put("{baskaBasHakem}", hesaplar.get(Kisi.BASKA_BAS_HAKEM).id());
            numaralar.put("{baskaMasaHakemi}", hesaplar.get(Kisi.BASKA_MASA_HAKEMI).id());
            numaralar.put("{oyuncu}", hesaplar.get(Kisi.OYUNCU).id());
            numaralar.put("{yok}", OLMAYAN_NUMARA);
        }

        /** Oyuncu sayısı tekse {mac} BAY geçilen maçtır. */
        void ilkTur() {
            var maclar = turuBaslat();
            JsonNode mac = maclar.get(0);
            for (var aday : maclar) if (aday.get("siyahId").isNull()) mac = aday;
            maciSec(mac);
        }

        void sonuclar() {
            ilkTur();
            numaralar.put("{eskiSurum}", numaralar.get("{surum}"));
            for (var mac : turnuva.maclar()) {
                var sonuc = api.basarili("PUT", "/maclar/" + mac.get("id") + "/sonuc", masaHakemi, Map.of("sonuc", "BEYAZ"));
                if (sonuc.get("id").asLong() == numaralar.get("{mac}")) maciSec(sonuc);
            }
        }

        void ikinciTur() {
            sonuclar();
            numaralar.remove("{eskiSurum}");
            numaralar.put("{eskiMac}", numaralar.get("{mac}"));
            numaralar.put("{eskiMacSurum}", numaralar.get("{surum}"));
            maciSec(turuBaslat().get(0));
        }

        void itiraz() {
            sonuclar();
            var itiraz = api.basarili("POST", "/maclar/" + numaralar.get("{mac}") + "/itirazlar", masaHakemi,
                    Map.of("aciklama", "Saat durdu"));
            numaralar.put("{itiraz}", itiraz.get("id").asLong());
        }

        void iletilenItiraz() {
            itiraz();
            api.basarili("POST", "/itirazlar/" + numaralar.get("{itiraz}") + "/ilet", masaHakemi, null);
        }

        void bitis() {
            sonuclar();
            api.basarili("POST", turnuva.yol() + "/bitir", turnuva.basHakem(), null);
        }

        private JsonNode turuBaslat() {
            return api.basarili("POST", turnuva.yol() + "/turlar", turnuva.basHakem(), null).get("maclar");
        }

        private void maciSec(JsonNode mac) {
            numaralar.put("{mac}", mac.get("id").asLong());
            numaralar.put("{surum}", mac.get("surum").asLong());
        }
    }
}
