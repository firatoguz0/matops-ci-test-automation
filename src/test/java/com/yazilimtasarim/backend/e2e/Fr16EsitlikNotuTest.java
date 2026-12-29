package com.yazilimtasarim.backend.e2e;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import com.yazilimtasarim.backend.destek.TarayiciTesti;
import com.yazilimtasarim.backend.e2e.sayfalar.GirisSayfasi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("e2e")
@Tag("FR-16")
@DisplayName("FR-16 Birincilikte eşitlik")
class Fr16EsitlikNotuTest extends TarayiciTesti {

    @ParameterizedTest(name = "FR-16.5: Tek maç {0} bitince eşitlik notu görünür mü: {1}")
    @CsvSource({"BERABERE, true", "BEYAZ, false"})
    void esitlikteSiralamaninNedeniYazar(String sonuc, boolean notVar) {
        var oya = kayitli("Oya", Role.ORGANIZATOR);
        String ad = benzersiz("Kış Kupası");
        var hazir = HazirTurnuva.kurulum(api).ad(ad).organizator(hesap(oya))
                .oyuncu("Ada", 1600).oyuncu("Bora", 1500).baslat();
        hazir.sonucGir(sonuc);
        api.basarili("POST", hazir.yol() + "/bitir", hazir.basHakem(), null);

        var turnuva = GirisSayfasi.ac(tarayici, adres).girisYap(oya).turnuvayaGir(ad);

        assertThat(turnuva.durum()).isEqualTo("Bitti");
        assertThat(turnuva.esitlikNotuVarMi()).isEqualTo(notVar);
    }
}
