package com.yazilimtasarim.backend.app.services.report;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.http.resources.tournament.TournamentResource;
import com.yazilimtasarim.backend.app.models.auth.User;
import com.yazilimtasarim.backend.app.models.tournament.TournamentStatus;
import com.yazilimtasarim.backend.app.repositories.match.MatchRepository;
import com.yazilimtasarim.backend.app.repositories.tournament.TournamentRepository;
import com.yazilimtasarim.backend.app.services.round.RoundService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.IOException;
import java.util.Locale;

@Service
public class ReportService {
    private final TournamentRepository tournaments;
    private final RoundService rounds;
    private final MatchRepository matches;

    public ReportService(TournamentRepository tournaments, RoundService rounds, MatchRepository matches) {
        this.tournaments = tournaments;
        this.rounds = rounds;
        this.matches = matches;
    }

    @Transactional(readOnly = true)
    public ReportCreator.File download(User user, long id, String format) throws IOException {
        var tournament = tournaments.findOrFail(id);
        tournament.requireOwner(user);
        if (tournament.getStatus() != TournamentStatus.BITTI) {
            throw ApiException.conflict("Sonuç raporu için turnuvayı bitirin.");
        }
        ReportCreator creator = switch (format.toLowerCase(Locale.ROOT)) {
            case "pdf" -> new PdfReportCreator();
            case "csv" -> new CsvReportCreator();
            default -> throw ApiException.invalid("Rapor formatı pdf veya csv olmalı.");
        };
        return creator.generate(new ReportData(TournamentResource.from(tournament),
                rounds.standings(tournament).puanDurumu(), matches.list(id)));
    }
}
