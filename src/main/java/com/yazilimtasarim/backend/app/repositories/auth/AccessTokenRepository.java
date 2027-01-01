package com.yazilimtasarim.backend.app.repositories.auth;

import com.yazilimtasarim.backend.app.models.auth.AccessToken;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AccessTokenRepository extends JpaRepository<AccessToken, Long> {
    Optional<AccessToken> findByDigestAndExpiresAtAfter(String digest, java.time.Instant now);
    void deleteByDigest(String digest);
    void deleteByUserIdAndDigestNot(Long userId, String digest);
    boolean existsByDigestAndExpiresAtAfter(String digest, java.time.Instant now);
}
