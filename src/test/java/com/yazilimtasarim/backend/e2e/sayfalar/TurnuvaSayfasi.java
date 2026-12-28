package com.yazilimtasarim.backend.e2e.sayfalar;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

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

    public String basHakem() { return metin("atanmis-bas-hakem"); }

    /** Tek masa hakemi olan turnuvada onun satırı. */
    public String masaHakemi() { return metin("atanmis-masa-hakemi"); }

    /** Çıkarır ve hakem seçiminin yeniden açılmasını bekler. */
    public void basHakemiCikar(String ad) {
        satirdakiDugme("atanmis-bas-hakem", ad, "bas-hakem-cikar").click();
        bekle("bas-hakem-ata");
    }

    public void masaHakeminiDegistir(String eski, String yeni) {
        satirdakiDugme("atanmis-masa-hakemi", eski, "masa-hakemi-degistir").click();
        satir("yeni-masa-hakemi-secenegi", yeni).click();
        tikla("yeni-masa-hakemi-ata");
        satir("atanmis-masa-hakemi", yeni);
    }

    public void basvur() { tikla("basvur"); }

    /** Oyuncunun kendi başvurusu: "Onay bekliyor" veya "Onaylandı". */
    public String basvuruDurumu() { return metin("basvuru-durumu"); }

    /** Başvuruyu onaylar. Düğme, sunucu onayı kaydedince yerini "Onaylandı" yazısına bırakır. */
    public void basvuruyuOnayla(String oyuncu) {
        satirdakiDugme("basvuru", oyuncu, "basvuru-onayla").click();
    }

    public boolean onayliMi(String oyuncu) { return satir("onayli-basvuru", oyuncu).isDisplayed(); }

    public GirisSayfasi cikisYap() {
        tikla("cikis");
        return new GirisSayfasi(tarayici).acilmasiniBekle();
    }

    private WebElement satirdakiDugme(String satirId, String yazi, String dugmeId) {
        return satir(satirId, yazi).findElement(By.cssSelector("[data-testid='" + dugmeId + "']"));
    }

    private void hakemAta(String gorev, String ad) {
        satir(gorev + "-secenegi", ad).click();
        tikla(gorev + "-ata");
        satir("atanmis-" + gorev, ad);
    }
}
