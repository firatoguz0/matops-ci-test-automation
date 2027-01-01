package com.yazilimtasarim.backend.unit;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.TestVerisi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.http.HttpStatus;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Tag("unit")
@Tag("FR-19")
@DisplayName("FR-19 Profil kuralları")
class Fr19ProfilKurallariTest {
    @ParameterizedTest(name = "{0}")
    @EnumSource(Role.class)
    @DisplayName("FR-19.3: Oyuncu Elo'suz, diğer roller Elo'yla değiştiremez ve eski bilgiler kalır")
    void eloYalnizOyuncudaGonderilir(Role rol) {
        var kullanici = TestVerisi.kullanici(1, rol);
        Integer eskiElo = kullanici.getElo();
        Integer yanlisElo = rol == Role.OYUNCU ? null : 1600;

        assertThatThrownBy(() -> kullanici.update("Yeni ad", yanlisElo))
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.status).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY));

        assertThat(kullanici.getName()).isEqualTo("Deniz");
        assertThat(kullanici.getElo()).isEqualTo(eskiElo);
    }

    @Test
    @DisplayName("FR-19.1: Ad, başındaki ve sonundaki boşluklar olmadan değişir")
    void adKirpilir() {
        var hakem = TestVerisi.kullanici(1, Role.BAS_HAKEM);

        hakem.update(" Baran Koç ", null);

        assertThat(hakem.getName()).isEqualTo("Baran Koç");
    }
}
