package com.yazilimtasarim.backend.unit;

import com.yazilimtasarim.backend.agent.Durum;
import com.yazilimtasarim.backend.agent.Kisi;
import com.yazilimtasarim.backend.agent.YetkiTablosu;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("unit")
@Tag("AI-04")
@DisplayName("AI-04 Yetki tablosuna soru sorma")
class Ai04YetkiSorusuTest {
    private final YetkiTablosu tablo = YetkiTablosu.oku();

    @ParameterizedTest(name = "{0}, {1} {2}, {3}: yetkili mi? {4}")
    @CsvSource({
            "MASA_HAKEMI, POST, /api/maclar/{mac}/geri-al?surum={surum}, SONUC_GIRILDI, true",
            "BAS_HAKEM,   POST, /api/maclar/{mac}/geri-al,               SONUC_GIRILDI, false",
            "OYUNCU,      GET,  /api/turnuvalar/{turnuva}/durum,         TASLAK,        false",
            "OYUNCU,      GET,  /api/turnuvalar/{turnuva}/durum,         BITTI,         true",
            "BAS_HAKEM,   PUT,  /api/itirazlar/{itiraz}/karar,           ITIRAZ_ACIK,   false",
            "BAS_HAKEM,   PUT,  /api/itirazlar/{itiraz}/karar,           ITIRAZ_ILETILDI, true",
            "GIRISSIZ,    GET,  /api/turnuvalar,                         TASLAK,        false",
            "GIRISSIZ,    GET,  /api/durum,                              TASLAK,        true"})
    @DisplayName("AI-04.2: Yetki; kişiye, isteğe ve turnuvanın durumuna göre bulunur")
    void yetkiBulunur(Kisi kisi, String yontem, String yol, Durum durum, boolean yetkili) {
        assertThat(tablo.yetkiliMi(kisi, yontem, yol, durum)).isEqualTo(yetkili);
    }

    @Test
    @DisplayName("AI-02.1: Tabloda olmayan yol veya yöntem bulunmaz")
    void olmayanYolBulunmaz() {
        assertThat(tablo.sablon("PUT", "/api/maclar/{mac}/sonuc")).contains("/api/maclar/{id}/sonuc");
        assertThat(tablo.sablon("DELETE", "/api/maclar/{mac}/sonuc")).isEmpty();
        assertThat(tablo.sablon("GET", "/api/oyuncular")).isEmpty();
    }
}
