package com.yazilimtasarim.backend.unit;

import com.yazilimtasarim.backend.agent.Durum;
import com.yazilimtasarim.backend.agent.Kisi;
import com.yazilimtasarim.backend.agent.Senaryo;
import com.yazilimtasarim.backend.agent.YetkiTablosu;
import com.yazilimtasarim.backend.agent.kontrol.Deneme;
import com.yazilimtasarim.backend.agent.kontrol.Karar.Sonuc;
import com.yazilimtasarim.backend.agent.kontrol.KararVerici;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("unit")
@Tag("AI-04")
@DisplayName("AI-04 Kararı kod verir")
class Ai04KararTest {
    private final KararVerici kararVerici = new KararVerici(YetkiTablosu.oku());

    @ParameterizedTest(name = "beklenen {0}, dönen {1}, onaylı {2}: {3}")
    @CsvSource({"200, 500, false, KESIN_HATA", "200, 503, true, KESIN_HATA", "500, 500, false, KESIN_HATA"})
    @DisplayName("AI-04.1: 500 ve üstü her zaman kesin hatadır, senaryo onu beklese bile")
    void sunucuHatasi(int beklenen, int donen, boolean onayli, Sonuc sonuc) {
        assertThat(geriAlma(Kisi.MASA_HAKEMI, beklenen, donen, onayli)).isEqualTo(sonuc);
    }

    @ParameterizedTest(name = "{0}, beklenen {1}, dönen {2}: {3}")
    @CsvSource({
            "BAS_HAKEM,   403, 200, KESIN_HATA",
            "BAS_HAKEM,   200, 200, KESIN_HATA",
            "GIRISSIZ,    401, 200, KESIN_HATA",
            "MASA_HAKEMI, 200, 200, GECTI",
            "BAS_HAKEM,   403, 409, INCELENMELI"})
    @DisplayName("AI-04.2: Yetkisiz kişinin isteği kabul edilirse kesin hatadır, reddedilirse değildir")
    void yetkiAsimi(Kisi kisi, int beklenen, int donen, Sonuc sonuc) {
        assertThat(geriAlma(kisi, beklenen, donen, false)).isEqualTo(sonuc);
    }

    @ParameterizedTest(name = "onaylı {0}, dönen {1}: {2}")
    @CsvSource({"false, 409, INCELENMELI", "true, 409, KESIN_HATA", "false, 200, GECTI", "true, 200, GECTI"})
    @DisplayName("AI-04.3, AI-04.4: Beklenmeyen kod yapay zekânın senaryosunda incelenmeli, onaylıda kesin hatadır")
    void beklenmeyenKod(boolean onayli, int donen, Sonuc sonuc) {
        assertThat(geriAlma(Kisi.MASA_HAKEMI, 200, donen, onayli)).isEqualTo(sonuc);
    }

    /** Sonucu geri alma: tabloya göre yalnız masa hakemi yapabilir. */
    private Sonuc geriAlma(Kisi kisi, int beklenen, int donen, boolean onayli) {
        var senaryo = new Senaryo("Geri alma", Durum.SONUC_GIRILDI, kisi, "POST", "/api/maclar/{mac}/geri-al", null,
                beklenen, "FR-12.1", "neden", "eksik");
        return kararVerici.ver(new Deneme(senaryo, onayli, donen)).sonuc();
    }
}
