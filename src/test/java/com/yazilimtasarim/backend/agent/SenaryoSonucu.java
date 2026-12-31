package com.yazilimtasarim.backend.agent;

import com.yazilimtasarim.backend.agent.kontrol.Karar;

/**
 * Denenmiş senaryo ve kodun verdiği karar. mesaj, uygulamanın hata mesajıdır.
 * İstek hiç yanıt almadıysa donen null olur.
 */
public record SenaryoSonucu(Senaryo senaryo, Tur tur, Integer donen, String mesaj, Karar karar) {
    public enum Tur { ONAYLI, YAPAY_ZEKA }
}
