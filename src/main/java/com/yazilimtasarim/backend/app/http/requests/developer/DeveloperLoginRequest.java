package com.yazilimtasarim.backend.app.http.requests.developer;

import jakarta.validation.constraints.Positive;

public record DeveloperLoginRequest(@Positive long kullaniciId) {}
