package com.yazilimtasarim.backend.unit;

import com.yazilimtasarim.backend.app.models.tournament.Pairing;
import com.yazilimtasarim.backend.app.models.tournament.Tournament;
import com.yazilimtasarim.backend.destek.TestVerisi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("unit")
@Tag("FR-07")
@DisplayName("FR-07 Elo sınırı")
class Fr07EloSiniriTest {

    @ParameterizedTest(name = "Elo {0}: uygun mu? {1}")
    @CsvSource({"1399,false", "1400,true", "1800,true", "1801,false"})
    @DisplayName("FR-07.2: 1400-1800 turnuvasında sınırlar dahildir, 1 dışı değildir")
    void sinirlarDahildir(int elo, boolean uygun) {
        var turnuva = new Tournament.Builder(1L).details("Kış Kupası", "15+10")
                .format(Pairing.HOLLANDA, 4).elo(1400, 1800).build();

        assertThat(turnuva.accepts(elo)).isEqualTo(uygun);
    }

    @Test
    @DisplayName("FR-07.2: Elo sınırı olmayan turnuva herkesi kabul eder")
    void sinirsizTurnuvaHerkesiKabulEder() {
        var turnuva = TestVerisi.hollanda(4);

        assertThat(turnuva.accepts(0)).isTrue();
        assertThat(turnuva.accepts(3000)).isTrue();
    }
}
