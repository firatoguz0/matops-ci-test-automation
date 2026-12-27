package com.yazilimtasarim.backend.integration;

import com.yazilimtasarim.backend.destek.EntegrasyonTesti;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
@Tag("CI-07")
@DisplayName("CI-07 Sürüm bilgisi")
class Ci07SurumTest extends EntegrasyonTesti {

    @Test
    @DisplayName("CI-07.2: Servis durumu, çalışan paketin sürümünü de verir")
    void durumSurumuVerir() {
        var yanit = api.gonder("GET", "/durum", null, null);

        assertThat(yanit.kod()).isEqualTo(200);
        assertThat(yanit.govde().get("durum").asText()).isEqualTo("AKTIF");
        assertThat(yanit.govde().get("proje").asText()).isEqualTo("MatOps");
        assertThat(yanit.govde().path("surum").asText()).isNotBlank();
    }
}
