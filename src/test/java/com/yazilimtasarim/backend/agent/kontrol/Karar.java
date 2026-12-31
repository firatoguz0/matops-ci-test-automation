package com.yazilimtasarim.backend.agent.kontrol;

public record Karar(Sonuc sonuc, String aciklama) {
    /** Yalnız KESIN_HATA aşamayı durdurur. */
    public enum Sonuc { GECTI, INCELENMELI, KESIN_HATA }
}
