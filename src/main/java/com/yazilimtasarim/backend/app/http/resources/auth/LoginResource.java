package com.yazilimtasarim.backend.app.http.resources.auth;

import java.time.Instant;

public record LoginResource(String token, Instant expiresAt, UserResource kullanici) {}
