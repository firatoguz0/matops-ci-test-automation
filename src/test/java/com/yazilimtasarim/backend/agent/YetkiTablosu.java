package com.yazilimtasarim.backend.agent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** docs/06'daki tabloyu okur ve "bu kişi, bu isteği, bu durumda yapabilir mi?" sorusunu yanıtlar. */
public class YetkiTablosu {
    private static final Path DOSYA = Path.of("docs", "06-yetki-tablosu.md");

    /** Tablonun "Ne zaman" sütunu ve karşılık gelen durumlar. Karar verilmiş itiraz, agent'ın durumlarında yoktur. */
    public enum Zaman {
        HER_ZAMAN("Her zaman", EnumSet.allOf(Durum.class)),
        TUR_BASLAMADAN("İlk tur başlamadan", EnumSet.of(Durum.TASLAK)),
        TUR_BASLAYINCA("İlk tur başlayınca", EnumSet.complementOf(EnumSet.of(Durum.TASLAK))),
        ITIRAZ_ACIKKEN("İtiraz açıkken", EnumSet.of(Durum.ITIRAZ_ACIK)),
        ITIRAZ_ILETILINCE("İtiraz iletilince", EnumSet.of(Durum.ITIRAZ_ILETILDI)),
        KARAR_VERILINCE("Karar verilince", EnumSet.noneOf(Durum.class));

        private final String yazi;
        private final Set<Durum> durumlar;

        Zaman(String yazi, Set<Durum> durumlar) {
            this.yazi = yazi;
            this.durumlar = durumlar;
        }

        public boolean kapsar(Durum durum) { return durumlar.contains(durum); }

        private static Zaman oku(String yazi) {
            return Arrays.stream(values()).filter(z -> z.yazi.equals(yazi)).findFirst()
                    .orElseThrow(() -> new IllegalStateException("06'da bilinmeyen zaman: " + yazi));
        }
    }

    public record Satir(String yontem, String yol, Zaman zaman, Set<Kisi> yetkililer) {
        /** Sorgu kısmına (?format=csv) bakmaz. {id} gibi bölümler her değere uyar. */
        private boolean uyar(String istenenYontem, String istenenYol) {
            var sablon = yol.split("/");
            var istenen = istenenYol.split("\\?")[0].split("/");
            if (!yontem.equals(istenenYontem) || sablon.length != istenen.length) return false;
            for (int i = 0; i < sablon.length; i++) {
                if (!sablon[i].startsWith("{") && !sablon[i].equals(istenen[i])) return false;
            }
            return true;
        }

        @Override
        public String toString() { return yontem + " " + yol + " (" + zaman.yazi + ")"; }
    }

    private final List<Satir> satirlar;

    private YetkiTablosu(List<Satir> satirlar) { this.satirlar = satirlar; }

    public static YetkiTablosu oku() {
        try {
            return coz(Files.readAllLines(DOSYA));
        } catch (IOException e) {
            throw new IllegalStateException(DOSYA + " okunamadı", e);
        }
    }

    static YetkiTablosu coz(List<String> dosya) {
        return new YetkiTablosu(dosya.stream().filter(s -> s.matches("\\| (GET|POST|PUT|PATCH|DELETE) \\|.*"))
                .map(YetkiTablosu::satir).toList());
    }

    public List<Satir> satirlar() { return satirlar; }

    /** İsteğin tablodaki yolu, örneğin /api/maclar/{id}/sonuc. Tabloda yoksa boştur. */
    public Optional<String> sablon(String yontem, String yol) {
        return satirlar.stream().filter(s -> s.uyar(yontem, yol)).map(Satir::yol).findFirst();
    }

    /** Tabloda bu durum için satır yoksa kimse yetkili değildir. */
    public boolean yetkiliMi(Kisi kisi, String yontem, String yol, Durum durum) {
        return satirlar.stream().anyMatch(s -> s.uyar(yontem, yol) && s.zaman().kapsar(durum)
                && s.yetkililer().contains(kisi));
    }

    private static Satir satir(String metin) {
        var sutunlar = metin.split("\\s*\\|\\s*");
        return new Satir(sutunlar[1], sutunlar[2].replace("`", ""), Zaman.oku(sutunlar[4]), kisiler(sutunlar[5]));
    }

    private static Set<Kisi> kisiler(String yazi) {
        var kisiler = EnumSet.noneOf(Kisi.class);
        for (String ad : yazi.split(", ")) {
            switch (ad) {
                case "HERKES" -> kisiler.addAll(EnumSet.allOf(Kisi.class));
                case "GIRISLI" -> kisiler.addAll(EnumSet.complementOf(EnumSet.of(Kisi.GIRISSIZ)));
                default -> kisiler.add(Kisi.valueOf(ad));
            }
        }
        return kisiler;
    }
}
