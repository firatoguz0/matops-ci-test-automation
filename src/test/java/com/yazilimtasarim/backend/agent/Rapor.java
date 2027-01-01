package com.yazilimtasarim.backend.agent;

import com.yazilimtasarim.backend.agent.SenaryoAyiklama.Gecersiz;
import com.yazilimtasarim.backend.agent.SenaryoSonucu.Tur;
import com.yazilimtasarim.backend.agent.kontrol.Karar.Sonuc;
import com.yazilimtasarim.backend.agent.yapayzeka.YapayZeka.Cevap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Agent'ın Türkçe raporu (AI-05). Markdown yazılır, GitHub sayfasında tablo olarak görünür. */
public class Rapor {
    private final List<SenaryoSonucu> sonuclar = new ArrayList<>();
    private final List<Gecersiz> gecersizler = new ArrayList<>();
    private final List<Analiz> analizler = new ArrayList<>();
    /** Sonucun 1'den başlayan sırası ve yapay zekânın yazdığı olası neden. */
    private final Map<Integer, String> nedenler = new HashMap<>();
    private String yapayZeka = "";
    private String analizYok = "";
    private String durmaNedeni;

    public void ekle(SenaryoSonucu sonuc) { sonuclar.add(sonuc); }

    public void yapayZekaYazdi(Cevap cevap, List<Gecersiz> gecersizler) {
        yapayZeka = "Yapay zekâ: " + cevap.yazan();
        gecersizEkle(gecersizler);
    }

    public void gecersizEkle(List<Gecersiz> gecersizler) { this.gecersizler.addAll(gecersizler); }

    public void yapayZekaYok(String neden) {
        yapayZeka = "Yapay zekâ kullanılamadı, yalnız onaylı senaryolar denendi. Neden: " + neden;
    }

    public void analizYazdi(Analiz analiz) {
        analizler.add(analiz);
        nedenler.putAll(analiz.nedenler());
    }

    /** AI-08.2: Kodun kararları geçerli kalır. */
    public void analizYok(String neden) { analizYok = "Analiz tamamlanamadı, kodun kararları geçerlidir. Neden: " + neden; }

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
        loglar(metin);
        eksikler(metin);
        analiz(metin);
        hepsi(metin, "Onaylı senaryolar", Tur.ONAYLI);
        hepsi(metin, "Yapay zekânın yazdığı senaryolar", Tur.YAPAY_ZEKA);
        takipler(metin);
        gecersizler(metin);
        return metin.toString();
    }

    private void ayrintilar(StringBuilder metin, String baslik, List<SenaryoSonucu> bulgular) {
        if (bulgular.isEmpty()) return;
        metin.append("\n## ").append(baslik).append("\n");
        satir(metin, "Senaryo", "İstek", "Beklenen", "Dönen", "Kural", "Karar nedeni", "Neden bu kod bekleniyordu?",
                "Olası neden (yapay zekâ yorumu)");
        satir(metin, "---", "---", "---", "---", "---", "---", "---", "---");
        for (var bulgu : bulgular) {
            var s = bulgu.senaryo();
            satir(metin, s.ad(), s.kisi() + ", " + s.durum() + ": `" + s.yontem() + " " + s.yol() + "`", s.beklenen(),
                    bulgu.donenYazi(), s.kural(), bulgu.karar().aciklama(), s.neden(),
                    nedenler.getOrDefault(sonuclar.indexOf(bulgu) + 1, "-"));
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

    /** AI-06.1 */
    private void loglar(StringBuilder metin) {
        var loglular = sonuclar.stream().filter(s -> !s.log().isEmpty()).toList();
        if (loglular.isEmpty()) return;
        metin.append("\n## Uygulama logu\nYalnız hatayla ilgili satırlar. E-posta, şifre ve token silindi.\n");
        for (var sonuc : loglular) {
            metin.append("\n").append(duz(sonuc.senaryo().ad())).append(":\n```\n").append(sonuc.log()).append("\n```\n");
        }
    }

    /** AI-05.1: Alıntı biçimi, yorumun nerede başlayıp bittiğini gösterir. */
    private void analiz(StringBuilder metin) {
        if (analizler.isEmpty() && analizYok.isEmpty()) return;
        metin.append("\n## Yapay zekânın analizi\n");
        for (var analiz : analizler) {
            metin.append("Yapay zekâ yorumu, kesin bilgi değildir. Yazan: ").append(duz(analiz.yazan())).append("\n\n");
            analiz.metin().lines().filter(s -> !s.isBlank()).forEach(s -> metin.append("> ").append(duz(s)).append("\n>\n"));
            metin.append("\n");
        }
        if (!analizYok.isEmpty()) metin.append(duz(analizYok)).append("\n");
    }

    /** AI-08.1: eksik alanında, takibin hangi sonuç yüzünden seçildiği yazar. */
    private void takipler(StringBuilder metin) {
        if (olanlar(Tur.TAKIP).isEmpty()) return;
        metin.append("\n## Takip senaryoları\nYapay zekâ bunları ilk sonuçları gördükten sonra seçti.\n\n");
        satir(metin, "Senaryo", "Neden seçildi", "Sonuç", "Beklenen", "Dönen", "Kural");
        satir(metin, "---", "---", "---", "---", "---", "---");
        for (var sonuc : olanlar(Tur.TAKIP)) {
            var s = sonuc.senaryo();
            satir(metin, s.ad(), s.eksik(), yazi(sonuc.karar().sonuc()), s.beklenen(), sonuc.donenYazi(), s.kural());
        }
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
            satir(metin, s.ad(), yazi(sonuc.karar().sonuc()), s.beklenen(), sonuc.donenYazi(), s.kural());
        }
    }

    private List<SenaryoSonucu> olanlar(Sonuc sonuc) {
        return sonuclar.stream().filter(s -> s.karar().sonuc() == sonuc).toList();
    }

    private List<SenaryoSonucu> olanlar(Tur tur) { return sonuclar.stream().filter(s -> s.tur() == tur).toList(); }

    private static String yazi(Sonuc sonuc) {
        return sonuc == Sonuc.KESIN_HATA ? "**" + sonuc.yazi() + "**" : sonuc.yazi();
    }

    private static void satir(StringBuilder metin, Object... hucreler) {
        for (Object hucre : hucreler) metin.append("| ").append(duz(hucre.toString()).replace("|", "\\|")).append(" ");
        metin.append("|\n");
    }

    /** Senaryoları yapay zekâ da yazar. Metni satır atlayamaz ve HTML açamaz. */
    private static String duz(String metin) { return metin.replaceAll("\\s+", " ").replace("<", "&lt;"); }
}
