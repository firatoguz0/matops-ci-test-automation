package com.yazilimtasarim.backend.app.http.requests.auth;

import jakarta.validation.constraints.*;

public record LoginRequest(@Email @NotBlank @Size(max = 254) String email,
                           @NotBlank @Size(max = 128) String sifre) {}
