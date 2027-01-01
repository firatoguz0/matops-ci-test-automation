package com.yazilimtasarim.backend.e2e;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import com.yazilimtasarim.backend.destek.TarayiciTesti;
import com.yazilimtasarim.backend.e2e.sayfalar.GirisSayfasi;
import java.io.IOException;
import java.nio.file.Files;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("e2e")
@Tag("FR-18")
@DisplayName("FR-18 Rapor indirme ekranı")
class Fr18RaporIndirmeTest extends TarayiciTesti {

    @Test
    @DisplayName("FR-18.4: Turnuva bitince sahibi PDF ve CSV indirir, bitmeden düğmeler görünmez")
    void sahibiBitenTurnuvaninRaporunuIndirir() throws IOException {
        var oya = kayitli("Oya", Role.ORGANIZATOR);
        String ad = benzersiz("Kış Kupası");
        var hazir = HazirTurnuva.kurulum(api).ad(ad).organizator(hesap(oya))
                .oyuncu("Işık", 1600).oyuncu("Çağrı", 1500).baslat();
        hazir.sonucGir("BEYAZ");
        var turnuva = GirisSayfasi.ac(tarayici, adres).girisYap(oya).turnuvayaGir(ad);
        assertThat(turnuva.raporVarMi()).isFalse();

        // Sayfa açık kalır, turnuvanın bittiğini canlı yayından öğrenir.
        bitir(hazir);

        turnuva.pdfIndir();
        try (var pdf = Loader.loadPDF(indirilen("matops-" + hazir.id() + ".pdf").toFile())) {
            assertThat(new PDFTextStripper().getText(pdf)).contains(ad, "Işık", "Çağrı", "1-0");
        }
        turnuva.csvIndir();
        assertThat(Files.readString(indirilen("matops-" + hazir.id() + ".csv"))).contains(ad, "Işık", "Çağrı", "1-0");
    }

    @Test
    @DisplayName("FR-18.4: Biten turnuvada baş hakem rapor düğmelerini görmez")
    void basHakemRaporDugmesiGormez() {
        var baran = kayitli("Baran", Role.BAS_HAKEM);
        String ad = benzersiz("Kış Kupası");
        var hazir = HazirTurnuva.kurulum(api).ad(ad).basHakem(hesap(baran))
                .oyuncu("Ada", 1600).oyuncu("Bora", 1500).baslat();
        hazir.sonucGir("BEYAZ");
        bitir(hazir);

        var turnuva = GirisSayfasi.ac(tarayici, adres).girisYap(baran).turnuvayaGir(ad);

        assertThat(turnuva.durum()).isEqualTo("Bitti");
        assertThat(turnuva.raporVarMi()).isFalse();
    }

    private void bitir(HazirTurnuva hazir) { api.basarili("POST", hazir.yol() + "/bitir", hazir.basHakem(), null); }
}
