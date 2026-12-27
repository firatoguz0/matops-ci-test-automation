package com.yazilimtasarim.backend.integration;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.ApiIstemcisi.Hesap;
import com.yazilimtasarim.backend.destek.EntegrasyonTesti;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import com.yazilimtasarim.backend.destek.TestVerisi;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
@Tag("FR-09")
@DisplayName("FR-09 Başvuru durumu")
class Fr09BasvuruDurumuTest extends EntegrasyonTesti {

    @Test
    @DisplayName("FR-09.1: Başvuru önce onay bekler, organizatör onaylayınca onaylı görünür")
    void onayBeklerSonraOnaylanir() {
        // Turnuvada onaylı bir oyuncu daha var: yanıt onun değil, isteği gönderenin başvurusu olmalı.
        var turnuva = HazirTurnuva.kurulum(api).oyuncu("Ada", 1600).kur();
        var bora = oyuncuKaydet("Bora");
        var basvuru = api.basarili("POST", turnuva.yol() + "/kayitlar", bora, null);

        var onaydanOnce = api.gonder("GET", turnuva.yol() + "/kayitlar/ben", bora, null);
        api.basarili("PATCH", "/kayitlar/" + basvuru.get("id"), turnuva.organizator(), Map.of("onaylandi", true));
        var onaydanSonra = api.gonder("GET", turnuva.yol() + "/kayitlar/ben", bora, null);

        assertThat(onaydanOnce.kod()).isEqualTo(200);
        assertThat(onaydanOnce.govde()).isEqualTo(basvuru);
        assertThat(onaydanOnce.govde().get("onaylandi").asBoolean()).isFalse();
        assertThat(onaydanSonra.govde().get("id")).isEqualTo(basvuru.get("id"));
        assertThat(onaydanSonra.govde().get("onaylandi").asBoolean()).isTrue();
    }

    @Test
    @DisplayName("FR-09.2: Başvurmamış oyuncu 404 alır, başka turnuvadaki başvurusu sayılmaz")
    void basvurmamisOyuncu() {
        var turnuva = HazirTurnuva.kurulum(api).oyuncu("Ada", 1600).kur();
        var baskaTurnuva = HazirTurnuva.kurulum(api).oyuncu("Bora", 1500).kur();

        var yanit = api.gonder("GET", turnuva.yol() + "/kayitlar/ben", baskaTurnuva.oyuncular().get(0), null);

        assertThat(yanit.kod()).isEqualTo(404);
        assertThat(yanit.mesaj()).isEqualTo("Başvuru bulunamadı.");
    }

    @Test
    @DisplayName("FR-09.2: Oyuncu olmayan biri başvuru durumu isteyemez")
    void oyuncuOlmayanIsteyemez() {
        var turnuva = HazirTurnuva.kurulum(api).oyuncu("Ada", 1600).kur();

        for (var kim : List.of(turnuva.organizator(), turnuva.basHakem(), turnuva.masaHakemi())) {
            assertThat(api.gonder("GET", turnuva.yol() + "/kayitlar/ben", kim, null).kod()).isEqualTo(403);
        }
    }

    private Hesap oyuncuKaydet(String ad) {
        var kayit = TestVerisi.kayit(ad, Role.OYUNCU, 1500);
        long id = api.basarili("POST", "/kayit", null, kayit).get("id").asLong();
        var giris = api.girisYap((String) kayit.get("email"), (String) kayit.get("sifre"));
        return new Hesap(id, giris.govde().get("token").asText());
    }
}
