package com.yazilimtasarim.backend.e2e.sayfalar;

import java.time.LocalDate;
import org.openqa.selenium.JavascriptExecutor;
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

    /** Tarih kutusuna yazma sırası tarayıcının diline göre değişir (gün.ay.yıl veya ay/gün/yıl), bu yüzden değer doğrudan verilir. */
    public TurnuvaFormuSayfasi tarih(LocalDate tarih) {
        ((JavascriptExecutor) tarayici).executeScript("""
                Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, 'value').set.call(arguments[0], arguments[1]);
                arguments[0].dispatchEvent(new Event('input', { bubbles: true }));
                """, bekle("turnuva-tarih"), tarih.toString());
        return this;
    }

    public TurnuvaSayfasi kaydet() {
        tikla("turnuva-kaydet");
        return new TurnuvaSayfasi(tarayici).acilmasiniBekle();
    }
}
