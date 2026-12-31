package com.yazilimtasarim.backend.destek;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.MissingNode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

/** Çalışan uygulamaya gerçek HTTP isteği gönderir. Adresi dışarıdan alır, bu yüzden E2E testleri de kullanabilir. */
public class ApiIstemcisi {
    public record Hesap(long id, String token) {}

    public record Yanit(int kod, JsonNode govde) {
        public String mesaj() { return govde.path("message").asText(); }
        public boolean hataliAlan(String ad) { return govde.path("errors").has(ad); }
    }

    // Sunucu veritabanı bağlantısını 30 saniye bekler. Daha uzun beklersek zaman aşımı yerine onun 500 yanıtını görürüz.
    private static final Duration ISTEK_SURESI = Duration.ofSeconds(40);

    // Java varsayılan olarak HTTP/2'ye geçmek ister, Vite bu isteği yanıtsız bırakır.
    private final HttpClient istemci = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(5)).build();
    private final ObjectMapper json = new ObjectMapper();
    private final String adres;

    public ApiIstemcisi(String adres) { this.adres = adres; }

    /** Giriş yapmadan gönderilen isteklerde kim, gövdesiz isteklerde govde null olur. */
    public Yanit gonder(String yontem, String yol, Hesap kim, Object govde) {
        try {
            var istek = HttpRequest.newBuilder(URI.create(adres + "/api" + yol)).timeout(ISTEK_SURESI);
            if (kim != null) istek.header("Authorization", "Bearer " + kim.token());
            if (govde != null) istek.header("Content-Type", "application/json");
            istek.method(yontem, govde == null ? HttpRequest.BodyPublishers.noBody()
                    : HttpRequest.BodyPublishers.ofByteArray(json.writeValueAsBytes(govde)));
            var yanit = istemci.send(istek.build(), HttpResponse.BodyHandlers.ofByteArray());
            // PDF ve CSV raporu JSON değildir, gövdesi okunmaz.
            boolean jsonDegil = !yanit.headers().firstValue("Content-Type").orElse("application/json").contains("json");
            return new Yanit(yanit.statusCode(), jsonDegil ? MissingNode.getInstance() : json.readTree(yanit.body()));
        } catch (Exception e) {
            throw new IllegalStateException(yontem + " " + yol + " gönderilemedi", e);
        }
    }

    /** Hazırlık adımları için: istek başarısızsa test burada, anlaşılır bir mesajla kalır. */
    public JsonNode basarili(String yontem, String yol, Hesap kim, Object govde) {
        var yanit = gonder(yontem, yol, kim, govde);
        if (yanit.kod() >= 300) {
            throw new AssertionError("Hazırlık başarısız: " + yontem + " " + yol + " -> " + yanit.kod() + " " + yanit.mesaj());
        }
        return yanit.govde();
    }

    public Yanit girisYap(String eposta, String sifre) {
        return gonder("POST", "/giris", null, Map.of("email", eposta, "sifre", sifre));
    }
}
