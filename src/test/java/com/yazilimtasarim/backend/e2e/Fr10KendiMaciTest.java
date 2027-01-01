package com.yazilimtasarim.backend.e2e;

import com.yazilimtasarim.backend.destek.HazirTurnuva;
import com.yazilimtasarim.backend.destek.TarayiciTesti;
import com.yazilimtasarim.backend.e2e.sayfalar.GirisSayfasi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("e2e")
@Tag("FR-10")
@DisplayName("FR-10 Oyuncunun kendi maçı")
class Fr10KendiMaciTest extends TarayiciTesti {
    @Test
    @DisplayName("FR-10.12: Oyuncunun maçı listenin başında ve işaretlidir, BAY geçen oyuncuda da öyledir")
    void kendiMaciBastaVeIsaretlidir() {
        var bora = kayitliOyuncu("Bora", 1700);
        var ece = kayitliOyuncu("Ece", 1400);
        // İlk tur: Masa 1 Ada–Cem, Masa 2 Bora–Deniz, Ece BAY.
        String ad = benzersiz("Kış Kupası");
        HazirTurnuva.kurulum(api).ad(ad).oyuncu("Ada", 1800).oyuncu(hesap(bora)).oyuncu("Cem", 1600)
                .oyuncu("Deniz", 1500).oyuncu(hesap(ece)).baslat();

        var turnuva = GirisSayfasi.ac(tarayici, adres).girisYap(bora).turnuvayaGir(ad);
        assertThat(turnuva.maclar()).hasSize(3);
        assertThat(turnuva.maclar().get(0)).contains("Masa 2", "Sizin maçınız", "Bora", "Deniz");
        assertThat(turnuva.maclar().get(1)).contains("Masa 1").doesNotContain("Sizin maçınız");
        assertThat(turnuva.maclar().get(2)).contains("BAY").doesNotContain("Sizin maçınız");

        turnuva = turnuva.cikisYap().girisYap(ece).turnuvayaGir(ad);
        assertThat(turnuva.maclar().get(0)).contains("Sizin maçınız", "Ece", "BAY").doesNotContain("Masa");
    }
}
