package com.yazilimtasarim.backend.e2e.sayfalar;

import com.yazilimtasarim.backend.app.models.tournament.TournamentStatus;
import java.util.List;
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

    public ProfilSayfasi profiliAc() {
        tikla("profil");
        return new ProfilSayfasi(tarayici).acilmasiniBekle();
    }

    public boolean olusturVarMi() { return varMi("turnuva-olustur"); }

    public TurnuvaFormuSayfasi yeniTurnuva() {
        tikla("turnuva-olustur");
        return new TurnuvaFormuSayfasi(tarayici).acilmasiniBekle();
    }

    public TurnuvaSayfasi turnuvayaGir(String ad) {
        satir("turnuva", ad).click();
        return new TurnuvaSayfasi(tarayici).acilmasiniBekle();
    }

    /** Turnuvanın kartında yazan her şey. */
    public String kart(String ad) { return satir("turnuva", ad).getText(); }

    public String tarih(String ad) { return satirdaki("turnuva", ad, "turnuva-tarihi").getText(); }

    public void ara(String metin) { yaz("turnuva-ara", metin); }

    public void durumaGoreGoster(TournamentStatus durum) { tikla("filtre-" + durum); }

    /** Listede o anda görünen turnuvaların adları. */
    public List<String> gorunenler() { return metinler("turnuva-adi"); }

    /** Arama kutusunun altındaki yazı, örneğin "1 turnuva bulundu." */
    public String aramaSonucu() { return metin("turnuva-ara-sonucu"); }

    public String bosListeMesaji() { return metin("durum-bos"); }

    /** Çıkış profil sayfasındadır. */
    public GirisSayfasi cikisYap() { return profiliAc().cikisYap(); }

    public boolean cikisVarMi() { return varMi("cikis"); }
}
