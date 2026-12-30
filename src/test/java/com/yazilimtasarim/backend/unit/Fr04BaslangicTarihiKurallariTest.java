package com.yazilimtasarim.backend.unit;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.models.tournament.Pairing;
import com.yazilimtasarim.backend.app.models.tournament.Tournament;
import com.yazilimtasarim.backend.destek.TestVerisi;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY;

/** Bugün elle verilir, böylece test hangi gün çalışırsa çalışsın aynı sonucu verir. */
@Tag("unit")
@Tag("FR-04")
@Tag("FR-10")
@DisplayName("FR-04 Başlangıç tarihi kuralları")
class Fr04BaslangicTarihiKurallariTest {
    private static final LocalDate BUGUN = LocalDate.of(2027, 1, 3);

    private Tournament tarihli(LocalDate tarih) {
        return new Tournament.Builder(1L).details("Kış Kupası", "15+10").format(Pairing.HOLLANDA, 3)
                .startsOn(tarih, BUGUN).build();
    }

    @ParameterizedTest(name = "bugünden {0} gün sonra")
    @ValueSource(ints = {0, 1, 365})
    @DisplayName("FR-04.8: Bugün ve ileri tarih seçilebilir")
    void bugunVeIleriTarihSecilir(int gun) {
        assertThat(tarihli(BUGUN.plusDays(gun)).getStartsOn()).isEqualTo(BUGUN.plusDays(gun));
    }

    @Test
    @DisplayName("FR-04.9: Geçmiş tarih ve 5 yıldan uzak tarih reddedilir, sınırın kendisi kabul edilir")
    void sinirDisiTarihReddedilir() {
        reddedilir(() -> tarihli(BUGUN.minusDays(1)), UNPROCESSABLE_ENTITY);
        reddedilir(() -> tarihli(BUGUN.plusYears(5).plusDays(1)), UNPROCESSABLE_ENTITY);
        assertThat(tarihli(BUGUN.plusYears(5)).getStartsOn()).isEqualTo(BUGUN.plusYears(5));
    }

    @Test
    @DisplayName("FR-04.10: Günü geçmiş taslakta tarih aynı kalabilir, başka geçmiş tarih seçilemez")
    void gunuGecmisTaslakDuzenlenir() {
        var turnuva = tarihli(BUGUN);
        var ikiGunSonra = BUGUN.plusDays(2);

        turnuva.schedule(BUGUN, ikiGunSonra);

        assertThat(turnuva.getStartsOn()).isEqualTo(BUGUN);
        reddedilir(() -> turnuva.schedule(BUGUN.plusDays(1), ikiGunSonra), UNPROCESSABLE_ENTITY);
    }

    @Test
    @DisplayName("BR-03: Turnuva başlayınca tarih değişmez")
    void baslayincaTarihDegismez() {
        var turnuva = TestVerisi.hollanda(3);
        turnuva.startRound(1, 4);

        reddedilir(() -> turnuva.schedule(BUGUN, BUGUN), CONFLICT);
    }

    @Test
    @DisplayName("FR-10.11: Tur bir gün önce başlamaz, gününde ve sonrasında başlar")
    void gunuGelmedenBaslamaz() {
        var turnuva = tarihli(BUGUN);

        assertThatThrownBy(() -> turnuva.requireStartDay(BUGUN.minusDays(1)))
                .hasFieldOrPropertyWithValue("status", CONFLICT)
                .hasMessage("Turnuva 3 Ocak 2027 tarihinden önce başlatılamaz.");
        turnuva.requireStartDay(BUGUN);
        turnuva.requireStartDay(BUGUN.plusDays(1));
    }

    @Test
    @DisplayName("FR-10.11: Tarihsiz eski turnuva her gün başlar")
    void tarihsizTurnuvaBeklemez() {
        TestVerisi.hollanda(3).requireStartDay(BUGUN);
    }

    private void reddedilir(Runnable islem, HttpStatus kod) {
        assertThatThrownBy(islem::run).isInstanceOf(ApiException.class).hasFieldOrPropertyWithValue("status", kod);
    }
}
