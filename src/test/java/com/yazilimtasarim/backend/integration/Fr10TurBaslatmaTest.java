package com.yazilimtasarim.backend.integration;

import com.yazilimtasarim.backend.destek.ApiIstemcisi.Hesap;
import com.yazilimtasarim.backend.destek.EntegrasyonTesti;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
@Tag("FR-10")
@DisplayName("FR-10 Tur başlatma")
class Fr10TurBaslatmaTest extends EntegrasyonTesti {

    @Test
    @DisplayName("FR-10.1: Elo eşitse başlangıç sırası Türkçe alfabeye göredir")
    void turkceAlfabeyeGoreSiralanir() {
        var turnuva = HazirTurnuva.kurulum(api)
                .oyuncu("Şule", 1500).oyuncu("Cem", 1500).oyuncu("Sude", 1500).oyuncu("Çağrı", 1500).kur();

        var tur = turnuva.turBaslat();

        assertThat(tur.kod()).isEqualTo(201);
        assertThat(tur.govde().get("durum").asText()).isEqualTo("DEVAM");
        assertThat(tur.govde().get("puanDurumu").findValuesAsText("ad"))
                .containsExactly("Cem", "Çağrı", "Sude", "Şule");
    }

    @Test
    @DisplayName("FR-10.1: Elo ve ad eşitse önce kaydolan oyuncu üsttedir")
    void adVeEloEsitseIdBelirler() {
        var turnuva = HazirTurnuva.kurulum(api).oyuncu("Deniz", 1500).oyuncu("Deniz", 1500).kur();

        var tur = turnuva.turBaslat();

        assertThat(tur.govde().get("puanDurumu").findValues("oyuncuId")).extracting(id -> id.asLong())
                .containsExactlyElementsOf(turnuva.oyuncular().stream().map(Hesap::id).toList());
    }

    @Test
    @DisplayName("FR-10.3: Tek oyuncuyla tur başlamaz, turnuva taslak kalır")
    void tekOyuncuylaBaslamaz() {
        var turnuva = HazirTurnuva.kurulum(api).oyuncu("Ada", 1500).kur();

        var tur = turnuva.turBaslat();

        assertThat(tur.kod()).isEqualTo(409);
        assertThat(turnuva.durum()).isEqualTo("TASLAK");
    }

    @Test
    @DisplayName("FR-10.7: Masa hakemi yoksa tur başlamaz, atanınca başlar")
    void masaHakemiOlmadanBaslamaz() {
        var turnuva = HazirTurnuva.kurulum(api).masaHakemsiz().oyuncu("Ada", 1600).oyuncu("Bora", 1500).kur();

        var hakemsiz = turnuva.turBaslat();
        String redSonrasi = turnuva.durum();
        turnuva.hakemAta(turnuva.masaHakemi());
        var hakemli = turnuva.turBaslat();

        assertThat(hakemsiz.kod()).isEqualTo(409);
        assertThat(hakemsiz.mesaj()).isEqualTo("Önce en az bir masa hakemi atayın.");
        assertThat(redSonrasi).isEqualTo("TASLAK");
        assertThat(hakemli.kod()).isEqualTo(201);
    }
}
