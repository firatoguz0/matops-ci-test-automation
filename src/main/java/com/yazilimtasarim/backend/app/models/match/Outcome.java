package com.yazilimtasarim.backend.app.models.match;

public enum Outcome {
    OYNANMADI, BEYAZ, SIYAH, BERABERE, BAY;

    public boolean playable() {
        return this == BEYAZ || this == SIYAH || this == BERABERE;
    }
}
