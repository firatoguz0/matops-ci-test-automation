package com.yazilimtasarim.backend.integration;

import com.yazilimtasarim.backend.app.models.tournament.Tournament;
import com.yazilimtasarim.backend.destek.EntegrasyonTesti;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
@Tag("FR-04")
@Tag("FR-10")
@DisplayName("FR-04 Turnuvanın başlangıç tarihi")
class Fr04BaslangicTarihiTest extends EntegrasyonTesti {
    private final LocalDate bugun = Tournament.today();

    private Map<String, Object> ayarlar(Object tarih) {
        var ayarlar = new HashMap<String, Object>(
                Map.of("ad", "Bahar Kupası", "tempo", "15+10", "eslestirmeTuru", "HOLLANDA", "turSayisi", 2));
        ayarlar.put("baslangicTarihi", tarih);
        return ayarlar;
    }

    @Test
    @DisplayName("FR-04.8: Seçilen ileri tarih kaydolur, tarihsiz turnuvaya sonradan eklenir ve değiştirilir")
    void ileriTarihKaydolur() {
        var tarihli = HazirTurnuva.kurulum(api).tarih(bugun.plusDays(10)).kur();
        var tarihsiz = HazirTurnuva.kurulum(api).kur();

        assertThat(tarih(tarihli)).isEqualTo(bugun.plusDays(10).toString());
        assertThat(tarih(tarihsiz)).isEqualTo("null");
        for (var yeni : new LocalDate[] {bugun.plusDays(3), bugun}) {
            api.basarili("PUT", tarihsiz.yol(), tarihsiz.organizator(), ayarlar(yeni.toString()));
            assertThat(tarih(tarihsiz)).isEqualTo(yeni.toString());
        }
    }

    @Test
    @DisplayName("FR-04.9: Geçmiş tarih reddedilir, eski tarih kalır")
    void gecmisTarihReddedilir() {
        var turnuva = HazirTurnuva.kurulum(api).tarih(bugun).kur();

        var yanit = api.gonder("PUT", turnuva.yol(), turnuva.organizator(), ayarlar(bugun.minusDays(1).toString()));

        assertThat(yanit.kod()).isEqualTo(422);
        assertThat(yanit.mesaj()).isEqualTo("Başlangıç tarihi geçmişte olamaz.");
        assertThat(tarih(turnuva)).isEqualTo(bugun.toString());
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"yarın", "2027-02-30", "+999999999-12-31"})
    @DisplayName("FR-04.9: Tarih olmayan veya çok uzak değer sunucu hatası vermeden reddedilir")
    void anlamsizTarihReddedilir(String deger) {
        var turnuva = HazirTurnuva.kurulum(api).kur();

        var yanit = api.gonder("PUT", turnuva.yol(), turnuva.organizator(), ayarlar(deger));

        assertThat(yanit.kod()).isBetween(400, 422);
        assertThat(tarih(turnuva)).isEqualTo("null");
    }

    @Test
    @DisplayName("FR-10.11: İlk tur, başlangıç günü gelmeden başlamaz; tarih bugüne alınınca başlar")
    void gunuGelmedenBaslamaz() {
        var turnuva = HazirTurnuva.kurulum(api).tarih(bugun.plusDays(1)).oyuncu("Ada", 1600).oyuncu("Bora", 1500).kur();

        var erken = turnuva.turBaslat();
        String redSonrasi = turnuva.durum();
        api.basarili("PUT", turnuva.yol(), turnuva.organizator(), ayarlar(bugun.toString()));
        var gununde = turnuva.turBaslat();

        assertThat(erken.kod()).isEqualTo(409);
        assertThat(erken.mesaj()).contains("tarihinden önce başlatılamaz");
        assertThat(redSonrasi).isEqualTo("TASLAK");
        assertThat(gununde.kod()).isEqualTo(201);
    }

    private String tarih(HazirTurnuva turnuva) {
        return api.basarili("GET", turnuva.yol(), turnuva.organizator(), null).path("baslangicTarihi").asText();
    }
}
