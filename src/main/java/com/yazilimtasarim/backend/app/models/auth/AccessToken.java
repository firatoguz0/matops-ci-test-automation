package com.yazilimtasarim.backend.app.models.auth;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "access_tokens")
public class AccessToken {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String digest;
    @ManyToOne(optional = false)
    private User user;
    private Instant expiresAt;

    protected AccessToken() {}

    public AccessToken(String digest, User user, Instant expiresAt) {
        this.digest = digest;
        this.user = user;
        this.expiresAt = expiresAt;
    }

    public User getUser() { return user; }
}
