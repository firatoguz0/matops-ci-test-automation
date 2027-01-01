package com.yazilimtasarim.backend.app.http.requests.auth;

import jakarta.validation.constraints.*;

public record ProfileRequest(
        @NotBlank @Size(max = 120) String ad,
        @PositiveOrZero @Max(3500) Integer elo) {}
