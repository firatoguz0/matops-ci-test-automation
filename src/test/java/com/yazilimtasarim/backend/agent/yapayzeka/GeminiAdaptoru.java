package com.yazilimtasarim.backend.agent.yapayzeka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.Map;

/**
 * Adapter: Google'ın Interactions API'sini YapayZeka arayüzüne çevirir. Google'a özgü her şey yalnız buradadır.
 * İstek biçimi: https://aistudio.google.com/docs/structured-output (01.01.2027'de okundu)
 */
public class GeminiAdaptoru implements YapayZeka {
    private static final ObjectMapper JSON = new ObjectMapper();

    private final HttpClient istemci = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final URI adres;
    private final String model;
    private final String anahtar;
    private final String dusunme;
    private final Duration sure;

    public GeminiAdaptoru(String adres, String model, String anahtar, String dusunme, Duration sure) {
        this.adres = URI.create(adres);
        this.model = model;
        this.anahtar = anahtar;
        this.dusunme = dusunme;
        this.sure = sure;
    }

    @Override
    public Cevap sor(String soru, JsonNode sema) {
        var yanit = gonder(Map.of(
                "model", model,
                "input", soru,
                "response_format", Map.of("type", "text", "mime_type", "application/json", "schema", sema),
                "generation_config", Map.of("thinking_level", dusunme),
                "store", false));
        if (yanit.statusCode() != 200) throw hata(aciklama(yanit));
        try {
            var govde = JSON.readTree(yanit.body());
            String durum = govde.path("status").asText();
            if (!durum.equals("completed")) throw hata("cevap tamamlanmadı, durum: " + durum);
            return new Cevap(model, JSON.readTree(metin(govde)));
        } catch (JsonProcessingException e) {
            throw hata("cevap okunamadı, JSON değil");
        }
    }

    private HttpResponse<String> gonder(Map<String, Object> govde) {
        try {
            var istek = HttpRequest.newBuilder(adres).timeout(sure)
                    .header("Content-Type", "application/json")
                    .header("Api-Revision", "2026-05-20")
                    .header("x-goog-api-key", anahtar)
                    .POST(HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(govde))).build();
            return istemci.send(istek, HttpResponse.BodyHandlers.ofString());
        } catch (HttpTimeoutException e) {
            throw hata(sure.toSeconds() + " saniyede yanıt vermedi");
        } catch (IllegalArgumentException e) {
            // Java'nın mesajı başlığın değerini, yani anahtarı yazar. O mesaj kullanılmaz.
            throw hata("anahtarda geçersiz karakter var");
        } catch (IOException e) {
            throw hata("bağlantı kurulamadı");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw hata("istek yarıda kesildi");
        }
    }

    /** Cevapta düşünme adımları da vardır, yalnız modelin yazdığı metin alınır. */
    private static String metin(JsonNode govde) {
        var metin = new StringBuilder();
        for (var adim : govde.path("steps")) {
            if (!adim.path("type").asText().equals("model_output")) continue;
            for (var parca : adim.path("content")) metin.append(parca.path("text").asText());
        }
        return metin.toString();
    }

    private String aciklama(HttpResponse<String> yanit) {
        if (yanit.statusCode() == 429) return "günlük veya dakikalık sınır doldu (429)";
        String mesaj = "";
        try {
            mesaj = JSON.readTree(yanit.body()).at("/error/message").asText();
        } catch (JsonProcessingException e) {
            // Mesaj JSON değilse kod yeter.
        }
        return yanit.statusCode() + " döndü. " + mesaj.substring(0, Math.min(600, mesaj.length()));
    }

    /** Mesaj rapora girer. Google anahtarı mesajda geri yazarsa silinir (NFR-01). */
    private Hata hata(String neden) { return new Hata(model + ": " + neden.replace(anahtar, "***")); }
}
