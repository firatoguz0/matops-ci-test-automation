package com.yazilimtasarim.backend.integration;

import com.yazilimtasarim.backend.destek.EntegrasyonTesti;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
@Tag("FR-13")
@DisplayName("FR-13 Baş hakem düzeltmesi")
class Fr13DuzeltmeTest extends EntegrasyonTesti {

    @Test
    @DisplayName("FR-13.2: Sürüm göndermeden düzeltme yapılamaz, sonuç değişmez")
    void surumsuzDuzeltmeReddedilir() {
        var turnuva = HazirTurnuva.kurulum(api).oyuncu("Ada", 1600).oyuncu("Bora", 1500).baslat();
        turnuva.sonucGir("BEYAZ");

        var yanit = turnuva.sonucDuzelt(Map.of("sonuc", "SIYAH"));

        assertThat(yanit.kod()).isEqualTo(422);
        assertThat(turnuva.ilkMac().get("sonuc").asText()).isEqualTo("BEYAZ");
    }

    @Test
    @DisplayName("FR-13.3: Sonucu girilmemiş maç düzeltilemez")
    void sonucsuzMacDuzeltilemez() {
        var turnuva = HazirTurnuva.kurulum(api).oyuncu("Ada", 1600).oyuncu("Bora", 1500).baslat();

        var yanit = turnuva.sonucDuzelt(Map.of("sonuc", "SIYAH", "surum", 0));

        assertThat(yanit.kod()).isEqualTo(409);
        assertThat(turnuva.ilkMac().get("sonuc").asText()).isEqualTo("OYNANMADI");
    }
}
