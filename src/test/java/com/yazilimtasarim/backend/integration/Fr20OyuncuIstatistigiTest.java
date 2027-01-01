package com.yazilimtasarim.backend.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.ApiIstemcisi.Hesap;
import com.yazilimtasarim.backend.destek.EntegrasyonTesti;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import com.yazilimtasarim.backend.destek.TestVerisi;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

/** Ada üç turnuvada oynar: ilkinde Bora'yı yener, ikincisinde Cem'le berabere kalır, üçüncüsünde sonuç girilmez. */
@Tag("integration")
@Tag("FR-20")
@DisplayName("FR-20 Oyuncunun genel istatistiği")
class Fr20OyuncuIstatistigiTest extends EntegrasyonTesti {
    private Hesap ada;
    private Hesap bora;
    private HazirTurnuva galibiyet;
    private HazirTurnuva beraberlik;

    @BeforeEach
    void adaUcTurnuvadaOynar() {
        ada = hesap("Ada", Role.OYUNCU, 1800);
        bora = hesap("Bora", Role.OYUNCU, 1700);
        galibiyet = HazirTurnuva.kurulum(api).ad("Kış Kupası").oyuncu(ada).oyuncu(bora).baslat();
        boolean adaBeyaz = galibiyet.ilkMac().get("beyazId").asLong() == ada.id();
        assertThat(galibiyet.sonucGir(adaBeyaz ? "BEYAZ" : "SIYAH").kod()).isEqualTo(200);
        beraberlik = HazirTurnuva.kurulum(api).ad("Güz Açık").oyuncu(ada).oyuncu("Cem", 1700).baslat();
        assertThat(beraberlik.sonucGir("BERABERE").kod()).isEqualTo(200);
        HazirTurnuva.kurulum(api).oyuncu(ada).oyuncu("Deniz", 1700).baslat();
    }

    @Test
    @DisplayName("FR-20.6: Bütün turnuvalar toplanır, sonuçsuz maç sayılmaz")
    void butunTurnuvalarToplanir() {
        var istatistik = istatistik(ada, ada);

        assertThat(sayilar(istatistik)).isEqualTo("1-1-0");
        assertThat(turnuvalar(istatistik)).containsExactly("Güz Açık 0-1-0", "Kış Kupası 1-0-0");
        assertThat(sayilar(istatistik(bora, bora))).isEqualTo("0-0-1");
    }

    @Test
    @DisplayName("FR-20.7: Toplamı giriş yapmış herkes görür, dökümde yalnız görebildiği turnuvalar vardır")
    void dokumdeYalnizGorebildigiTurnuvalarVardir() {
        var disaridan = hesap("Zeynep", Role.OYUNCU, 1500);
        var baskaOrganizator = hesap("Oya", Role.ORGANIZATOR, null);

        for (var kim : List.of(bora, galibiyet.organizator(), galibiyet.basHakem(), galibiyet.masaHakemi())) {
            assertThat(sayilar(istatistik(ada, kim))).isEqualTo("1-1-0");
            assertThat(turnuvalar(istatistik(ada, kim))).containsExactly("Kış Kupası 1-0-0");
        }
        assertThat(turnuvalar(istatistik(ada, beraberlik.basHakem()))).containsExactly("Güz Açık 0-1-0");
        for (var kim : List.of(disaridan, baskaOrganizator)) {
            assertThat(sayilar(istatistik(ada, kim))).isEqualTo("1-1-0");
            assertThat(turnuvalar(istatistik(ada, kim))).isEmpty();
        }
    }

    @Test
    @DisplayName("FR-20.7: Oyuncu olmayan veya kayıtsız ID 404, oturumsuz istek 401 alır")
    void oyuncuOlmayaninIstatistigiYoktur() {
        assertThat(api.gonder("GET", yol(galibiyet.basHakem().id()), ada, null).kod()).isEqualTo(404);
        assertThat(api.gonder("GET", yol(999_999_999), ada, null).kod()).isEqualTo(404);
        assertThat(api.gonder("GET", yol(ada.id()), null, null).kod()).isEqualTo(401);
    }

    private static String yol(long oyuncuId) { return "/oyuncular/" + oyuncuId + "/istatistik"; }

    private JsonNode istatistik(Hesap oyuncu, Hesap bakan) {
        return api.basarili("GET", yol(oyuncu.id()), bakan, null);
    }

    /** Galibiyet, beraberlik ve yenilgi, örneğin "1-1-0". */
    private static String sayilar(JsonNode sonuc) {
        return sonuc.get("galibiyet") + "-" + sonuc.get("beraberlik") + "-" + sonuc.get("yenilgi");
    }

    private static List<String> turnuvalar(JsonNode istatistik) {
        var satirlar = new ArrayList<String>();
        istatistik.get("turnuvalar").forEach(t -> satirlar.add(t.get("ad").asText() + " " + sayilar(t)));
        return satirlar;
    }

    private Hesap hesap(String ad, Role rol, Integer elo) {
        Map<String, Object> kayit = TestVerisi.kayit(ad, rol, elo);
        long id = api.basarili("POST", "/kayit", null, kayit).get("id").asLong();
        var giris = Map.of("email", kayit.get("email"), "sifre", kayit.get("sifre"));
        return new Hesap(id, api.basarili("POST", "/giris", null, giris).get("token").asText());
    }
}
