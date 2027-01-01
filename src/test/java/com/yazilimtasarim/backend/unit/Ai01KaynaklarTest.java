package com.yazilimtasarim.backend.unit;

import com.yazilimtasarim.backend.agent.Agent;
import com.yazilimtasarim.backend.agent.Durum;
import com.yazilimtasarim.backend.agent.Kaynaklar;
import com.yazilimtasarim.backend.agent.YetkiTablosu;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("unit")
@Tag("AI-01")
@DisplayName("AI-01 Yapay zekâya giden metin")
class Ai01KaynaklarTest {
    private final String metin = new Kaynaklar().senaryoIstegi();

    @Test
    @DisplayName("AI-01.1: Metinde uygulama kuralları, iş kuralları ve hata kodları vardır")
    void kurallarVardir() {
        assertThat(metin).contains("| FR-13.3 |", "| BR-09 |", "| 409 | İşlem mevcut durumla çakışıyor |")
                .as("Pipeline kuralları uygulamanın kuralı değildir").doesNotContain("| CI-02.2 |");
    }

    @Test
    @DisplayName("AI-01.1: Metinde yetki tablosunun bütün yolları vardır")
    void yetkiTablosuVardir() {
        assertThat(YetkiTablosu.oku().satirlar()).isNotEmpty()
                .allSatisfy(satir -> assertThat(metin).contains("| " + satir.yontem() + " | `" + satir.yol() + "` |"));
    }

    @Test
    @DisplayName("AI-01.1: Metinde kendi testlerimizin, MatOps testlerinin ve onaylı senaryoların adları vardır")
    void testAdlariVardir() {
        assertThat(metin).contains("FR-10.10: ", "FR-06.11: Her rol, turnuvaya atanmış hakemleri görür",
                "MatOpsApiTest.concurrentScoresOnlyCommitOnceAndImpossibleRoundRollsBack");
        assertThat(Agent.onayliListe()).isNotEmpty()
                .allSatisfy(senaryo -> assertThat(metin).contains(senaryo.get("ad").asText()));
    }

    @Test
    @DisplayName("AI-01.1: Metin, yetki tablosunun zaten denendiğini söyler ve yetki senaryosu istemez")
    void yetkiTablosuYenidenIstenmez() {
        assertThat(metin).contains("Yalnız yetkiyi deneyen senaryo yazma").doesNotContain("yetkisiz erişimi");
    }

    @Test
    @DisplayName("AI-02: Her hazır durum ve yer tutucu metinde anlatılır, doldurulmamış bölüm kalmaz")
    void durumlarAnlatilir() {
        for (Durum durum : Durum.values()) {
            assertThat(metin).contains("| " + durum + " |").contains(durum.yerTutucular());
        }
        assertThat(metin).doesNotContain("[[");
    }

    @Test
    @DisplayName("NFR-01.2: Metinde e-posta, token ve anahtar yoktur")
    void gizliBilgiYoktur() {
        assertThat(metin).isNotBlank().doesNotContainPattern("[\\w.+-]+@[\\w-]+\\.\\w+")
                .doesNotContainPattern("Bearer\\s+[\\w-]{16,}").doesNotContainPattern("AIza[\\w-]{20,}");
    }
}
