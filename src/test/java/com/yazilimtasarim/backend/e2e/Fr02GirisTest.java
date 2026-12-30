package com.yazilimtasarim.backend.e2e;

import com.yazilimtasarim.backend.destek.HazirTurnuva;
import com.yazilimtasarim.backend.destek.TarayiciTesti;
import com.yazilimtasarim.backend.destek.TestVerisi;
import com.yazilimtasarim.backend.e2e.sayfalar.GirisSayfasi;
import com.yazilimtasarim.backend.e2e.sayfalar.TurnuvalarSayfasi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("e2e")
@Tag("FR-02")
@DisplayName("FR-02 Giriş ekranı")
class Fr02GirisTest extends TarayiciTesti {

    @Test
    @DisplayName("FR-02.1: Doğru e-posta ve şifreyle turnuva listesi açılır")
    void dogruBilgilerleListeAcilir() {
        var ada = kayitliOyuncu("Ada");

        var liste = GirisSayfasi.ac(tarayici, adres).girisYap(ada);

        assertThat(liste.kullaniciAdi()).isEqualTo("Ada");
    }

    @Test
    @DisplayName("FR-02.1: Adreste eski bir turnuva kalmışsa da girişten sonra liste açılır")
    void eskiAdresleGirisYapincaListeAcilir() {
        var turnuva = HazirTurnuva.kurulum(api).kur();

        var liste = GirisSayfasi.ac(tarayici, adres + "/#/turnuva/" + turnuva.id()).girisYap(kayitliOyuncu("Ada"));

        assertThat(liste.kullaniciAdi()).isEqualTo("Ada");
    }

    @Test
    @DisplayName("FR-02.2: Yanlış şifreyle giriş yapılamaz")
    void yanlisSifreReddedilir() {
        var ada = kayitliOyuncu("Ada");
        var giris = GirisSayfasi.ac(tarayici, adres);

        giris.bilgileriGonder(ada.eposta(), TestVerisi.yeniSifre());

        assertThat(giris.hata()).isEqualTo("E-posta veya şifre hatalı.");
        assertThat(new TurnuvalarSayfasi(tarayici).acikMi()).isFalse();
    }

    @Test
    @DisplayName("FR-02.2: Kayıtsız e-posta, yanlış şifreyle aynı mesajı alır")
    void kayitsizEpostaReddedilir() {
        var giris = GirisSayfasi.ac(tarayici, adres);

        giris.bilgileriGonder(TestVerisi.yeniEposta(), TestVerisi.yeniSifre());

        assertThat(giris.hata()).isEqualTo("E-posta veya şifre hatalı.");
        assertThat(new TurnuvalarSayfasi(tarayici).acikMi()).isFalse();
    }

    @Test
    @DisplayName("FR-02.5: Sayfa yenilenince oturum açık kalır")
    void yenileyinceOturumAcikKalir() {
        var liste = GirisSayfasi.ac(tarayici, adres).girisYap(kayitliOyuncu("Ada"));

        tarayici.navigate().refresh();

        assertThat(liste.acilmasiniBekle().kullaniciAdi()).isEqualTo("Ada");
    }

    @Test
    @DisplayName("FR-02.6: Çıkıştan sonra giriş ekranı gelir, yenileyince de liste açılmaz")
    void cikistanSonraListeAcilmaz() {
        var liste = GirisSayfasi.ac(tarayici, adres).girisYap(kayitliOyuncu("Ada"));

        var giris = liste.cikisYap();
        tarayici.navigate().refresh();

        giris.acilmasiniBekle();
        assertThat(liste.acikMi()).isFalse();
    }
}
