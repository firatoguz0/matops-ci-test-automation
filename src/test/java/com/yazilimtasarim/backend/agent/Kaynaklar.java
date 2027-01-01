package com.yazilimtasarim.backend.agent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/** docs/11, "Oku" adımı: yapay zekâya giden metni proje dosyalarından kurar. Metnin kendisi senaryo-istegi.md'dedir. */
public class Kaynaklar {
    private static final Path ISTEKLER = Path.of("src", "test", "resources", "agent");
    private static final Path TESTLER = Path.of("src", "test", "java");
    private static final Pattern TEST_ADI = Pattern.compile("@DisplayName\\(\"([^\"]+)\"\\)");

    public String senaryoIstegi() {
        return oku(ISTEKLER.resolve("senaryo-istegi.md"))
                .replace("[[YETKILER]]", bolum(oku(Path.of("docs", "06-yetki-tablosu.md")), "## Kişiler", "## Tablo değişirse"))
                .replace("[[KURALLAR]]", bolum(oku(Path.of("docs", "02-functional-requirements.md")),
                        "### Kabul koşulları: hesap", "## Açık sorular"))
                .replace("[[TESTLER]]", testAdlari())
                .replace("[[MATOPS_TESTLERI]]", bolum(oku(Path.of("docs", "07-traceability.md")), "## MatOps'tan gelen testler", ""))
                .replace("[[ONAYLILAR]]", onayliAdlari());
    }

    /** AI-08: İlk turun bütün sonuçları. Takip senaryosu yazabilmesi için kurallar yeniden gider, konuşma saklanmaz. */
    public String analizIstegi(List<SenaryoSonucu> sonuclar) { return yorumIstegi("analiz-istegi.md", sonuclar, s -> true); }

    /** Takip senaryolarından yalnız beklenmeyen sonuç verenler. */
    public String bulguIstegi(List<SenaryoSonucu> sonuclar) { return yorumIstegi("bulgu-istegi.md", sonuclar, SenaryoSonucu::takipBulgusu); }

    private String yorumIstegi(String dosya, List<SenaryoSonucu> sonuclar, Predicate<SenaryoSonucu> secim) {
        var metin = IntStream.range(0, sonuclar.size()).filter(i -> secim.test(sonuclar.get(i)))
                .mapToObj(i -> (i + 1) + ". " + sonucMetni(sonuclar.get(i))).collect(Collectors.joining("\n"));
        return oku(ISTEKLER.resolve(dosya)).replace("[[SONUCLAR]]", UygulamaLogu.temizle(metin))
                .replace("[[SENARYO_KURALLARI]]", bolum(senaryoIstegi(), "# Senaryonun alanları", ""));
    }

    private static String sonucMetni(SenaryoSonucu sonuc) {
        var s = sonuc.senaryo();
        return sonuc.karar().sonuc().yazi() + " | " + s.ad() + " | " + s.durum() + ", " + s.kisi() + ": " + s.yontem() + " " + s.yol()
                + (s.govde() == null ? "" : " " + s.govde()) + " | beklenen " + s.beklenen() + ", dönen " + sonuc.donenYazi()
                + " | kural " + s.kural() + (sonuc.log().isEmpty() ? "" : "\n   Uygulama logu:\n" + sonuc.log().indent(3).stripTrailing());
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
