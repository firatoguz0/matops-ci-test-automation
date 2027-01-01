package com.yazilimtasarim.backend.agent;

import com.yazilimtasarim.backend.agent.SenaryoAyiklama.Gecersiz;
import com.yazilimtasarim.backend.agent.SenaryoSonucu.Tur;
import com.yazilimtasarim.backend.agent.kontrol.Karar.Sonuc;
import com.yazilimtasarim.backend.agent.yapayzeka.YapayZeka.Cevap;
import java.util.ArrayList;
import java.util.List;

/** Agent'ın Türkçe raporu (AI-05). Markdown yazılır, GitHub sayfasında tablo olarak görünür. */
public class Rapor {
    private final List<SenaryoSonucu> sonuclar = new ArrayList<>();
    private final List<Gecersiz> gecersizler = new ArrayList<>();
    private String yapayZeka = "";
    private String durmaNedeni;

    public void ekle(SenaryoSonucu sonuc) { sonuclar.add(sonuc); }

    public void yapayZekaYazdi(Cevap cevap, List<Gecersiz> gecersizler) {
        yapayZeka = "Yapay zekâ: " + cevap.model();
        if (!cevap.yedekNedeni().isEmpty()) yapayZeka += " (yedek). Asıl model cevap vermedi: " + cevap.yedekNedeni();
        this.gecersizler.addAll(gecersizler);
    }

    public void yapayZekaYok(String neden) {
        yapayZeka = "Yapay zekâ kullanılamadı, yalnız onaylı senaryolar denendi. Neden: " + neden;
    }

    /** Agent işini bitiremedi: uygulama yanıt vermedi veya onaylı liste bozuk. */
    public void durdur(String neden) { durmaNedeni = neden; }

    /** Agent işini bitirdiyse null. */
    public String durmaNedeni() { return durmaNedeni; }

    public List<SenaryoSonucu> sonuclar() { return List.copyOf(sonuclar); }

    public String metin() {
        boolean durdu = durmaNedeni != null || !olanlar(Sonuc.KESIN_HATA).isEmpty();
        var metin = new StringBuilder("# AI Test Agent raporu\n\n**")
                .append(durdu ? "Aşama durdu, Deploy başlamaz." : "Aşama geçti.").append("**\n\n");
        if (durmaNedeni != null) metin.append("Agent işini bitiremedi: ").append(duz(durmaNedeni)).append("\n\n");
        if (!yapayZeka.isEmpty()) metin.append(duz(yapayZeka)).append("\n\n");
        satir(metin, "Geçti", "Kesin hata", "İncelenmeli", "Geçersiz");
        satir(metin, "---", "---", "---", "---");
        satir(metin, olanlar(Sonuc.GECTI).size(), olanlar(Sonuc.KESIN_HATA).size(), olanlar(Sonuc.INCELENMELI).size(),
                gecersizler.size());
        ayrintilar(metin, "Kesin hatalar", olanlar(Sonuc.KESIN_HATA));
        ayrintilar(metin, "İncelenmeli", olanlar(Sonuc.INCELENMELI));
        eksikler(metin);
        hepsi(metin, "Onaylı senaryolar", Tur.ONAYLI);
        hepsi(metin, "Yapay zekânın yazdığı senaryolar", Tur.YAPAY_ZEKA);
        gecersizler(metin);
        return metin.toString();
    }

    private void ayrintilar(StringBuilder metin, String baslik, List<SenaryoSonucu> bulgular) {
        if (bulgular.isEmpty()) return;
        metin.append("\n## ").append(baslik).append("\n");
        satir(metin, "Senaryo", "İstek", "Beklenen", "Dönen", "Kural", "Karar nedeni", "Neden bu kod bekleniyordu?");
        satir(metin, "---", "---", "---", "---", "---", "---", "---");
        for (var bulgu : bulgular) {
            var s = bulgu.senaryo();
            satir(metin, s.ad(), s.kisi() + ", " + s.durum() + ": `" + s.yontem() + " " + s.yol() + "`", s.beklenen(),
                    donen(bulgu), s.kural(), bulgu.karar().aciklama(), s.neden());
        }
    }

    /** AI-01.2 */
    private void eksikler(StringBuilder metin) {
        var yeniler = olanlar(Tur.YAPAY_ZEKA);
        if (yeniler.isEmpty()) return;
        metin.append("\n## Testlerde bulunan eksikler\nYapay zekâ yorumu, kesin bilgi değildir.\n\n");
        satir(metin, "Eksik", "Kural", "Bunu deneyen senaryo");
        satir(metin, "---", "---", "---");
        for (var yeni : yeniler) satir(metin, yeni.senaryo().eksik(), yeni.senaryo().kural(), yeni.senaryo().ad());
    }

    private void gecersizler(StringBuilder metin) {
        if (gecersizler.isEmpty()) return;
        metin.append("\n## Geçersiz senaryolar\nÇalıştırılmadılar.\n\n");
        satir(metin, "Senaryo", "Neden");
        satir(metin, "---", "---");
        for (var gecersiz : gecersizler) satir(metin, gecersiz.ad(), gecersiz.neden());
    }

    private void hepsi(StringBuilder metin, String baslik, Tur tur) {
        if (olanlar(tur).isEmpty()) return;
        metin.append("\n## ").append(baslik).append("\n");
        satir(metin, "Senaryo", "Sonuç", "Beklenen", "Dönen", "Kural");
        satir(metin, "---", "---", "---", "---", "---");
        for (var sonuc : olanlar(tur)) {
            var s = sonuc.senaryo();
            satir(metin, s.ad(), yazi(sonuc.karar().sonuc()), s.beklenen(), donen(sonuc), s.kural());
        }
    }

    private List<SenaryoSonucu> olanlar(Sonuc sonuc) {
        return sonuclar.stream().filter(s -> s.karar().sonuc() == sonuc).toList();
    }

    private List<SenaryoSonucu> olanlar(Tur tur) { return sonuclar.stream().filter(s -> s.tur() == tur).toList(); }

    private static String donen(SenaryoSonucu sonuc) {
        if (sonuc.donen() == null) return "yanıt yok";
        return sonuc.mesaj().isEmpty() ? sonuc.donen().toString() : sonuc.donen() + ": " + sonuc.mesaj();
    }

    private static String yazi(Sonuc sonuc) {
        return switch (sonuc) {
            case GECTI -> "Geçti";
            case INCELENMELI -> "İncelenmeli";
            case KESIN_HATA -> "**Kesin hata**";
        };
    }

    private static void satir(StringBuilder metin, Object... hucreler) {
        for (Object hucre : hucreler) metin.append("| ").append(duz(hucre.toString()).replace("|", "\\|")).append(" ");
        metin.append("|\n");
    }

    /** Senaryoları yapay zekâ da yazar. Metni satır atlayamaz ve HTML açamaz. */
    private static String duz(String metin) { return metin.replaceAll("\\s+", " ").replace("<", "&lt;"); }
}
