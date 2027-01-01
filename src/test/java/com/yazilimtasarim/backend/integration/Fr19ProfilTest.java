package com.yazilimtasarim.backend.integration;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.ApiIstemcisi.Hesap;
import com.yazilimtasarim.backend.destek.ApiIstemcisi.Yanit;
import com.yazilimtasarim.backend.destek.EntegrasyonTesti;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import com.yazilimtasarim.backend.destek.TestVerisi;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
@Tag("FR-19")
@DisplayName("FR-19 Profil")
class Fr19ProfilTest extends EntegrasyonTesti {
    @Test
    @DisplayName("FR-19.1: Yeni ad ve Elo kaydolur, başlamış turnuvada eski ad kalır")
    void adVeEloDegisir() {
        var turnuva = HazirTurnuva.kurulum(api).oyuncu("Ada", 1600).oyuncu("Bora", 1500).baslat();
        var ada = turnuva.oyuncular().get(0);

        var yanit = api.gonder("PUT", "/ben", ada, Map.of("ad", " Ada Yılmaz ", "elo", 1700));

        assertThat(yanit.kod()).isEqualTo(200);
        var ben = api.basarili("GET", "/ben", ada, null);
        assertThat(ben).isEqualTo(yanit.govde());
        assertThat(ben.get("ad").asText()).isEqualTo("Ada Yılmaz");
        assertThat(ben.get("elo").asInt()).isEqualTo(1700);
        assertThat(api.basarili("GET", turnuva.yol() + "/durum", ada, null).get("puanDurumu").findValuesAsText("ad"))
                .contains("Ada").doesNotContain("Ada Yılmaz");
    }

    @Test
    @DisplayName("FR-19.2: Başvurulan taslağın aralığı dışına çıkan Elo 409 alır, eski Elo kalır. Başlamış turnuva engellemez")
    void basvuruluTaslakEloyuSinirlar() {
        var organizator = hesap(TestVerisi.kayit("Oya", Role.ORGANIZATOR, null));
        var ada = hesap(TestVerisi.kayit("Ada", Role.OYUNCU, 1500));
        // Başlamış turnuvanın aralığı yoktur, taslağınki 1400-1600'dür.
        HazirTurnuva.kurulum(api).oyuncu(ada).oyuncu("Bora", 1500).baslat();
        var taslak = api.basarili("POST", "/turnuvalar", organizator, Map.of("ad", "Sınırlı", "tempo", "15+10",
                "eslestirmeTuru", "HOLLANDA", "turSayisi", 2, "minElo", 1400, "maxElo", 1600));
        api.basarili("POST", "/turnuvalar/" + taslak.get("id") + "/kayitlar", ada, null);

        for (int disarida : new int[] {1399, 1601}) {
            assertThat(eloDegistir(ada, disarida)).isEqualTo(409);
            assertThat(api.basarili("GET", "/ben", ada, null).get("elo").asInt()).isEqualTo(1500);
        }
        for (int sinirda : new int[] {1400, 1600}) assertThat(eloDegistir(ada, sinirda)).isEqualTo(200);

        api.basarili("DELETE", "/turnuvalar/" + taslak.get("id"), organizator, null);
        assertThat(eloDegistir(ada, 2000)).isEqualTo(200);
    }

    @Test
    @DisplayName("FR-19.4: Yanlış eski şifre ve kısa yeni şifre 422 alır, şifre değişmez")
    void hataliSifreDegismez() {
        var kayit = TestVerisi.kayit("Ada", Role.OYUNCU, 1500);
        var ada = hesap(kayit);
        String eski = kayit.get("sifre").toString();

        var yanlis = sifreDegistir(ada, TestVerisi.yeniSifre(), TestVerisi.yeniSifre());
        var kisa = sifreDegistir(ada, eski, "1234567");

        assertThat(yanlis.kod()).isEqualTo(422);
        assertThat(yanlis.mesaj()).isEqualTo("Eski şifreniz hatalı.");
        assertThat(kisa.kod()).isEqualTo(422);
        assertThat(kisa.hataliAlan("yeniSifre")).isTrue();
        assertThat(api.girisYap(kayit.get("email").toString(), eski).kod()).isEqualTo(200);
    }

    @Test
    @DisplayName("FR-19.5: Şifre değişince eskisiyle girilemez, kişinin diğer oturumları kapanır, bu oturum açık kalır")
    void sifreDegisinceDigerOturumlarKapanir() {
        var kayit = TestVerisi.kayit("Ada", Role.OYUNCU, 1500);
        var bora = hesap(TestVerisi.kayit("Bora", Role.OYUNCU, 1500));
        var buOturum = hesap(kayit);
        String eposta = kayit.get("email").toString(), eski = kayit.get("sifre").toString(), yeni = TestVerisi.yeniSifre();
        var digerOturum = new Hesap(buOturum.id(), api.girisYap(eposta, eski).govde().get("token").asText());

        assertThat(sifreDegistir(buOturum, eski, yeni).kod()).isEqualTo(204);

        assertThat(api.gonder("GET", "/ben", digerOturum, null).kod()).isEqualTo(401);
        assertThat(api.gonder("GET", "/ben", buOturum, null).kod()).isEqualTo(200);
        assertThat(api.gonder("GET", "/ben", bora, null).kod()).isEqualTo(200);
        assertThat(api.girisYap(eposta, eski).kod()).isEqualTo(401);
        assertThat(api.girisYap(eposta, yeni).kod()).isEqualTo(200);
    }

    @Test
    @DisplayName("FR-19.7: Herkes yalnız kendi turnuvalarını yeniden eskiye görür")
    void kendiTurnuvalariGelir() {
        var ada = hesap(TestVerisi.kayit("Ada", Role.OYUNCU, 1500));
        var eski = HazirTurnuva.kurulum(api).oyuncu(ada).oyuncu("Bora", 1500).baslat();
        var yeni = HazirTurnuva.kurulum(api).organizator(eski.organizator()).oyuncu(ada).kur();
        HazirTurnuva.kurulum(api).oyuncu("Cem", 1500).kur();

        assertThat(turnuvalari(eski.organizator())).containsExactly(yeni.id(), eski.id());
        assertThat(turnuvalari(ada)).containsExactly(yeni.id(), eski.id());
        assertThat(turnuvalari(eski.basHakem())).containsExactly(eski.id());
        assertThat(turnuvalari(eski.masaHakemi())).containsExactly(eski.id());
        assertThat(turnuvalari(hesap(TestVerisi.kayit("Derya", Role.OYUNCU, 1500)))).isEmpty();
        // Alanlar turnuva listesindekiyle aynıdır.
        assertThat(api.basarili("GET", "/ben/turnuvalar", eski.basHakem(), null).get(0))
                .isEqualTo(api.basarili("GET", eski.yol(), ada, null));
    }

    @Test
    @DisplayName("FR-19.7: Onaysız başvuru da görünür. Görevden alınan hakemin listesinden turnuva çıkar")
    void basvuruGorunurAlinanGorevCikar() {
        var turnuva = HazirTurnuva.kurulum(api).oyuncu("Bora", 1500).kur();
        var ada = hesap(TestVerisi.kayit("Ada", Role.OYUNCU, 1500));
        api.basarili("POST", turnuva.yol() + "/kayitlar", ada, null);
        assertThat(turnuvalari(ada)).containsExactly(turnuva.id());

        var masaHakemi = turnuva.masaHakemi();
        api.basarili("DELETE", turnuva.yol() + "/hakemler/" + masaHakemi.id(), turnuva.organizator(), null);
        assertThat(turnuvalari(masaHakemi)).isEmpty();
    }

    private List<Long> turnuvalari(Hesap kim) {
        var idler = new ArrayList<Long>();
        api.basarili("GET", "/ben/turnuvalar", kim, null).forEach(t -> idler.add(t.get("id").asLong()));
        return idler;
    }

    private int eloDegistir(Hesap kim, int elo) {
        return api.gonder("PUT", "/ben", kim, Map.of("ad", "Ada", "elo", elo)).kod();
    }

    private Yanit sifreDegistir(Hesap kim, String eski, String yeni) {
        return api.gonder("PUT", "/ben/sifre", kim, Map.of("eskiSifre", eski, "yeniSifre", yeni));
    }

    private Hesap hesap(Map<String, Object> kayit) {
        long id = api.basarili("POST", "/kayit", null, kayit).get("id").asLong();
        var giris = api.girisYap(kayit.get("email").toString(), kayit.get("sifre").toString());
        return new Hesap(id, giris.govde().get("token").asText());
    }
}
