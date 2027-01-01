package com.yazilimtasarim.backend.integration;

import com.yazilimtasarim.backend.destek.ApiIstemcisi.Hesap;
import com.yazilimtasarim.backend.destek.EntegrasyonTesti;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
@Tag("FR-21")
@DisplayName("FR-21 Başvuruyu geri çekme")
class Fr21BasvuruGeriCekmeTest extends EntegrasyonTesti {

    @Test
    @DisplayName("FR-21.1: Onaylı başvuru da geri çekilir, yeniden başvuru onay bekler")
    void geriCekilirVeYenidenBasvurulur() {
        var turnuva = ikiKisilik().kur();
        var ada = turnuva.oyuncular().get(0);

        assertThat(geriCek(turnuva, ada)).isEqualTo(204);

        assertThat(api.gonder("GET", turnuva.yol() + "/kayitlar/ben", ada, null).kod()).isEqualTo(404);
        assertThat(api.basarili("GET", turnuva.yol() + "/kayitlar", turnuva.organizator(), null).findValuesAsText("ad"))
                .containsExactly("Bora");
        var yeni = api.basarili("POST", turnuva.yol() + "/kayitlar", ada, null);
        assertThat(yeni.get("onaylandi").asBoolean()).isFalse();
    }

    @Test
    @DisplayName("FR-21.2: Başlamış turnuvada, başvurusuz veya oyuncu olmayan kişi geri çekemez")
    void yanlisDurumdaGeriCekilemez() {
        var taslak = ikiKisilik().kur();
        var baslamis = ikiKisilik().baslat();

        assertThat(geriCek(baslamis, baslamis.oyuncular().get(0))).isEqualTo(409);
        assertThat(geriCek(taslak, baslamis.oyuncular().get(0))).isEqualTo(404);
        for (var kim : List.of(taslak.organizator(), taslak.basHakem(), taslak.masaHakemi())) {
            assertThat(geriCek(taslak, kim)).isEqualTo(403);
        }
        assertThat(baslamis.maclar()).hasSize(1);
    }

    @Test
    @DisplayName("FR-21.10: Aynı anda onaylanan başvuru yine silinir, kimse 500 almaz")
    void onaylaAyniAndaGeriCekilir() throws Exception {
        var kurulum = HazirTurnuva.kurulum(api);
        for (int i = 0; i < 8; i++) kurulum.oyuncu("Oyuncu " + i, 1500);
        var turnuva = kurulum.kur();
        var havuz = Executors.newFixedThreadPool(2);
        try {
            for (var oyuncu : turnuva.oyuncular()) {
                // Hazır turnuvada başvurular onaylıdır. Onaysız başlasın diye yeniden başvurulur.
                geriCek(turnuva, oyuncu);
                var basvuru = api.basarili("POST", turnuva.yol() + "/kayitlar", oyuncu, null).get("id");
                var baslangic = new CyclicBarrier(2);
                Callable<Integer> onay = () -> {
                    baslangic.await();
                    return api.gonder("PATCH", "/kayitlar/" + basvuru, turnuva.organizator(), Map.of("onaylandi", true)).kod();
                };
                Callable<Integer> cekme = () -> {
                    baslangic.await();
                    return geriCek(turnuva, oyuncu);
                };
                var kodlar = havuz.invokeAll(List.of(onay, cekme));

                assertThat(kodlar.get(0).get()).isIn(200, 404, 409);
                assertThat(kodlar.get(1).get()).isEqualTo(204);
            }
        } finally {
            havuz.shutdownNow();
        }
        assertThat(api.basarili("GET", turnuva.yol() + "/kayitlar", turnuva.organizator(), null)).isEmpty();
    }

    private HazirTurnuva.Kurulum ikiKisilik() {
        return HazirTurnuva.kurulum(api).oyuncu("Ada", 1600).oyuncu("Bora", 1500);
    }

    private int geriCek(HazirTurnuva turnuva, Hesap kim) {
        return api.gonder("DELETE", turnuva.yol() + "/kayitlar/ben", kim, null).kod();
    }
}
