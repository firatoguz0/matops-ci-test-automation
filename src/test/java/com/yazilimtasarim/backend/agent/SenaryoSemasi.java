package com.yazilimtasarim.backend.agent;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Yapay zekânın cevabının biçimi. Seçenekler koddan alınır: yeni bir durum eklenince şemaya da girer.
 * Bilerek sadedir: Gemini ayrıntılı şemayı "too many states" diyerek reddetti. Gerisini SenaryoAyiklama denetler.
 */
final class SenaryoSemasi {
    private static final ObjectMapper JSON = new ObjectMapper();

    private SenaryoSemasi() {}

    /** Alan sırası bilerek böyledir: model önce eksiği ve kuralı yazar, beklenen koda en son karar verir. */
    static JsonNode olustur() {
        try {
            return JSON.readTree("""
                    {"type": "object", "required": ["senaryolar"], "properties": {"senaryolar": {
                      "type": "array", "items": {"type": "object",
                        "required": ["eksik", "kural", "neden", "ad", "durum", "kisi", "yontem", "yol", "govde", "beklenen"],
                        "properties": {
                          "eksik": {"type": "string"},
                          "kural": {"type": "string"},
                          "neden": {"type": "string"},
                          "ad": {"type": "string"},
                          "durum": {"type": "string", "enum": %s},
                          "kisi": {"type": "string", "enum": %s},
                          "yontem": {"type": "string", "enum": ["GET", "POST", "PUT", "PATCH", "DELETE"]},
                          "yol": {"type": "string", "description": "Yalnız yol, /api/ ile başlar. Yöntem ve tırnak yazılmaz"},
                          "govde": {"type": ["string", "null"], "description": "İstek gövdesi, JSON metni olarak"},
                          "beklenen": {"type": "integer"}}}}}}
                    """.formatted(JSON.writeValueAsString(Durum.values()), JSON.writeValueAsString(Kisi.values())));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Senaryo şeması bozuk", e);
        }
    }
}
