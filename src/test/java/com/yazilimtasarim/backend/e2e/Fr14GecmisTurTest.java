package com.yazilimtasarim.backend.e2e;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import com.yazilimtasarim.backend.destek.TarayiciTesti;
import com.yazilimtasarim.backend.e2e.sayfalar.GirisSayfasi;
import com.yazilimtasarim.backend.e2e.sayfalar.TurnuvaSayfasi;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

/** Üç oyunculu, ikinci turu süren turnuva. Sayfayı, sonuç girebilen tek kişi olan masa hakemi açar. */
@Tag("e2e")
@Tag("FR-14")
@DisplayName("FR-14 Geçmiş tur ekranı")
class Fr14GecmisTurTest extends TarayiciTesti {
    private HazirTurnuva hazir;
    private TurnuvaSayfasi sayfa;

    @BeforeEach
    void ikinciTurAcilir() {
        var mine = kayitli("Mine", Role.MASA_HAKEMI);
        String ad = benzersiz("Kış Kupası");
        // İlk turda Ada ile Bora oynar, son sıradaki Nil BAY geçer (FR-10.2).
        hazir = HazirTurnuva.kurulum(api).ad(ad).masaHakemi(hesap(mine))
                .oyuncu("Ada", 1800).oyuncu("Bora", 1700).oyuncu("Nil", 1400).baslat();
        hazir.sonucGir("BERABERE");
        api.basarili("POST", hazir.yol() + "/turlar", hazir.basHakem(), null);
        sayfa = GirisSayfasi.ac(tarayici, adres).girisYap(mine).turnuvayaGir(ad);
    }

    @Test
    @DisplayName("FR-14.7: Tur çizgisinde 1'e basılınca ilk turun sonuçları gelir, sonra son tura dönülür")
    void gecmisTurunSonuclariGorunur() {
        assertThat(sayfa.turBasligi()).isEqualTo("2. tur maçları");
        assertThat(sayfa.sonucGirilebilirMi()).isTrue();

        sayfa.turSec(1);
        assertThat(sayfa.sonuc("Ada")).isEqualTo("½ – ½");
        assertThat(sayfa.sonucGirilebilirMi()).isFalse();
        assertThat(sayfa.mac("Nil")).contains("BAY", "1 puan", "Rakip yok");

        sayfa.sonTuraDon();
        assertThat(sayfa.turBasligi()).isEqualTo("2. tur maçları");
        assertThat(sayfa.sonucGirilebilirMi()).isTrue();
    }

    @Test
    @DisplayName("FR-14.7: Geçmiş tur açıkken güncel turda sonuç girilir, puan değişir ama açık tur değişmez")
    void canliSonucAcikTuruDegistirmez() {
        sayfa.turSec(1);
        sayfa.puanBekle("Nil", "1");

        // Nil ilk turda BAY geçtiği için ikinci turda oynar. Beraberlik, rengi ne olursa olsun ona yarım puan verir.
        var mac = hazir.maclar().findParents("turNo").stream()
                .filter(m -> m.get("turNo").asInt() == 2 && m.get("sonuc").asText().equals("OYNANMADI")).findFirst().orElseThrow();
        api.basarili("PUT", "/maclar/" + mac.get("id") + "/sonuc", hazir.masaHakemi(), Map.of("sonuc", "BERABERE"));

        sayfa.puanBekle("Nil", "1,5");
        assertThat(sayfa.turBasligi()).isEqualTo("1. tur maçları");
    }
}
