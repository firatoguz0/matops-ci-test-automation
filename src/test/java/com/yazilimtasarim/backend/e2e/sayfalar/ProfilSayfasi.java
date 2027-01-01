package com.yazilimtasarim.backend.e2e.sayfalar;

import java.util.List;
import org.openqa.selenium.WebDriver;

/** Üst çubuktaki Profil düğmesinin açtığı profil sayfası. */
public class ProfilSayfasi extends ListeliSayfa {
    public ProfilSayfasi(WebDriver tarayici) { super(tarayici); }

    public ProfilSayfasi acilmasiniBekle() {
        bekle("profil-formu");
        return this;
    }

    /** Üst çubukta yazan ad. */
    public String kullaniciAdi() { return metin("kullanici-adi"); }

    public String elo() { return bekle("profil-elo").getDomProperty("value"); }

    public boolean eloVarMi() { return varMi("profil-elo"); }

    public void adVeEloKaydet(String ad, int elo) {
        yaz("profil-ad", ad);
        yaz("profil-elo", String.valueOf(elo));
        tikla("profil-kaydet");
        bekle("profil-kaydedildi");
    }

    public void sifreDegistir(String eski, String yeni) {
        yaz("sifre-eski", eski);
        yaz("sifre-yeni", yeni);
        yaz("sifre-tekrar", yeni);
        tikla("sifre-kaydet");
    }

    public String sifreHatasi() { return metin("sifre-hatasi"); }

    public void sifreDegismesiniBekle() { bekle("sifre-degisti"); }

    /** "Turnuvalarım" bölümündeki adlar. */
    public List<String> turnuvalarim() {
        bekle("turnuvalarim-listesi");
        return metinler("turnuva-adi");
    }

    public String turnuvamYokMesaji() { return metin("turnuvalarim-bos"); }

    public TurnuvaSayfasi turnuvayaGir(String ad) {
        satir("turnuva", ad).click();
        return new TurnuvaSayfasi(tarayici).acilmasiniBekle();
    }

    public GirisSayfasi cikisYap() {
        tikla("cikis");
        return new GirisSayfasi(tarayici).acilmasiniBekle();
    }
}
