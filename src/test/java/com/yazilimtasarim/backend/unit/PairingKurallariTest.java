package com.yazilimtasarim.backend.unit;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.http.resources.round.StandingResource;
import com.yazilimtasarim.backend.app.http.resources.tournament.TournamentResource;
import com.yazilimtasarim.backend.app.models.match.Match;
import com.yazilimtasarim.backend.app.models.match.Outcome;
import com.yazilimtasarim.backend.app.models.tournament.Pairing;
import com.yazilimtasarim.backend.app.models.tournament.Tournament;
import com.yazilimtasarim.backend.app.models.tournament.TournamentStatus;
import com.yazilimtasarim.backend.app.services.report.CsvReportCreator;
import com.yazilimtasarim.backend.app.services.report.ReportData;
import com.yazilimtasarim.backend.destek.TestVerisi;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Eşleştirme yöntemine göre değişen kurallar. Kuralların kodda nerede durduğuna bakmaz, yalnız sonucu dener. */
@Tag("unit")
@Tag("FR-04")
@Tag("FR-10")
@Tag("FR-18")
@DisplayName("Eşleştirme yöntemine bağlı kurallar")
class PairingKurallariTest {

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource({"HOLLANDA,Temel Hollanda", "DONER,Döner sistem"})
    @DisplayName("FR-18.1: Raporda yöntemin görünen adı yazar")
    void raporYontemAdiniYazar(Pairing yontem, String gorunenAd) throws Exception {
        var turnuva = new TournamentResource(1L, 2L, "Kış Kupası", "15+10", yontem, 1,
                null, null, TournamentStatus.BITTI, 3L, Set.of(4L), null);
        var puanDurumu = List.of(new StandingResource(10, "Ada", 1800, 1, 1.0),
                new StandingResource(20, "Bora", 1700, 2, 0.0));
        var maclar = List.of(new Match(1, 1, 1, 1, 10, 20L, Outcome.BEYAZ, 1));

        byte[] csv = new CsvReportCreator().generate(new ReportData(turnuva, puanDurumu, maclar)).bytes();

        assertThat(new String(csv, StandardCharsets.UTF_8))
                .contains("\"Kış Kupası\",\"15+10\",\"" + gorunenAd + "\",\"1\",\"1\"");
    }

    @ParameterizedTest(name = "{0}, tur sayısı {1}")
    @CsvSource({"HOLLANDA,", "DONER,3"})
    @DisplayName("FR-04.3: Yönteme uymayan tur sayısı iki yöntemde de aynı mesajla reddedilir")
    void uymayanTurSayisiAyniMesajiVerir(Pairing yontem, Integer turSayisi) {
        var kurulum = new Tournament.Builder(1L).details("Kış Kupası", "15+10").format(yontem, turSayisi);

        assertThatThrownBy(kurulum::build).isInstanceOf(ApiException.class)
                .hasMessage("Hollanda için turSayisi zorunludur. Döner sistemde otomatik hesaplanır.");
    }

    @ParameterizedTest(name = "{0} oyuncu")
    @ValueSource(ints = {2, 5, 8})
    @DisplayName("BR-08: Hollanda sisteminde tur sayısı oyuncu sayısından etkilenmez")
    void hollandaPlanlananTuruKorur(int oyuncuSayisi) {
        var turnuva = TestVerisi.hollanda(4);

        turnuva.startRound(1, oyuncuSayisi);

        assertThat(turnuva.getRoundCount()).isEqualTo(4);
    }

    @Test
    @DisplayName("BR-08: Döner sistemde tur sayısı ilk tur başlayana kadar boştur")
    void donerTurSayisiBastaBostur() {
        assertThat(TestVerisi.doner().getRoundCount()).isNull();
    }
}
