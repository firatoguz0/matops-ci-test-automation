package com.yazilimtasarim.backend.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yazilimtasarim.backend.agent.Agent;
import com.yazilimtasarim.backend.agent.SenaryoSonucu;
import com.yazilimtasarim.backend.agent.yapayzeka.YapayZeka;
import com.yazilimtasarim.backend.destek.EntegrasyonTesti;
import java.util.ArrayList;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;
import static org.assertj.core.api.Assertions.assertThat;

/** Agent'ın bütün akışı. Uygulama gerçek, yapay zekâ sahtedir. */
@Tag("integration")
@Tag("AI-07")
@DisplayName("AI-07 Agent ve yapay zekâ")
class Ai07YapayZekaliAgentTest extends EntegrasyonTesti {
    /** Biri doğru, birinin beklentisi yanlış, biri tabloda olmayan bir yola gidiyor. */
    private static final String CEVAP = """
            {"senaryolar": [
              {"ad": "Doğru senaryo", "durum": "ILK_TUR", "kisi": "MASA_HAKEMI", "yontem": "PUT",
               "yol": "/api/maclar/{mac}/sonuc", "govde": "{\\"sonuc\\": \\"SIYAH\\", \\"surum\\": \\"{surum}\\"}", "beklenen": 200,
               "kural": "FR-11.1", "neden": "neden", "eksik": "eksik"},
              {"ad": "Yanlış beklenti", "durum": "ILK_TUR", "kisi": "MASA_HAKEMI", "yontem": "POST",
               "yol": "/api/maclar/{mac}/itirazlar", "govde": {"aciklama": "Saat durdu"}, "beklenen": 409,
               "kural": "FR-17.1", "neden": "neden", "eksik": "eksik"},
              {"ad": "Uydurma yol", "durum": "ILK_TUR", "kisi": "SAHIP", "yontem": "GET", "yol": "/api/oyuncular",
               "govde": null, "beklenen": 200, "kural": "FR-05", "neden": "neden", "eksik": "eksik"}]}""";

    @LocalServerPort private int port;

    @Test
    @DisplayName("AI-02.1, AI-04.3: Yapay zekânın yanlış beklentisi incelenmeli olur, uydurma yol denenmez, aşama geçer")
    void yeniSenaryolarDenenir() {
        var rapor = agent((soru, sema) -> new YapayZeka.Cevap("sahte-model", json(CEVAP))).calistir();

        assertThat(rapor.sonuclar()).filteredOn(sonuc -> sonuc.tur() == SenaryoSonucu.Tur.YAPAY_ZEKA)
                .extracting(sonuc -> sonuc.senaryo().ad() + " " + sonuc.donen() + " " + sonuc.karar().sonuc())
                .containsExactly("Doğru senaryo 200 GECTI", "Yanlış beklenti 201 INCELENMELI");
        assertThat(rapor.metin()).contains("Aşama geçti", "Yapay zekâ: sahte-model", "| Uydurma yol |");
    }

    @Test
    @DisplayName("AI-07.2: Yapay zekâ çalışmazsa onaylı senaryolar yine denenir, aşama geçer, neden yazar")
    void yapayZekaYoksaOnaylilarCalisir() {
        var rapor = agent((soru, sema) -> { throw new YapayZeka.Hata("sınır doldu"); }).calistir();

        assertThat(rapor.sonuclar()).hasSize(Agent.onayliListe().size());
        assertThat(rapor.metin()).contains("Aşama geçti", "yalnız onaylı senaryolar denendi", "sınır doldu");
    }

    @Test
    @DisplayName("AI-02: Şemada eleman sayısı sınırı ve isteğe bağlı alan yoktur, Gemini öyle şemayı reddediyor")
    void semaSadedir() {
        var semalar = new ArrayList<JsonNode>();
        agent((soru, sema) -> {
            semalar.add(sema);
            throw new YapayZeka.Hata("yalnız şemaya bakılıyor");
        }).calistir();

        var senaryo = semalar.get(0).at("/properties/senaryolar/items");
        assertThat(semalar.get(0).toString()).doesNotContain("minItems", "maxItems");
        assertThat(senaryo.get("required")).hasSameSizeAs(senaryo.get("properties"));
        assertThat(senaryo.at("/properties/govde").has("properties")).isFalse();
    }

    private Agent agent(YapayZeka yapayZeka) { return new Agent("http://127.0.0.1:" + port, yapayZeka); }

    private static JsonNode json(String metin) {
        try {
            return new ObjectMapper().readTree(metin);
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    }
}
