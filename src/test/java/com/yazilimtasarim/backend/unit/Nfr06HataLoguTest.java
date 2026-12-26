package com.yazilimtasarim.backend.unit;

import com.yazilimtasarim.backend.app.exceptions.Handler;
import com.yazilimtasarim.backend.destek.TestVerisi;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.servlet.function.EntityResponse;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("unit")
@Tag("NFR-06")
@Tag("NFR-01")
@ExtendWith(OutputCaptureExtension.class)
@DisplayName("NFR-06 Hata logu")
class Nfr06HataLoguTest {
    private final String sifre = TestVerisi.yeniSifre();
    private final String token = TestVerisi.yeniSifre();

    @Test
    @DisplayName("NFR-06.1: Beklenmeyen hata yöntem, yol ve yığın iziyle loglanır")
    void hataninYeriLogdanBulunur(CapturedOutput log) {
        new Handler().filter(girisIstegi(), this::bozukIslem);

        assertThat(log).contains("POST /api/giris")
                .contains("IllegalStateException: Beklenmeyen durum")
                .contains("at " + getClass().getName() + ".bozukIslem");
    }

    @Test
    @DisplayName("NFR-06.1: İstemciye giden yanıtta hatanın ayrıntısı yoktur")
    void yanitAyrintiVermez() {
        var yanit = new Handler().filter(girisIstegi(), this::bozukIslem);

        assertThat(yanit.statusCode().value()).isEqualTo(500);
        assertThat(((EntityResponse<?>) yanit).entity())
                .isEqualTo(Map.of("status", 500, "message", "İstek işlenemedi.", "errors", Map.of()));
    }

    @Test
    @DisplayName("NFR-01.1: İstekteki şifre ve token loga düşmez")
    void gizliBilgiLogaDusmez(CapturedOutput log) {
        new Handler().filter(girisIstegi(), this::bozukIslem);

        assertThat(log).contains("API işlem hatası").doesNotContain(sifre, token);
    }

    /** Şifre gövdede, token hem başlıkta hem adresin sonunda. */
    private ServerRequest girisIstegi() {
        var istek = new MockHttpServletRequest("POST", "/api/giris");
        istek.setQueryString("token=" + token);
        istek.addHeader("Authorization", "Bearer " + token);
        istek.setContentType("application/json");
        istek.setContent(("{\"sifre\":\"" + sifre + "\"}").getBytes(StandardCharsets.UTF_8));
        return ServerRequest.create(istek, List.of());
    }

    private ServerResponse bozukIslem(ServerRequest istek) {
        throw new IllegalStateException("Beklenmeyen durum");
    }
}
