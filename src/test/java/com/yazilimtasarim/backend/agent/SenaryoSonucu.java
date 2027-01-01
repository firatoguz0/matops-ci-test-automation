package com.yazilimtasarim.backend.agent;

import com.yazilimtasarim.backend.agent.kontrol.Karar;
import com.yazilimtasarim.backend.agent.kontrol.Karar.Sonuc;

/**
 * Denenmiş senaryo ve kodun verdiği karar. mesaj, uygulamanın hata mesajıdır.
 * log, istek 500 aldıysa uygulama logunun o isteğe ait temizlenmiş satırlarıdır (AI-06.1).
 * İstek hiç yanıt almadıysa donen null olur.
 */
public record SenaryoSonucu(Senaryo senaryo, Tur tur, Integer donen, String mesaj, Karar karar, String log) {
    /** TAKIP: yapay zekânın ilk sonuçları gördükten sonra seçtiği senaryo (AI-08). */
    public enum Tur { ONAYLI, YAPAY_ZEKA, TAKIP }

    public SenaryoSonucu(Senaryo senaryo, Tur tur, Integer donen, String mesaj, Karar karar) {
        this(senaryo, tur, donen, mesaj, karar, "");
    }

    /** Takip senaryosu beklenmeyen sonuç verdi: kesin hata veya incelenmeli. */
    public boolean takipBulgusu() { return tur == Tur.TAKIP && karar.sonuc() != Sonuc.GECTI; }

    /** "409: Önce açık itirazları karara bağlayın." gibi. */
    public String donenYazi() {
        if (donen == null) return "yanıt yok";
        return mesaj.isEmpty() ? donen.toString() : donen + ": " + mesaj;
    }
}
