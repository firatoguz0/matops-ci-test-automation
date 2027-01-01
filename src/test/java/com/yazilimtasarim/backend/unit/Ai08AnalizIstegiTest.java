package com.yazilimtasarim.backend.unit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yazilimtasarim.backend.agent.Durum;
import com.yazilimtasarim.backend.agent.Kaynaklar;
import com.yazilimtasarim.backend.agent.Kisi;
import com.yazilimtasarim.backend.agent.Senaryo;
import com.yazilimtasarim.backend.agent.SenaryoSonucu;
import com.yazilimtasarim.backend.agent.SenaryoSonucu.Tur;
import com.yazilimtasarim.backend.agent.kontrol.Karar;
import com.yazilimtasarim.backend.agent.kontrol.Karar.Sonuc;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("unit")
@Tag("AI-08")
@DisplayName("AI-08 Analiz için yapay zekâya giden metin")
class Ai08AnalizIstegiTest {
    private final String metin = new Kaynaklar().analizIstegi(List.of(
            sonuc("Sonuç girilir", 200, "", Sonuc.GECTI, ""),
            sonuc("Geçmiş görülür", 500, "ali@example.com işlenemedi", Sonuc.KESIN_HATA, "IllegalStateException: geçmiş yok")));

    @Test
    @DisplayName("AI-08: Metinde numaralı sonuçlar, isteğin gövdesi ve hatanın logu vardır")
    void sonuclarVardir() {
        assertThat(metin).contains("1. Geçti | Sonuç girilir | ILK_TUR, MASA_HAKEMI: PUT /api/maclar/{mac}/sonuc {\"sonuc\":\"BEYAZ\"}",
                "2. Kesin hata | Geçmiş görülür", "beklenen 200, dönen 500", "IllegalStateException: geçmiş yok");
    }

    @Test
    @DisplayName("AI-08: Takip senaryosu yazabilmesi için hazır durumlar, yetki tablosu ve kurallar da vardır")
    void kurallarVardir() {
        assertThat(metin).contains("# Hazır durumlar", "| FR-13.3 |", "# Yetki tablosu").doesNotContain("[[", "tam 15");
    }

    @Test
    @DisplayName("AI-08: Takipler için de zaten denenenler verilir ve bunların yeniden seçilmemesi istenir")
    void denenenlerYenidenIstenmez() {
        assertThat(metin).contains("\"Zaten denenenler\" bölümündekileri seçme", "# Zaten denenenler",
                "MatOpsApiTest.seedsScoresUndoCorrectionAndPermissions");
    }

    @Test
    @DisplayName("NFR-01.2: Uygulamanın mesajındaki e-posta gönderilmez")
    void gizliBilgiGitmez() {
        assertThat(metin).contains("işlenemedi").doesNotContain("ali@example.com");
    }

    private static SenaryoSonucu sonuc(String ad, int donen, String mesaj, Sonuc sonuc, String log) {
        var govde = new ObjectMapper().createObjectNode().put("sonuc", "BEYAZ");
        var senaryo = new Senaryo(ad, Durum.ILK_TUR, Kisi.MASA_HAKEMI, "PUT", "/api/maclar/{mac}/sonuc", govde, 200,
                "FR-11.1", "neden", "eksik");
        return new SenaryoSonucu(senaryo, Tur.YAPAY_ZEKA, donen, mesaj, new Karar(sonuc, "açıklama"), log);
    }
}
