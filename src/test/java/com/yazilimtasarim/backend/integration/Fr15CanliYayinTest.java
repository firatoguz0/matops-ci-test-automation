package com.yazilimtasarim.backend.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.yazilimtasarim.backend.destek.EntegrasyonTesti;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
@Tag("FR-15")
@DisplayName("FR-15 Canlı güncelleme")
class Fr15CanliYayinTest extends EntegrasyonTesti {
    private static final int MAC_SAYISI = 20;

    @Test
    @DisplayName("FR-15.3: Canlı izleyen varken 20 sonuç aynı anda girilir, hepsi kaydolur ve yayınlanır")
    void ayniAndaGirilenSonuclarKilitlenmez() throws Exception {
        var kurulum = HazirTurnuva.kurulum(api);
        for (int i = 1; i <= 2 * MAC_SAYISI; i++) kurulum.oyuncu("Oyuncu " + i, 1500 + i);
        var turnuva = kurulum.baslat();

        try (var izleyici = izle(turnuva, turnuva.basHakem())) {
            assertThat(izleyici.sonrakiOlay().get("olay").asText()).isEqualTo("ABONE");

            assertThat(hepsineAyniAndaSonucGir(turnuva)).hasSize(MAC_SAYISI).containsOnly(200);
            var olaylar = new ArrayList<JsonNode>();
            for (int i = 0; i < MAC_SAYISI; i++) olaylar.add(izleyici.sonrakiOlay());

            assertThat(olaylar).extracting(olay -> olay.get("olay").asText()).containsOnly("SONUC_GIRILDI");
            // Her maç 1 puan dağıtır. Toplamlar 1'den 20'ye kadarsa hiçbir olay kaybolmamış demektir.
            assertThat(olaylar).extracting(this::dagitilanPuan)
                    .containsExactlyInAnyOrderElementsOf(IntStream.rangeClosed(1, MAC_SAYISI).boxed().toList());
        }
    }

    private List<Integer> hepsineAyniAndaSonucGir(HazirTurnuva turnuva) throws Exception {
        var baslangic = new CyclicBarrier(MAC_SAYISI);
        var istekler = new ArrayList<Callable<Integer>>();
        for (var mac : turnuva.maclar()) {
            istekler.add(() -> {
                baslangic.await();
                return api.gonder("PUT", "/maclar/" + mac.get("id") + "/sonuc", turnuva.masaHakemi(),
                        Map.of("sonuc", "BEYAZ")).kod();
            });
        }
        var havuz = Executors.newFixedThreadPool(MAC_SAYISI);
        try {
            var kodlar = new ArrayList<Integer>();
            for (var sonuc : havuz.invokeAll(istekler)) kodlar.add(sonuc.get());
            return kodlar;
        } finally {
            havuz.shutdownNow();
        }
    }

    private int dagitilanPuan(JsonNode olay) {
        double toplam = 0;
        for (var oyuncu : olay.at("/durum/puanDurumu")) toplam += oyuncu.get("puan").asDouble();
        return (int) toplam;
    }
}
