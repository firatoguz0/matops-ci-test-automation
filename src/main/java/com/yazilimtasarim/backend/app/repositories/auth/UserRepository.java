package com.yazilimtasarim.backend.app.repositories.auth;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.app.models.auth.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    /** Hakemin bitmemiş turnuvalardaki görevleri. Müsaitlik kuralı yalnız burada yazılıdır (FR-06.12, FR-06.13). */
    String OPEN_DUTIES = "(select t.id from Tournament t where t.status <> TournamentStatus.BITTI"
            + " and (t.chiefId = u.id or u.id member of t.arbiterIds)";

    Optional<User> findByEmail(String email);
    List<User> findByRoleIn(Collection<Role> roles);

    /** Aynı hakemi isteyen atamaları sıraya alır. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<User> findForUpdateById(Long id);

    @Query("select u from User u where u.role in :roles and not exists " + OPEN_DUTIES + ")")
    List<User> findAvailable(Collection<Role> roles);

    @Query("select count(u) > 0 from User u where u.id = :id and exists " + OPEN_DUTIES + " and t.id <> :tournamentId)")
    boolean isBusyOutside(Long id, Long tournamentId);
}
