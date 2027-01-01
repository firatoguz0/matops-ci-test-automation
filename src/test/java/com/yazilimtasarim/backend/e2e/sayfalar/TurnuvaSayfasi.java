package com.yazilimtasarim.backend.e2e.sayfalar;

import java.time.Duration;
import java.util.List;
import java.util.stream.IntStream;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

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

    public String tarih() { return metin("detay-tarih"); }

    public TurnuvaFormuSayfasi duzenle() {
        tikla("turnuva-duzenle");
        return new TurnuvaFormuSayfasi(tarayici).acilmasiniBekle();
    }

    /** Organizatörün, tur sayısı onaylı oyuncu sayısına uymayınca gördüğü yazı. */
    public String turUyarisi() { return metin("tur-uyarisi"); }

    public boolean turUyarisiVarMi() { return varMi("tur-uyarisi"); }

    /** Biten turnuvada birincinin puanına ulaşan başka oyuncu varsa çıkan açıklama. */
    public boolean esitlikNotuVarMi() { return varMi("esitlik-notu"); }

    /** Hakemi atar ve adının hakemler arasında görünmesini bekler. */
    public void basHakemAta(String ad) { hakemAta("bas-hakem", ad); }

    public void masaHakemiAta(String ad) { hakemAta("masa-hakemi", ad); }

    public String basHakem() { return metin("atanmis-bas-hakem"); }

    /** Tek masa hakemi olan turnuvada onun satırı. */
    public String masaHakemi() { return metin("atanmis-masa-hakemi"); }

    /** Masa hakemi seçeneklerinde o anda yazanlar. Önce beklenen hakemin yüklenmesi beklenir. */
    public List<String> masaHakemiSecenekleri(String beklenen) {
        satir("masa-hakemi-secenegi", beklenen);
        return metinler("masa-hakemi-secenegi");
    }

    /** Müsait hakemleri sayfayı yenilemeden yeniden okur. */
    public void masaHakemleriniYenile() { tikla("masa-hakemi-yenile"); }

    /** Çıkarır ve hakem seçiminin yeniden açılmasını bekler. */
    public void basHakemiCikar(String ad) {
        satirdaki("atanmis-bas-hakem", ad, "bas-hakem-cikar").click();
        bekle("bas-hakem-ata");
    }

    public void masaHakeminiDegistir(String eski, String yeni) {
        satirdaki("atanmis-masa-hakemi", eski, "masa-hakemi-degistir").click();
        satir("yeni-masa-hakemi-secenegi", yeni).click();
        tikla("yeni-masa-hakemi-ata");
        // Açık seçim kutusu da yeni hakemin adını taşır. Kapanmadan bakılırsa eski kart okunabilir.
        kapanmasiniBekle("yeni-masa-hakemi-ata");
        satir("atanmis-masa-hakemi", yeni);
    }

    public void basvur() { tikla("basvur"); }

    /** Onaylayarak geri çeker ve "Turnuvaya başvur" düğmesinin gelmesini bekler. */
    public void basvuruyuGeriCek() {
        tikla("basvuruyu-geri-cek");
        tikla("basvuruyu-geri-cek-onayla");
        bekle("basvur");
    }

    /** Çekilmek ister, onaylamaz. Ekranda yazan uyarıyı döndürür. */
    public String cekilmektenVazgec() {
        tikla("turnuvadan-cekil");
        String uyari = metin("turnuvadan-cekil-uyarisi");
        tikla("turnuvadan-cekil-vazgec");
        bekle("turnuvadan-cekil");
        return uyari;
    }

    /** Onaylayarak çekilir ve sayfanın bunu yazmasını bekler. */
    public void cekil() {
        tikla("turnuvadan-cekil");
        tikla("turnuvadan-cekil-onayla");
        satir("basvuru-durumu", "Çekildi");
    }

    /** Oyuncunun kendi başvurusu: "Onay bekliyor" veya "Onaylandı". */
    public String basvuruDurumu() { return metin("basvuru-durumu"); }

    /** Başvuruyu onaylar. Düğme, sunucu onayı kaydedince yerini "Onaylandı" yazısına bırakır. */
    public void basvuruyuOnayla(String oyuncu) {
        satirdaki("basvuru", oyuncu, "basvuru-onayla").click();
    }

    public boolean onayliMi(String oyuncu) { return satir("onayli-basvuru", oyuncu).isDisplayed(); }

    /** Günü gelmemiş turnuvada baş hakemin gördüğü yazı. */
    public String baslamaGunu() { return metin("baslama-gunu"); }

    public boolean turBaslatilabilirMi() { return bekle("tur-baslat").isEnabled(); }

    public boolean turBaslatmaVarMi() { return varMi("tur-baslat"); }

    /** Sıradaki turu başlatır ve o turun maçlarının görünmesini bekler. */
    public void turBaslat(int tur) {
        tikla("tur-baslat");
        satir("tur-basligi", tur + ". tur");
    }

    /** Oyuncunun güncel turdaki maçını, rengine bakmadan, onun galibiyetiyle sonuçlandırır. */
    public void kazandir(String oyuncu) { sonucGir(oyuncu, oyuncu + " kazandı"); }

    public void berabereBitir(String oyuncu) { sonucGir(oyuncu, "berabere"); }

    /** Oyuncunun maçında yazan sonuç, örneğin "1 – 0". Oynanmamış maçta "Bekleniyor". */
    public String sonuc(String oyuncu) { return satirdaki("mac", oyuncu, "mac-sonucu").getText(); }

    /** Oyuncunun maç satırında yazan her şey. */
    public String mac(String oyuncu) { return satir("mac", oyuncu).getText(); }

    /** Gösterilen maçların yazıları, ekrandaki sırayla. */
    public List<String> maclar() {
        bekle("mac");
        return metinler("mac");
    }

    /** Maçları gösterilen tur, örneğin "2. tur maçları". */
    public String turBasligi() { return metin("tur-basligi"); }

    /** Tur çizgisinde bir tura basar ve o turun maçlarının gelmesini bekler. */
    public void turSec(int tur) {
        tikla("tur-sec-" + tur);
        satir("tur-basligi", tur + ". tur");
    }

    public void sonTuraDon() {
        tikla("son-tura-don");
        kapanmasiniBekle("son-tura-don");
    }

    /** Gösterilen maçlarda sonuç girme veya geri alma düğmesi var mı? */
    public boolean sonucGirilebilirMi() { return varMi("sonuc-gir") || varMi("geri-al"); }

    /** Oyuncunun güncel turda oynadığı masa, örneğin "Masa 2". */
    public String masa(String oyuncu) { return satirdaki("mac", oyuncu, "masa-no").getText(); }

    /** Güncel turda ekranda yazan bütün masa numaraları. */
    public List<String> masalar() {
        bekle("masa-no");
        return metinler("masa-no");
    }

    /** Sonucu geri alır ve "Sonuç gir" düğmesinin geri gelmesini bekler. */
    public void sonucuGeriAl(String oyuncu) {
        satirdaki("mac", oyuncu, "geri-al").click();
        satirdaki("mac", oyuncu, "sonuc-gir");
    }

    /** Gösterilen maçlarda baş hakemin düzeltme düğmesi var mı? */
    public boolean duzeltilebilirMi() { return varMi("sonuc-duzelt"); }

    /** Girilmiş sonucu değiştirir. Seçenek, sonucun anlamıdır: "Ada kazandı" veya "berabere". */
    public void sonucuDuzelt(String oyuncu, String secenek) {
        satirdaki("mac", oyuncu, "sonuc-duzelt").click();
        sonucSec(oyuncu, secenek);
        kapanmasiniBekle("sonuc-secenekleri");
    }

    public String puan(String oyuncu) { return satirdaki("puan-satiri", oyuncu, "puan").getText(); }

    /** Açık sayfada oyuncunun puanının bu değere gelmesini bekler. Sayfayı yenilemez. */
    public void puanBekle(String oyuncu, String puan) {
        new WebDriverWait(tarayici, Duration.ofSeconds(5)).ignoring(StaleElementReferenceException.class)
                .withMessage(oyuncu + " oyuncusunun puanı " + puan + " olmadı")
                .until(t -> puan(oyuncu).equals(puan));
    }

    /** Puan durumunda oyuncunun adına basar. */
    public OyuncuSayfasi oyuncuyaGir(String oyuncu) {
        satirdaki("puan-satiri", oyuncu, "oyuncu-sayfasi").click();
        return new OyuncuSayfasi(tarayici).acilmasiniBekle(oyuncu);
    }

    public void oyuncuAra(String metin) { yaz("oyuncu-ara", metin); }

    /** Puan durumunda görünen satırların sırası ve adı, örneğin "3. Işık". Kişinin kendi satırında "Siz" de yazar. */
    public List<String> siralama() {
        bekle("puan-satiri");
        var siralar = metinler("puan-sirasi");
        var adlar = metinler("puan-adi");
        return IntStream.range(0, adlar.size()).mapToObj(i -> siralar.get(i) + ". " + adlar.get(i)).toList();
    }

    /** Arama kutusunun altındaki yazı, örneğin "1 oyuncu bulundu." */
    public String aramaSonucu() { return metin("oyuncu-ara-sonucu"); }

    /** Bitirmek ister, onaylamaz. Ekranda yazan uyarıyı döndürür. */
    public String bitirmektenVazgec() {
        tikla("turnuvayi-bitir");
        String uyari = metin("bitirme-uyarisi");
        tikla("bitirmekten-vazgec");
        bekle("turnuvayi-bitir");
        return uyari;
    }

    /** Onaylayarak bitirir ve durumun değişmesini bekler. */
    public void bitir() {
        tikla("turnuvayi-bitir");
        tikla("bitirmeyi-onayla");
        satir("detay-durum", "Bitti");
    }

    /** Baş hakeme neyin beklendiğini söyleyen yazı. */
    public String turDurumu() { return metin("tur-durumu"); }

    public boolean bitirilebilirMi() { return bekle("turnuvayi-bitir").isEnabled(); }

    /** Oyuncunun güncel turdaki maçına itiraz açar. */
    public void itirazAc(String oyuncu, String aciklama) {
        satirdaki("mac", oyuncu, "itiraz-et").click();
        yaz("itiraz-metni", aciklama);
        tikla("itiraz-metni-kaydet");
        satir("itiraz", aciklama);
    }

    /** İtirazın kartında yazan her şey. */
    public String itiraz(String aciklama) { return satir("itiraz", aciklama).getText(); }

    /** O anda görünen bütün itiraz kartları. */
    public List<String> itirazlar() { return metinler("itiraz"); }

    public boolean itirazVarMi() { return varMi("itiraz"); }

    /** Açık sayfada itirazın bu duruma gelmesini bekler. Sayfayı yenilemez. */
    public void itirazDurumuBekle(String aciklama, String durum) {
        new WebDriverWait(tarayici, Duration.ofSeconds(5)).ignoring(StaleElementReferenceException.class)
                .withMessage("\"" + aciklama + "\" itirazının durumu " + durum + " olmadı")
                .until(t -> satirdaki("itiraz", aciklama, "itiraz-durumu").getText().equals(durum));
    }

    public void itirazIlet(String aciklama) { satirdaki("itiraz", aciklama, "itiraz-ilet").click(); }

    public boolean itirazaKararVerilebilirMi() { return varMi("karar-ver"); }

    public void itirazaKararVer(String aciklama, String karar) {
        satirdaki("itiraz", aciklama, "karar-ver").click();
        yaz("karar-metni", karar);
        tikla("karar-metni-kaydet");
    }

    public boolean raporVarMi() { return varMi("pdf-indir") || varMi("csv-indir"); }

    public void pdfIndir() { tikla("pdf-indir"); }

    public void csvIndir() { tikla("csv-indir"); }

    /** Silmek ister, onaylamaz. Ekranda yazan uyarıyı döndürür. */
    public String silmektenVazgec() {
        tikla("turnuvayi-sil");
        String uyari = metin("silme-uyarisi");
        tikla("silmekten-vazgec");
        bekle("turnuvayi-sil");
        return uyari;
    }

    /** Onaylayarak siler, liste açılır. */
    public TurnuvalarSayfasi sil() {
        tikla("turnuvayi-sil");
        tikla("silmeyi-onayla");
        return new TurnuvalarSayfasi(tarayici).acilmasiniBekle();
    }

    public TurnuvalarSayfasi listeyeDon() {
        tikla("listeye-don");
        return new TurnuvalarSayfasi(tarayici).acilmasiniBekle();
    }

    /** Çıkış profil sayfasındadır. */
    public GirisSayfasi cikisYap() {
        tikla("profil");
        return new ProfilSayfasi(tarayici).acilmasiniBekle().cikisYap();
    }

    private void sonucGir(String oyuncu, String secenek) {
        satirdaki("mac", oyuncu, "sonuc-gir").click();
        sonucSec(oyuncu, secenek);
        satirdaki("mac", oyuncu, "geri-al");
    }

    private void sonucSec(String oyuncu, String secenek) {
        satirdaki("mac", oyuncu, "sonuc-secenekleri").findElements(By.tagName("button")).stream()
                .filter(dugme -> dugme.getAccessibleName().contains(secenek)).findFirst().orElseThrow().click();
    }

    private void hakemAta(String gorev, String ad) {
        satir(gorev + "-secenegi", ad).click();
        tikla(gorev + "-ata");
        satir("atanmis-" + gorev, ad);
    }
}
