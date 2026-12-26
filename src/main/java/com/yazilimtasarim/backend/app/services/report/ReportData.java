package com.yazilimtasarim.backend.app.services.report;

import com.yazilimtasarim.backend.app.http.resources.round.StandingResource;
import com.yazilimtasarim.backend.app.http.resources.tournament.TournamentResource;
import com.yazilimtasarim.backend.app.models.match.Match;
import com.yazilimtasarim.backend.app.models.tournament.Pairing;
import java.util.*;

public record ReportData(TournamentResource tournament, List<StandingResource> standings, List<Match> games) {
    public String format() {
        return tournament.eslestirmeTuru() == Pairing.HOLLANDA ? "Temel Hollanda" : "Döner sistem";
    }

    public int roundsPlayed() { return games.get(games.size()-1).round(); }

    public List<List<String>> rankingRows() {
        List<List<String>> rows = new ArrayList<>();
        for (var player : standings) {
            rows.add(List.of(Integer.toString(rows.size()+1), player.ad(), Integer.toString(player.elo()),
                    Integer.toString(player.baslangicSirasi()), Double.toString(player.puan())));
        }
        return rows;
    }

    public List<List<String>> gameRows() {
        Map<Long,String> names = new HashMap<>();
        standings.forEach(p -> names.put(p.oyuncuId(), p.ad() + " (#" + p.baslangicSirasi() + ")"));
        List<List<String>> rows = new ArrayList<>();
        for (Match game : games) {
            String result = switch (game.outcome()) {
                case BEYAZ -> "1-0";
                case SIYAH -> "0-1";
                case BERABERE -> "½-½";
                case BAY -> "BAY";
                case OYNANMADI -> throw new IllegalStateException("Eksik maç sonucu.");
            };
            rows.add(List.of(Integer.toString(game.round()), Integer.toString(game.board()),
                    names.get(game.white()), names.getOrDefault(game.black(), "—"), result));
        }
        return rows;
    }

    static final List<String> RANKING = List.of("Sıra","Oyuncu","Elo","İlk sıra","Puan");
    static final List<String> GAMES = List.of("Tur","Masa","Beyaz","Siyah","Sonuç");
}
