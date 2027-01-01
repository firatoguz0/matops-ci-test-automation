package com.yazilimtasarim.backend.unit;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.yazilimtasarim.backend.agent.Durum;
import com.yazilimtasarim.backend.agent.Kisi;
import com.yazilimtasarim.backend.agent.SenaryoAyiklama;
import com.yazilimtasarim.backend.agent.YetkiTablosu;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("unit")
@Tag("AI-02")
@DisplayName("AI-02 Senaryo ayıklama")
class Ai02SenaryoAyiklamaTest {
    private static final ObjectMapper JSON = new ObjectMapper();
    private final SenaryoAyiklama ayiklama = new SenaryoAyiklama(YetkiTablosu.oku());

    @Test
    @DisplayName("AI-02: Biçimi doğru senaryo bütün alanlarıyla kabul edilir")
    void dogruSenaryoKabulEdilir() throws Exception {
        var sonuc = ayiklama.ayikla(liste(gecerli()));

        assertThat(sonuc.gecersizler()).isEmpty();
        assertThat(sonuc.gecerliler()).singleElement().satisfies(senaryo -> {
            assertThat(senaryo.durum()).isEqualTo(Durum.IKINCI_TUR);
            assertThat(senaryo.kisi()).isEqualTo(Kisi.MASA_HAKEMI);
            assertThat(senaryo.govde().get("sonuc").asText()).isEqualTo("BEYAZ");
            assertThat(senaryo.beklenen()).isEqualTo(409);
        });
    }

    @ParameterizedTest(name = "[{0}]")
    @ValueSource(strings = {"PUT /api/maclar/{mac}/sonuc", "`/api/maclar/{mac}/sonuc`", "PUT `/api/maclar/{mac}/sonuc`",
            " /api/maclar/{mac}/sonuc ", "\"/api/maclar/{mac}/sonuc\"", "/maclar/{mac}/sonuc", "api/maclar/{mac}/sonuc",
            "{/api/maclar/{mac}/sonuc"})
    @DisplayName("AI-02: Yolun çevresindeki yöntem, tırnak, boşluk ve fazla { silinir, unutulan /api eklenir")
    void yolunCevresiTemizlenir(String yol) throws Exception {
        assertThat(ayiklama.ayikla(liste(gecerli().put("yol", yol))).gecerliler())
                .singleElement().satisfies(s -> assertThat(s.yol()).isEqualTo("/api/maclar/{mac}/sonuc"));
    }

    @ParameterizedTest(name = "[{0}]")
    @ValueSource(strings = {"PUT http://example.com/api/maclar/{mac}/sonuc", "//example.com/api/maclar/{mac}/sonuc",
            "/api/../ws", "DELETE /api/maclar/{mac}/sonuc"})
    @DisplayName("AI-02.1: Başka adrese giden veya yöntemi tutmayan yol yine elenir, yazılan yol nedende görünür")
    void yabanciYolElenir(String yol) throws Exception {
        var sonuc = ayiklama.ayikla(liste(gecerli().put("yol", yol)));

        assertThat(sonuc.gecerliler()).isEmpty();
        assertThat(sonuc.gecersizler()).singleElement().satisfies(g -> assertThat(g.neden()).contains(yol));
    }

    @Test
    @DisplayName("AI-02: Gövde JSON metni olarak gelirse nesneye çevrilir, boş metin gövde yok demektir")
    void metinGovdeCozulur() throws Exception {
        var dolu = ayiklama.ayikla(liste(gecerli().put("govde", "{\"sonuc\": \"BEYAZ\"}"))).gecerliler();
        var bos = ayiklama.ayikla(liste(gecerli().put("govde", ""))).gecerliler();

        assertThat(dolu).singleElement().satisfies(s -> assertThat(s.govde().get("sonuc").asText()).isEqualTo("BEYAZ"));
        assertThat(bos).singleElement().satisfies(s -> assertThat(s.govde()).isNull());
    }

    @ParameterizedTest(name = "{0} = {1}: {2}")
    @CsvSource(delimiter = ';', value = {
            "eksik;    '\"\"';                                    eksik",
            "ad;       null;                                      ad",
            "durum;    '\"YARIM\"';                               durum",
            "kisi;     '\"HAKEM\"';                               kisi",
            "beklenen; '\"409\"';                                 beklenen",
            "beklenen; 500;                                       beklenen",
            "govde;    '\"metin\"';                               govde",
            "yontem;   '\"DELETE\"';                              06",
            "yol;      '\"/api/oyuncular\"';                      06",
            "yol;      '\"http://example.com/api/maclar/{mac}/sonuc\"'; yol",
            "yol;      '\"/api/maclar/5/sonuc\"';                 numara",
            "yol;      '\"/api/maclar/{turnuva}/sonuc\"';         numara",
            "yol;      '\"/api/maclar/{mac}/sonuc?itiraz={itiraz}\"'; '{itiraz}'",
            "govde;    '{\"surum\": \"{eskiSurum}\"}';            '{eskiSurum}'",
            "govde;    '{\"hakemId\": 5}';                        numara"})
    @DisplayName("AI-02.1, AI-01.2: Hatalı senaryo ayrılır ve nedeni yazar")
    void hataliSenaryoAyrilir(String alan, String deger, String nedendeGecen) throws Exception {
        var bozuk = gecerli().set(alan, JSON.readTree(deger));

        var sonuc = ayiklama.ayikla(liste(bozuk));

        assertThat(sonuc.gecerliler()).isEmpty();
        assertThat(sonuc.gecersizler()).singleElement()
                .satisfies(gecersiz -> assertThat(gecersiz.neden()).contains(nedendeGecen));
    }

    @ParameterizedTest(name = "{0} {1}")
    @CsvSource({"POST, /api/kayit", "POST, /api/giris", "POST, /api/cikis"})
    @DisplayName("AI-02.1: Şifre taşıyan ve oturum kapatan yollar denenmez")
    void denenmeyenYollar(String yontem, String yol) throws Exception {
        var sonuc = ayiklama.ayikla(liste(gecerli().put("yontem", yontem).put("yol", yol)));

        assertThat(sonuc.gecersizler()).singleElement()
                .satisfies(gecersiz -> assertThat(gecersiz.neden()).contains("denenmeyen"));
    }

    @Test
    @DisplayName("AI-08.1: Aynı istek, adı farklı olsa da sonraki turda bir daha denenmez")
    void tekrarElenir() throws Exception {
        ayiklama.ayikla(liste(gecerli()));

        var ikinciTur = ayiklama.ayikla(liste(gecerli().put("ad", "Başka ad")));

        assertThat(ikinciTur.gecersizler()).singleElement()
                .satisfies(gecersiz -> assertThat(gecersiz.neden()).contains("tekrar"));
    }

    @Test
    @DisplayName("AI-02.1: Bir senaryonun hatası diğerlerini etkilemez, liste olmayan cevap boş sayılır")
    void hataDigerleriniEtkilemez() throws Exception {
        var sonuc = ayiklama.ayikla(liste(JSON.readTree("7"), gecerli()));

        assertThat(sonuc.gecerliler()).hasSize(1);
        assertThat(sonuc.gecersizler()).hasSize(1);
        assertThat(ayiklama.ayikla(JSON.readTree("{}")).gecerliler()).isEmpty();
    }

    private static ObjectNode gecerli() throws Exception {
        return (ObjectNode) JSON.readTree("""
                {"ad": "Geçmiş turdaki maça sonuç girilemez", "durum": "IKINCI_TUR", "kisi": "MASA_HAKEMI",
                 "yontem": "PUT", "yol": "/api/maclar/{eskiMac}/sonuc",
                 "govde": {"sonuc": "BEYAZ", "surum": "{eskiMacSurum}"}, "beklenen": 409, "kural": "BR-09",
                 "neden": "Masa hakemi yalnız güncel turda işlem yapar", "eksik": "Geçmiş tura sonuç girme denenmiyor"}""");
    }

    private static JsonNode liste(JsonNode... senaryolar) { return JSON.valueToTree(senaryolar); }
}
