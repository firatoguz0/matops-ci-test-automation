package com.yazilimtasarim.backend.app.http.requests.auth;

import jakarta.validation.constraints.*;

public record PasswordRequest(
        @NotBlank @Size(max = 128) String eskiSifre,
        @NotBlank @Size(min = 8, max = 128) String yeniSifre) {}
