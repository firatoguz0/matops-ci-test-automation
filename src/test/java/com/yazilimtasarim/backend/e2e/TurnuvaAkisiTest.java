package com.yazilimtasarim.backend.e2e;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.TarayiciTesti;
import com.yazilimtasarim.backend.e2e.sayfalar.GirisSayfasi;
import com.yazilimtasarim.backend.e2e.sayfalar.TurnuvaSayfasi;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

/** Sunumun ana testi. Hesaplar API ile hazırlanır, turnuvayla ilgili her iş ekrandan yapılır. */
@Tag("e2e")
@Tag("E2E-01")
@Tag("FR-04")
@Tag("FR-07")
@Tag("FR-08")
@Tag("FR-09")
@DisplayName("E2E-01 Turnuva baştan sona")
class TurnuvaAkisiTest extends TarayiciTesti {
    private final String turnuvaAdi = benzersiz("Kış Kupası");

    @Test
    @DisplayName("E2E-01: Dört rol bir turnuvayı tarayıcıda baştan sona oynar")
    void turnuvaBastanSonaOynanir() {
        var organizator = kayitli("Oya Organizatör", Role.ORGANIZATOR);
        var basHakem = kayitli(benzersiz("Baran"), Role.BAS_HAKEM);
        var masaHakemi = kayitli(benzersiz("Mine"), Role.MASA_HAKEMI);
        var oyuncular = List.of(kayitliOyuncu("Ada", 1800), kayitliOyuncu("Bora", 1700),
                kayitliOyuncu("Cem", 1600), kayitliOyuncu("Deniz", 1500));

        // Organizatör turnuvayı açar ve hakemleri atar
        var liste = GirisSayfasi.ac(tarayici, adres).girisYap(organizator);
        var turnuva = liste.yeniTurnuva().hollanda(turnuvaAdi, "15+10", 2).kaydet();
        assertThat(turnuva.ad()).as("FR-04.1: açılan turnuvanın adı").isEqualTo(turnuvaAdi);
        assertThat(turnuva.durum()).as("FR-04.1: yeni turnuvanın durumu").isEqualTo("Taslak");
        turnuva.basHakemAta(basHakem.ad());
        turnuva.masaHakemiAta(masaHakemi.ad());
        turnuva.cikisYap();

        // Oyuncular başvurur
        for (var oyuncu : oyuncular) {
            turnuva = turnuvayiAc(oyuncu);
            turnuva.basvur();
            assertThat(turnuva.basvuruDurumu()).as("FR-07.1: %s başvurdu", oyuncu.ad()).isEqualTo("Onay bekliyor");
            turnuva.cikisYap();
        }

        // Organizatör başvuruları onaylar
        turnuva = turnuvayiAc(organizator);
        for (var oyuncu : oyuncular) {
            turnuva.basvuruyuOnayla(oyuncu.ad());
            assertThat(turnuva.onayliMi(oyuncu.ad())).as("FR-08.1: %s onaylandı", oyuncu.ad()).isTrue();
        }
        turnuva.cikisYap();

        // Oyuncu onaylandığını görür
        turnuva = turnuvayiAc(oyuncular.get(0));
        assertThat(turnuva.basvuruDurumu()).as("FR-09.1: oyuncunun gördüğü durum").isEqualTo("Onaylandı");
    }

    private TurnuvaSayfasi turnuvayiAc(Kullanici kisi) {
        return new GirisSayfasi(tarayici).acilmasiniBekle().girisYap(kisi).turnuvayaGir(turnuvaAdi);
    }
}
