package com.yazilimtasarim.backend.e2e;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import com.yazilimtasarim.backend.destek.TarayiciTesti;
import com.yazilimtasarim.backend.e2e.sayfalar.GirisSayfasi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("e2e")
@Tag("FR-12")
@DisplayName("FR-12 Sonucu geri alma ekranı")
class Fr12GeriAlmaTest extends TarayiciTesti {

    @Test
    @DisplayName("FR-12.1: Masa hakemi yanlış girdiği sonucu geri alır, puan da geri düşer")
    void yanlisSonucGeriAlinir() {
        var mine = kayitli("Mine", Role.MASA_HAKEMI);
        String ad = benzersiz("Kış Kupası");
        HazirTurnuva.kurulum(api).ad(ad).masaHakemi(hesap(mine)).oyuncu("Ada", 1600).oyuncu("Bora", 1500).baslat();
        var turnuva = GirisSayfasi.ac(tarayici, adres).girisYap(mine).turnuvayaGir(ad);
        turnuva.kazandir("Ada");
        assertThat(turnuva.puan("Ada")).isEqualTo("1");

        turnuva.sonucuGeriAl("Ada");

        assertThat(turnuva.sonuc("Ada")).isEqualTo("Bekleniyor");
        assertThat(turnuva.puan("Ada")).isEqualTo("0");
    }
}
