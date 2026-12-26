package com.yazilimtasarim.backend.unit;

import com.yazilimtasarim.backend.app.models.match.Match;
import com.yazilimtasarim.backend.app.models.match.Outcome;
import com.yazilimtasarim.backend.app.services.pairing.History;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("unit")
@Tag("FR-14")
@DisplayName("FR-14 Puan hesabı")
class Fr14PuanHesabiTest {
    private static final long BEYAZ = 1;
    private static final long SIYAH = 2;

    /** Tek maçlık turnuvada oyuncunun puanı. History puanı yarım puan birimiyle tutar, ikiye bölünür. */
    private double puan(long oyuncu, Long rakip, Outcome sonuc) {
        var gecmis = new History(List.of(new Match(1, 1, 1, 1, BEYAZ, rakip, sonuc, 1)));
        return gecmis.points(oyuncu) / 2.0;
    }

    @ParameterizedTest(name = "{0}: beyaz {1}, siyah {2}")
    @CsvSource({"BEYAZ,1.0,0.0", "SIYAH,0.0,1.0", "BERABERE,0.5,0.5", "OYNANMADI,0.0,0.0"})
    @DisplayName("FR-14.1: Galibiyet 1, beraberlik 0,5, yenilgi 0 puandır")
    void macSonucuPuanaCevrilir(Outcome sonuc, double beyazPuani, double siyahPuani) {
        assertThat(puan(BEYAZ, SIYAH, sonuc)).isEqualTo(beyazPuani);
        assertThat(puan(SIYAH, SIYAH, sonuc)).isEqualTo(siyahPuani);
    }

    @Test
    @DisplayName("FR-14.1: BAY geçen oyuncu 1 puan alır")
    void bayBirPuandir() {
        assertThat(puan(BEYAZ, null, Outcome.BAY)).isEqualTo(1.0);
    }
}
