package com.yazilimtasarim.backend.app.http.requests.match;

import com.yazilimtasarim.backend.app.models.match.Outcome;
import jakarta.validation.constraints.*;

public record ScoreRequest(@NotNull Outcome sonuc, @PositiveOrZero Integer surum) {}
