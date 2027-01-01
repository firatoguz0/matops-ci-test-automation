package com.yazilimtasarim.backend.unit;

import com.yazilimtasarim.backend.app.models.match.Match;
import com.yazilimtasarim.backend.app.models.match.Outcome;
import com.yazilimtasarim.backend.app.models.match.PlayerStats;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("unit")
@Tag("FR-20")
@DisplayName("FR-20 İstatistik hesabı")
class Fr20IstatistikHesabiTest {
    private static final long BEYAZ = 1;
    private static final long SIYAH = 2;

    private static Match mac(Long rakip, Outcome sonuc) { return new Match(1, 1, 1, 1, BEYAZ, rakip, sonuc, 1); }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"BEYAZ,1,0,0,0,0,1", "SIYAH,0,0,1,1,0,0", "BERABERE,0,1,0,0,1,0", "OYNANMADI,0,0,0,0,0,0"})
    @DisplayName("FR-20.6: Sonuç iki oyuncu için de doğru sayılır, sonuçsuz maç sayılmaz")
    void sonucIkiOyuncuyaDaSayilir(Outcome sonuc, int beyazG, int beyazB, int beyazY, int siyahG, int siyahB, int siyahY) {
        var maclar = List.of(mac(SIYAH, sonuc));

        assertThat(PlayerStats.of(BEYAZ, maclar)).isEqualTo(new PlayerStats(beyazG, beyazB, beyazY));
        assertThat(PlayerStats.of(SIYAH, maclar)).isEqualTo(new PlayerStats(siyahG, siyahB, siyahY));
    }

    @Test
    @DisplayName("FR-20.6: BAY galibiyet sayılmaz")
    void baySayilmaz() {
        assertThat(PlayerStats.of(BEYAZ, List.of(mac(null, Outcome.BAY)))).isEqualTo(new PlayerStats(0, 0, 0));
    }
}
