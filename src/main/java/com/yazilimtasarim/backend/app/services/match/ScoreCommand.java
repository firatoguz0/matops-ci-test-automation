package com.yazilimtasarim.backend.app.services.match;

import com.yazilimtasarim.backend.app.models.match.Outcome;

public interface ScoreCommand {
    void execute(Outcome outcome);
    void undo();
}
