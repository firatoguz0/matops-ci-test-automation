package com.yazilimtasarim.backend.app.repositories.registration;

import com.yazilimtasarim.backend.app.models.registration.Registration;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    boolean existsByTournamentIdAndPlayerId(Long tournamentId, Long playerId);

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = "player")
    java.util.List<Registration> findByTournamentIdOrderById(Long tournamentId);

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = "player")
    java.util.Optional<Registration> findByTournamentIdAndPlayerId(Long tournamentId, Long playerId);
}
