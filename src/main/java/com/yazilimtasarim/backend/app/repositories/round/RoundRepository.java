package com.yazilimtasarim.backend.app.repositories.round;

import com.yazilimtasarim.backend.app.models.round.Seed;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class RoundRepository {
    private final JdbcTemplate db;
    public RoundRepository(JdbcTemplate db) { this.db = db; }

    public void seed(long id, Seed seed) {
        db.update("""
                INSERT INTO tournament_seeds (tournament_id, player_id, seed_no, player_name, elo)
                VALUES (?,?,?,?,?)
                """, id, seed.playerId(), seed.number(), seed.name(), seed.elo());
    }

    public List<Seed> seeds(long id) {
        return db.query("""
                SELECT player_id, seed_no, player_name, elo FROM tournament_seeds
                WHERE tournament_id=? ORDER BY seed_no
                """, (rs, i) -> new Seed(rs.getLong(1), rs.getInt(2), rs.getString(3), rs.getInt(4)), id);
    }

    public int current(long id) {
        return db.queryForObject("SELECT COALESCE(MAX(round_no),0) FROM tournament_rounds WHERE tournament_id=?",
                Integer.class, id);
    }

    public void start(long id, int number) {
        db.update("INSERT INTO tournament_rounds (tournament_id,round_no) VALUES (?,?)", id, number);
    }
}
