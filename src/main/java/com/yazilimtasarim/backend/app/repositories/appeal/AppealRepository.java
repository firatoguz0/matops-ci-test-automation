package com.yazilimtasarim.backend.app.repositories.appeal;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.models.appeal.Appeal;
import org.springframework.jdbc.core.*;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import java.sql.Statement;
import java.util.List;
import java.util.Objects;

@Repository
public class AppealRepository {
    private final JdbcTemplate db;
    private static final RowMapper<Appeal> ROW = (rs,i) -> new Appeal(rs.getLong("id"),rs.getLong("match_id"),
            rs.getLong("submitted_by"),rs.getString("description"),Appeal.Status.valueOf(rs.getString("status")),
            rs.getString("decision"),rs.getObject("decided_by",Long.class));

    public AppealRepository(JdbcTemplate db) { this.db = db; }

    public boolean hasPending(long tournamentId) {
        return db.queryForObject("""
                SELECT COUNT(*) FROM appeals a JOIN chess_matches m ON a.match_id=m.id
                WHERE m.tournament_id=? AND a.status <> 'COZULDU'
                """, Long.class, tournamentId) > 0;
    }

    public Appeal find(long id) {
        return db.query("SELECT * FROM appeals WHERE id=?",ROW,id).stream().findFirst()
                .orElseThrow(() -> ApiException.missing("İtiraz"));
    }

    public List<Appeal> list(long matchId) {
        return db.query("SELECT * FROM appeals WHERE match_id=? ORDER BY id",ROW,matchId);
    }

    public List<Appeal> listByTournament(long tournamentId) {
        return db.query("""
                SELECT a.* FROM appeals a JOIN chess_matches m ON a.match_id=m.id
                WHERE m.tournament_id=? ORDER BY a.id
                """, ROW, tournamentId);
    }

    public List<Appeal> listByPlayer(long tournamentId, long playerId) {
        return db.query("""
                SELECT a.* FROM appeals a JOIN chess_matches m ON a.match_id=m.id
                WHERE m.tournament_id=? AND ? IN (m.white_id, m.black_id) ORDER BY a.id
                """, ROW, tournamentId, playerId);
    }

    public Appeal create(long id, long actor, String description) {
        var key = new GeneratedKeyHolder();
        db.update(connection -> {
            var s = connection.prepareStatement("""
                    INSERT INTO appeals (match_id,submitted_by,description,status) VALUES (?,?,?,'ACIK')
                    """, Statement.RETURN_GENERATED_KEYS);
            s.setLong(1,id);
            s.setLong(2,actor);
            s.setString(3,description);
            return s;
        },key);
        return find(Objects.requireNonNull(key.getKey()).longValue());
    }

    public Appeal forward(long id) {
        db.update("UPDATE appeals SET status='BAS_HAKEMDE' WHERE id=?",id);
        return find(id);
    }

    public Appeal decide(long id, long actor, String decision) {
        db.update("UPDATE appeals SET status='COZULDU', decided_by=?, decision=? WHERE id=?",actor,decision,id);
        return find(id);
    }
}
