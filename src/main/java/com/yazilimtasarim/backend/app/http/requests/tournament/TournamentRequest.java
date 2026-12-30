package com.yazilimtasarim.backend.app.http.requests.tournament;

import com.yazilimtasarim.backend.app.models.tournament.Pairing;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record TournamentRequest(
        @NotBlank @Size(max = 150) String ad,
        @NotBlank @Size(max = 60) String tempo,
        @NotNull Pairing eslestirmeTuru,
        @Positive Integer turSayisi,
        @PositiveOrZero Integer minElo,
        @PositiveOrZero Integer maxElo,
        LocalDate baslangicTarihi) {}
