package com.yazilimtasarim.backend.e2e.sayfalar;

import com.yazilimtasarim.backend.app.models.auth.Role;
import org.openqa.selenium.WebDriver;

/** Kayıt ekranı. */
public class KayitSayfasi extends Sayfa {
    public KayitSayfasi(WebDriver tarayici) { super(tarayici); }

    public KayitSayfasi acilmasiniBekle() {
        bekle("kayit-formu");
        return this;
    }

    public void oyuncuKaydet(String ad, String eposta, String sifre, int elo) {
        tikla("kayit-rol-" + Role.OYUNCU);
        yaz("kayit-ad", ad);
        yaz("kayit-eposta", eposta);
        yaz("kayit-sifre", sifre);
        yaz("kayit-elo", String.valueOf(elo));
        tikla("kayit-gonder");
    }

    public void rolSec(Role rol) { tikla("kayit-rol-" + rol); }

    /** Ad kutusunun üstünde yazan etiket. */
    public String adEtiketi() { return bekle("kayit-ad").getAccessibleName(); }

    /** Kutunun altındaki hata yazısı. Alan adları API'deki gibidir: ad, email, sifre. */
    public String alanHatasi(String alan) { return metin("kayit-hatasi-" + alan); }

    public boolean alanHatasiVarMi(String alan) { return varMi("kayit-hatasi-" + alan); }
}
