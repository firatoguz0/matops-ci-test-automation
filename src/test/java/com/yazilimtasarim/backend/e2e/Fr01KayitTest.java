package com.yazilimtasarim.backend.e2e;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.TarayiciTesti;
import com.yazilimtasarim.backend.destek.TestVerisi;
import com.yazilimtasarim.backend.e2e.sayfalar.GirisSayfasi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("e2e")
@Tag("FR-01")
@DisplayName("FR-01 Kayıt ekranı")
class Fr01KayitTest extends TarayiciTesti {

    @Test
    @DisplayName("FR-01.1: Oyuncu kayıt olur, giriş ekranına döner ve hesabı açılmıştır")
    void oyuncuKayitOlur() {
        String eposta = TestVerisi.yeniEposta();
        String sifre = TestVerisi.yeniSifre();
        var kayit = GirisSayfasi.ac(tarayici, adres).kayitEkraninaGec();

        kayit.oyuncuKaydet("Ada", eposta, sifre, 1500);

        var giris = new GirisSayfasi(tarayici).acilmasiniBekle();
        assertThat(giris.bilgi()).contains("Kayıt tamamlandı");
        assertThat(api.girisYap(eposta, sifre).kod()).isEqualTo(200);
    }

    @Test
    @DisplayName("FR-01.6: Organizatör kurum adı da yazabilir, diğer roller ad soyad yazar")
    void adEtiketiRoleGoreDegisir() {
        var kayit = GirisSayfasi.ac(tarayici, adres).kayitEkraninaGec();

        kayit.rolSec(Role.ORGANIZATOR);
        String organizator = kayit.adEtiketi();
        kayit.rolSec(Role.MASA_HAKEMI);
        String hakem = kayit.adEtiketi();

        assertThat(organizator).isEqualTo("Ad veya kurum adı");
        assertThat(hakem).isEqualTo("Ad soyad");
    }

    @Test
    @DisplayName("FR-01.3: Boş ad ve kısa şifrenin hatası kendi kutusunun altında görünür")
    void hataliAlanlarGosterilir() {
        String kisaSifre = TestVerisi.yeniSifre().substring(0, 7);
        var kayit = GirisSayfasi.ac(tarayici, adres).kayitEkraninaGec();

        kayit.oyuncuKaydet("", TestVerisi.yeniEposta(), kisaSifre, 1500);

        assertThat(kayit.alanHatasi("sifre")).isEqualTo("Şifre 8 ile 128 karakter arasında olmalı.");
        assertThat(kayit.alanHatasi("ad")).isEqualTo("Adınızı yazın (en çok 120 karakter).");
        assertThat(kayit.alanHatasiVarMi("email")).isFalse();
    }
}
