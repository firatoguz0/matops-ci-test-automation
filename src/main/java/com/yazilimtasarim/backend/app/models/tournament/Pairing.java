package com.yazilimtasarim.backend.app.models.tournament;

import com.yazilimtasarim.backend.app.exceptions.ApiException;

public enum Pairing {
    HOLLANDA {
        @Override public void requireRounds(Integer rounds) { if (rounds == null) throw invalidRounds(); }
        @Override public Integer roundCount(Integer planned, int players) { return planned; }
        @Override public boolean keepsWithdrawn() { return false; }
        @Override public String label() { return "Temel Hollanda"; }
    },
    DONER {
        @Override public void requireRounds(Integer rounds) { if (rounds != null) throw invalidRounds(); }
        // Herkes herkesle bir kez oynar. Tek sayıda oyuncuda her tur bir kişi BAY geçer.
        @Override public Integer roundCount(Integer planned, int players) {
            return players % 2 == 0 ? players - 1 : players;
        }
        // Fikstür ilk turda bellidir. Çekilen çıkarılsaydı kalanların rakipleri değişir, aynı iki kişi yeniden eşleşebilirdi.
        @Override public boolean keepsWithdrawn() { return true; }
        @Override public String label() { return "Döner sistem"; }
    };

    /** Turnuva ayarında gönderilen tur sayısı bu yönteme uymuyorsa hata verir. */
    public abstract void requireRounds(Integer rounds);

    /** Turnuvanın toplam tur sayısı. */
    public abstract Integer roundCount(Integer planned, int players);

    /** Turnuvadan çekilen oyuncu sonraki turların eşleştirmesinde kalır mı? (FR-21.4, FR-21.5) */
    public abstract boolean keepsWithdrawn();

    /** Raporda görünen ad. */
    public abstract String label();

    private static ApiException invalidRounds() {
        return ApiException.invalid("Hollanda için turSayisi zorunludur. Döner sistemde otomatik hesaplanır.");
    }
}
