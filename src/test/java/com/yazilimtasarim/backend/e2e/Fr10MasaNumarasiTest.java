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
@Tag("FR-10")
@DisplayName("FR-10 Maçların masa numarası")
class Fr10MasaNumarasiTest extends TarayiciTesti {

    @Test
    @DisplayName("FR-10.9: Masa hakemi her maçın masa numarasını görür, BAY geçilen maçta numara yazmaz")
    void masaHakemiMasaNumaralariniGorur() {
        var mine = kayitli("Mine", Role.MASA_HAKEMI);
        String ad = benzersiz("Kış Kupası");
        HazirTurnuva.kurulum(api).ad(ad).masaHakemi(hesap(mine)).oyuncu("Ada", 1800).oyuncu("Bora", 1700)
                .oyuncu("Işık", 1600).oyuncu("Mert", 1500).oyuncu("Nil", 1400).baslat();

        var turnuva = GirisSayfasi.ac(tarayici, adres).girisYap(mine).turnuvayaGir(ad);

        // 1–3, 2–4 eşleşir, sonuncu BAY geçer (FR-10.2, BR-05).
        assertThat(turnuva.masa("Ada")).isEqualTo("Masa 1");
        assertThat(turnuva.masa("Mert")).isEqualTo("Masa 2");
        assertThat(turnuva.sonuc("Nil")).isEqualTo("1 puan");
        assertThat(turnuva.masalar()).containsExactly("Masa 1", "Masa 2");
    }
}
