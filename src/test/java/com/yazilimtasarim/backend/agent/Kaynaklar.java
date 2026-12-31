package com.yazilimtasarim.backend.agent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/** docs/11, "Oku" adımı: yapay zekâya giden metni proje dosyalarından kurar. Metnin kendisi senaryo-istegi.md'dedir. */
public class Kaynaklar {
    private static final Path ISTEK = Path.of("src", "test", "resources", "agent", "senaryo-istegi.md");
    private static final Path TESTLER = Path.of("src", "test", "java");
    private static final Pattern TEST_ADI = Pattern.compile("@DisplayName\\(\"([^\"]+)\"\\)");

    public String senaryoIstegi() {
        return oku(ISTEK)
                .replace("[[YETKILER]]", bolum(oku(Path.of("docs", "06-yetki-tablosu.md")), "## Kişiler", "## Tablo değişirse"))
                .replace("[[KURALLAR]]", bolum(oku(Path.of("docs", "02-functional-requirements.md")),
                        "### Kabul koşulları: hesap", "## Açık sorular"))
                .replace("[[TESTLER]]", testAdlari())
                .replace("[[MATOPS_TESTLERI]]", bolum(oku(Path.of("docs", "07-traceability.md")), "## MatOps'tan gelen testler", ""))
                .replace("[[ONAYLILAR]]", onayliAdlari());
    }

    private static String testAdlari() {
        try (var dosyalar = Files.walk(TESTLER)) {
            return dosyalar.filter(dosya -> dosya.toString().endsWith("Test.java")).sorted()
                    .flatMap(dosya -> TEST_ADI.matcher(oku(dosya)).results())
                    .map(ad -> "- " + ad.group(1)).collect(Collectors.joining("\n"));
        } catch (IOException e) {
            throw new IllegalStateException("Test adları okunamadı", e);
        }
    }

    private static String onayliAdlari() {
        return StreamSupport.stream(Agent.onayliListe().spliterator(), false)
                .map(senaryo -> "- " + senaryo.get("ad").asText()).collect(Collectors.joining("\n"));
    }

    /** İki başlığın arası. Başlık değişirse eksik metin göndermek yerine burada kalır. */
    private static String bolum(String metin, String bas, String son) {
        int ilk = metin.indexOf(bas);
        int bitis = son.isEmpty() ? metin.length() : metin.indexOf(son, ilk);
        if (ilk < 0 || bitis < 0) throw new IllegalStateException("Dokümanda bulunamadı: " + bas + " ... " + son);
        return metin.substring(ilk, bitis).strip();
    }

    private static String oku(Path dosya) {
        try {
            return Files.readString(dosya).replace("\r\n", "\n");
        } catch (IOException e) {
            throw new IllegalStateException(dosya + " okunamadı", e);
        }
    }
}
