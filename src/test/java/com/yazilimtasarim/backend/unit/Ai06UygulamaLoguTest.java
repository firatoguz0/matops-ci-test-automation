package com.yazilimtasarim.backend.unit;

import com.yazilimtasarim.backend.agent.UygulamaLogu;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("unit")
@Tag("AI-06")
@DisplayName("AI-06 Uygulama logunu inceleme")
class Ai06UygulamaLoguTest {
    private static final String LOG = """
            2027-01-01T12:00:01.000+03:00 ERROR 1 --- [backend] [exec-1] c.y.b.app.exceptions.Handler : API işlem hatası: GET /api/maclar/7/gecmis

            java.lang.IllegalStateException: eski hata
            \tat com.yazilimtasarim.backend.app.services.Eski.bul(Eski.java:1) ~[classes/:na]
            2027-01-01T12:00:02.000+03:00  INFO 1 --- [backend] [exec-2] c.y.b.Baska : başka satır
            2027-01-01T12:00:03.000+03:00 ERROR 1 --- [backend] [exec-3] c.y.b.app.exceptions.Handler : API işlem hatası: GET /api/maclar/7/gecmis

            java.lang.IllegalStateException: geçmiş okunamadı, ali@example.com
            \tat com.yazilimtasarim.backend.app.services.MatchService.history(MatchService.java:42) ~[classes/:na]
            \tat org.springframework.web.Cerceve.calis(Cerceve.java:9) ~[spring.jar:na]
            Caused by: java.sql.SQLException: tablo yok
            2027-01-01T12:00:04.000+03:00 ERROR 1 --- [backend] [exec-4] c.y.b.app.exceptions.Handler : API işlem hatası: GET /api/maclar/77/gecmis
            java.lang.IllegalStateException: başka maç
            """;

    @TempDir private Path klasor;

    @Test
    @DisplayName("AI-06.1: Yalnız o isteğin son hatası alınır: hata, nedeni ve bizim kodumuzun satırları")
    void istegeAitSatirlar() throws IOException {
        String hata = log(LOG).hata("GET", "/api/maclar/7/gecmis");

        assertThat(hata).contains("geçmiş okunamadı", "MatchService.java:42", "Caused by: java.sql.SQLException: tablo yok")
                .doesNotContain("eski hata", "başka satır", "başka maç", "org.springframework", "ali@example.com");
    }

    @Test
    @DisplayName("AI-06.1: Log dosyası verilmediyse, yoksa veya hata yazmıyorsa agent durmaz, log boş kalır")
    void logYoksaBos() throws IOException {
        assertThat(new UygulamaLogu(null).hata("GET", "/api/ben")).isEmpty();
        assertThat(new UygulamaLogu(klasor.resolve("yok.log")).hata("GET", "/api/ben")).isEmpty();
        assertThat(log(LOG).hata("POST", "/api/maclar/7/gecmis")).isEmpty();
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = ';', value = {
            "Duplicate entry 'ali@example.com' for key;             ali@example.com",
            "Authorization: Bearer abc.def-123;                     abc.def-123",
            "{\"sifre\": \"Gizli123!\"};                            Gizli123",
            "password=Gizli123! user=sa;                            Gizli123",
            "token: kisaToken;                                      kisaToken",
            "oturum 3f2b8c1e-9d47-4b6a-8f10-2c5d7e9a1b34 yok;       3f2b8c1e-9d47",
            "hash pZ8xQ2mN7vL4kR9tW1yB6cD3fG5hJ0sA yok;             pZ8xQ2mN7vL4"})
    @DisplayName("NFR-01.2: E-posta, şifre ve token metinden silinir")
    void gizliBilgiSilinir(String metin, String gizli) {
        assertThat(UygulamaLogu.temizle(metin)).doesNotContain(gizli).contains("[gizli]");
    }

    @Test
    @DisplayName("AI-06.1: Temizleme, nedeni gösteren sınıf adlarını ve satırları bozmaz")
    void nedenKalir() {
        String satir = "org.springframework.web.HttpRequestMethodNotSupportedException at MatchService.java:42";

        assertThat(UygulamaLogu.temizle(satir)).isEqualTo(satir);
    }

    private UygulamaLogu log(String metin) throws IOException {
        return new UygulamaLogu(Files.writeString(klasor.resolve("uygulama.log"), metin));
    }
}
