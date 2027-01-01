package com.yazilimtasarim.backend.unit;

import com.yazilimtasarim.backend.agent.Durum;
import com.yazilimtasarim.backend.agent.Kisi;
import com.yazilimtasarim.backend.agent.Rapor;
import com.yazilimtasarim.backend.agent.Senaryo;
import com.yazilimtasarim.backend.agent.SenaryoAyiklama.Gecersiz;
import com.yazilimtasarim.backend.agent.SenaryoSonucu;
import com.yazilimtasarim.backend.agent.SenaryoSonucu.Tur;
import com.yazilimtasarim.backend.agent.kontrol.Karar;
import com.yazilimtasarim.backend.agent.kontrol.Karar.Sonuc;
import com.yazilimtasarim.backend.agent.yapayzeka.YapayZeka.Cevap;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("unit")
@Tag("AI-05")
@DisplayName("AI-05 Agent raporu")
class Ai05RaporTest {
    private final Rapor rapor = new Rapor();

    @Test
    @DisplayName("AI-05: Kesin hatada istek, beklenen ve dönen kod, kural ve neden yazar")
    void kesinHataAyrintilidir() {
        rapor.ekle(sonuc("Baş hakem geri alamaz", 200, Sonuc.KESIN_HATA));
        rapor.ekle(sonuc("Başka senaryo", 403, Sonuc.GECTI));

        assertThat(rapor.metin()).contains("Aşama durdu", "| 1 | 1 | 0 | 0 |", "## Kesin hatalar")
                .contains("| Baş hakem geri alamaz | BAS_HAKEM, SONUC_GIRILDI: `POST /api/maclar/{mac}/geri-al` | 403 | 200: mesaj | FR-12.1 | açıklama | neden |");
    }

    @Test
    @DisplayName("AI-04.3: Yalnız incelenmeli sonuç varsa aşama geçer, sonuç kendi bölümünde yazar")
    void incelenmeliAsamayiDurdurmaz() {
        rapor.ekle(sonuc("Şüpheli", 409, Sonuc.INCELENMELI));

        assertThat(rapor.metin()).contains("Aşama geçti", "## İncelenmeli").doesNotContain("## Kesin hatalar");
    }

    @Test
    @DisplayName("AI-01.2, AI-02.1: Bulunan eksikler yapay zekâ yorumu diye, çalıştırılmayanlar nedeniyle yazar")
    void eksiklerVeGecersizler() {
        rapor.yapayZekaYazdi(new Cevap("deneme-modeli", null), List.of(new Gecersiz("Hatalı senaryo", "yol biçimi hatalı")));
        rapor.ekle(sonuc("Yeni senaryo", 403, Sonuc.GECTI));

        assertThat(rapor.metin()).contains("Yapay zekâ: deneme-modeli", "| 1 | 0 | 0 | 1 |",
                "## Testlerde bulunan eksikler\nYapay zekâ yorumu", "| eksik | FR-12.1 | Yeni senaryo |",
                "| Hatalı senaryo | yol biçimi hatalı |");
    }

    @Test
    @DisplayName("AI-07.1: Yedek model cevap verdiyse asıl modelin neden cevap vermediği de yazar")
    void yedekNedeniYazar() {
        rapor.yapayZekaYazdi(new Cevap("yedek-model", null, "asıl-model: 180 saniyede yanıt vermedi"), List.of());

        assertThat(rapor.metin()).contains("Yapay zekâ: yedek-model (yedek)", "asıl-model: 180 saniyede yanıt vermedi");
    }

    @Test
    @DisplayName("AI-05: Senaryo adındaki işaretler tabloyu bozmaz")
    void isaretlerTabloyuBozmaz() {
        rapor.ekle(sonuc("Bir | iki\n## üç <b>", 403, Sonuc.GECTI));

        assertThat(rapor.metin()).contains("Bir \\| iki ## üç &lt;b>");
    }

    private static SenaryoSonucu sonuc(String ad, int donen, Sonuc sonuc) {
        var senaryo = new Senaryo(ad, Durum.SONUC_GIRILDI, Kisi.BAS_HAKEM, "POST", "/api/maclar/{mac}/geri-al", null,
                403, "FR-12.1", "neden", "eksik");
        return new SenaryoSonucu(senaryo, Tur.YAPAY_ZEKA, donen, "mesaj", new Karar(sonuc, "açıklama"));
    }
}
