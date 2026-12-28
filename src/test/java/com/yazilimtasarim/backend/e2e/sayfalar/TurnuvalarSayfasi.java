package com.yazilimtasarim.backend.e2e.sayfalar;

import org.openqa.selenium.WebDriver;

/** Girişten sonra açılan turnuva listesi ve üst çubuk. */
public class TurnuvalarSayfasi extends ListeliSayfa {
    public TurnuvalarSayfasi(WebDriver tarayici) { super(tarayici); }

    public TurnuvalarSayfasi acilmasiniBekle() {
        bekle("turnuvalar");
        return this;
    }

    public boolean acikMi() { return varMi("turnuvalar"); }

    public String kullaniciAdi() { return metin("kullanici-adi"); }

    public boolean olusturVarMi() { return varMi("turnuva-olustur"); }

    public TurnuvaFormuSayfasi yeniTurnuva() {
        tikla("turnuva-olustur");
        return new TurnuvaFormuSayfasi(tarayici).acilmasiniBekle();
    }

    public TurnuvaSayfasi turnuvayaGir(String ad) {
        satir("turnuva", ad).click();
        return new TurnuvaSayfasi(tarayici).acilmasiniBekle();
    }

    public String bosListeMesaji() { return metin("durum-bos"); }

    public GirisSayfasi cikisYap() {
        tikla("cikis");
        return new GirisSayfasi(tarayici).acilmasiniBekle();
    }
}
