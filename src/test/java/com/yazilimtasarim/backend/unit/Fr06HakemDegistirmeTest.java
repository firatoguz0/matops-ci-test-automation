package com.yazilimtasarim.backend.unit;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.app.models.auth.User;
import com.yazilimtasarim.backend.app.models.tournament.Tournament;
import com.yazilimtasarim.backend.destek.TestVerisi;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY;

@Tag("unit")
@Tag("FR-06")
@DisplayName("FR-06 Hakem çıkarma ve değiştirme")
class Fr06HakemDegistirmeTest {
    private static final long BAS = 10, YENI_BAS = 11, MASA = 20, IKINCI_MASA = 21, YENI_MASA = 22;

    private final Tournament turnuva = TestVerisi.hakemsizHollanda(4);

    @BeforeEach
    void hakemleriAta() {
        turnuva.assign(basHakem(BAS));
        turnuva.assign(masaHakemi(MASA));
        turnuva.assign(masaHakemi(IKINCI_MASA));
    }

    @Test
    @DisplayName("FR-06.5: Taslakta çıkarılan baş hakemin yerine başkası atanabilir")
    void basHakemCikarilir() {
        turnuva.unassign(BAS);
        assertThat(turnuva.getChiefId()).isNull();

        turnuva.assign(basHakem(YENI_BAS));

        assertThat(turnuva.getChiefId()).isEqualTo(YENI_BAS);
    }

    @Test
    @DisplayName("FR-06.5: Taslakta masa hakemi çıkarılınca diğeri kalır")
    void masaHakemiCikarilir() {
        turnuva.unassign(MASA);

        assertThat(turnuva.getArbiterIds()).containsExactly(IKINCI_MASA);
    }

    @Test
    @DisplayName("FR-06.6: Turnuva sürerken baş hakem değişir, masa hakemleri aynı kalır")
    void surerkenBasHakemDegisir() {
        turnuva.startRound(1, 4);

        turnuva.replace(BAS, basHakem(YENI_BAS));

        assertThat(turnuva.getChiefId()).isEqualTo(YENI_BAS);
        assertThat(turnuva.getArbiterIds()).containsExactlyInAnyOrder(MASA, IKINCI_MASA);
    }

    @Test
    @DisplayName("FR-06.6: Turnuva sürerken masa hakemi değişir, diğer hakemler aynı kalır")
    void surerkenMasaHakemiDegisir() {
        turnuva.startRound(1, 4);

        turnuva.replace(MASA, masaHakemi(YENI_MASA));

        assertThat(turnuva.getArbiterIds()).containsExactlyInAnyOrder(IKINCI_MASA, YENI_MASA);
        assertThat(turnuva.getChiefId()).isEqualTo(BAS);
    }

    @Test
    @DisplayName("FR-06.7: Başlamış turnuvadan hakem çıkarılamaz")
    void surerkenCikarilamaz() {
        turnuva.startRound(1, 4);

        reddedilir(CONFLICT, () -> turnuva.unassign(MASA));

        assertThat(turnuva.getArbiterIds()).contains(MASA);
    }

    @Test
    @DisplayName("FR-06.7: Biten turnuvada hakem değiştirilemez")
    void bitinceDegistirilemez() {
        turnuva.startRound(1, 4);
        turnuva.finish();

        reddedilir(CONFLICT, () -> turnuva.replace(BAS, basHakem(YENI_BAS)));

        assertThat(turnuva.getChiefId()).isEqualTo(BAS);
    }

    @Test
    @DisplayName("FR-06.8: Atanmamış hakem çıkarılamaz ve değiştirilemez")
    void atanmamisHakemBulunamaz() {
        reddedilir(NOT_FOUND, () -> turnuva.unassign(YENI_MASA));
        reddedilir(NOT_FOUND, () -> turnuva.replace(YENI_MASA, masaHakemi(YENI_MASA)));
    }

    @Test
    @DisplayName("FR-06.8: Yerine başka roldeki biri konamaz")
    void baskaRoldekiKonamaz() {
        reddedilir(UNPROCESSABLE_ENTITY, () -> turnuva.replace(BAS, masaHakemi(YENI_MASA)));
        reddedilir(UNPROCESSABLE_ENTITY, () -> turnuva.replace(MASA, basHakem(YENI_BAS)));
        reddedilir(UNPROCESSABLE_ENTITY, () -> turnuva.replace(MASA, TestVerisi.kullanici(30, Role.OYUNCU)));
    }

    @Test
    @DisplayName("FR-06.8: Yerine zaten atanmış bir hakem konamaz")
    void atanmisHakemKonamaz() {
        reddedilir(CONFLICT, () -> turnuva.replace(MASA, masaHakemi(IKINCI_MASA)));
        reddedilir(CONFLICT, () -> turnuva.replace(BAS, basHakem(BAS)));

        assertThat(turnuva.getArbiterIds()).containsExactlyInAnyOrder(MASA, IKINCI_MASA);
    }

    private static User basHakem(long id) { return TestVerisi.kullanici(id, Role.BAS_HAKEM); }

    private static User masaHakemi(long id) { return TestVerisi.kullanici(id, Role.MASA_HAKEMI); }

    private static void reddedilir(HttpStatus kod, ThrowingCallable islem) {
        assertThatThrownBy(islem).isInstanceOf(ApiException.class).hasFieldOrPropertyWithValue("status", kod);
    }
}
