package com.yazilimtasarim.backend.unit;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.models.tournament.TournamentStatus;
import com.yazilimtasarim.backend.destek.TestVerisi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.http.HttpStatus.CONFLICT;

@Tag("unit")
@Tag("FR-10")
@DisplayName("FR-10 Tur kuralları")
class Fr10TurKurallariTest {

    @ParameterizedTest(name = "{0} oyuncu")
    @ValueSource(ints = {0, 1})
    @DisplayName("FR-10.3: 2'den az oyuncuyla tur başlamaz")
    void azOyuncuylaBaslamaz(int oyuncuSayisi) {
        assertThatThrownBy(() -> TestVerisi.hollanda(4).startRound(1, oyuncuSayisi))
                .isInstanceOf(ApiException.class).hasFieldOrPropertyWithValue("status", CONFLICT);
    }

    @Test
    @DisplayName("FR-10.6: Hollanda sisteminde planlanan son turdan sonra tur açılmaz")
    void sonTurdanSonraAcilmaz() {
        var turnuva = TestVerisi.hollanda(2);
        turnuva.startRound(1, 4);
        turnuva.startRound(2, 4);

        assertThatThrownBy(() -> turnuva.startRound(3, 4))
                .isInstanceOf(ApiException.class).hasFieldOrPropertyWithValue("status", CONFLICT);
    }

    @Test
    @DisplayName("FR-10.7: Masa hakemi atanmadan tur başlamaz, turnuva taslak kalır")
    void masaHakemiOlmadanBaslamaz() {
        var turnuva = TestVerisi.hakemsizHollanda(4);

        assertThatThrownBy(() -> turnuva.startRound(1, 4))
                .isInstanceOf(ApiException.class).hasFieldOrPropertyWithValue("status", CONFLICT);
        assertThat(turnuva.getStatus()).isEqualTo(TournamentStatus.TASLAK);
    }

    @ParameterizedTest(name = "{0} oyuncu: {1} tur")
    @CsvSource({"2,1", "3,3", "4,3", "5,5"})
    @DisplayName("BR-08: Döner sistemde tur sayısı çift oyuncuda bir eksik, tekte oyuncu sayısı kadardır")
    void donerTurSayisiniHesaplar(int oyuncuSayisi, int beklenenTur) {
        var turnuva = TestVerisi.doner();

        turnuva.startRound(1, oyuncuSayisi);

        assertThat(turnuva.getRoundCount()).isEqualTo(beklenenTur);
    }
}
