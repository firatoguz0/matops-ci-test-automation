package com.yazilimtasarim.backend.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.ApiIstemcisi;
import com.yazilimtasarim.backend.destek.ApiIstemcisi.Hesap;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import com.yazilimtasarim.backend.destek.TestVerisi;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * docs/11'deki hazır durumları kurar. Turnuva her çağrıda yenidir: bir senaryonun yaptığı değişiklik sonrakini etkilemez.
 * Organizatör ve oyuncu hesapları bir kez açılır ve paylaşılır, çünkü şifre özeti hesaplamak yavaştır.
 * Hakemler paylaşılmaz: önceki turnuva bitmediği için ikinci turnuvada meşgul sayılırlardı (FR-06.13).
 */
public class HazirDurumlar {
    private static final long OLMAYAN_NUMARA = 99_999_999;

    private final ApiIstemcisi api;
    private final Map<Kisi, Hesap> ortakHesaplar = new EnumMap<>(Kisi.class);
    private final List<Hesap> oyuncular = new ArrayList<>();
    private final Hesap basvuran;

    public HazirDurumlar(ApiIstemcisi api) {
        this.api = api;
        var kisiler = Arrays.stream(Kisi.values()).filter(kisi -> kisi != Kisi.GIRISSIZ && !hakemMi(kisi)).toList();
        var roller = new ArrayList<>(kisiler.stream().map(Kisi::rol).toList());
        // Turnuvayı dolduran üç oyuncu ve onay bekleyen başvuran.
        roller.addAll(Collections.nCopies(4, Role.OYUNCU));

        // Sırayla açılsalar yerelde 40 saniye sürüyor. Liste yine roller sırasında gelir.
        var acilan = roller.parallelStream().map(this::hesapAc).toList();
        for (int i = 0; i < kisiler.size(); i++) ortakHesaplar.put(kisiler.get(i), acilan.get(i));
        oyuncular.add(ortakHesaplar.get(Kisi.OYUNCU));
        oyuncular.addAll(acilan.subList(kisiler.size(), kisiler.size() + 3));
        basvuran = acilan.get(kisiler.size() + 3);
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
        return new HazirDurum(api, hazirlik.hesaplar, hazirlik.numaralar);
    }

    private static boolean hakemMi(Kisi kisi) { return kisi.rol() == Role.BAS_HAKEM || kisi.rol() == Role.MASA_HAKEMI; }

    /** Ortak hesaplar ve bu turnuva için yeni açılan dört hakem. */
    private Map<Kisi, Hesap> hakemlerleBirlikte() {
        var hakemler = Arrays.stream(Kisi.values()).parallel().filter(HazirDurumlar::hakemMi)
                .collect(Collectors.toMap(kisi -> kisi, kisi -> hesapAc(kisi.rol())));
        var hepsi = new EnumMap<>(ortakHesaplar);
        hepsi.putAll(hakemler);
        return hepsi;
    }

    private Hesap hesapAc(Role rol) {
        var kayit = TestVerisi.kayit("Agent " + rol, rol, rol == Role.OYUNCU ? 1500 : null);
        long id = api.basarili("POST", "/kayit", null, kayit).get("id").asLong();
        var giris = api.girisYap(kayit.get("email").toString(), kayit.get("sifre").toString());
        return new Hesap(id, giris.govde().get("token").asText());
    }

    /** Tek bir turnuvayı adım adım ilerletir. Her adım, kendinden önceki adımı da yapar. */
    private class Hazirlik {
        private final Map<String, Long> numaralar = new HashMap<>();
        private final Map<Kisi, Hesap> hesaplar = hakemlerleBirlikte();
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
