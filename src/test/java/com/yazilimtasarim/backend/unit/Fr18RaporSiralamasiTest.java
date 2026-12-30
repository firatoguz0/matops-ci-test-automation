package com.yazilimtasarim.backend.unit;

import com.yazilimtasarim.backend.app.http.resources.round.StandingResource;
import com.yazilimtasarim.backend.app.http.resources.tournament.TournamentResource;
import com.yazilimtasarim.backend.app.models.match.Match;
import com.yazilimtasarim.backend.app.models.match.Outcome;
import com.yazilimtasarim.backend.app.models.tournament.Pairing;
import com.yazilimtasarim.backend.app.models.tournament.TournamentStatus;
import com.yazilimtasarim.backend.app.services.report.CsvReportCreator;
import com.yazilimtasarim.backend.app.services.report.ReportData;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("unit")
@Tag("FR-18")
@DisplayName("FR-18 Rapor sıralaması")
class Fr18RaporSiralamasiTest {

    @Test
    @DisplayName("FR-18.1: Raporda oyuncular puan durumundaki sırayla yazılır")
    void siralamaKorunur() throws Exception {
        // Puan durumu: Şule ikinci sıradan başladı ama kazandı, Çağrı altına düştü.
        var turnuva = new TournamentResource(1L, 2L, "Kış Kupası", "15+10", Pairing.HOLLANDA, 1,
                null, null, TournamentStatus.BITTI, 3L, Set.of(4L), null);
        var puanDurumu = List.of(new StandingResource(20, "Şule", 1700, 2, 1.0),
                new StandingResource(10, "Çağrı", 1800, 1, 0.0));
        var maclar = List.of(new Match(1, 1, 1, 1, 10, 20L, Outcome.SIYAH, 1));

        byte[] csv = new CsvReportCreator().generate(new ReportData(turnuva, puanDurumu, maclar)).bytes();

        assertThat(new String(csv, StandardCharsets.UTF_8)).containsSubsequence(
                "\"1\",\"Şule\",\"1700\",\"2\",\"1.0\"",
                "\"2\",\"Çağrı\",\"1800\",\"1\",\"0.0\"");
    }
}
