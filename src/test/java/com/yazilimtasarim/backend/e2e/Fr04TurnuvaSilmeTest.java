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
@DisplayName("FR-04 Turnuva silme ekranı")
class Fr04TurnuvaSilmeTest extends TarayiciTesti {

    @Test
    @DisplayName("FR-04.11: Organizatör önce vazgeçer, sonra onaylar; turnuva listeden kalkar")
    void onaylanincaSilinir() {
        var oya = kayitli("Oya", Role.ORGANIZATOR);
        String silinen = benzersiz("Yanlış Kupa");
        String kalan = benzersiz("Doğru Kupa");
        turnuvaAc(oya, silinen);
        turnuvaAc(oya, kalan);
        var turnuva = GirisSayfasi.ac(tarayici, adres).girisYap(oya).turnuvayaGir(silinen);

        assertThat(turnuva.silmektenVazgec()).contains(silinen, "geri alınamaz");
        assertThat(turnuva.ad()).isEqualTo(silinen);
        var liste = turnuva.sil();

        assertThat(liste.tarih(kalan)).isNotBlank();
        assertThat(liste.gorunenler()).contains(kalan).doesNotContain(silinen);
    }
}
