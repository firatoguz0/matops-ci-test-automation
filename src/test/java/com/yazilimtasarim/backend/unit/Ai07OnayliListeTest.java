package com.yazilimtasarim.backend.unit;

import com.yazilimtasarim.backend.agent.Agent;
import com.yazilimtasarim.backend.agent.SenaryoAyiklama;
import com.yazilimtasarim.backend.agent.YetkiTablosu;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("unit")
@Tag("AI-07")
@DisplayName("AI-07 Onaylı senaryolar")
class Ai07OnayliListeTest {

    @Test
    @DisplayName("AI-07: Listedeki her senaryo ayıklamadan geçer, tekrar yoktur")
    void herSenaryoGecerlidir() {
        var sonuc = new SenaryoAyiklama(YetkiTablosu.oku()).ayikla(Agent.onayliListe());

        assertThat(sonuc.gecersizler()).isEmpty();
        assertThat(sonuc.gecerliler()).hasSizeGreaterThanOrEqualTo(10);
    }
}
