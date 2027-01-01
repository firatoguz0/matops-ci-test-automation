package com.yazilimtasarim.backend.e2e;

import com.yazilimtasarim.backend.destek.HazirTurnuva;
import com.yazilimtasarim.backend.destek.TarayiciTesti;
import com.yazilimtasarim.backend.e2e.sayfalar.GirisSayfasi;
import com.yazilimtasarim.backend.e2e.sayfalar.TurnuvaSayfasi;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.JavascriptExecutor;

/** Oyuncu sayfayı açık tutar, hakem sonucu başka yerden (API) girer. Testler sayfayı hiç yenilemez. */
@Tag("e2e")
@Tag("FR-15")
@DisplayName("FR-15 Canlı puan ekranı")
class Fr15CanliPuanTest extends TarayiciTesti {
    private HazirTurnuva hazir;
    private TurnuvaSayfasi sayfa;

    @BeforeEach
    void oyuncuSayfayiAcar() {
        var ada = kayitliOyuncu("Ada", 1800);
        String ad = benzersiz("Kış Kupası");
        hazir = HazirTurnuva.kurulum(api).ad(ad).oyuncu(hesap(ada)).oyuncu("Bora", 1700).baslat();
        var liste = GirisSayfasi.ac(tarayici, adres).girisYap(ada);
        // Sayfanın açacağı son canlı bağlantı, testin onu koparabilmesi için saklanır.
        js("window.WebSocket = class extends WebSocket { constructor(a) { super(a); window.sonBaglanti = this; } }");
        sayfa = liste.turnuvayaGir(ad);
        sayfa.puanBekle("Ada", "0");
    }

    @Test
    @DisplayName("FR-15.1: Hakem sonuç girer ve geri alır, oyuncunun açık sayfasında puan değişir")
    void puanYenilemedenDegisir() {
        sonucGir("BERABERE");
        sayfa.puanBekle("Ada", "0,5");

        api.basarili("POST", hazir.ilkMacYolu() + "/geri-al", hazir.masaHakemi(), null);
        sayfa.puanBekle("Ada", "0");
    }

    @Test
    @DisplayName("FR-15.4: Canlı bağlantı kopar, sayfa aradaki sonucu da sonrakini de gösterir")
    void kopanBaglantiYenidenKurulur() {
        js("window.sonBaglanti.close()");
        sonucGir("BERABERE");
        sayfa.puanBekle("Ada", "0,5");

        api.basarili("POST", hazir.ilkMacYolu() + "/geri-al", hazir.masaHakemi(), null);
        sayfa.puanBekle("Ada", "0");
    }

    private void sonucGir(String sonuc) {
        api.basarili("PUT", hazir.ilkMacYolu() + "/sonuc", hazir.masaHakemi(), Map.of("sonuc", sonuc));
    }

    private void js(String kod) { ((JavascriptExecutor) tarayici).executeScript(kod); }
}
