package com.yazilimtasarim.backend.app.repositories.match;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.models.match.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class MatchRepository {
    private static final RowMapper<Match> ROW = (rs, i) -> new Match(rs.getLong("id"),
            rs.getLong("tournament_id"), rs.getInt("round_no"), rs.getInt("board_no"),
            rs.getLong("white_id"), rs.getObject("black_id", Long.class),
            Outcome.valueOf(rs.getString("outcome")), rs.getInt("revision"));
    private final JdbcTemplate db;
    public MatchRepository(JdbcTemplate db) { this.db = db; }

    public void create(long tournament, int round, int board, long white, Long black) {
        db.update("""
                INSERT INTO chess_matches (tournament_id,round_no,board_no,white_id,black_id,outcome)
                VALUES (?,?,?,?,?,?)
                """, tournament, round, board, white, black, black == null ? "BAY" : "OYNANMADI");
    }

    public Match find(long id) {
        return db.query("SELECT * FROM chess_matches WHERE id=?", ROW, id).stream()
                .findFirst().orElseThrow(() -> ApiException.missing("Maç"));
    }

    public List<Match> list(long tournament) {
        return db.query("SELECT * FROM chess_matches WHERE tournament_id=? ORDER BY round_no,board_no", ROW, tournament);
    }

    /** Oyuncunun bütün turnuvalardaki maçları. */
    public List<Match> ofPlayer(long playerId) {
        return db.query("SELECT * FROM chess_matches WHERE white_id=? OR black_id=? ORDER BY id", ROW, playerId, playerId);
    }

    public void change(Match match, long actor, String action, Outcome outcome) {
        int count = db.update("""
                UPDATE chess_matches SET outcome=?, revision=revision+1 WHERE id=? AND revision=?
                """, outcome.name(), match.id(), match.revision());
        if (count != 1) throw ApiException.conflict("Maç değişti. Güncel sonucu kontrol edin.");
        db.update("""
                INSERT INTO score_history (match_id,revision,actor_id,action_type,previous_result,new_result)
                VALUES (?,?,?,?,?,?)
                """, match.id(), match.revision()+1, actor, action, match.outcome().name(), outcome.name());
    }

    public List<ScoreEvent> history(long matchId) {
        return db.query("""
                SELECT revision,actor_id,action_type,previous_result,new_result,recorded_at
                FROM score_history WHERE match_id=? ORDER BY revision DESC
                """, (rs,i) -> new ScoreEvent(rs.getInt(1),rs.getLong(2),rs.getString(3),
                Outcome.valueOf(rs.getString(4)),Outcome.valueOf(rs.getString(5)),rs.getTimestamp(6).toInstant()),matchId);
    }
}
