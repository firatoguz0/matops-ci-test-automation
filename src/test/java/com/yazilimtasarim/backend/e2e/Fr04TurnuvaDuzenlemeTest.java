package com.yazilimtasarim.backend.e2e;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.TarayiciTesti;
import com.yazilimtasarim.backend.e2e.sayfalar.GirisSayfasi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("e2e")
@Tag("FR-04")
@DisplayName("FR-04 Turnuva düzenleme")
class Fr04TurnuvaDuzenlemeTest extends TarayiciTesti {

    @Test
    @DisplayName("FR-04.6: Organizatörün değiştirdiği ayarlar detayda görünür")
    void degisenAyarDetaydaGorunur() {
        var oya = kayitli("Oya", Role.ORGANIZATOR);
        String eskiAd = benzersiz("Kış Kupası");
        String yeniAd = benzersiz("Bahar Kupası");
        turnuvaAc(oya, eskiAd);
        var turnuva = GirisSayfasi.ac(tarayici, adres).girisYap(oya).turnuvayaGir(eskiAd);

        turnuva = turnuva.duzenle().hollanda(yeniAd, "90+30", 5).kaydet();

        assertThat(turnuva.ad()).isEqualTo(yeniAd);
        assertThat(turnuva.tempo()).isEqualTo("90+30");
        assertThat(turnuva.turSayisi()).isEqualTo("5");
    }
}
