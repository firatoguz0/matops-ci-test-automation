package com.yazilimtasarim.backend.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yazilimtasarim.backend.agent.Durum;
import com.yazilimtasarim.backend.agent.HazirDurumlar;
import com.yazilimtasarim.backend.agent.Kisi;
import com.yazilimtasarim.backend.agent.YetkiTablosu;
import com.yazilimtasarim.backend.agent.YetkiTablosu.Satir;
import com.yazilimtasarim.backend.agent.YetkiTablosu.Zaman;
import com.yazilimtasarim.backend.destek.EntegrasyonTesti;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
@Tag("AI-04")
@DisplayName("AI-04 Yetki tablosu uygulamayla aynı mı?")
class Ai04YetkiTablosuTest extends EntegrasyonTesti {
    private static final YetkiTablosu TABLO = YetkiTablosu.oku();
    private static final Map<String, Object> TURNUVA =
            Map.of("ad", "Yeni", "tempo", "15+10", "eslestirmeTuru", "HOLLANDA", "turSayisi", 2);

    /** Geçerli gövdeler. Gövde yanlış olsaydı yetkisiz kişi 403 yerine 422 alırdı (docs/06, hata sırası). */
    private static final Map<String, Map<String, Object>> GOVDELER = Map.of(
            "POST /api/turnuvalar", TURNUVA,
            "PUT /api/turnuvalar/{id}", TURNUVA,
            "POST /api/turnuvalar/{id}/hakemler", Map.of("hakemId", "{baskaMasaHakemi}"),
            "PUT /api/turnuvalar/{id}/hakemler/{hakemId}", Map.of("hakemId", "{baskaMasaHakemi}"),
            "PATCH /api/kayitlar/{id}", Map.of("onaylandi", true),
            "PUT /api/maclar/{id}/sonuc", Map.of("sonuc", "SIYAH"),
            "PATCH /api/maclar/{id}/sonuc", Map.of("sonuc", "SIYAH", "surum", "{surum}"),
            "POST /api/maclar/{id}/itirazlar", Map.of("aciklama", "Saat durdu"),
            "PUT /api/itirazlar/{id}/karar", Map.of("karar", "Tamam"));

    private static HazirDurumlar durumlar;

    @Autowired private RouterFunction<ServerResponse> rotalar;

    @Test
    @DisplayName("AI-04.5: Uygulamadaki her yol tablodadır, tabloda fazladan yol yoktur")
    void herYolTablodadir() {
        // Spring'in kendi listesi: "(GET && /api/ben) -> ..."
        var uygulamada = Pattern.compile("\\((GET|POST|PUT|PATCH|DELETE) && (/api/[^)]+)\\)").matcher(rotalar.toString())
                .results().map(yol -> yol.group(1) + " " + yol.group(2)).toList();

        assertThat(TABLO.satirlar()).extracting(satir -> satir.yontem() + " " + satir.yol()).isNotEmpty()
                .hasSameElementsAs(uygulamada);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("denenecekSatirlar")
    @DisplayName("AI-04.5: Tabloda yetkisi olmayan 403, oturumu olmayan 401 alır, yetkili ikisini de almaz")
    void satirUygulamaylaAynidir(Satir satir) {
        if (durumlar == null) durumlar = new HazirDurumlar(api);
        var hazir = durumlar.kur(durumSec(satir));
        if (satir.zaman() == Zaman.KARAR_VERILINCE) {
            hazir.gonder(Kisi.MASA_HAKEMI, "PUT", "/api/itirazlar/{itiraz}/karar", govde(satir));
        }

        // Önce yetkisizler: yetkilinin isteği turnuvayı değiştirir.
        for (Kisi kisi : yetkisizlerOnce(satir)) {
            int kod = hazir.gonder(kisi, satir.yontem(), yerTutuculuYol(satir), govde(satir)).kod();

            if (satir.yetkililer().contains(kisi)) assertThat(kod).as(kisi.name()).isLessThan(500).isNotIn(401, 403);
            else assertThat(kod).as(kisi.name()).isEqualTo(kisi == Kisi.GIRISSIZ ? 401 : 403);
        }
    }

    /** Çıkış denenmez: ortak hesapların oturumunu kapatırdı. Onu Fr02OturumTest dener. */
    static List<Satir> denenecekSatirlar() {
        return TABLO.satirlar().stream().filter(satir -> !satir.yol().equals("/api/cikis")).toList();
    }

    private static List<Kisi> yetkisizlerOnce(Satir satir) {
        return Arrays.stream(Kisi.values()).sorted((a, b) -> Boolean.compare(
                satir.yetkililer().contains(a), satir.yetkililer().contains(b))).toList();
    }

    /** Satırın geçerli olduğu ve yoldaki kaydın bulunduğu ilk durum. */
    private static Durum durumSec(Satir satir) {
        if (satir.zaman() == Zaman.KARAR_VERILINCE) return Durum.ITIRAZ_ACIK;
        return Arrays.stream(Durum.values()).filter(satir.zaman()::kapsar)
                .filter(durum -> !yerTutuculuYol(satir).contains("{mac}") || durum.yerTutucular().contains("{mac}"))
                .filter(durum -> !yerTutuculuYol(satir).contains("{itiraz}") || durum.yerTutucular().contains("{itiraz}"))
                .findFirst().orElseThrow();
    }

    private static String yerTutuculuYol(Satir satir) {
        return satir.yol().replace("turnuvalar/{id}", "turnuvalar/{turnuva}").replace("kayitlar/{id}", "kayitlar/{basvuru}")
                .replace("maclar/{id}", "maclar/{mac}").replace("itirazlar/{id}", "itirazlar/{itiraz}")
                .replace("oyuncular/{id}", "oyuncular/{oyuncu}").replace("{oyuncuId}", "{oyuncu}")
                .replace("{hakemId}", "{masaHakemi}");
    }

    private static JsonNode govde(Satir satir) {
        boolean kayitVeyaGiris = List.of("/api/kayit", "/api/giris").contains(satir.yol());
        var govde = kayitVeyaGiris ? Map.of() : GOVDELER.get(satir.yontem() + " " + satir.yol());
        return new ObjectMapper().valueToTree(govde);
    }
}
