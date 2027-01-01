package com.yazilimtasarim.backend.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yazilimtasarim.backend.agent.Agent;
import com.yazilimtasarim.backend.agent.Kisi;
import com.yazilimtasarim.backend.agent.Rapor;
import com.yazilimtasarim.backend.agent.SenaryoSonucu.Tur;
import com.yazilimtasarim.backend.agent.kontrol.Karar.Sonuc;
import com.yazilimtasarim.backend.agent.yapayzeka.YapayZeka;
import com.yazilimtasarim.backend.destek.EntegrasyonTesti;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;
import static org.assertj.core.api.Assertions.assertThat;

/** İkinci turun akışı. Uygulama gerçek, yapay zekânın cevapları sırayla verilir. */
@Tag("integration")
@Tag("AI-08")
@DisplayName("AI-08 Takip senaryoları")
class Ai08TakipSenaryolariTest extends EntegrasyonTesti {
    private static final String BOS_LISTE = "{\"senaryolar\": []}";

    @LocalServerPort private int port;
    private final List<String> sorular = new ArrayList<>();

    @Test
    @DisplayName("AI-08.1, AI-05.1: En çok 5 takip denenir, fazlası elenir, bulgu yoksa üçüncü istek gitmez")
    void enCokBesTakip() {
        var takipler = Stream.of(Kisi.SAHIP, Kisi.BAS_HAKEM, Kisi.MASA_HAKEMI, Kisi.OYUNCU, Kisi.BASKA_OYUNCU, Kisi.BASKA_BAS_HAKEM)
                .map(kisi -> takip(kisi, 200)).collect(Collectors.joining(","));

        var rapor = calistir(BOS_LISTE, analiz("Kurallar sağlam.", "", takipler));

        assertThat(takipSonuclari(rapor)).hasSize(5).containsOnly(Sonuc.GECTI);
        assertThat(rapor.metin()).contains("> Kurallar sağlam.", "## Takip senaryoları", "| BASKA_BAS_HAKEM listeyi görür | en çok 5");
        assertThat(sorular).hasSize(2);
    }

    @Test
    @DisplayName("AI-08.1: Takip senaryosunda bulgu çıkarsa yapay zekâ onu da yorumlar, üçüncü tur olmaz")
    void bulguYorumlanir() {
        int no = Agent.onayliListe().size() + 1;
        var rapor = calistir(BOS_LISTE, analiz("İlk yorum.", "", takip(Kisi.SAHIP, 409)),
                analiz("İkinci yorum.", "{\"no\": " + no + ", \"neden\": \"Beklenti yanlış olabilir\"}", takip(Kisi.OYUNCU, 200)));

        assertThat(takipSonuclari(rapor)).containsExactly(Sonuc.INCELENMELI);
        assertThat(rapor.metin()).contains("Aşama geçti", "> İlk yorum.", "> İkinci yorum.", "| Beklenti yanlış olabilir |");
        assertThat(sorular).hasSize(3);
    }

    @Test
    @DisplayName("AI-08.2: Analiz isteği başarısız olursa ilk turun sonuçları ve kararı kalır, neden yazar")
    void analizBasarisiz() {
        var rapor = calistir(BOS_LISTE);

        assertThat(rapor.sonuclar()).hasSize(Agent.onayliListe().size());
        assertThat(rapor.metin()).contains("Aşama geçti", "Analiz tamamlanamadı", "cevap kalmadı");
    }

    /** Verilen cevaplar bitince servis hata verir. */
    private Rapor calistir(String... cevaplar) {
        Deque<String> sira = new ArrayDeque<>(List.of(cevaplar));
        return new Agent("http://127.0.0.1:" + port, (soru, sema) -> {
            sorular.add(soru);
            if (sira.isEmpty()) throw new YapayZeka.Hata("cevap kalmadı");
            try {
                return new YapayZeka.Cevap("sahte-model", new ObjectMapper().readTree(sira.poll()));
            } catch (Exception e) {
                throw new IllegalArgumentException(e);
            }
        }).calistir();
    }

    private static List<Sonuc> takipSonuclari(Rapor rapor) {
        return rapor.sonuclar().stream().filter(s -> s.tur() == Tur.TAKIP).map(s -> s.karar().sonuc()).toList();
    }

    private static String analiz(String metin, String nedenler, String takipler) {
        return "{\"analiz\": \"%s\", \"nedenler\": [%s], \"takipler\": [%s]}".formatted(metin, nedenler, takipler);
    }

    private static String takip(Kisi kisi, int beklenen) {
        return """
                {"ad": "%s listeyi görür", "durum": "TASLAK", "kisi": "%s", "yontem": "GET", "yol": "/api/turnuvalar",
                 "govde": null, "beklenen": %d, "kural": "06", "neden": "neden", "eksik": "ilk sonuç"}""".formatted(kisi, kisi, beklenen);
    }
}
