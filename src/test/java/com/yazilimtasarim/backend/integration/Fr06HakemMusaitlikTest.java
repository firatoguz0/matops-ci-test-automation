package com.yazilimtasarim.backend.integration;

import com.yazilimtasarim.backend.destek.ApiIstemcisi.Hesap;
import com.yazilimtasarim.backend.destek.ApiIstemcisi.Yanit;
import com.yazilimtasarim.backend.destek.EntegrasyonTesti;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
@Tag("FR-06")
@DisplayName("FR-06 Hakem müsaitliği")
class Fr06HakemMusaitlikTest extends EntegrasyonTesti {

    @Test
    @DisplayName("FR-06.12: Müsait hakemler istenince, bitmemiş turnuvada görevli hakemler listede yoktur")
    void mesgulHakemListelenmez() {
        var turnuva = HazirTurnuva.kurulum(api).kur();
        var musait = atanmamisMasaHakemli().masaHakemi();

        assertThat(musaitler(turnuva.organizator())).contains(musait.id())
                .doesNotContain(turnuva.basHakem().id(), turnuva.masaHakemi().id());
    }

    @Test
    @DisplayName("FR-06.13: Taslak turnuvada görevli hakem başka turnuvaya atanamaz")
    void mesgulHakemAtanamaz() {
        var mesgul = HazirTurnuva.kurulum(api).kur().masaHakemi();
        var diger = atanmamisMasaHakemli();

        var yanit = diger.hakemAta(mesgul);

        assertThat(yanit.kod()).isEqualTo(409);
        assertThat(yanit.mesaj()).contains("başka bir turnuvada görevli");
        assertThat(diger.hakemAta(diger.masaHakemi()).kod()).isEqualTo(200);
    }

    @Test
    @DisplayName("FR-06.13: Süren turnuvadaki hakemin yerine, başka turnuvada görevli hakem geçemez")
    void mesgulHakemYerineGecemez() {
        var mesgul = HazirTurnuva.kurulum(api).kur();
        var suren = ikiKisilik().baslat();

        assertThat(degistir(suren, suren.basHakem(), mesgul.basHakem()).kod()).isEqualTo(409);
        assertThat(degistir(suren, suren.masaHakemi(), mesgul.masaHakemi()).kod()).isEqualTo(409);
        assertThat(suren.sonucGir("BEYAZ").kod()).as("eski hakem görevde kalır").isEqualTo(200);
    }

    @Test
    @DisplayName("FR-06.13: Aynı hakemi aynı anda isteyen turnuvalardan yalnız biri alır")
    void ayniAndaYalnizBiriAlir() {
        var ilk = atanmamisMasaHakemli();
        var hakem = Map.of("hakemId", ilk.masaHakemi().id());
        var ayarlar = Map.of("ad", "Yarış", "tempo", "15+10", "eslestirmeTuru", "HOLLANDA", "turSayisi", 2);
        var yollar = IntStream.range(0, 6).mapToObj(i ->
                "/turnuvalar/" + api.basarili("POST", "/turnuvalar", ilk.organizator(), ayarlar).get("id") + "/hakemler").toList();

        var istekler = yollar.stream().map(yol -> CompletableFuture.supplyAsync(
                () -> api.gonder("POST", yol, ilk.organizator(), hakem).kod())).toList();

        assertThat(istekler).extracting(CompletableFuture::join).containsOnlyOnce(200).containsOnly(200, 409);
    }

    @Test
    @DisplayName("FR-06.14: Turnuva bitince hakemleri yeniden atanabilir")
    void turnuvaBitinceMusaitOlur() {
        var biten = ikiKisilik().baslat();
        biten.sonucGir("BEYAZ");
        api.basarili("POST", biten.yol() + "/bitir", biten.basHakem(), null);

        assertThat(musaitler(biten.organizator())).contains(biten.basHakem().id(), biten.masaHakemi().id());
        assertThat(atanmamisMasaHakemli().hakemAta(biten.masaHakemi()).kod()).isEqualTo(200);
    }

    @Test
    @DisplayName("FR-06.14: Görevden çıkan ve taslağı silinen hakem yeniden atanabilir")
    void gorevdenCikincaMusaitOlur() {
        var taslak = HazirTurnuva.kurulum(api).kur();
        var diger = atanmamisMasaHakemli();
        api.basarili("DELETE", taslak.yol() + "/hakemler/" + taslak.masaHakemi().id(), taslak.organizator(), null);
        assertThat(diger.hakemAta(taslak.masaHakemi()).kod()).isEqualTo(200);

        api.basarili("DELETE", taslak.yol(), taslak.organizator(), null);

        assertThat(musaitler(taslak.organizator())).contains(taslak.basHakem().id());
    }

    private List<Long> musaitler(Hesap organizator) {
        var liste = api.basarili("GET", "/hakemler?musait=true", organizator, null);
        return StreamSupport.stream(liste.spliterator(), false).map(hakem -> hakem.get("id").asLong()).toList();
    }

    /** Taslak. Masa hakeminin hesabı açılmıştır ama hiçbir turnuvada görevi yoktur. */
    private HazirTurnuva atanmamisMasaHakemli() { return HazirTurnuva.kurulum(api).masaHakemsiz().kur(); }

    private HazirTurnuva.Kurulum ikiKisilik() {
        return HazirTurnuva.kurulum(api).oyuncu("Ada", 1600).oyuncu("Bora", 1500);
    }

    private Yanit degistir(HazirTurnuva turnuva, Hesap eski, Hesap yeni) {
        return api.gonder("PUT", turnuva.yol() + "/hakemler/" + eski.id(), turnuva.organizator(), Map.of("hakemId", yeni.id()));
    }
}
