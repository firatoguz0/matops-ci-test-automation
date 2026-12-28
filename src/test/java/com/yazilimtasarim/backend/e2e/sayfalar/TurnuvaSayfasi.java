package com.yazilimtasarim.backend.e2e.sayfalar;

import org.openqa.selenium.By;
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

    /** Hakemi atar ve adının hakemler arasında görünmesini bekler. */
    public void basHakemAta(String ad) { hakemAta("bas-hakem", ad); }

    public void masaHakemiAta(String ad) { hakemAta("masa-hakemi", ad); }

    public void basvur() { tikla("basvur"); }

    /** Oyuncunun kendi başvurusu: "Onay bekliyor" veya "Onaylandı". */
    public String basvuruDurumu() { return metin("basvuru-durumu"); }

    /** Başvuruyu onaylar. Düğme, sunucu onayı kaydedince yerini "Onaylandı" yazısına bırakır. */
    public void basvuruyuOnayla(String oyuncu) {
        satir("basvuru", oyuncu).findElement(By.cssSelector("[data-testid='basvuru-onayla']")).click();
    }

    public boolean onayliMi(String oyuncu) { return satir("onayli-basvuru", oyuncu).isDisplayed(); }

    public GirisSayfasi cikisYap() {
        tikla("cikis");
        return new GirisSayfasi(tarayici).acilmasiniBekle();
    }

    private void hakemAta(String gorev, String ad) {
        satir(gorev + "-secenegi", ad).click();
        tikla(gorev + "-ata");
        satir("atanmis-" + gorev, ad);
    }
}
