package com.yazilimtasarim.backend.integration;

import com.yazilimtasarim.backend.app.models.auth.AccessToken;
import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.app.repositories.auth.AccessTokenRepository;
import com.yazilimtasarim.backend.app.repositories.auth.UserRepository;
import com.yazilimtasarim.backend.app.services.auth.TokenService;
import com.yazilimtasarim.backend.destek.ApiIstemcisi.Hesap;
import com.yazilimtasarim.backend.destek.EntegrasyonTesti;
import com.yazilimtasarim.backend.destek.TestVerisi;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

@Tag("integration")
@Tag("FR-02")
@DisplayName("FR-02 Oturum")
class Fr02OturumTest extends EntegrasyonTesti {
    @Autowired UserRepository kullanicilar;
    @Autowired AccessTokenRepository tokenlar;

    /** 12 saat beklememek için, bitiş zamanını bizim seçtiğimiz bir oturum açar. */
    private Hesap oturum(Instant bitis) {
        long id = api.basarili("POST", "/kayit", null, TestVerisi.kayit("Ada", Role.OYUNCU, 1500)).get("id").asLong();
        String token = TestVerisi.yeniSifre();
        tokenlar.save(new AccessToken(TokenService.digest(token), kullanicilar.findById(id).orElseThrow(), bitis));
        return new Hesap(id, token);
    }

    @Test
    @DisplayName("FR-02.2: Yanlış şifre ve kayıtsız e-posta aynı yanıtı alır")
    void hangisininYanlisOlduguBelliEdilmez() {
        var kayit = TestVerisi.kayit("Ada", Role.OYUNCU, 1500);
        api.basarili("POST", "/kayit", null, kayit);

        var yanlisSifre = api.girisYap(kayit.get("email").toString(), TestVerisi.yeniSifre());
        var kayitsizEposta = api.girisYap(TestVerisi.yeniEposta(), kayit.get("sifre").toString());

        assertThat(yanlisSifre.kod()).isEqualTo(401);
        assertThat(yanlisSifre.mesaj()).isEqualTo("E-posta veya şifre hatalı.");
        assertThat(kayitsizEposta).isEqualTo(yanlisSifre);
    }

    @Test
    @DisplayName("FR-02.4: Süresi dolmuş token reddedilir, süresi dolmamış olan kabul edilir")
    void suresiDolmusTokenReddedilir() {
        var dolmus = oturum(Instant.now().minus(Duration.ofMinutes(1)));
        var gecerli = oturum(Instant.now().plus(Duration.ofMinutes(1)));

        assertThat(api.gonder("GET", "/ben", dolmus, null).kod()).isEqualTo(401);
        assertThat(api.gonder("GET", "/ben", gecerli, null).kod()).isEqualTo(200);
    }

    @Test
    @DisplayName("FR-02.4: Girişte verilen oturumun süresi 12 saattir")
    void oturumOnIkiSaatSurer() {
        var kayit = TestVerisi.kayit("Ada", Role.OYUNCU, 1500);
        api.basarili("POST", "/kayit", null, kayit);

        var giris = api.girisYap(kayit.get("email").toString(), kayit.get("sifre").toString());

        assertThat(Instant.parse(giris.govde().get("expiresAt").asText()))
                .isCloseTo(Instant.now().plus(Duration.ofHours(12)), within(1, ChronoUnit.MINUTES));
    }
}
