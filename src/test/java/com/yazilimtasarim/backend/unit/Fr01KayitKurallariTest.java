package com.yazilimtasarim.backend.unit;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.app.models.auth.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY;

@Tag("unit")
@Tag("FR-01")
@DisplayName("FR-01 Kayıt kuralları")
class Fr01KayitKurallariTest {

    private User kullanici(Role rol, Integer elo) { return new User("Ada", "ada@example.test", "ozet", rol, elo); }

    @Test
    @DisplayName("FR-01.4: Elo göndermeyen oyuncu reddedilir")
    void elosuzOyuncuReddedilir() {
        assertThatThrownBy(() -> kullanici(Role.OYUNCU, null))
                .isInstanceOf(ApiException.class).hasFieldOrPropertyWithValue("status", UNPROCESSABLE_ENTITY);
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(value = Role.class, names = {"BAS_HAKEM", "MASA_HAKEMI"})
    @DisplayName("FR-01.4: Elo gönderen hakem reddedilir")
    void eloluHakemReddedilir(Role hakem) {
        assertThatThrownBy(() -> kullanici(hakem, 1500))
                .isInstanceOf(ApiException.class).hasFieldOrPropertyWithValue("status", UNPROCESSABLE_ENTITY);
    }

    @Test
    @DisplayName("FR-01.4: Elo'lu oyuncu ve Elo'suz hakem kabul edilir")
    void dogruBilgilerKabulEdilir() {
        assertThat(kullanici(Role.OYUNCU, 1500).getElo()).isEqualTo(1500);
        assertThat(kullanici(Role.BAS_HAKEM, null).getElo()).isNull();
    }
}
