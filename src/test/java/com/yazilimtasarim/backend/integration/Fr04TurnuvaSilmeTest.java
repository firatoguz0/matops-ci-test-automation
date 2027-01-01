package com.yazilimtasarim.backend.integration;

import com.yazilimtasarim.backend.destek.ApiIstemcisi.Hesap;
import com.yazilimtasarim.backend.destek.EntegrasyonTesti;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
@Tag("FR-04")
@DisplayName("FR-04 Turnuva silme")
class Fr04TurnuvaSilmeTest extends EntegrasyonTesti {

    @Test
    @DisplayName("FR-04.11: Sahibi, tarihi, hakemleri ve başvuruları olan taslağı siler")
    void taslakSilinir() {
        var turnuva = ikiKisilik().tarih(LocalDate.now(ZoneId.of("Europe/Istanbul")).plusDays(7)).kur();
        var kalan = HazirTurnuva.kurulum(api).organizator(turnuva.organizator()).kur();

        assertThat(sil(turnuva, turnuva.organizator())).isEqualTo(204);

        assertThat(api.gonder("GET", turnuva.yol(), turnuva.organizator(), null).kod()).isEqualTo(404);
        assertThat(api.gonder("GET", turnuva.yol() + "/kayitlar/ben", turnuva.oyuncular().get(0), null).kod()).isEqualTo(404);
        assertThat(api.basarili("GET", "/turnuvalar", turnuva.organizator(), null).findValuesAsText("id"))
                .contains(String.valueOf(kalan.id())).doesNotContain(String.valueOf(turnuva.id()));
    }

    @Test
    @DisplayName("FR-04.12: Başlamış ve bitmiş turnuva silinemez")
    void baslamisTurnuvaSilinemez() {
        var turnuva = ikiKisilik().baslat();
        assertThat(sil(turnuva, turnuva.organizator())).isEqualTo(409);

        turnuva.sonucGir("BEYAZ");
        api.basarili("POST", turnuva.yol() + "/bitir", turnuva.basHakem(), null);

        assertThat(sil(turnuva, turnuva.organizator())).isEqualTo(409);
        assertThat(turnuva.durum()).isEqualTo("BITTI");
        assertThat(turnuva.maclar()).hasSize(1);
    }

    @Test
    @DisplayName("FR-04.12: Turnuvanın sahibi olmayan biri silemez")
    void sahibiOlmayanSilemez() {
        var turnuva = ikiKisilik().kur();
        var baskaOrganizator = HazirTurnuva.kurulum(api).kur().organizator();

        for (var kim : List.of(baskaOrganizator, turnuva.basHakem(), turnuva.masaHakemi(), turnuva.oyuncular().get(0))) {
            assertThat(sil(turnuva, kim)).isEqualTo(403);
        }
        assertThat(turnuva.durum()).isEqualTo("TASLAK");
    }

    private HazirTurnuva.Kurulum ikiKisilik() {
        return HazirTurnuva.kurulum(api).oyuncu("Ada", 1600).oyuncu("Bora", 1500);
    }

    private int sil(HazirTurnuva turnuva, Hesap kim) { return api.gonder("DELETE", turnuva.yol(), kim, null).kod(); }
}
