package com.yazilimtasarim.backend.e2e.sayfalar;

import com.yazilimtasarim.backend.destek.TarayiciTesti.Kullanici;
import org.openqa.selenium.WebDriver;

/** Giriş ekranı. */
public class GirisSayfasi extends Sayfa {
    public GirisSayfasi(WebDriver tarayici) { super(tarayici); }

    public static GirisSayfasi ac(WebDriver tarayici, String adres) {
        tarayici.get(adres);
        return new GirisSayfasi(tarayici).acilmasiniBekle();
    }

    public GirisSayfasi acilmasiniBekle() {
        bekle("giris-formu");
        return this;
    }

    public void bilgileriGonder(String eposta, String sifre) {
        yaz("giris-eposta", eposta);
        yaz("giris-sifre", sifre);
        tikla("giris-gonder");
    }

    /** Doğru bilgilerle girer ve listenin açılmasını bekler. */
    public TurnuvalarSayfasi girisYap(Kullanici kullanici) {
        bilgileriGonder(kullanici.eposta(), kullanici.sifre());
        return new TurnuvalarSayfasi(tarayici).acilmasiniBekle();
    }

    public KayitSayfasi kayitEkraninaGec() {
        tikla("kayit-ekranina-gec");
        return new KayitSayfasi(tarayici).acilmasiniBekle();
    }

    public String hata() { return metin("giris-hatasi"); }

    /** Kayıttan sonra görünen "Kayıt tamamlandı" yazısı. */
    public String bilgi() { return metin("giris-bilgisi"); }
}
