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
@Tag("FR-16")
@DisplayName("FR-16 Turnuvayı bitirme ekranı")
class Fr16BitirmeTest extends TarayiciTesti {

    @Test
    @DisplayName("FR-16.4: Baş hakem bitirmekten vazgeçerse turnuva devam eder")
    void vazgecinceDevamEder() {
        var baran = kayitli("Baran", Role.BAS_HAKEM);
        String ad = benzersiz("Kış Kupası");
        HazirTurnuva.kurulum(api).ad(ad).basHakem(hesap(baran)).oyuncu("Ada", 1600).oyuncu("Bora", 1500)
                .baslat().sonucGir("BEYAZ");
        var turnuva = GirisSayfasi.ac(tarayici, adres).girisYap(baran).turnuvayaGir(ad);

        String uyari = turnuva.bitirmektenVazgec();

        assertThat(uyari).contains("Oynanan tur: 1 / 2");
        tarayici.navigate().refresh();
        assertThat(turnuva.acilmasiniBekle().durum()).isEqualTo("Devam ediyor");
    }
}
