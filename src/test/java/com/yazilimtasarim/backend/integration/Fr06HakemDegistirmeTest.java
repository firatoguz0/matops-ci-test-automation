package com.yazilimtasarim.backend.integration;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.ApiIstemcisi.Hesap;
import com.yazilimtasarim.backend.destek.ApiIstemcisi.Yanit;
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
@Tag("FR-06")
@DisplayName("FR-06 Hakem çıkarma ve değiştirme")
class Fr06HakemDegistirmeTest extends EntegrasyonTesti {

    @Test
    @DisplayName("FR-06.5: Taslakta çıkarılan hakemlerin yerine başkaları atanır")
    void taslaktaCikarilir() {
        var turnuva = HazirTurnuva.kurulum(api).kur();
        var yeniBas = hakem(Role.BAS_HAKEM);
        var yeniMasa = hakem(Role.MASA_HAKEMI);

        assertThat(cikar(turnuva, turnuva.organizator(), turnuva.basHakem()).kod()).isEqualTo(200);
        assertThat(cikar(turnuva, turnuva.organizator(), turnuva.masaHakemi()).kod()).isEqualTo(200);
        turnuva.hakemAta(yeniBas);
        turnuva.hakemAta(yeniMasa);

        var kayitli = api.basarili("GET", turnuva.yol(), turnuva.organizator(), null);
        assertThat(kayitli.get("basHakemId").asLong()).isEqualTo(yeniBas.id());
        assertThat(kayitli.get("masaHakemiIdleri")).hasSize(1);
        assertThat(kayitli.get("masaHakemiIdleri").get(0).asLong()).isEqualTo(yeniMasa.id());
    }

    @Test
    @DisplayName("FR-06.6: Yeni masa hakemi sonuç girer, eskisi giremez, eskisinin girdiği sonuç kalır")
    void surerkenMasaHakemiDegisir() {
        var turnuva = HazirTurnuva.kurulum(api).oyuncu("Ada", 1800).oyuncu("Bora", 1700)
                .oyuncu("Cem", 1600).oyuncu("Deniz", 1500).baslat();
        turnuva.sonucGir("BEYAZ");
        var yeni = hakem(Role.MASA_HAKEMI);

        var yanit = degistir(turnuva, turnuva.organizator(), turnuva.masaHakemi(), yeni);

        assertThat(yanit.kod()).isEqualTo(200);
        assertThat(turnuva.ilkMac().get("sonuc").asText()).isEqualTo("BEYAZ");
        String ikinciMac = "/maclar/" + turnuva.maclar().get(1).get("id") + "/sonuc";
        var sonuc = Map.of("sonuc", "SIYAH");
        assertThat(api.gonder("PUT", ikinciMac, turnuva.masaHakemi(), sonuc).kod()).isEqualTo(403);
        assertThat(api.gonder("PUT", ikinciMac, yeni, sonuc).kod()).isEqualTo(200);
    }

    @Test
    @DisplayName("FR-06.6: Yeni baş hakem turnuvayı bitirir, eskisi bitiremez")
    void surerkenBasHakemDegisir() {
        var turnuva = ikiKisilik().baslat();
        turnuva.sonucGir("BEYAZ");
        var yeni = hakem(Role.BAS_HAKEM);

        degistir(turnuva, turnuva.organizator(), turnuva.basHakem(), yeni);

        assertThat(api.gonder("POST", turnuva.yol() + "/bitir", turnuva.basHakem(), null).kod()).isEqualTo(403);
        assertThat(api.gonder("POST", turnuva.yol() + "/bitir", yeni, null).kod()).isEqualTo(200);
    }

    @Test
    @DisplayName("FR-06.7: Başlamış turnuvadan hakem çıkarılamaz, biten turnuvada değiştirilemez")
    void yanlisDurumdaReddedilir() {
        var turnuva = ikiKisilik().baslat();
        assertThat(cikar(turnuva, turnuva.organizator(), turnuva.masaHakemi()).kod()).isEqualTo(409);

        turnuva.sonucGir("BEYAZ");
        api.basarili("POST", turnuva.yol() + "/bitir", turnuva.basHakem(), null);

        var yanit = degistir(turnuva, turnuva.organizator(), turnuva.masaHakemi(), hakem(Role.MASA_HAKEMI));
        assertThat(yanit.kod()).isEqualTo(409);
    }

    @Test
    @DisplayName("FR-06.9: Turnuvanın sahibi olmayan biri hakem çıkaramaz ve değiştiremez")
    void sahibiOlmayanReddedilir() {
        var turnuva = ikiKisilik().kur();
        var baskaOrganizator = HazirTurnuva.kurulum(api).kur().organizator();
        var yeni = hakem(Role.MASA_HAKEMI);

        for (var kim : List.of(baskaOrganizator, turnuva.basHakem(), turnuva.masaHakemi(), turnuva.oyuncular().get(0))) {
            assertThat(cikar(turnuva, kim, turnuva.masaHakemi()).kod()).isEqualTo(403);
            assertThat(degistir(turnuva, kim, turnuva.masaHakemi(), yeni).kod()).isEqualTo(403);
        }
    }

    @Test
    @DisplayName("FR-06.10: Görevi biten hakemin canlı bağlantısı kesilir, yeni hakeminki açık kalır")
    void gorevdenAlinaninBaglantisiKesilir() throws Exception {
        var turnuva = ikiKisilik().baslat();
        var yeni = hakem(Role.MASA_HAKEMI);
        try (var eskiIzleyici = izle(turnuva, turnuva.masaHakemi())) {
            assertThat(eskiIzleyici.sonrakiOlay().get("olay").asText()).isEqualTo("ABONE");

            degistir(turnuva, turnuva.organizator(), turnuva.masaHakemi(), yeni);

            assertThat(eskiIzleyici.sonrakiOlay().get("olay").asText()).isEqualTo("KOPTU_1008");
            try (var yeniIzleyici = izle(turnuva, yeni)) {
                assertThat(yeniIzleyici.sonrakiOlay().get("olay").asText()).isEqualTo("ABONE");
            }
        }
    }

    private HazirTurnuva.Kurulum ikiKisilik() {
        return HazirTurnuva.kurulum(api).oyuncu("Ada", 1600).oyuncu("Bora", 1500);
    }

    private Hesap hakem(Role rol) {
        var kayit = TestVerisi.kayit("Yedek hakem", rol, null);
        long id = api.basarili("POST", "/kayit", null, kayit).get("id").asLong();
        var giris = api.girisYap(kayit.get("email").toString(), kayit.get("sifre").toString());
        return new Hesap(id, giris.govde().get("token").asText());
    }

    private Yanit cikar(HazirTurnuva turnuva, Hesap kim, Hesap hakem) {
        return api.gonder("DELETE", turnuva.yol() + "/hakemler/" + hakem.id(), kim, null);
    }

    private Yanit degistir(HazirTurnuva turnuva, Hesap kim, Hesap eski, Hesap yeni) {
        return api.gonder("PUT", turnuva.yol() + "/hakemler/" + eski.id(), kim, Map.of("hakemId", yeni.id()));
    }
}
