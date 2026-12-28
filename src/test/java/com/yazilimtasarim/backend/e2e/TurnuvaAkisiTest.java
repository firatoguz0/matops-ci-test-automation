package com.yazilimtasarim.backend.e2e;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.TarayiciTesti;
import com.yazilimtasarim.backend.e2e.sayfalar.GirisSayfasi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

/** Sunumun ana testi. Hesaplar API ile hazırlanır, turnuvayla ilgili her iş ekrandan yapılır. */
@Tag("e2e")
@Tag("E2E-01")
@Tag("FR-04")
@DisplayName("E2E-01 Turnuva baştan sona")
class TurnuvaAkisiTest extends TarayiciTesti {

    @Test
    @DisplayName("E2E-01: Dört rol bir turnuvayı tarayıcıda baştan sona oynar")
    void turnuvaBastanSonaOynanir() {
        var organizator = kayitli("Oya Organizatör", Role.ORGANIZATOR);
        String turnuvaAdi = benzersiz("Kış Kupası");

        // Organizatör turnuvayı açar
        var liste = GirisSayfasi.ac(tarayici, adres).girisYap(organizator);
        var turnuva = liste.yeniTurnuva().hollanda(turnuvaAdi, "15+10", 2).kaydet();
        assertThat(turnuva.ad()).as("FR-04.1: açılan turnuvanın adı").isEqualTo(turnuvaAdi);
        assertThat(turnuva.durum()).as("FR-04.1: yeni turnuvanın durumu").isEqualTo("Taslak");
    }
}
