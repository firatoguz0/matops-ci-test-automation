package com.yazilimtasarim.backend.e2e.sayfalar;

import java.util.List;
import org.openqa.selenium.WebDriver;

/** Bir oyuncunun turnuvadaki durumu ve maçları. Puan durumundaki ada basınca açılır. */
public class OyuncuSayfasi extends ListeliSayfa {
    public OyuncuSayfasi(WebDriver tarayici) { super(tarayici); }

    /** Giriş yapılmış tarayıcıda adresi elle yazmak gibidir. Sayfanın açılması beklenmez, hata da çıkabilir. */
    public static OyuncuSayfasi adrestenAc(WebDriver tarayici, String adres, long turnuvaId, long oyuncuId) {
        tarayici.get(adres + "/#/turnuva/" + turnuvaId + "/oyuncu/" + oyuncuId);
        return new OyuncuSayfasi(tarayici);
    }

    /** Rakibin sayfasına geçilirken eski oyuncunun sayfası okunmasın diye ad da beklenir. */
    public OyuncuSayfasi acilmasiniBekle(String ad) {
        satir("oyuncu-adi", ad);
        return this;
    }

    public String ad() { return metin("oyuncu-adi"); }

    public String elo() { return metin("oyuncu-elo"); }

    public String sira() { return metin("oyuncu-sirasi"); }

    public String puan() { return metin("oyuncu-puani"); }

    public String galibiyet() { return metin("oyuncu-galibiyet"); }

    public String beraberlik() { return metin("oyuncu-beraberlik"); }

    public String yenilgi() { return metin("oyuncu-yenilgi"); }

    /** Oyuncunun maçlarında yazanlar, tur sırasıyla. */
    public List<String> maclar() {
        bekle("oyuncu-maci");
        return metinler("oyuncu-maci");
    }

    /** Açık sayfada bir maçın bu sonucu göstermesini bekler. Sayfayı yenilemez. */
    public void sonucBekle(String sonuc) { satir("oyuncu-maci", sonuc); }

    /** Bütün turnuvalardaki sonuçlar, örneğin "6 galibiyet 3 beraberlik 1 yenilgi". */
    public String genelSonuclar() { return metin("genel-sonuclar").replaceAll("\\s+", " "); }

    /** Genel istatistikteki turnuva satırları, yeniden eskiye. */
    public List<String> genelTurnuvalar() {
        bekle("genel-turnuva");
        return metinler("genel-turnuva");
    }

    public String macYokMesaji() { return metin("genel-bos"); }

    /** Baş hakem oyuncuyu onaylayarak çeker ve adının yanında "Çekildi" yazmasını bekler. */
    public void turnuvadanCek() {
        tikla("oyuncuyu-cek");
        tikla("oyuncuyu-cek-onayla");
        satir("oyuncu-adi", "Çekildi");
    }

    public OyuncuSayfasi rakibeGec(String rakip) {
        satirdaki("oyuncu-maci", rakip, "oyuncu-sayfasi").click();
        return new OyuncuSayfasi(tarayici).acilmasiniBekle(rakip);
    }

    public TurnuvaSayfasi turnuvayaDon() {
        tikla("turnuvaya-don");
        return new TurnuvaSayfasi(tarayici).acilmasiniBekle();
    }

    public String hata() { return metin("durum-hata"); }

    public boolean bilgiVarMi() { return varMi("oyuncu-adi") || varMi("oyuncu-maci"); }
}
