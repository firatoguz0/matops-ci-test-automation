package com.yazilimtasarim.backend.agent;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Yapay zekânın cevabının biçimi. Seçenekler koddan alınır: yeni bir durum eklenince şemaya da girer.
 * Bilerek sadedir: Gemini ayrıntılı şemayı "too many states" diyerek reddetti. Gerisini SenaryoAyiklama denetler.
 */
final class SenaryoSemasi {
    private static final ObjectMapper JSON = new ObjectMapper();

    private static final String METIN = "{\"type\": \"string\"}";
    private static final String NEDEN = """
            {"type": "object", "required": ["no", "neden"],
             "properties": {"no": {"type": "integer"}, "neden": {"type": "string"}}}""";

    private SenaryoSemasi() {}

    /** İlk istek: yeni senaryolar. */
    static JsonNode olustur() { return nesne(Map.of("senaryolar", liste(senaryo()))); }

    /** İkinci istek: sonuçların yorumu ve takip senaryoları. */
    static JsonNode analiz() {
        return nesne(Map.of("analiz", METIN, "nedenler", liste(NEDEN), "takipler", liste(senaryo())));
    }

    /** Üçüncü istek: takiplerde çıkan bulguların yorumu. Yeni senaryo istenmez, tur bir kez döner. */
    static JsonNode bulgu() { return nesne(Map.of("analiz", METIN, "nedenler", liste(NEDEN))); }

    /** Alan sırası bilerek böyledir: model önce eksiği ve kuralı yazar, beklenen koda en son karar verir. */
    private static String senaryo() {
        try {
            return """
                    {"type": "object",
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
                       "beklenen": {"type": "integer"}}}
                    """.formatted(JSON.writeValueAsString(Durum.values()), JSON.writeValueAsString(Kisi.values()));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Senaryo şeması bozuk", e);
        }
    }

    private static String liste(String eleman) { return "{\"type\": \"array\", \"items\": " + eleman + "}"; }

    /** Bütün alanlar zorunludur. Alanlar ada göre sıralanır: önce analiz, sonra nedenler ve takipler yazılır. */
    private static JsonNode nesne(Map<String, String> alanlar) {
        var sirali = new TreeMap<>(alanlar);
        var ozellikler = sirali.entrySet().stream().map(a -> "\"" + a.getKey() + "\": " + a.getValue()).collect(Collectors.joining(", "));
        try {
            return JSON.readTree("{\"type\": \"object\", \"required\": " + JSON.writeValueAsString(sirali.keySet())
                    + ", \"properties\": {" + ozellikler + "}}");
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cevap şeması bozuk", e);
        }
    }
}
