package com.yazilimtasarim.backend.integration;

import com.yazilimtasarim.backend.destek.EntegrasyonTesti;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
@Tag("FR-14")
@DisplayName("FR-14 Oyuncu ne zaman görür?")
class Fr14PuanGorunurluguTest extends EntegrasyonTesti {

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"/durum", "/maclar"})
    @DisplayName("FR-14.6: Oyuncu puan durumunu ve maç listesini ilk tur başlayınca görür, önce 403 alır")
    void ilkTurBaslayincaGorur(String liste) {
        var turnuva = HazirTurnuva.kurulum(api).oyuncu("Ada", 1600).oyuncu("Bora", 1500).kur();
        var ada = turnuva.oyuncular().get(0);

        var turdanOnce = api.gonder("GET", turnuva.yol() + liste, ada, null);
        turnuva.turBaslat();
        var turdanSonra = api.gonder("GET", turnuva.yol() + liste, ada, null);

        assertThat(turdanOnce.kod()).isEqualTo(403);
        assertThat(turdanSonra.kod()).isEqualTo(200);
    }
}
