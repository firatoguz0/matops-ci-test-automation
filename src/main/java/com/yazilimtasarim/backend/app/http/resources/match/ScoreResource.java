package com.yazilimtasarim.backend.app.http.resources.match;

import com.yazilimtasarim.backend.app.models.match.*;
import java.time.Instant;

public record ScoreResource(int surum, long hakemId, String islem, Outcome eskiSonuc, Outcome yeniSonuc, Instant zaman) {
    public static ScoreResource from(ScoreEvent event) {
        return new ScoreResource(event.revision(), event.actor(), event.action(), event.before(), event.after(), event.time());
    }
}
