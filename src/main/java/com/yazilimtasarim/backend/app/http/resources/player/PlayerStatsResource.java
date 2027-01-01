package com.yazilimtasarim.backend.app.http.resources.player;

import com.yazilimtasarim.backend.app.models.match.PlayerStats;
import com.yazilimtasarim.backend.app.models.tournament.Tournament;
import java.util.List;

public record PlayerStatsResource(long oyuncuId, int galibiyet, int beraberlik, int yenilgi, List<Row> turnuvalar) {

    /** Oyuncunun tek turnuvadaki sayıları. */
    public record Row(long turnuvaId, String ad, int galibiyet, int beraberlik, int yenilgi) {
        public static Row from(Tournament t, PlayerStats s) {
            return new Row(t.getId(), t.getName(), s.wins(), s.draws(), s.losses());
        }
    }

    public static PlayerStatsResource from(long playerId, PlayerStats total, List<Row> rows) {
        return new PlayerStatsResource(playerId, total.wins(), total.draws(), total.losses(), rows);
    }
}
