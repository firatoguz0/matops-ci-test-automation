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
@Tag("FR-19")
@DisplayName("FR-19 Profil ekranı")
class Fr19ProfilEkraniTest extends TarayiciTesti {
    @Test
    @DisplayName("FR-19.1: Oyuncu adını ve Elo'sunu değiştirir, yeni ad üst çubukta yazar ve yenileyince kalır")
    void adVeEloDegisir() {
        var profil = GirisSayfasi.ac(tarayici, adres).girisYap(kayitliOyuncu("Ada", 1500)).profiliAc();

        profil.adVeEloKaydet("Ada Yılmaz", 1620);
        assertThat(profil.kullaniciAdi()).isEqualTo("Ada Yılmaz");

        tarayici.navigate().refresh();
        assertThat(profil.acilmasiniBekle().kullaniciAdi()).isEqualTo("Ada Yılmaz");
        assertThat(profil.elo()).isEqualTo("1620");
    }

    @Test
    @DisplayName("FR-19.7: Profilde yalnız kişinin kendi turnuvaları yazar ve karta basınca turnuva açılır")
    void kendiTurnuvalariGorunur() {
        var oya = kayitli("Oya", Role.ORGANIZATOR);
        turnuvaAc(oya, "Oya Kupası");
        turnuvaAc(kayitli("Ece", Role.ORGANIZATOR), "Ece Kupası");

        var profil = GirisSayfasi.ac(tarayici, adres).girisYap(oya).profiliAc();
        assertThat(profil.turnuvalarim()).containsExactly("Oya Kupası");
        profil.turnuvayaGir("Oya Kupası").cikisYap();

        profil = GirisSayfasi.ac(tarayici, adres).girisYap(kayitliOyuncu("Ada")).profiliAc();
        assertThat(profil.turnuvamYokMesaji()).isEqualTo("Henüz bir turnuvaya başvurmadınız.");
    }

    @Test
    @DisplayName("FR-19.6: Sağ üstteki Profil düğmesi profili açar, çıkış yalnız profil sayfasındadır")
    void cikisProfilSayfasindadir() {
        var liste = GirisSayfasi.ac(tarayici, adres).girisYap(kayitliOyuncu("Ada"));
        assertThat(liste.cikisVarMi()).isFalse();

        var giris = liste.profiliAc().cikisYap();

        tarayici.navigate().refresh();
        giris.acilmasiniBekle();
    }

    @Test
    @DisplayName("FR-19.4, FR-19.5: Yanlış eski şifre reddedilir, doğrusuyla şifre değişir ve yalnız yenisiyle girilir")
    void sifreDegisir() {
        var baran = kayitli("Baran", Role.BAS_HAKEM);
        String yeni = TestVerisi.yeniSifre();
        var profil = GirisSayfasi.ac(tarayici, adres).girisYap(baran).profiliAc();
        assertThat(profil.eloVarMi()).isFalse();

        profil.sifreDegistir(TestVerisi.yeniSifre(), yeni);
        assertThat(profil.sifreHatasi()).isEqualTo("Eski şifreniz hatalı.");

        profil.sifreDegistir(baran.sifre(), yeni);
        profil.sifreDegismesiniBekle();
        // Oturum açık kalır, çıkışı kullanıcı yapar.
        var giris = profil.cikisYap();

        giris.bilgileriGonder(baran.eposta(), baran.sifre());
        assertThat(giris.hata()).isEqualTo("E-posta veya şifre hatalı.");
        assertThat(giris.girisYap(new Kullanici("Baran", baran.eposta(), yeni)).kullaniciAdi()).isEqualTo("Baran");
    }
}
