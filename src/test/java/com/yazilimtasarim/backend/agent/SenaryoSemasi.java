package com.yazilimtasarim.backend.agent;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.TreeSet;

/** Yapay zekânın cevabının biçimi. Seçenekler koddan alınır: yeni bir durum eklenince şemaya da girer. */
final class SenaryoSemasi {
    private static final ObjectMapper JSON = new ObjectMapper();

    private SenaryoSemasi() {}

    /** Alan sırası bilerek böyledir: model önce eksiği ve kuralı yazar, beklenen koda en son karar verir. */
    static JsonNode olustur() {
        try {
            return JSON.readTree("""
                    {"type": "object", "required": ["senaryolar"], "properties": {"senaryolar": {
                      "type": "array", "minItems": 15, "maxItems": 15, "items": {"type": "object",
                        "required": ["eksik", "kural", "neden", "ad", "durum", "kisi", "yontem", "yol", "govde", "beklenen"],
                        "properties": {
                          "eksik": {"type": "string"},
                          "kural": {"type": "string"},
                          "neden": {"type": "string"},
                          "ad": {"type": "string"},
                          "durum": {"type": "string", "enum": %s},
                          "kisi": {"type": "string", "enum": %s},
                          "yontem": {"type": "string", "enum": ["GET", "POST", "PUT", "PATCH", "DELETE"]},
                          "yol": {"type": "string"},
                          "govde": {"type": ["object", "null"], "properties": {
                            "sonuc": {"type": "string"},
                            "surum": {"type": "string", "description": "Yalnız yer tutucu, örneğin {surum}"},
                            "aciklama": {"type": "string"},
                            "karar": {"type": "string"},
                            "onaylandi": {"type": "boolean"},
                            "hakemId": {"type": "string", "description": "Yalnız yer tutucu, örneğin {baskaBasHakem}"},
                            "ad": {"type": "string"},
                            "tempo": {"type": "string"},
                            "eslestirmeTuru": {"type": "string"},
                            "turSayisi": {"type": "integer"},
                            "minElo": {"type": "integer"},
                            "maxElo": {"type": "integer"},
                            "baslangicTarihi": {"type": "string"}}},
                          "beklenen": {"type": "integer", "enum": %s}}}}}}
                    """.formatted(JSON.writeValueAsString(Durum.values()), JSON.writeValueAsString(Kisi.values()),
                    new TreeSet<>(SenaryoAyiklama.KODLAR)));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Senaryo şeması bozuk", e);
        }
    }
}
