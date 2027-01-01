package com.yazilimtasarim.backend.app.repositories.tournament;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.models.tournament.Tournament;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface TournamentRepository extends JpaRepository<Tournament, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Tournament> findForUpdateById(Long id);

    /** Oyuncunun başvurduğu, henüz başlamamış turnuvalar. */
    @Query("""
            select t from Tournament t where t.status = TournamentStatus.TASLAK
            and exists (select r.id from Registration r where r.tournamentId = t.id and r.player.id = :playerId)
            """)
    List<Tournament> findDraftsOfPlayer(Long playerId);

    /** Kişinin açtığı, hakem olduğu veya başvurduğu turnuvalar, yeniden eskiye. */
    @Query("""
            select t from Tournament t where t.organizerId = :userId or t.chiefId = :userId
            or :userId member of t.arbiterIds
            or exists (select r.id from Registration r where r.tournamentId = t.id and r.player.id = :userId)
            order by t.id desc
            """)
    List<Tournament> findOfUser(Long userId);

    default Tournament findOrFail(long id) {
        return findById(id).orElseThrow(() -> ApiException.missing("Turnuva"));
    }

    // Aynı turnuvada ayar ve kayıt değişikliklerini sıraya al.
    default Tournament lockOrFail(long id) {
        return findForUpdateById(id).orElseThrow(() -> ApiException.missing("Turnuva"));
    }
}
