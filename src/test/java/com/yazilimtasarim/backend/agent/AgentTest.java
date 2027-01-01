package com.yazilimtasarim.backend.agent;

import com.yazilimtasarim.backend.agent.kontrol.Karar.Sonuc;
import com.yazilimtasarim.backend.agent.yapayzeka.YapayZeka;
import com.yazilimtasarim.backend.agent.yapayzeka.YedekliYapayZeka;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

/**
 * Pipeline'ın AI Agent aşaması. Uygulamayı kendisi açmaz, çalışan uygulamaya bağlanır:
 * mvnw test -Pagent -Dmatops.adres=http://localhost:8091
 * -Dmatops.log=uygulama.log verilirse 500 hatasının nedeni o dosyada aranır.
 * GEMINI_API_KEY yoksa yalnız onaylı senaryoları dener.
 */
@Tag("agent")
@DisplayName("AI Agent")
class AgentTest {
    private static final Path KLASOR = Path.of("target", "agent");

    @TestFactory
    @DisplayName("Senaryolar")
    Stream<DynamicTest> senaryolar() throws IOException {
        Files.createDirectories(KLASOR);
        for (int no = 1; no <= 3; no++) Files.deleteIfExists(cevapDosyasi(no));
        String log = System.getProperty("matops.log");
        var yapayZeka = kaydeden(YedekliYapayZeka.ayarlardan(System.getenv("GEMINI_API_KEY")));
        var rapor = new Agent(System.getProperty("matops.adres", "http://localhost:8080"), yapayZeka,
                new UygulamaLogu(log == null ? null : Path.of(log))).calistir();

        // Rapor kontrollerden önce yazılır: aşama kalsa da okunabilir.
        Files.writeString(KLASOR.resolve("rapor.md"), rapor.metin());

        var bitti = dynamicTest("Agent işini bitirdi", () -> assertThat(rapor.durmaNedeni()).isNull());
        return Stream.concat(Stream.of(bitti), rapor.sonuclar().stream().map(AgentTest::test));
    }

    private static Path cevapDosyasi(int no) { return KLASOR.resolve("cevap-" + no + ".json"); }

    /** Modelin cevaplarını olduğu gibi saklar: 1 senaryolar, 2 analiz ve takipler, 3 takip bulgularının yorumu. Bir senaryo beklenmedik biçimde elenirse nedeni buradan görülür. */
    private static YapayZeka kaydeden(YapayZeka servis) {
        var no = new AtomicInteger();
        return (soru, sema) -> {
            var cevap = servis.sor(soru, sema);
            try {
                Files.writeString(cevapDosyasi(no.incrementAndGet()), cevap.icerik().toPrettyString());
            } catch (IOException e) {
                throw new UncheckedIOException("Modelin cevabı kaydedilemedi", e);
            }
            return cevap;
        };
    }

    /** İncelenmeli sonuç "atlandı" görünür: aşamayı durdurmaz ama gözden de kaçmaz. */
    private static DynamicTest test(SenaryoSonucu sonuc) {
        var karar = sonuc.karar();
        return dynamicTest(sonuc.senaryo().ad(), () -> {
            assumeTrue(karar.sonuc() != Sonuc.INCELENMELI, karar.aciklama());
            assertThat(karar.sonuc()).as("%s (beklenen %s, dönen %s)", karar.aciklama(), sonuc.senaryo().beklenen(),
                    sonuc.donen()).isEqualTo(Sonuc.GECTI);
        });
    }
}
