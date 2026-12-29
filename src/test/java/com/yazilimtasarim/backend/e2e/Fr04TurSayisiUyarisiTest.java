package com.yazilimtasarim.backend.e2e;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import com.yazilimtasarim.backend.destek.TarayiciTesti;
import com.yazilimtasarim.backend.e2e.sayfalar.GirisSayfasi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

/** HazirTurnuva 2 turludur. Uyarı, onaylı oyuncu sayısına göre çıkar. */
@Tag("e2e")
@Tag("FR-04")
@DisplayName("FR-04 Tur sayısı uyarısı")
class Fr04TurSayisiUyarisiTest extends TarayiciTesti {
    private final String ad = benzersiz("Kış Kupası");

    @Test
    @DisplayName("FR-04.7: 5 oyuncuya 2 tur az gelir, tur sayısı 3 yapılınca uyarı kalkar")
    void azTurdaUyarir() {
        var oya = kayitli("Oya", Role.ORGANIZATOR);
        HazirTurnuva.kurulum(api).ad(ad).organizator(hesap(oya)).oyuncu("Ada", 1900).oyuncu("Bora", 1800)
                .oyuncu("Cem", 1700).oyuncu("Deniz", 1600).oyuncu("Ece", 1500).kur();
        var turnuva = GirisSayfasi.ac(tarayici, adres).girisYap(oya).turnuvayaGir(ad);
        assertThat(turnuva.turUyarisi()).contains("5 oyuncu", "en az 3 tur");

        turnuva = turnuva.duzenle().hollanda(ad, "15+10", 3).kaydet();

        assertThat(turnuva.turUyarisiVarMi()).isFalse();
    }

    @Test
    @DisplayName("FR-04.7: 2 oyuncuyla 2 tur oynanamaz, organizatör uyarılır")
    void fazlaTurdaUyarir() {
        var oya = kayitli("Oya", Role.ORGANIZATOR);
        HazirTurnuva.kurulum(api).ad(ad).organizator(hesap(oya)).oyuncu("Ada", 1600).oyuncu("Bora", 1500).kur();

        var turnuva = GirisSayfasi.ac(tarayici, adres).girisYap(oya).turnuvayaGir(ad);

        assertThat(turnuva.turUyarisi()).contains("2 oyuncu", "en fazla 1 tur");
    }
}
