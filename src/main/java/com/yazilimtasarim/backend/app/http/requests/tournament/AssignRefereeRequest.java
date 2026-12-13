package com.yazilimtasarim.backend.app.http.requests.tournament;

import jakarta.validation.constraints.*;

public record AssignRefereeRequest(@NotNull @Positive Long hakemId) {}
