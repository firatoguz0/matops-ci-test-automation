package com.yazilimtasarim.backend.integration;

import com.yazilimtasarim.backend.destek.EntegrasyonTesti;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
@Tag("FR-12")
@DisplayName("FR-12 Sonucu geri alma")
class Fr12GeriAlmaTest extends EntegrasyonTesti {

    @Test
    @DisplayName("FR-12.2: Masa hakemi, baş hakemin düzeltmesini geri alamaz")
    void basHakemDuzeltmesiGeriAlinamaz() {
        var turnuva = HazirTurnuva.kurulum(api).oyuncu("Ada", 1600).oyuncu("Bora", 1500).baslat();
        turnuva.sonucGir("BEYAZ");
        var duzeltme = turnuva.sonucDuzelt(Map.of("sonuc", "SIYAH", "surum", 1));
        assertThat(duzeltme.kod()).isEqualTo(200);

        var yanit = api.gonder("POST", turnuva.ilkMacYolu() + "/geri-al", turnuva.masaHakemi(), null);

        assertThat(yanit.kod()).isEqualTo(409);
        assertThat(turnuva.ilkMac().get("sonuc").asText()).isEqualTo("SIYAH");
    }
}
