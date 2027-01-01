package com.yazilimtasarim.backend.e2e;

import com.fasterxml.jackson.databind.JsonNode;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import com.yazilimtasarim.backend.destek.TarayiciTesti;
import com.yazilimtasarim.backend.e2e.sayfalar.GirisSayfasi;
import com.yazilimtasarim.backend.e2e.sayfalar.OyuncuSayfasi;
import com.yazilimtasarim.backend.e2e.sayfalar.TurnuvaSayfasi;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

/** Üç oyunculu turnuva. 1. tur: Ada, Bora'yı yener, Cem BAY geçer. 2. tur: Ada–Cem oynanmadı, Bora BAY geçer. */
@Tag("e2e")
@Tag("FR-20")
@DisplayName("FR-20 Oyuncu sayfası")
class Fr20OyuncuSayfasiTest extends TarayiciTesti {
    private Kullanici ada;
    private HazirTurnuva hazir;
    private String turnuvaAdi;

    @BeforeEach
    void ikinciTuraGelinir() {
        ada = kayitliOyuncu("Ada", 1800);
        turnuvaAdi = benzersiz("Kış Kupası");
        hazir = HazirTurnuva.kurulum(api).ad(turnuvaAdi).oyuncu(hesap(ada)).oyuncu("Bora", 1700).oyuncu("Cem", 1600)
                .baslat();
        sonucGir(adaninMaci(1), adaBeyazMi(1) ? "BEYAZ" : "SIYAH");
        assertThat(hazir.turBaslat().kod()).isEqualTo(201);
    }

    @Test
    @DisplayName("FR-20.1: Puan durumunda ada basınca oyuncunun sırası, puanı ve maçları açılır, rakibe de geçilir")
    void adaBasincaOyuncununSayfasiAcilir() {
        var sayfa = turnuvayiAc().oyuncuyaGir("Ada");

        assertThat(sayfa.ad()).isEqualTo("Ada Siz");
        assertThat(sayfa.elo()).isEqualTo("1800");
        assertThat(sayfa.sira()).isEqualTo("1.");
        assertThat(sayfa.puan()).isEqualTo("1");
        assertThat(sayfa.maclar()).hasSize(2);
        assertThat(sayfa.maclar().get(0)).contains("1. tur", renk(1), "Bora", "Kazandı", "1 puan");

        var rakip = sayfa.rakibeGec("Bora");
        assertThat(rakip.ad()).isEqualTo("Bora");
        assertThat(rakip.maclar().get(0)).contains("1. tur", "Ada", "Kaybetti", "0 puan");
        assertThat(rakip.turnuvayaDon().ad()).isEqualTo(turnuvaAdi);
    }

    @Test
    @DisplayName("FR-20.2: Sonuçsuz maç ve BAY galibiyet sayılmaz, BAY'ın puanı kalır")
    void sonucsuzMacVeBaySayilmaz() {
        var sayfa = turnuvayiAc().oyuncuyaGir("Ada");
        assertThat(sayfa.maclar().get(1)).contains("2. tur", "Cem", "Bekleniyor").doesNotContain("puan");
        assertThat(sayfa.galibiyet()).isEqualTo("1");

        var bora = sayfa.rakibeGec("Bora");
        assertThat(bora.maclar().get(1)).contains("2. tur", "Rakip yok", "BAY", "1 puan");
        assertThat(bora.puan()).isEqualTo("1");
        assertThat(bora.galibiyet()).isEqualTo("0");
        assertThat(bora.yenilgi()).isEqualTo("1");
    }

    @Test
    @DisplayName("FR-20.3: Hakem sonuç girince açık sayfada sonuç, puan ve sayılar değişir")
    void sonucYenilemedenDegisir() {
        var sayfa = turnuvayiAc().oyuncuyaGir("Ada");
        assertThat(sayfa.beraberlik()).isEqualTo("0");

        sonucGir(adaninMaci(2), "BERABERE");

        sayfa.sonucBekle("Berabere");
        assertThat(sayfa.maclar().get(1)).contains("Cem", "0,5 puan");
        assertThat(sayfa.puan()).isEqualTo("1,5");
        assertThat(sayfa.beraberlik()).isEqualTo("1");
    }

    @Test
    @DisplayName("FR-20.4: Turnuvada oynamayan birinin adresi açıklama gösterir")
    void oynamayanKisininSayfasiYoktur() {
        turnuvayiAc();

        var sayfa = OyuncuSayfasi.adrestenAc(tarayici, adres, hazir.id(), hazir.basHakem().id());

        assertThat(sayfa.hata()).contains("Bu oyuncu bu turnuvada oynamıyor.");
        assertThat(sayfa.bilgiVarMi()).isFalse();
    }

    @Test
    @DisplayName("FR-20.5: Turnuvada olmayan oyuncu, adresi yazsa da sayfayı göremez")
    void maclariGoremeyenSayfayiDaGoremez() {
        var disaridan = kayitliOyuncu("Zeynep", 1500);
        GirisSayfasi.ac(tarayici, adres).girisYap(disaridan);

        var sayfa = OyuncuSayfasi.adrestenAc(tarayici, adres, hazir.id(), hazir.oyuncular().get(0).id());

        assertThat(sayfa.hata()).contains("yetkiniz");
        assertThat(sayfa.bilgiVarMi()).isFalse();
    }

    @Test
    @DisplayName("FR-20.8: Genel istatistik bütün turnuvaları toplar, sonuçlanmış maçı olmayana bunu söyler")
    void genelIstatistikButunTurnuvalariToplar() {
        String ikinciAd = benzersiz("Güz Açık");
        HazirTurnuva.kurulum(api).ad(ikinciAd).oyuncu(hesap(ada)).oyuncu("Deniz", 1500).baslat().sonucGir("BERABERE");

        var sayfa = turnuvayiAc().oyuncuyaGir("Ada");

        assertThat(sayfa.genelSonuclar()).isEqualTo("1 galibiyet 1 beraberlik 0 yenilgi");
        assertThat(sayfa.genelTurnuvalar()).hasSize(2);
        assertThat(sayfa.genelTurnuvalar().get(0)).contains(ikinciAd, "1 maç");
        assertThat(sayfa.genelTurnuvalar().get(1)).contains(turnuvaAdi, "1 maç");
        assertThat(sayfa.rakibeGec("Cem").macYokMesaji()).contains("Henüz oynanmış maçı yok.");
    }

    private TurnuvaSayfasi turnuvayiAc() {
        return GirisSayfasi.ac(tarayici, adres).girisYap(ada).turnuvayaGir(turnuvaAdi);
    }

    private JsonNode adaninMaci(int tur) {
        long id = hazir.oyuncular().get(0).id();
        for (var mac : hazir.maclar()) {
            boolean oynuyor = mac.get("beyazId").asLong() == id || mac.get("siyahId").asLong() == id;
            if (mac.get("turNo").asInt() == tur && oynuyor) return mac;
        }
        throw new AssertionError("Ada'nın " + tur + ". turda maçı yok");
    }

    private boolean adaBeyazMi(int tur) {
        return adaninMaci(tur).get("beyazId").asLong() == hazir.oyuncular().get(0).id();
    }

    private String renk(int tur) { return adaBeyazMi(tur) ? "Beyaz" : "Siyah"; }

    private void sonucGir(JsonNode mac, String sonuc) {
        api.basarili("PUT", "/maclar/" + mac.get("id") + "/sonuc", hazir.masaHakemi(), Map.of("sonuc", sonuc));
    }
}
