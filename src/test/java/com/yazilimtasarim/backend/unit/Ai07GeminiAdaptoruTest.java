package com.yazilimtasarim.backend.unit;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import com.yazilimtasarim.backend.agent.yapayzeka.GeminiAdaptoru;
import com.yazilimtasarim.backend.agent.yapayzeka.YapayZeka;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Gemini'nin yerine bu bilgisayarda küçük bir sunucu açılır. İnternete istek gitmez, günlük sınır harcanmaz. */
@Tag("unit")
@Tag("AI-07")
@DisplayName("AI-07 Gemini adaptörü")
class Ai07GeminiAdaptoruTest {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final String ANAHTAR = "deneme-anahtari";

    private HttpServer sunucu;
    private int kod = 200;
    private String yanit = tamamlanan("{\\\"senaryolar\\\": []}");
    private long gecikme;
    private Duration sure = Duration.ofSeconds(10);
    private String gelenAnahtar;
    private JsonNode gelenIstek;

    @BeforeEach
    void sahteGeminiyiAc() throws IOException {
        sunucu = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        sunucu.createContext("/", istek -> {
            gelenAnahtar = istek.getRequestHeaders().getFirst("x-goog-api-key");
            gelenIstek = JSON.readTree(istek.getRequestBody());
            bekle(gecikme);
            byte[] govde = yanit.getBytes(StandardCharsets.UTF_8);
            istek.sendResponseHeaders(kod, govde.length);
            istek.getResponseBody().write(govde);
            istek.close();
        });
        sunucu.start();
    }

    @AfterEach
    void kapat() { sunucu.stop(0); }

    @Test
    @DisplayName("AI-07: İstekte model, metin, şema ve düşünme düzeyi vardır, anahtar başlıkta gider, Google'da saklama kapalıdır")
    void istekDogruKurulur() throws Exception {
        var cevap = sor();

        assertThat(cevap.model()).isEqualTo("deneme-modeli");
        assertThat(cevap.icerik().get("senaryolar").isArray()).isTrue();
        assertThat(gelenAnahtar).isEqualTo(ANAHTAR);
        assertThat(gelenIstek.get("model").asText()).isEqualTo("deneme-modeli");
        assertThat(gelenIstek.get("input").asText()).isEqualTo("Soru");
        assertThat(gelenIstek.at("/response_format/schema/type").asText()).isEqualTo("object");
        assertThat(gelenIstek.at("/generation_config/thinking_level").asText()).isEqualTo("medium");
        assertThat(gelenIstek.get("store").asBoolean(true)).isFalse();
    }

    @ParameterizedTest(name = "Gemini {0} dönerse")
    @CsvSource({"429, sınır", "503, 503", "400, 400"})
    @DisplayName("AI-07.1: Servis hata verirse neden yazar, anahtar mesajda görünmez")
    void servisHatasi(int hataKodu, String mesajda) {
        kod = hataKodu;
        yanit = "{\"error\": {\"message\": \"Hata, anahtar: " + ANAHTAR + "\"}}";

        assertThatThrownBy(this::sor).isInstanceOf(YapayZeka.Hata.class)
                .hasMessageContaining("deneme-modeli").hasMessageContaining(mesajda)
                .hasMessageNotContaining(ANAHTAR);
    }

    @Test
    @DisplayName("NFR-01: Bozuk anahtar istek gitmeden reddedilir, mesajda görünmez")
    void bozukAnahtar() {
        var adaptor = new GeminiAdaptoru("http://localhost:1", "deneme-modeli", "gizli\nanahtar", "medium", sure);

        assertThatThrownBy(() -> adaptor.sor("Soru", JSON.createObjectNode())).isInstanceOf(YapayZeka.Hata.class)
                .hasMessageContaining("geçersiz karakter").hasMessageNotContaining("gizli");
    }

    @Test
    @DisplayName("AI-07.1: Yarım kalan cevap, içindeki JSON okunabilse bile kullanılmaz")
    void yarimCevap() {
        yanit = yanit.replace("completed", "incomplete");

        assertThatThrownBy(this::sor).isInstanceOf(YapayZeka.Hata.class).hasMessageContaining("incomplete");
    }

    @Test
    @DisplayName("AI-07.1: JSON olmayan cevap kullanılmaz")
    void bozukCevap() {
        yanit = tamamlanan("{\\\"senaryolar\\\": [");

        assertThatThrownBy(this::sor).isInstanceOf(YapayZeka.Hata.class).hasMessageContaining("okunamadı");
    }

    @Test
    @DisplayName("AI-07.1: Süresinde gelmeyen cevap beklenmez")
    void zamanAsimi() {
        gecikme = 1000;
        sure = Duration.ofMillis(300);

        assertThatThrownBy(this::sor).isInstanceOf(YapayZeka.Hata.class).hasMessageContaining("yanıt vermedi");
    }

    private YapayZeka.Cevap sor() throws IOException {
        var adres = "http://localhost:" + sunucu.getAddress().getPort() + "/v1beta/interactions";
        return new GeminiAdaptoru(adres, "deneme-modeli", ANAHTAR, "medium", sure)
                .sor("Soru", JSON.readTree("{\"type\": \"object\"}"));
    }

    /** Google'ın dokümanındaki örnek yanıtın kısası. Düşünme adımı atlanmalı, yalnız model_output okunmalıdır. */
    private static String tamamlanan(String metin) {
        return "{\"status\": \"completed\", \"steps\": [{\"type\": \"thought\", \"signature\": \"x\"}, "
                + "{\"type\": \"model_output\", \"content\": [{\"type\": \"text\", \"text\": \"" + metin + "\"}]}]}";
    }

    private static void bekle(long sure) {
        try {
            Thread.sleep(sure);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
