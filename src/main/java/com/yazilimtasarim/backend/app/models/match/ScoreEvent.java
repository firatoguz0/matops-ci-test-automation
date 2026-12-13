package com.yazilimtasarim.backend.app.models.match;

import java.time.Instant;

public record ScoreEvent(int revision, long actor, String action, Outcome before, Outcome after, Instant time) {}
