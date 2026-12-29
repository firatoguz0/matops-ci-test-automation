package com.yazilimtasarim.backend.integration;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.EntegrasyonTesti;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import com.yazilimtasarim.backend.destek.TestVerisi;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
@Tag("FR-06")
@DisplayName("FR-06 Turnuvanın atanmış hakemleri")
class Fr06AtananHakemlerTest extends EntegrasyonTesti {

    @Test
    @DisplayName("FR-06.11: Her rol, turnuvaya atanmış hakemleri görür, diğer hakemler listede yoktur")
    void herRolGorur() {
        var turnuva = HazirTurnuva.kurulum(api).oyuncu("Ada", 1500).kur();
        api.basarili("POST", "/kayit", null, TestVerisi.kayit("Atanmamış", Role.MASA_HAKEMI, null));

        for (var kim : List.of(turnuva.organizator(), turnuva.basHakem(), turnuva.masaHakemi(), turnuva.oyuncular().get(0))) {
            var yanit = api.gonder("GET", turnuva.yol() + "/hakemler", kim, null);

            assertThat(yanit.kod()).isEqualTo(200);
            assertThat(yanit.govde()).extracting(satir -> satir.get("id").asLong())
                    .containsExactlyInAnyOrder(turnuva.basHakem().id(), turnuva.masaHakemi().id());
        }
    }

    @Test
    @DisplayName("FR-06.11: Yanıtta ad ve rol vardır, e-posta yoktur")
    void epostaGorunmez() {
        var turnuva = HazirTurnuva.kurulum(api).masaHakemsiz().oyuncu("Ada", 1500).kur();

        var hakemler = api.basarili("GET", turnuva.yol() + "/hakemler", turnuva.oyuncular().get(0), null);

        assertThat(hakemler).hasSize(1);
        assertThat(hakemler.get(0).get("ad").asText()).isEqualTo("Baş hakem");
        assertThat(hakemler.get(0).fieldNames()).toIterable().containsExactlyInAnyOrder("id", "ad", "rol");
    }

    @Test
    @DisplayName("FR-06.11: Olmayan turnuvada 404, giriş yapmadan 401 döner")
    void olmayanTurnuvaVeOturumsuzIstek() {
        var turnuva = HazirTurnuva.kurulum(api).kur();

        assertThat(api.gonder("GET", "/turnuvalar/999999/hakemler", turnuva.organizator(), null).kod()).isEqualTo(404);
        assertThat(api.gonder("GET", turnuva.yol() + "/hakemler", null, null).kod()).isEqualTo(401);
    }
}
