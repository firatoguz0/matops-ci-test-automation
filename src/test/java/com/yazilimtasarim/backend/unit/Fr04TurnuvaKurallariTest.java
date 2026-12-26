package com.yazilimtasarim.backend.unit;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.models.tournament.Pairing;
import com.yazilimtasarim.backend.app.models.tournament.Tournament;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY;

@Tag("unit")
@Tag("FR-04")
@DisplayName("FR-04 Turnuva kuralları")
class Fr04TurnuvaKurallariTest {

    private Tournament turnuva(Pairing sistem, Integer turSayisi, Integer enDusukElo, Integer enYuksekElo) {
        return new Tournament.Builder(1L).details("Kış Kupası", "15+10")
                .format(sistem, turSayisi).elo(enDusukElo, enYuksekElo).build();
    }

    @Test
    @DisplayName("FR-04.2: En düşük Elo en yüksekten büyükse reddedilir")
    void tersEloAraligiReddedilir() {
        assertThatThrownBy(() -> turnuva(Pairing.HOLLANDA, 4, 1801, 1800))
                .isInstanceOf(ApiException.class).hasFieldOrPropertyWithValue("status", UNPROCESSABLE_ENTITY);
    }

    @Test
    @DisplayName("FR-04.2: En düşük ve en yüksek Elo eşit olabilir")
    void esitEloSinirlariKabulEdilir() {
        assertThat(turnuva(Pairing.HOLLANDA, 4, 1800, 1800).accepts(1800)).isTrue();
    }

    @Test
    @DisplayName("FR-04.3: Hollanda sisteminde tur sayısı zorunludur")
    void hollandaTurSayisiIster() {
        assertThatThrownBy(() -> turnuva(Pairing.HOLLANDA, null, null, null))
                .isInstanceOf(ApiException.class).hasFieldOrPropertyWithValue("status", UNPROCESSABLE_ENTITY);
    }

    @Test
    @DisplayName("FR-04.3: Döner sistemde tur sayısı gönderilemez")
    void donerTurSayisiKabulEtmez() {
        assertThatThrownBy(() -> turnuva(Pairing.DONER, 3, null, null))
                .isInstanceOf(ApiException.class).hasFieldOrPropertyWithValue("status", UNPROCESSABLE_ENTITY);
    }
}
