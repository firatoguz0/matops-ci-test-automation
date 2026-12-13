package com.yazilimtasarim.backend.app.models.match;

public record Match(long id, long tournamentId, int round, int board, long white, Long black,
                    Outcome outcome, int revision) {}
