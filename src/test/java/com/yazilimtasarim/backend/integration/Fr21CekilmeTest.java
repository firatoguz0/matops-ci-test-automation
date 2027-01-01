package com.yazilimtasarim.backend.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.yazilimtasarim.backend.destek.ApiIstemcisi.Hesap;
import com.yazilimtasarim.backend.destek.EntegrasyonTesti;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

/** Dört kişilik ilk turlar: Hollanda'da Ada–Cem ve Bora–Deniz, döner sistemde Ada–Deniz ve Bora–Cem. */
@Tag("integration")
@Tag("FR-21")
@DisplayName("FR-21 Turnuvadan çekilme")
class Fr21CekilmeTest extends EntegrasyonTesti {
    private static final int ADA = 0;
    private static final int BORA = 1;
    private static final int CEM = 2;
    private static final int DENIZ = 3;

    private HazirTurnuva turnuva;

    @Test
    @DisplayName("FR-21.3: Çekilenin oynanmamış maçını rakibi kazanır, diğer maç bekler, izleyenlere haber gider")
    void oynanmamisMaciRakipKazanir() throws Exception {
        turnuva = dortKisilik().baslat();

        try (var izleyici = izle(turnuva, turnuva.basHakem())) {
            assertThat(izleyici.sonrakiOlay().get("olay").asText()).isEqualTo("ABONE");
            assertThat(cekil(CEM)).isEqualTo(200);
            assertThat(izleyici.sonrakiOlay().get("olay").asText()).isEqualTo("OYUNCU_CEKILDI");
        }

        assertThat(maclar(1)).containsExactlyInAnyOrder("Ada yendi Cem", "Bora - Deniz");
        assertThat(puanlar()).containsExactly("Ada 1.0", "Bora 0.0", "Cem 0.0 çekildi", "Deniz 0.0");
    }

    @Test
    @DisplayName("FR-21.3: Girilmiş sonuç, puan ve sıra çekilince değişmez")
    void girilmisSonucKalir() {
        turnuva = dortKisilik().baslat();
        kazandir(DENIZ, 1);

        assertThat(cekil(DENIZ)).isEqualTo(200);

        assertThat(maclar(1)).contains("Deniz yendi Bora");
        assertThat(puanlar().get(0)).isEqualTo("Deniz 1.0 çekildi");
    }

    @Test
    @DisplayName("FR-21.4: Hollanda sisteminde çekilen oyuncu sonraki turda eşleşmez")
    void hollandadaEslesmez() {
        turnuva = dortKisilik().baslat();
        cekil(CEM);
        kazandir(BORA, 1);

        assertThat(turnuva.turBaslat().kod()).isEqualTo(201);

        // Kalan üç oyuncudan biri BAY geçer.
        assertThat(maclar(2)).hasSize(2);
        assertThat(String.join(" ", maclar(2))).contains("Ada", "Bora", "Deniz", "BAY").doesNotContain("Cem");
    }

    @Test
    @DisplayName("FR-21.5: Döner sistemde fikstür değişmez, rakip maçı kazanır, iki çekilen arasında maç açılmaz")
    void donerdeRakipKazanir() {
        turnuva = dortKisilik().doner().baslat();
        cekil(CEM);
        cekil(DENIZ);
        assertThat(maclar(1)).containsExactlyInAnyOrder("Ada yendi Deniz", "Bora yendi Cem");

        assertThat(turnuva.turBaslat().kod()).isEqualTo(201);
        assertThat(maclar(2)).containsExactlyInAnyOrder("Ada yendi Cem", "Bora yendi Deniz");

        assertThat(turnuva.turBaslat().kod()).isEqualTo(201);
        assertThat(maclar(3)).containsExactly("Ada - Bora");
        assertThat(puanlar()).containsExactly("Ada 2.0", "Bora 2.0", "Cem 0.0 çekildi", "Deniz 0.0 çekildi");
    }

    @Test
    @DisplayName("FR-21.5: Döner sistemde çekilen oyuncuya BAY puanı verilmez")
    void cekileneBayVerilmez() {
        turnuva = HazirTurnuva.kurulum(api).doner().oyuncu("Ada", 1800).oyuncu("Bora", 1700).oyuncu("Cem", 1600).baslat();
        cekil(BORA);

        assertThat(turnuva.turBaslat().kod()).isEqualTo(201);

        // 2. turda sıra Bora'nın BAY'ındaydı.
        assertThat(maclar(2)).containsExactly("Ada - Cem");
        assertThat(puanlar()).contains("Bora 0.0 çekildi");
    }

    @Test
    @DisplayName("FR-21.6: Tek oyuncu kalınca yeni tur açılmaz, baş hakem turnuvayı bitirir")
    void tekOyuncuKalincaBiter() {
        turnuva = HazirTurnuva.kurulum(api).oyuncu("Ada", 1800).oyuncu("Bora", 1700).baslat();
        cekil(BORA);

        assertThat(turnuva.turBaslat().kod()).isEqualTo(409);
        assertThat(maclar(2)).isEmpty();

        assertThat(api.gonder("POST", turnuva.yol() + "/bitir", turnuva.basHakem(), null).kod()).isEqualTo(200);
        assertThat(cekil(ADA)).isEqualTo(409);
    }

    @Test
    @DisplayName("FR-21.7: Baş hakem gelmeyen oyuncuyu çeker")
    void basHakemCeker() {
        turnuva = dortKisilik().baslat();

        assertThat(cek(turnuva.basHakem(), oyuncu(CEM).id())).isEqualTo(200);

        assertThat(maclar(1)).contains("Ada yendi Cem");
        assertThat(puanlar()).contains("Cem 0.0 çekildi");
    }

    @Test
    @DisplayName("FR-21.8: Taslakta ve ikinci kez çekilme 409 alır")
    void yanlisZamandaCekilemez() {
        turnuva = dortKisilik().kur();
        assertThat(cekil(CEM)).isEqualTo(409);
        assertThat(cek(turnuva.basHakem(), oyuncu(CEM).id())).isEqualTo(409);

        turnuva.turBaslat();
        assertThat(cekil(CEM)).isEqualTo(200);
        assertThat(cekil(CEM)).isEqualTo(409);
        assertThat(cek(turnuva.basHakem(), oyuncu(CEM).id())).isEqualTo(409);
    }

    @Test
    @DisplayName("FR-21.8: Yalnız turnuvanın oyuncusu çekilir, başkasını yalnız baş hakem çeker")
    void yetkisizCekemez() {
        turnuva = dortKisilik().baslat();
        var baska = HazirTurnuva.kurulum(api).oyuncu("Zeynep", 1500).kur();
        var zeynep = baska.oyuncular().get(0);

        assertThat(api.gonder("POST", turnuva.yol() + "/cekil", zeynep, null).kod()).isEqualTo(403);
        for (var kim : List.of(oyuncu(ADA), oyuncu(CEM), turnuva.masaHakemi(), turnuva.organizator(), baska.basHakem())) {
            assertThat(cek(kim, oyuncu(CEM).id())).isEqualTo(403);
        }
        assertThat(cek(turnuva.basHakem(), zeynep.id())).isEqualTo(404);
        assertThat(String.join(" ", puanlar())).doesNotContain("çekildi");
    }

    @Test
    @DisplayName("FR-21.9: Çekilmeyle kapanan maçı masa hakemi geri alamaz, baş hakem düzeltir")
    void kapananMaciBasHakemDuzeltir() {
        turnuva = dortKisilik().baslat();
        cekil(CEM);
        var mac = mac(CEM, 1);
        String yol = "/maclar/" + mac.get("id");

        assertThat(api.gonder("POST", yol + "/geri-al", turnuva.masaHakemi(), null).kod()).isEqualTo(409);
        var duzeltme = Map.of("sonuc", "BERABERE", "surum", mac.get("surum"));
        assertThat(api.gonder("PATCH", yol + "/sonuc", turnuva.basHakem(), duzeltme).kod()).isEqualTo(200);

        assertThat(api.basarili("GET", yol + "/gecmis", turnuva.basHakem(), null).findValuesAsText("islem"))
                .containsExactly("DUZELTME", "CEKILDI");
        assertThat(puanlar()).contains("Ada 0.5", "Cem 0.5 çekildi");
    }

    private HazirTurnuva.Kurulum dortKisilik() {
        return HazirTurnuva.kurulum(api).oyuncu("Ada", 1800).oyuncu("Bora", 1700).oyuncu("Cem", 1600).oyuncu("Deniz", 1500);
    }

    private Hesap oyuncu(int sira) { return turnuva.oyuncular().get(sira); }

    private int cekil(int sira) { return api.gonder("POST", turnuva.yol() + "/cekil", oyuncu(sira), null).kod(); }

    private int cek(Hesap kim, long oyuncuId) {
        return api.gonder("POST", turnuva.yol() + "/oyuncular/" + oyuncuId + "/cekil", kim, null).kod();
    }

    private void kazandir(int sira, int tur) {
        var mac = mac(sira, tur);
        String sonuc = mac.get("beyazId").asLong() == oyuncu(sira).id() ? "BEYAZ" : "SIYAH";
        api.basarili("PUT", "/maclar/" + mac.get("id") + "/sonuc", turnuva.masaHakemi(), Map.of("sonuc", sonuc));
    }

    private JsonNode mac(int sira, int tur) {
        long id = oyuncu(sira).id();
        for (var mac : turnuva.maclar()) {
            boolean oynuyor = mac.get("beyazId").asLong() == id || mac.get("siyahId").asLong() == id;
            if (mac.get("turNo").asInt() == tur && oynuyor) return mac;
        }
        throw new AssertionError(sira + ". oyuncunun " + tur + ". turda maçı yok");
    }

    /** Turun maçları, renge bakmadan: "Ada yendi Cem", "Ada - Bora" (oynanmadı), "Ada BAY". Oynanmamışta adlar alfabetiktir. */
    private List<String> maclar(int tur) {
        var sonuc = new ArrayList<String>();
        for (var mac : turnuva.maclar()) {
            if (mac.get("turNo").asInt() != tur) continue;
            String beyaz = ad(mac.get("beyazId").asLong());
            String siyah = mac.get("siyahId").isNull() ? "" : ad(mac.get("siyahId").asLong());
            sonuc.add(switch (mac.get("sonuc").asText()) {
                case "BEYAZ" -> beyaz + " yendi " + siyah;
                case "SIYAH" -> siyah + " yendi " + beyaz;
                case "BAY" -> beyaz + " BAY";
                case "OYNANMADI" -> beyaz.compareTo(siyah) < 0 ? beyaz + " - " + siyah : siyah + " - " + beyaz;
                default -> beyaz + " berabere " + siyah;
            });
        }
        return sonuc;
    }

    private String ad(long id) {
        for (var satir : puanDurumu()) if (satir.get("oyuncuId").asLong() == id) return satir.get("ad").asText();
        throw new AssertionError(id + " puan durumunda yok");
    }

    /** Puan durumu, sırasıyla: "Ada 1.0", "Cem 0.0 çekildi". */
    private List<String> puanlar() {
        var sonuc = new ArrayList<String>();
        for (var satir : puanDurumu()) {
            sonuc.add(satir.get("ad").asText() + " " + satir.get("puan") + (satir.path("cekildi").asBoolean() ? " çekildi" : ""));
        }
        return sonuc;
    }

    private JsonNode puanDurumu() {
        return api.basarili("GET", turnuva.yol() + "/durum", turnuva.basHakem(), null).get("puanDurumu");
    }
}
