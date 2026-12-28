package com.yazilimtasarim.backend.e2e.sayfalar;

import org.openqa.selenium.WebDriver;

/** Turnuva detayı. */
public class TurnuvaSayfasi extends ListeliSayfa {
    public TurnuvaSayfasi(WebDriver tarayici) { super(tarayici); }

    public TurnuvaSayfasi acilmasiniBekle() {
        bekle("turnuva-detayi");
        return this;
    }

    public String ad() { return metin("detay-ad"); }

    public String durum() { return metin("detay-durum"); }

    public String tempo() { return metin("detay-tempo"); }

    public String turSayisi() { return metin("detay-tur-sayisi"); }

    public TurnuvaFormuSayfasi duzenle() {
        tikla("turnuva-duzenle");
        return new TurnuvaFormuSayfasi(tarayici).acilmasiniBekle();
    }
}
