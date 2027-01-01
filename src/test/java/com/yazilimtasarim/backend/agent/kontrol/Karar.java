package com.yazilimtasarim.backend.agent.kontrol;

public record Karar(Sonuc sonuc, String aciklama) {
    /** Yalnız KESIN_HATA aşamayı durdurur. */
    public enum Sonuc {
        GECTI("Geçti"), INCELENMELI("İncelenmeli"), KESIN_HATA("Kesin hata");

        private final String yazi;

        Sonuc(String yazi) { this.yazi = yazi; }

        public String yazi() { return yazi; }
    }
}
