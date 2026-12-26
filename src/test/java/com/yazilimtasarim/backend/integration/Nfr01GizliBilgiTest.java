package com.yazilimtasarim.backend.integration;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.app.services.auth.TokenService;
import com.yazilimtasarim.backend.destek.ApiIstemcisi.Hesap;
import com.yazilimtasarim.backend.destek.EntegrasyonTesti;
import com.yazilimtasarim.backend.destek.TestVerisi;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

@Tag("integration")
@Tag("NFR-01")
@Tag("NFR-06")
@ExtendWith(OutputCaptureExtension.class)
@DisplayName("NFR-01 Gizli bilgi loga düşmez")
class Nfr01GizliBilgiTest extends EntegrasyonTesti {
    /** Gerçek servis çalışır, yalnız testin istediği metot hata verir. Ayar her testten sonra sıfırlanır. */
    @MockitoSpyBean TokenService tokenServisi;

    private final Map<String, Object> kayit = TestVerisi.kayit("Ada", Role.OYUNCU, 1500);
    private final String eposta = kayit.get("email").toString();
    private final String sifre = kayit.get("sifre").toString();

    @Test
    @DisplayName("NFR-01.1: Kayıt, giriş, yanlış şifre ve çıkışta şifre ve token loglanmaz")
    void normalAkistaLogTemizdir(CapturedOutput log) {
        String yanlisSifre = TestVerisi.yeniSifre();
        var hesap = kayitOlVeGir();

        assertThat(api.girisYap(eposta, yanlisSifre).kod()).isEqualTo(401);
        assertThat(api.gonder("GET", "/ben", hesap, null).kod()).isEqualTo(200);
        assertThat(api.gonder("POST", "/cikis", hesap, null).kod()).isEqualTo(204);

        assertThat(log).doesNotContain(sifre, yanlisSifre, hesap.token());
    }

    @Test
    @DisplayName("NFR-01.1, NFR-06.1: Şifre taşıyan istek 500 alınca hata loglanır, şifre loglanmaz")
    void sifreliIstekHataVerince(CapturedOutput log) {
        api.basarili("POST", "/kayit", null, kayit);
        doThrow(new IllegalStateException("Token kaydedilemedi")).when(tokenServisi).issue(any());

        var yanit = api.girisYap(eposta, sifre);

        assertThat(yanit.kod()).isEqualTo(500);
        assertThat(yanit.mesaj()).isEqualTo("İstek işlenemedi.");
        assertThat(log).contains("POST /api/giris").contains("AuthService.login").doesNotContain(sifre);
    }

    @Test
    @DisplayName("NFR-01.1, NFR-06.1: Token taşıyan istek 500 alınca hata loglanır, token loglanmaz")
    void tokenliIstekHataVerince(CapturedOutput log) {
        var hesap = kayitOlVeGir();
        doThrow(new IllegalStateException("Oturum okunamadı")).when(tokenServisi).authenticate(any());

        var yanit = api.gonder("GET", "/ben", hesap, null);

        assertThat(yanit.kod()).isEqualTo(500);
        assertThat(log).contains("GET /api/ben").contains("Oturum okunamadı").doesNotContain(hesap.token());
    }

    private Hesap kayitOlVeGir() {
        long id = api.basarili("POST", "/kayit", null, kayit).get("id").asLong();
        return new Hesap(id, api.girisYap(eposta, sifre).govde().get("token").asText());
    }
}
