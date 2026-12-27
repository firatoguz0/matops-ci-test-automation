package com.yazilimtasarim.backend.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.EntegrasyonTesti;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import com.yazilimtasarim.backend.destek.TestVerisi;
import java.util.List;
import java.util.stream.StreamSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
@Tag("FR-06")
@DisplayName("FR-06 Hakem listesi")
class Fr06HakemListesiTest extends EntegrasyonTesti {

    @Test
    @DisplayName("FR-06.1: Listede yalnız hakemler vardır, organizatör ve oyuncu yoktur")
    void yalnizHakemlerListelenir() {
        var turnuva = HazirTurnuva.kurulum(api).oyuncu("Ada", 1500).kur();

        var yanit = api.gonder("GET", "/hakemler", turnuva.organizator(), null);

        assertThat(yanit.kod()).isEqualTo(200);
        assertThat(yanit.govde().findValuesAsText("rol")).containsOnly("BAS_HAKEM", "MASA_HAKEMI");
        assertThat(satirlar(yanit.govde())).extracting(satir -> satir.get("id").asLong())
                .contains(turnuva.basHakem().id(), turnuva.masaHakemi().id())
                .doesNotContain(turnuva.organizator().id(), turnuva.oyuncular().get(0).id());
    }

    @Test
    @DisplayName("FR-06.1: Yanıtta yalnız ID, ad ve rol bulunur, e-posta görünmez")
    void epostaGorunmez() {
        var turnuva = HazirTurnuva.kurulum(api).kur();

        var yanit = api.gonder("GET", "/hakemler", turnuva.organizator(), null);

        assertThat(satirlar(yanit.govde())).isNotEmpty().allSatisfy(satir ->
                assertThat(satir.fieldNames()).toIterable().containsExactlyInAnyOrder("id", "ad", "rol"));
    }

    @Test
    @DisplayName("FR-06.1: Hakemler Türkçe alfabeye göre sıralanır")
    void turkceAlfabeyeGoreSiralanir() {
        var organizator = HazirTurnuva.kurulum(api).kur().organizator();
        // Diğer testlerin hakemleri de listededir, yalnız burada kaydedilenlere bakılır.
        var kaydedilenler = List.of(hakemKaydet("Şule", Role.BAS_HAKEM), hakemKaydet("Cem", Role.MASA_HAKEMI),
                hakemKaydet("Sude", Role.MASA_HAKEMI), hakemKaydet("Çağrı", Role.BAS_HAKEM));

        var yanit = api.gonder("GET", "/hakemler", organizator, null);

        assertThat(satirlar(yanit.govde()).stream().filter(satir -> kaydedilenler.contains(satir.get("id").asLong())))
                .extracting(satir -> satir.get("ad").asText())
                .containsExactly("Cem", "Çağrı", "Sude", "Şule");
    }

    @Test
    @DisplayName("FR-06.2: Organizatör olmayan biri listeyi göremez")
    void organizatorOlmayanGoremez() {
        var turnuva = HazirTurnuva.kurulum(api).oyuncu("Ada", 1500).kur();

        for (var kim : List.of(turnuva.basHakem(), turnuva.masaHakemi(), turnuva.oyuncular().get(0))) {
            assertThat(api.gonder("GET", "/hakemler", kim, null).kod()).isEqualTo(403);
        }
    }

    private long hakemKaydet(String ad, Role rol) {
        return api.basarili("POST", "/kayit", null, TestVerisi.kayit(ad, rol, null)).get("id").asLong();
    }

    private static List<JsonNode> satirlar(JsonNode liste) {
        return StreamSupport.stream(liste.spliterator(), false).toList();
    }
}
