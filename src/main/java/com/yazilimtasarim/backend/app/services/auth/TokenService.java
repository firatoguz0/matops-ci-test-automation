package com.yazilimtasarim.backend.app.services.auth;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.http.resources.auth.LoginResource;
import com.yazilimtasarim.backend.app.http.resources.auth.UserResource;
import com.yazilimtasarim.backend.app.models.auth.AccessToken;
import com.yazilimtasarim.backend.app.models.auth.User;
import com.yazilimtasarim.backend.app.repositories.auth.AccessTokenRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.*;
import java.util.*;

@Service
public class TokenService {
    private final SecureRandom random = new SecureRandom();
    private final AccessTokenRepository tokens;

    public TokenService(AccessTokenRepository tokens) {
        this.tokens = tokens;
    }

    @Transactional
    public LoginResource issue(User user) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        Instant expiry = Instant.now().plus(Duration.ofHours(12));
        tokens.save(new AccessToken(digest(token), user, expiry));
        return new LoginResource(token, expiry, UserResource.from(user));
    }

    public User authenticate(String header) {
        if (header == null || !header.regionMatches(true, 0, "Bearer ", 0, 7)) throw unauthorized();
        return tokens.findByDigestAndExpiresAtAfter(digest(header.substring(7)), Instant.now())
                .orElseThrow(this::unauthorized).getUser();
    }

    @Transactional
    public void revoke(String header) {
        tokens.deleteByDigest(digest(header.substring(7)));
    }

    /** Kişinin bu oturum dışındaki bütün oturumlarını kapatır. */
    @Transactional
    public void revokeOthers(User user, String header) {
        tokens.deleteByUserIdAndDigestNot(user.getId(), digest(header.substring(7)));
    }

    private ApiException unauthorized() {
        return new ApiException(HttpStatus.UNAUTHORIZED, "Oturum geçersiz veya süresi dolmuş.");
    }

    @Transactional(readOnly = true, propagation = Propagation.REQUIRES_NEW)
    public boolean active(String digest) {
        return tokens.existsByDigestAndExpiresAtAfter(digest, Instant.now());
    }

    public static String digest(String token) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
