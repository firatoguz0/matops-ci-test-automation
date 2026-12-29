package com.yazilimtasarim.backend.integration;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.EntegrasyonTesti;
import com.yazilimtasarim.backend.destek.TestVerisi;
import java.util.Locale;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
@Tag("FR-01")
@DisplayName("FR-01 Kayıt")
class Fr01KayitTest extends EntegrasyonTesti {

    @Test
    @DisplayName("FR-01.2: Aynı e-postayla, büyük harfle bile, ikinci kayıt reddedilir")
    void ayniEpostaReddedilir() {
        var ilk = TestVerisi.kayit("Ada", Role.OYUNCU, 1500);
        api.basarili("POST", "/kayit", null, ilk);
        var ikinci = TestVerisi.kayit("Bora", Role.OYUNCU, 1600);
        ikinci.put("email", ilk.get("email").toString().toUpperCase(Locale.ROOT));

        var yanit = api.gonder("POST", "/kayit", null, ikinci);

        assertThat(yanit.kod()).isEqualTo(409);
        assertThat(yanit.mesaj()).isEqualTo("Bu e-posta zaten kayıtlı.");
    }

    @Test
    @DisplayName("FR-01.3: 7 karakterlik şifre reddedilir, 8 karakterlik kabul edilir")
    void kisaSifreReddedilir() {
        var bilgiler = TestVerisi.kayit("Ada", Role.OYUNCU, 1500);

        bilgiler.put("sifre", TestVerisi.yeniSifre().substring(0, 7));
        var kisa = api.gonder("POST", "/kayit", null, bilgiler);
        bilgiler.put("sifre", TestVerisi.yeniSifre().substring(0, 8));
        var yeterli = api.gonder("POST", "/kayit", null, bilgiler);

        assertThat(kisa.kod()).isEqualTo(422);
        assertThat(kisa.hataliAlan("sifre")).isTrue();
        assertThat(yeterli.kod()).isEqualTo(201);
    }

    @Test
    @DisplayName("FR-01.3: Zorunlu alan boşsa hangi alanın hatalı olduğu belirtilir")
    void bosAlanBelirtilir() {
        var bilgiler = TestVerisi.kayit(" ", Role.OYUNCU, 1500);

        var yanit = api.gonder("POST", "/kayit", null, bilgiler);

        assertThat(yanit.kod()).isEqualTo(422);
        assertThat(yanit.hataliAlan("ad")).isTrue();
        assertThat(yanit.hataliAlan("email")).isFalse();
    }

    @ParameterizedTest(name = "Elo {0}")
    @ValueSource(ints = {0, 3500})
    @DisplayName("FR-01.5: Elo sınırları dahildir, 0 ve 3500 kabul edilir")
    void sinirdakiEloKabulEdilir(int elo) {
        var yanit = api.gonder("POST", "/kayit", null, TestVerisi.kayit("Ada", Role.OYUNCU, elo));

        assertThat(yanit.kod()).isEqualTo(201);
    }

    @ParameterizedTest(name = "Elo {0}")
    @ValueSource(ints = {-1, 3501})
    @DisplayName("FR-01.5: Elo sınırının 1 dışı reddedilir ve hatalı alan belirtilir")
    void sinirDisiEloReddedilir(int elo) {
        var yanit = api.gonder("POST", "/kayit", null, TestVerisi.kayit("Ada", Role.OYUNCU, elo));

        assertThat(yanit.kod()).isEqualTo(422);
        assertThat(yanit.hataliAlan("elo")).isTrue();
    }
}
