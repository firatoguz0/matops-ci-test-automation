package com.yazilimtasarim.backend.app.http.resources.round;

public record StandingResource(long oyuncuId, String ad, int elo, int baslangicSirasi, double puan, boolean cekildi) {
    /** Turnuvadan çekilmemiş oyuncu. */
    public StandingResource(long oyuncuId, String ad, int elo, int baslangicSirasi, double puan) {
        this(oyuncuId, ad, elo, baslangicSirasi, puan, false);
    }
}
