package com.yazilimtasarim.backend.agent;

import com.yazilimtasarim.backend.agent.yapayzeka.YapayZeka;
import java.util.HashMap;
import java.util.Map;

/** Yapay zekânın sonuçlara yorumu. nedenler: sonucun rapordaki sırası ve olası nedeni. Karar vermez (AI-04). */
public record Analiz(String yazan, String metin, Map<Integer, String> nedenler) {

    static Analiz oku(YapayZeka.Cevap cevap) {
        String metin = cevap.icerik().path("analiz").asText();
        if (metin.isBlank()) throw new YapayZeka.Hata(cevap.model() + ": cevapta analiz yok");
        var nedenler = new HashMap<Integer, String>();
        for (var neden : cevap.icerik().path("nedenler")) nedenler.put(neden.path("no").asInt(), neden.path("neden").asText());
        return new Analiz(cevap.yazan(), metin, nedenler);
    }
}
