package com.yazilimtasarim.backend.integration;

import com.yazilimtasarim.backend.destek.EntegrasyonTesti;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
@Tag("FR-11")
@DisplayName("FR-11 Maç sonucu girme")
class Fr11SonucGirmeTest extends EntegrasyonTesti {

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"BAY", "OYNANMADI"})
    @DisplayName("FR-11.7: BAY veya OYNANMADI sonuç olarak girilemez, maç değişmez")
    void macSonucuOlmayanDegerReddedilir(String gecersizSonuc) {
        var turnuva = HazirTurnuva.kurulum(api).oyuncu("Ada", 1600).oyuncu("Bora", 1500).baslat();
        var once = turnuva.ilkMac();

        var yanit = turnuva.sonucGir(gecersizSonuc);

        assertThat(yanit.kod()).isEqualTo(422);
        assertThat(turnuva.ilkMac()).isEqualTo(once);
    }
}
