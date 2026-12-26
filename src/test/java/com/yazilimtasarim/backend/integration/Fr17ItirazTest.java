package com.yazilimtasarim.backend.integration;

import com.yazilimtasarim.backend.destek.EntegrasyonTesti;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
@Tag("FR-17")
@DisplayName("FR-17 İtiraz")
class Fr17ItirazTest extends EntegrasyonTesti {
    private static final Map<String, String> ITIRAZ = Map.of("aciklama", "Saat durdu");

    @Test
    @DisplayName("FR-17.1: Masa hakeminin açtığı itiraz ACIK durumundadır")
    void yeniItirazAciktir() {
        var turnuva = HazirTurnuva.kurulum(api).oyuncu("Ada", 1600).oyuncu("Bora", 1500).baslat();

        var yanit = api.gonder("POST", turnuva.ilkMacYolu() + "/itirazlar", turnuva.masaHakemi(), ITIRAZ);

        assertThat(yanit.kod()).isEqualTo(201);
        assertThat(yanit.govde().get("durum").asText()).isEqualTo("ACIK");
    }

    @Test
    @DisplayName("BR-10: İtiraz kararı maç sonucunu değiştirmez")
    void kararSonucuDegistirmez() {
        var turnuva = HazirTurnuva.kurulum(api).oyuncu("Ada", 1600).oyuncu("Bora", 1500).baslat();
        turnuva.sonucGir("BEYAZ");
        var once = turnuva.ilkMac();
        var itiraz = api.basarili("POST", turnuva.ilkMacYolu() + "/itirazlar", turnuva.masaHakemi(), ITIRAZ);

        var karar = api.gonder("PUT", "/itirazlar/" + itiraz.get("id") + "/karar", turnuva.masaHakemi(),
                Map.of("karar", "Siyah haklı"));

        assertThat(karar.govde().get("durum").asText()).isEqualTo("COZULDU");
        assertThat(turnuva.ilkMac()).isEqualTo(once);
    }
}
