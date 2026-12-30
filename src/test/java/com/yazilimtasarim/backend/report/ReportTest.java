package com.yazilimtasarim.backend.report;

import com.yazilimtasarim.backend.app.http.resources.round.StandingResource;
import com.yazilimtasarim.backend.app.http.resources.tournament.TournamentResource;
import com.yazilimtasarim.backend.app.models.match.*;
import com.yazilimtasarim.backend.app.models.tournament.*;
import com.yazilimtasarim.backend.app.services.report.*;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("unit")
class ReportTest {
    @Test
    void multiplePagesByesAndCsvQuoting() throws Exception {
        var tournament = new TournamentResource(1L,2L,"Şehir, \"A\"","3+2", Pairing.DONER,
                101,null,null,TournamentStatus.BITTI,3L,Set.of(4L),null);
        var players = new ArrayList<StandingResource>();
        var games = new ArrayList<Match>();
        for (int i=1; i<=101; i++) {
            players.add(new StandingResource(i, i==1 ? "=Deneme" : "Oyuncu "+i, 1500, i, 0.5));
            if (i%2==0) games.add(new Match(i,1,1,i/2,i-1,(long)i,Outcome.BERABERE,1));
        }
        games.add(new Match(102,1,1,51,101,null,Outcome.BAY,0));
        var data = new ReportData(tournament, players, games);
        try (var pdf = Loader.loadPDF(new PdfReportCreator().generate(data).bytes())) {
            assertThat(pdf.getNumberOfPages()).isGreaterThan(2);
            String text = new PDFTextStripper().getText(pdf);
            assertThat(text).contains("Oyuncu 101 (#101)", "BAY", "½-½", "Sayfa "+pdf.getNumberOfPages());
        }
        var csv = new String(new CsvReportCreator().generate(data).bytes(), StandardCharsets.UTF_8);
        assertThat(csv).contains("\"Şehir, \"\"A\"\"\"", "\"'=Deneme\"", "½-½", "BAY");
    }
}
