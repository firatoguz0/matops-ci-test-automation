package com.yazilimtasarim.backend.integration;

import com.yazilimtasarim.backend.agent.Durum;
import com.yazilimtasarim.backend.agent.HazirDurumlar;
import com.yazilimtasarim.backend.agent.Kisi;
import com.yazilimtasarim.backend.destek.EntegrasyonTesti;
import java.util.Arrays;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
@Tag("AI-03")
@DisplayName("AI-03 Agent'ın hazır durumları")
class Ai03HazirDurumlarTest extends EntegrasyonTesti {
    private static HazirDurumlar durumlar;

    @Test
    @DisplayName("AI-03: Her durum kurulur ve 11'de yazan yer tutucuların hepsinin gerçek numarası vardır")
    void herDurumKurulur() {
        for (Durum durum : Durum.values()) {
            assertThat(durumlar().kur(durum).numaralar().keySet()).as(durum.name())
                    .containsExactlyInAnyOrderElementsOf(durum.yerTutucular());
        }
    }

    @Test
    @DisplayName("AI-03: BAY_VAR durumunda {mac}, rakibi olmayan maçtır")
    void bayMaciSecilir() {
        var hazir = durumlar().kur(Durum.BAY_VAR);

        var maclar = hazir.gonder(Kisi.BAS_HAKEM, "GET", "/api/turnuvalar/{turnuva}/maclar", null).govde();

        assertThat(maclar).filteredOn(mac -> mac.get("id").asLong() == hazir.numaralar().get("{mac}"))
                .singleElement().satisfies(mac -> assertThat(mac.get("siyahId").isNull()).isTrue());
    }

    @Test
    @DisplayName("AI-03: GIRISSIZ dışındaki her kişinin hesabı vardır")
    void herKisininHesabiVardir() {
        var hazir = durumlar().kur(Durum.TASLAK);

        assertThat(hazir.hesaplar().keySet()).containsExactlyInAnyOrderElementsOf(
                Arrays.stream(Kisi.values()).filter(kisi -> kisi != Kisi.GIRISSIZ).toList());
    }

    /** Hesaplar sınıfta bir kez açılır. */
    private HazirDurumlar durumlar() {
        if (durumlar == null) durumlar = new HazirDurumlar(api);
        return durumlar;
    }
}
