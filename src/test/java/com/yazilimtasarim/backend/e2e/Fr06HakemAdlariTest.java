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
@Tag("FR-06")
@DisplayName("FR-06 Hakem adları")
class Fr06HakemAdlariTest extends TarayiciTesti {

    @Test
    @DisplayName("FR-06.11: Oyuncu, turnuvanın hakemlerini adlarıyla görür")
    void oyuncuHakemAdlariniGorur() {
        var ada = kayitliOyuncu("Ada");
        String ad = benzersiz("Kış Kupası");
        HazirTurnuva.kurulum(api).ad(ad).basHakem(hesap(kayitli("Baran", Role.BAS_HAKEM)))
                .masaHakemi(hesap(kayitli("Mine", Role.MASA_HAKEMI))).kur();

        var turnuva = GirisSayfasi.ac(tarayici, adres).girisYap(ada).turnuvayaGir(ad);

        assertThat(turnuva.basHakem()).contains("Baran");
        assertThat(turnuva.masaHakemi()).contains("Mine");
    }
}
