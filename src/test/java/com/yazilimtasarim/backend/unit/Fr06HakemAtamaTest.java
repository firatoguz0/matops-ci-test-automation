package com.yazilimtasarim.backend.unit;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.app.models.tournament.Tournament;
import com.yazilimtasarim.backend.destek.TestVerisi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY;

@Tag("unit")
@Tag("FR-06")
@DisplayName("FR-06 Hakem atama")
class Fr06HakemAtamaTest {
    private final Tournament turnuva = TestVerisi.hakemsizHollanda(4);

    @Test
    @DisplayName("FR-06.3: İkinci baş hakem atanamaz, ilk atanan kalır")
    void ikinciBasHakemReddedilir() {
        turnuva.assign(TestVerisi.kullanici(10, Role.BAS_HAKEM));

        assertThatThrownBy(() -> turnuva.assign(TestVerisi.kullanici(11, Role.BAS_HAKEM)))
                .isInstanceOf(ApiException.class).hasFieldOrPropertyWithValue("status", CONFLICT);
        assertThat(turnuva.getChiefId()).isEqualTo(10);
    }

    @Test
    @DisplayName("FR-06.3: Aynı masa hakemi ikinci kez atanamaz")
    void ayniMasaHakemiReddedilir() {
        turnuva.assign(TestVerisi.kullanici(20, Role.MASA_HAKEMI));

        assertThatThrownBy(() -> turnuva.assign(TestVerisi.kullanici(20, Role.MASA_HAKEMI)))
                .isInstanceOf(ApiException.class).hasFieldOrPropertyWithValue("status", CONFLICT);
    }

    @Test
    @DisplayName("BR-04: Birden çok masa hakemi atanabilir")
    void farkliMasaHakemleriAtanir() {
        turnuva.assign(TestVerisi.kullanici(20, Role.MASA_HAKEMI));
        turnuva.assign(TestVerisi.kullanici(21, Role.MASA_HAKEMI));

        assertThat(turnuva.getArbiterIds()).containsExactlyInAnyOrder(20L, 21L);
    }

    @Test
    @DisplayName("FR-06.4: Hakem olmayan biri atanamaz")
    void oyuncuHakemAtanamaz() {
        assertThatThrownBy(() -> turnuva.assign(TestVerisi.kullanici(30, Role.OYUNCU)))
                .isInstanceOf(ApiException.class).hasFieldOrPropertyWithValue("status", UNPROCESSABLE_ENTITY);
    }
}
