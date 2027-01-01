package com.yazilimtasarim.backend.agent;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Çalıştırılamayacak senaryoları ayırır (AI-02.1). Yapay zekânın cevabı veridir: yalnız burada denetlenen istekler gider.
 * Kabul ettiği istekleri hatırlar, aynısı sonraki turda gelirse tekrar sayar.
 */
public class SenaryoAyiklama {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final Pattern YOL = Pattern.compile("/api/[\\w/{}-]+(\\?[\\w=&{}-]*)?");
    private static final Pattern YER_TUTUCU = Pattern.compile("\\{\\w+}");
    private static final Set<String> DENENMEYEN_YOLLAR = Set.of("/api/kayit", "/api/giris", "/api/cikis");
    private static final Set<Integer> KODLAR = Set.of(200, 201, 400, 401, 403, 404, 409, 415, 422);

    /** Yolda hangi bölümden sonra hangi yer tutucu gelebilir. Maç yerine turnuva numarası konamaz. */
    private static final Map<String, Set<String>> NUMARALAR = Map.of(
            "turnuvalar", Set.of("{turnuva}", "{yok}"),
            "kayitlar", Set.of("{basvuru}", "{yok}"),
            "oyuncular", Set.of("{oyuncu}", "{yok}"),
            "maclar", Set.of("{mac}", "{eskiMac}", "{yok}"),
            "itirazlar", Set.of("{itiraz}", "{yok}"),
            "hakemler", Set.of("{basHakem}", "{masaHakemi}", "{baskaBasHakem}", "{baskaMasaHakemi}", "{oyuncu}", "{yok}"));

    public record Gecersiz(String ad, String neden) {}

    public record Ayiklanan(List<Senaryo> gecerliler, List<Gecersiz> gecersizler) {}

    private static class GecersizSenaryo extends RuntimeException {
        GecersizSenaryo(String neden) { super(neden); }
    }

    private final YetkiTablosu tablo;
    private final Set<String> oncekiIstekler = new HashSet<>();

    public SenaryoAyiklama(YetkiTablosu tablo) { this.tablo = tablo; }

    public Ayiklanan ayikla(JsonNode adaylar) {
        var sonuc = new Ayiklanan(new ArrayList<>(), new ArrayList<>());
        if (!adaylar.isArray()) return sonuc;
        for (var aday : adaylar) {
            try {
                sonuc.gecerliler().add(denetle(aday));
            } catch (GecersizSenaryo e) {
                sonuc.gecersizler().add(new Gecersiz(aday.path("ad").asText("(adsız)"), e.getMessage()));
            }
        }
        return sonuc;
    }

    private Senaryo denetle(JsonNode aday) {
        var senaryo = bicimiOku(aday);
        yoluDenetle(senaryo);
        yerTutuculariDenetle(senaryo);
        var istek = String.join(" ", senaryo.durum().name(), senaryo.kisi().name(), senaryo.yontem(), senaryo.yol(),
                String.valueOf(senaryo.govde()));
        kosul(oncekiIstekler.add(istek), "aynı isteğin tekrarı");
        return senaryo;
    }

    private Senaryo bicimiOku(JsonNode aday) {
        var govde = govde(aday.path("govde"));
        kosul(aday.path("beklenen").isInt() && KODLAR.contains(aday.path("beklenen").asInt()),
                "beklenen kod uygulamanın bilinçli döndürdüğü bir kod değil");
        return new Senaryo(metin(aday, "ad"), secenek(aday, "durum", Durum.class), secenek(aday, "kisi", Kisi.class),
                metin(aday, "yontem"), yol(aday), govde, aday.path("beklenen").asInt(),
                metin(aday, "kural"), metin(aday, "neden"), metin(aday, "eksik"));
    }

    /** Yapay zekâ yolu "PUT `/api/...`" gibi yazabilir. Çevresi temizlenir, kalan yol bütün denetimlerden yine geçer. */
    private static String yol(JsonNode aday) {
        String ham = metin(aday, "yol");
        String yol = cevresiz(ham);
        if (yol.startsWith(metin(aday, "yontem"))) yol = cevresiz(yol.substring(metin(aday, "yontem").length()));
        if (yol.startsWith("{/")) yol = yol.substring(1); // Hydrogen 15 yolun hepsini böyle yazdı (01.01.2027)
        if (!yol.startsWith("/")) yol = "/" + yol;
        if (!yol.startsWith("/api/")) yol = "/api" + yol;
        kosul(YOL.matcher(yol).matches(), "yol biçimi hatalı: " + ham.substring(0, Math.min(100, ham.length())));
        return yol;
    }

    /** Baştaki ve sondaki boşluk ile tırnakları siler, ortadakilere dokunmaz. */
    private static String cevresiz(String metin) { return metin.replaceAll("^[\\s`'\"]+|[\\s`'\"]+$", ""); }

    /** Gemini gövdeyi JSON metni olarak yazar, onaylı listede doğrudan nesnedir. Gövde yoksa null. */
    private static JsonNode govde(JsonNode ham) {
        if (ham.isMissingNode() || ham.isNull() || ham.isTextual() && ham.asText().isBlank()) return null;
        try {
            var govde = ham.isTextual() ? JSON.readTree(ham.asText()) : ham;
            kosul(govde.isObject() || govde.isNull(), "govde bir JSON nesnesi değil");
            return govde.isNull() ? null : govde;
        } catch (JsonProcessingException e) {
            throw new GecersizSenaryo("govde okunamadı, JSON değil");
        }
    }

    private void yoluDenetle(Senaryo senaryo) {
        String[] yol = senaryo.yol().split("\\?")[0].split("/");
        kosul(!DENENMEYEN_YOLLAR.contains(String.join("/", yol)), "agent'ın denenmeyen yollarından biri");
        String[] sablon = tablo.sablon(senaryo.yontem(), senaryo.yol())
                .orElseThrow(() -> new GecersizSenaryo("istek 06'daki tabloda yok: " + senaryo.yontem() + " " + senaryo.yol())).split("/");
        for (int i = 0; i < yol.length; i++) {
            boolean numaraYeri = sablon[i].startsWith("{");
            kosul(!numaraYeri || NUMARALAR.get(sablon[i - 1]).contains(yol[i]), "yolda bu numara kullanılamaz: " + yol[i]);
        }
    }

    private void yerTutuculariDenetle(Senaryo senaryo) {
        var kullanilanlar = YER_TUTUCU.matcher(senaryo.yol() + " " + senaryo.govde());
        while (kullanilanlar.find()) {
            kosul(senaryo.durum().yerTutucular().contains(kullanilanlar.group()),
                    senaryo.durum() + " durumunda " + kullanilanlar.group() + " yok");
        }
        kosul(senaryo.govde() == null || !senaryo.govde().path("hakemId").isNumber(), "hakemId'ye numara elle yazılamaz");
    }

    private static String metin(JsonNode aday, String alan) {
        var deger = aday.path(alan);
        kosul(deger.isTextual() && !deger.asText().isBlank(), alan + " alanı yok veya boş");
        return deger.asText();
    }

    private static <E extends Enum<E>> E secenek(JsonNode aday, String alan, Class<E> tur) {
        String deger = metin(aday, alan);
        try {
            return Enum.valueOf(tur, deger);
        } catch (IllegalArgumentException e) {
            throw new GecersizSenaryo("bilinmeyen " + alan + ": " + deger);
        }
    }

    private static void kosul(boolean saglandi, String neden) {
        if (!saglandi) throw new GecersizSenaryo(neden);
    }
}
