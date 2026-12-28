package com.yazilimtasarim.backend.e2e.sayfalar;

import org.openqa.selenium.WebDriver;

/** Girişten sonra açılan turnuva listesi ve üst çubuk. */
public class TurnuvalarSayfasi extends Sayfa {
    public TurnuvalarSayfasi(WebDriver tarayici) { super(tarayici); }

    public TurnuvalarSayfasi acilmasiniBekle() {
        bekle("turnuvalar");
        return this;
    }

    public boolean acikMi() { return varMi("turnuvalar"); }

    public String kullaniciAdi() { return metin("kullanici-adi"); }

    public GirisSayfasi cikisYap() {
        tikla("cikis");
        return new GirisSayfasi(tarayici).acilmasiniBekle();
    }
}
