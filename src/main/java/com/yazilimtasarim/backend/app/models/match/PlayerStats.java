package com.yazilimtasarim.backend.app.models.match;

import java.util.List;

/** Bir oyuncunun sonuçlanmış maçlarının sayısı. Sonuçsuz maç ve BAY sayılmaz (FR-20.6). */
public record PlayerStats(int wins, int draws, int losses) {
    public static PlayerStats of(long playerId, List<Match> matches) {
        int wins = 0, draws = 0, losses = 0;
        for (Match m : matches) {
            if (!m.outcome().playable()) continue;
            if (m.outcome() == Outcome.BERABERE) draws++;
            else if ((m.outcome() == Outcome.BEYAZ) == (m.white() == playerId)) wins++;
            else losses++;
        }
        return new PlayerStats(wins, draws, losses);
    }
}
