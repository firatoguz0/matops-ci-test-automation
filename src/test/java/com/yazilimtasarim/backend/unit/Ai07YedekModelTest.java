package com.yazilimtasarim.backend.unit;

import com.fasterxml.jackson.databind.node.NullNode;
import com.yazilimtasarim.backend.agent.yapayzeka.YapayZeka;
import com.yazilimtasarim.backend.agent.yapayzeka.YapayZeka.Cevap;
import com.yazilimtasarim.backend.agent.yapayzeka.YedekliYapayZeka;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Tag("unit")
@Tag("AI-07")
@DisplayName("AI-07 Yedek modele geçiş")
class Ai07YedekModelTest {
    private final List<String> sorulanlar = new ArrayList<>();

    @Test
    @DisplayName("AI-07.1: Asıl model çalışıyorsa yedeğe sorulmaz")
    void aslYeter() {
        var cevap = sor(calisan("asıl"), calisan("yedek"));

        assertThat(cevap.model()).isEqualTo("asıl");
        assertThat(cevap.yedekNedeni()).isEmpty();
        assertThat(sorulanlar).containsExactly("asıl");
    }

    @Test
    @DisplayName("AI-07.1: Asıl model hata verirse yedek denenir, ikisine de birer kez sorulur")
    void yedegeGecer() {
        var cevap = sor(bozuk("asıl"), calisan("yedek"));

        assertThat(cevap.model()).isEqualTo("yedek");
        assertThat(cevap.yedekNedeni()).isEqualTo("asıl bozuk");
        assertThat(sorulanlar).containsExactly("asıl", "yedek");
    }

    @Test
    @DisplayName("AI-07.1: Cevap vermeyen model aynı çalıştırmada yeniden beklenmez")
    void cevapVermeyeneTekrarSorulmaz() {
        var servis = new YedekliYapayZeka(List.of(bozuk("asıl"), calisan("yedek")));

        servis.sor("Birinci", NullNode.getInstance());
        var ikinci = servis.sor("İkinci", NullNode.getInstance());

        assertThat(ikinci.yedekNedeni()).isEqualTo("asıl bozuk");
        assertThat(sorulanlar).containsExactly("asıl", "yedek", "yedek");
    }

    @Test
    @DisplayName("AI-07.2: İkisi de çalışmazsa hata iki nedeni de söyler")
    void ikisiDeCalismaz() {
        assertThatThrownBy(() -> sor(bozuk("asıl"), bozuk("yedek"))).isInstanceOf(YapayZeka.Hata.class)
                .hasMessageContaining("asıl bozuk").hasMessageContaining("yedek bozuk");
    }

    @Test
    @DisplayName("AI-07.2: Anahtar yoksa hiçbir istek gitmez, neden yazar")
    void anahtarYok() {
        for (String anahtar : new String[]{null, " "}) {
            assertThatThrownBy(() -> YedekliYapayZeka.ayarlardan(anahtar).sor("Soru", NullNode.getInstance()))
                    .isInstanceOf(YapayZeka.Hata.class).hasMessageContaining("GEMINI_API_KEY");
        }
    }

    private Cevap sor(YapayZeka... servisler) {
        return new YedekliYapayZeka(List.of(servisler)).sor("Soru", NullNode.getInstance());
    }

    private YapayZeka calisan(String ad) {
        return (soru, sema) -> {
            sorulanlar.add(ad);
            return new Cevap(ad, NullNode.getInstance());
        };
    }

    private YapayZeka bozuk(String ad) {
        return (soru, sema) -> {
            sorulanlar.add(ad);
            throw new YapayZeka.Hata(ad + " bozuk");
        };
    }
}
