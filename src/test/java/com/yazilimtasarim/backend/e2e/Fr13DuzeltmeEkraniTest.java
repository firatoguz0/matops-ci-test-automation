package com.yazilimtasarim.backend.e2e;

import com.fasterxml.jackson.databind.JsonNode;
import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import com.yazilimtasarim.backend.destek.TarayiciTesti;
import com.yazilimtasarim.backend.e2e.sayfalar.GirisSayfasi;
import java.util.List;
import java.util.stream.StreamSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("e2e")
@Tag("FR-13")
@DisplayName("FR-13 Sonuç düzeltme ekranı")
class Fr13DuzeltmeEkraniTest extends TarayiciTesti {
    @Test
    @DisplayName("FR-13.4: Baş hakem geçmiş turdaki sonucu düzeltir, puan değişir, güncel turun eşleşmeleri aynı kalır")
    void gecmisTurDuzeltilir() {
        var basHakem = kayitli("Baran", Role.BAS_HAKEM);
        String ad = benzersiz("Kış Kupası");
        // İlk turda Ada ile Bora berabere kalır, Nil BAY geçer. İkinci turun sonuçları bekleniyor.
        var hazir = HazirTurnuva.kurulum(api).ad(ad).basHakem(hesap(basHakem))
                .oyuncu("Ada", 1800).oyuncu("Bora", 1700).oyuncu("Nil", 1400).baslat();
        hazir.sonucGir("BERABERE");
        api.basarili("POST", hazir.yol() + "/turlar", hazir.basHakem(), null);
        var eslesmeler = ikinciTur(hazir);

        var sayfa = GirisSayfasi.ac(tarayici, adres).girisYap(basHakem).turnuvayaGir(ad);
        sayfa.puanBekle("Ada", "0,5");
        // Ekranda yalnız sonuçsuz maç ve BAY var, ikisi de düzeltilemez.
        assertThat(sayfa.duzeltilebilirMi()).isFalse();

        sayfa.turSec(1);
        sayfa.sonucuDuzelt("Ada", "Ada kazandı");

        sayfa.puanBekle("Ada", "1");
        assertThat(sayfa.turBasligi()).isEqualTo("1. tur maçları");
        assertThat(sayfa.sonuc("Ada")).isIn("1 – 0", "0 – 1");
        assertThat(ikinciTur(hazir)).isEqualTo(eslesmeler);
    }

    private static List<JsonNode> ikinciTur(HazirTurnuva turnuva) {
        return StreamSupport.stream(turnuva.maclar().spliterator(), false)
                .filter(mac -> mac.get("turNo").asInt() == 2).toList();
    }
}
