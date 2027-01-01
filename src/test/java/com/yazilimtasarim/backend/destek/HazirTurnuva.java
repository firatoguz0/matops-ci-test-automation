package com.yazilimtasarim.backend.destek;

import com.fasterxml.jackson.databind.JsonNode;
import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.ApiIstemcisi.Hesap;
import com.yazilimtasarim.backend.destek.ApiIstemcisi.Yanit;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Hakemleri atanmış, oyuncuları onaylanmış taslak turnuva. API üzerinden kurulur. masaHakemsiz() ile kurulursa masa hakemi atanmaz. */
public record HazirTurnuva(ApiIstemcisi api, String yol, Hesap organizator, Hesap basHakem, Hesap masaHakemi,
                           List<Hesap> oyuncular) {

    public JsonNode maclar() { return api.basarili("GET", yol + "/maclar", basHakem, null); }

    /** İlk maçı güncel haliyle okur. */
    public JsonNode ilkMac() { return maclar().get(0); }

    public String ilkMacYolu() { return "/maclar/" + ilkMac().get("id"); }

    public String durum() { return api.basarili("GET", yol, organizator, null).get("durum").asText(); }

    public long id() { return Long.parseLong(yol.substring(yol.lastIndexOf('/') + 1)); }

    public Yanit hakemAta(Hesap hakem) {
        return api.gonder("POST", yol + "/hakemler", organizator, Map.of("hakemId", hakem.id()));
    }

    public Yanit turBaslat() { return api.gonder("POST", yol + "/turlar", basHakem, null); }

    public Yanit sonucGir(String sonuc) {
        return api.gonder("PUT", ilkMacYolu() + "/sonuc", masaHakemi, Map.of("sonuc", sonuc));
    }

    public Yanit sonucDuzelt(Map<String, Object> govde) {
        return api.gonder("PATCH", ilkMacYolu() + "/sonuc", basHakem, govde);
    }

    public static Kurulum kurulum(ApiIstemcisi api) { return new Kurulum(api); }

    /** Builder: test yalnız kendisi için önemli olan oyuncuları yazar, gerisi burada tamamlanır. */
    public static class Kurulum {
        private final ApiIstemcisi api;
        private final List<Supplier<Hesap>> oyuncular = new ArrayList<>();

        private boolean masaHakemiAtansin = true;
        private String ad = "Kış Kupası";
        private boolean doner;
        private LocalDate tarih;
        private Hesap organizator, basHakem, masaHakemi;

        private Kurulum(ApiIstemcisi api) { this.api = api; }

        public Kurulum masaHakemsiz() {
            masaHakemiAtansin = false;
            return this;
        }

        /** Verilmezse turnuva, tarih eklenmeden önce açılmış olanlar gibi tarihsizdir. */
        public Kurulum tarih(LocalDate tarih) {
            this.tarih = tarih;
            return this;
        }

        /** Verilmezse 2 turlu Hollanda sistemidir. */
        public Kurulum doner() {
            doner = true;
            return this;
        }

        public Kurulum ad(String ad) {
            this.ad = ad;
            return this;
        }

        /** Ekrandan giriş yapacak kişiyi test kendisi kaydeder, çünkü şifresini bilmesi gerekir. */
        public Kurulum organizator(Hesap hesap) {
            organizator = hesap;
            return this;
        }

        public Kurulum basHakem(Hesap hesap) {
            basHakem = hesap;
            return this;
        }

        public Kurulum masaHakemi(Hesap hesap) {
            masaHakemi = hesap;
            return this;
        }

        public Kurulum oyuncu(String ad, int elo) {
            oyuncular.add(() -> hesap(TestVerisi.kayit(ad, Role.OYUNCU, elo)));
            return this;
        }

        /** Hesabı önceden açılmış oyuncu. */
        public Kurulum oyuncu(Hesap hesap) {
            oyuncular.add(() -> hesap);
            return this;
        }

        public HazirTurnuva kur() {
            if (organizator == null) organizator = hesap(TestVerisi.kayit("Organizatör", Role.ORGANIZATOR, null));
            if (basHakem == null) basHakem = hesap(TestVerisi.kayit("Baş hakem", Role.BAS_HAKEM, null));
            if (masaHakemi == null) masaHakemi = hesap(TestVerisi.kayit("Masa hakemi", Role.MASA_HAKEMI, null));
            var ayarlar = new HashMap<String, Object>(
                    Map.of("ad", ad, "tempo", "15+10", "eslestirmeTuru", doner ? "DONER" : "HOLLANDA"));
            // Döner sistemde tur sayısını sunucu hesaplar.
            if (!doner) ayarlar.put("turSayisi", 2);
            if (tarih != null) ayarlar.put("baslangicTarihi", tarih.toString());
            String yol = "/turnuvalar/" + api.basarili("POST", "/turnuvalar", organizator, ayarlar).get("id");
            for (var hakem : masaHakemiAtansin ? List.of(basHakem, masaHakemi) : List.of(basHakem)) {
                api.basarili("POST", yol + "/hakemler", organizator, Map.of("hakemId", hakem.id()));
            }
            var hesaplar = oyuncular.stream().map(Supplier::get).toList();
            // Başvurular ters sırada yapılır: sıralama testleri başvuru sırası sayesinde geçemez.
            for (int i = hesaplar.size() - 1; i >= 0; i--) {
                var basvuru = api.basarili("POST", yol + "/kayitlar", hesaplar.get(i), null);
                api.basarili("PATCH", "/kayitlar/" + basvuru.get("id"), organizator, Map.of("onaylandi", true));
            }
            return new HazirTurnuva(api, yol, organizator, basHakem, masaHakemi, hesaplar);
        }

        /** Turnuvayı kurar ve ilk turu başlatır. */
        public HazirTurnuva baslat() {
            var turnuva = kur();
            api.basarili("POST", turnuva.yol() + "/turlar", turnuva.basHakem(), null);
            return turnuva;
        }

        private Hesap hesap(Map<String, Object> kayit) {
            long id = api.basarili("POST", "/kayit", null, kayit).get("id").asLong();
            var giris = Map.of("email", kayit.get("email"), "sifre", kayit.get("sifre"));
            return new Hesap(id, api.basarili("POST", "/giris", null, giris).get("token").asText());
        }
    }
}
