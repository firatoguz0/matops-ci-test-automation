package com.yazilimtasarim.backend.app.http.requests.auth;

import com.yazilimtasarim.backend.app.models.auth.Role;
import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank @Size(max = 120) String ad,
        @Email @NotBlank @Size(max = 254) String email,
        @NotBlank @Size(min = 8, max = 128) String sifre,
        @NotNull Role rol,
        @PositiveOrZero @Max(3500) Integer elo) {}
