package com.yazilimtasarim.backend.agent;

import com.yazilimtasarim.backend.agent.kontrol.Karar.Sonuc;
import java.util.ArrayList;
import java.util.List;

/** Agent'ın Türkçe raporu (AI-05). Markdown yazılır, GitHub sayfasında tablo olarak görünür. */
public class Rapor {
    private final List<SenaryoSonucu> sonuclar = new ArrayList<>();
    private String durmaNedeni;

    public void ekle(SenaryoSonucu sonuc) { sonuclar.add(sonuc); }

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
        satir(metin, "Geçti", "Kesin hata", "İncelenmeli");
        satir(metin, "---", "---", "---");
        satir(metin, olanlar(Sonuc.GECTI).size(), olanlar(Sonuc.KESIN_HATA).size(), olanlar(Sonuc.INCELENMELI).size());
        ayrintilar(metin, "Kesin hatalar", olanlar(Sonuc.KESIN_HATA));
        ayrintilar(metin, "İncelenmeli", olanlar(Sonuc.INCELENMELI));
        hepsi(metin);
        return metin.toString();
    }

    private void ayrintilar(StringBuilder metin, String baslik, List<SenaryoSonucu> bulgular) {
        if (bulgular.isEmpty()) return;
        metin.append("\n## ").append(baslik).append("\n");
        satir(metin, "Senaryo", "İstek", "Beklenen", "Dönen", "Kural", "Karar nedeni");
        satir(metin, "---", "---", "---", "---", "---", "---");
        for (var bulgu : bulgular) {
            var s = bulgu.senaryo();
            satir(metin, s.ad(), s.kisi() + ", " + s.durum() + ": `" + s.yontem() + " " + s.yol() + "`", s.beklenen(),
                    donen(bulgu), s.kural(), bulgu.karar().aciklama());
        }
    }

    private void hepsi(StringBuilder metin) {
        metin.append("\n## Bütün senaryolar\n");
        satir(metin, "Senaryo", "Sonuç", "Beklenen", "Dönen", "Kural");
        satir(metin, "---", "---", "---", "---", "---");
        for (var sonuc : sonuclar) {
            var s = sonuc.senaryo();
            satir(metin, s.ad(), yazi(sonuc.karar().sonuc()), s.beklenen(), donen(sonuc), s.kural());
        }
    }

    private List<SenaryoSonucu> olanlar(Sonuc sonuc) {
        return sonuclar.stream().filter(s -> s.karar().sonuc() == sonuc).toList();
    }

    private static String donen(SenaryoSonucu sonuc) {
        return sonuc.donen() == null ? "yanıt yok" : sonuc.donen().toString();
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
