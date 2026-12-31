package com.yazilimtasarim.backend.unit;

import com.yazilimtasarim.backend.agent.Agent;
import com.yazilimtasarim.backend.agent.yapayzeka.YapayZeka;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Tag("unit")
@Tag("AI-03")
@DisplayName("AI-03 Agent yalnız test ortamında çalışır")
class Ai03AgentSinirlariTest {
    private static final YapayZeka YOK = (soru, sema) -> { throw new YapayZeka.Hata("bu testte yok"); };

    @ParameterizedTest(name = "adres: {0}")
    @ValueSource(strings = {"https://matops-production.up.railway.app", "http://localhost.example.com",
            "http://localhost@example.com", "http://192.168.1.10:8080", "localhost:8080", ""})
    @DisplayName("AI-03.1: localhost dışındaki adreste hiç başlamaz")
    void yabanciAdresReddedilir(String adres) {
        assertThatThrownBy(() -> new Agent(adres, YOK)).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("localhost");
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"http://localhost:8080", "http://127.0.0.1:8091"})
    @DisplayName("AI-03.1: Bu bilgisayardaki uygulama kabul edilir")
    void yerelAdresKabulEdilir(String adres) {
        assertThatCode(() -> new Agent(adres, YOK)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("AI-03.2: Uygulama yanıt vermezse agent durur, nedeni raporda yazar")
    void uygulamaKapaliysaDurur() {
        // 1 numaralı portta hiçbir uygulama yoktur, bağlantı hemen reddedilir.
        var rapor = new Agent("http://localhost:1", YOK).calistir();

        assertThat(rapor.durmaNedeni()).contains("/durum gönderilemedi");
        assertThat(rapor.metin()).contains("Aşama durdu").contains(rapor.durmaNedeni());
    }
}
