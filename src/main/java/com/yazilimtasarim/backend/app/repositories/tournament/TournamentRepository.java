package com.yazilimtasarim.backend.app.repositories.tournament;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.models.tournament.Tournament;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TournamentRepository extends JpaRepository<Tournament, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Tournament> findForUpdateById(Long id);

    default Tournament findOrFail(long id) {
        return findById(id).orElseThrow(() -> ApiException.missing("Turnuva"));
    }

    // Aynı turnuvada ayar ve kayıt değişikliklerini sıraya al.
    default Tournament lockOrFail(long id) {
        return findForUpdateById(id).orElseThrow(() -> ApiException.missing("Turnuva"));
    }
}
