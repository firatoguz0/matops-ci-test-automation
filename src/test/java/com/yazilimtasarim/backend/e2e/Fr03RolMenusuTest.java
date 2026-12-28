package com.yazilimtasarim.backend.e2e;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.TarayiciTesti;
import com.yazilimtasarim.backend.e2e.sayfalar.GirisSayfasi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("e2e")
@Tag("FR-03")
@DisplayName("FR-03 Role göre menü")
class Fr03RolMenusuTest extends TarayiciTesti {

    @Test
    @DisplayName("FR-03.1: Oyuncu \"Turnuva oluştur\" düğmesini görmez")
    void oyuncuOlusturGormez() {
        var liste = GirisSayfasi.ac(tarayici, adres).girisYap(kayitliOyuncu("Ada"));

        assertThat(liste.olusturVarMi()).isFalse();
    }

    // Bu test olmasa üstteki, düğme hiç kimseye görünmezken de geçerdi.
    @Test
    @DisplayName("FR-03.1: Organizatör \"Turnuva oluştur\" düğmesini görür")
    void organizatorOlusturGorur() {
        var liste = GirisSayfasi.ac(tarayici, adres).girisYap(kayitli("Oya", Role.ORGANIZATOR));

        assertThat(liste.olusturVarMi()).isTrue();
    }
}
