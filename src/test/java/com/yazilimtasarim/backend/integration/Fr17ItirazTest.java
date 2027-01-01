package com.yazilimtasarim.backend.integration;

import com.yazilimtasarim.backend.destek.EntegrasyonTesti;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
@Tag("FR-17")
@DisplayName("FR-17 İtiraz")
class Fr17ItirazTest extends EntegrasyonTesti {
    private static final Map<String, String> ITIRAZ = Map.of("aciklama", "Saat durdu");

    @Test
    @DisplayName("FR-17.1: Masa hakeminin açtığı itiraz ACIK durumundadır")
    void yeniItirazAciktir() {
        var turnuva = HazirTurnuva.kurulum(api).oyuncu("Ada", 1600).oyuncu("Bora", 1500).baslat();

        var yanit = api.gonder("POST", turnuva.ilkMacYolu() + "/itirazlar", turnuva.masaHakemi(), ITIRAZ);

        assertThat(yanit.kod()).isEqualTo(201);
        assertThat(yanit.govde().get("durum").asText()).isEqualTo("ACIK");
    }

    @Test
    @DisplayName("BR-10: İtiraz kararı maç sonucunu değiştirmez")
    void kararSonucuDegistirmez() {
        var turnuva = HazirTurnuva.kurulum(api).oyuncu("Ada", 1600).oyuncu("Bora", 1500).baslat();
        turnuva.sonucGir("BEYAZ");
        var once = turnuva.ilkMac();
        var itiraz = api.basarili("POST", turnuva.ilkMacYolu() + "/itirazlar", turnuva.masaHakemi(), ITIRAZ);

        var karar = api.gonder("PUT", "/itirazlar/" + itiraz.get("id") + "/karar", turnuva.masaHakemi(),
                Map.of("karar", "Siyah haklı"));

        assertThat(karar.govde().get("durum").asText()).isEqualTo("COZULDU");
        assertThat(turnuva.ilkMac()).isEqualTo(once);
    }

    @Test
    @DisplayName("FR-17.6: Hakemler turnuvanın bütün turlarındaki itirazları tek listede görür, diğerleri 403 alır")
    void hakemlerButunItirazlariGorur() {
        var turnuva = HazirTurnuva.kurulum(api).oyuncu("Ada", 1600).oyuncu("Bora", 1500).oyuncu("Nil", 1400).baslat();
        var diger = HazirTurnuva.kurulum(api).oyuncu("Can", 1600).oyuncu("Ece", 1500).baslat();
        itirazAc(diger, 1, "Başka turnuvanın itirazı");
        itirazAc(turnuva, 1, "Birinci tur itirazı");
        turnuva.sonucGir("BEYAZ");
        turnuva.turBaslat();
        itirazAc(turnuva, 2, "İkinci tur itirazı");
        String yol = turnuva.yol() + "/itirazlar";

        for (var hakem : List.of(turnuva.basHakem(), turnuva.masaHakemi())) {
            assertThat(api.basarili("GET", yol, hakem, null).findValuesAsText("aciklama"))
                    .containsExactly("Birinci tur itirazı", "İkinci tur itirazı");
        }
        for (var yetkisiz : List.of(turnuva.organizator(), turnuva.oyuncular().get(0), diger.basHakem(), diger.masaHakemi())) {
            assertThat(api.gonder("GET", yol, yetkisiz, null).kod()).isEqualTo(403);
        }
    }

    @Test
    @DisplayName("FR-17.7: Oyuncu yalnız kendi maçındaki itirazı görür, oyuncu olmayan 403 alır")
    void oyuncuYalnizKendiItiraziniGorur() {
        var turnuva = HazirTurnuva.kurulum(api).oyuncu("Ada", 1600).oyuncu("Bora", 1500).oyuncu("Nil", 1400).baslat();
        // İlk turda Ada ile Bora oynar, Nil BAY geçer.
        itirazAc(turnuva, 1, "Saat durdu");
        String yol = turnuva.yol() + "/itirazlar/ben";

        for (int oynayan : List.of(0, 1)) {
            assertThat(api.basarili("GET", yol, turnuva.oyuncular().get(oynayan), null).findValuesAsText("aciklama"))
                    .containsExactly("Saat durdu");
        }
        assertThat(api.basarili("GET", yol, turnuva.oyuncular().get(2), null)).isEmpty();
        for (var yetkisiz : List.of(turnuva.organizator(), turnuva.basHakem(), turnuva.masaHakemi())) {
            assertThat(api.gonder("GET", yol, yetkisiz, null).kod()).isEqualTo(403);
        }
    }

    private void itirazAc(HazirTurnuva turnuva, int tur, String aciklama) {
        for (var mac : turnuva.maclar()) {
            if (mac.get("turNo").asInt() != tur || mac.get("siyahId").isNull()) continue;
            api.basarili("POST", "/maclar/" + mac.get("id") + "/itirazlar", turnuva.masaHakemi(), Map.of("aciklama", aciklama));
            return;
        }
        throw new AssertionError(tur + ". turda maç yok");
    }
}
