package com.yazilimtasarim.backend.e2e.sayfalar;

import org.openqa.selenium.WebDriver;

/** Turnuva oluşturma ve düzenleme formu. */
public class TurnuvaFormuSayfasi extends Sayfa {
    public TurnuvaFormuSayfasi(WebDriver tarayici) { super(tarayici); }

    public TurnuvaFormuSayfasi acilmasiniBekle() {
        bekle("turnuva-formu");
        return this;
    }

    public TurnuvaFormuSayfasi hollanda(String ad, String tempo, int turSayisi) {
        tikla("turnuva-yontem-HOLLANDA");
        yaz("turnuva-ad", ad);
        yaz("turnuva-tempo", tempo);
        yaz("turnuva-tur-sayisi", String.valueOf(turSayisi));
        return this;
    }

    public TurnuvaSayfasi kaydet() {
        tikla("turnuva-kaydet");
        return new TurnuvaSayfasi(tarayici).acilmasiniBekle();
    }
}
