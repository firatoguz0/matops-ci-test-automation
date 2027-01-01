package com.yazilimtasarim.backend.agent;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** AI-06: 500 alan isteğin hatasını uygulamanın log dosyasında bulur. Log dosyası verilmediyse hep boş döner. */
public class UygulamaLogu {
    private static final int EN_COK_SATIR = 15;
    private static final Pattern KAYIT_BASI = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}[T ].*");

    private static final Pattern EPOSTA = Pattern.compile("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+");
    private static final Pattern BEARER = Pattern.compile("(?i)(bearer\\s+)\\S+");
    private static final Pattern GIZLI_ALAN = Pattern.compile(
            "(?iu)([\"']?(?:şifre|sifre|parola|password|token|secret|anahtar|api[-_]?key)[\"']?\\s*[:=]\\s*)[\"']?[^\\s\"',;}]+");
    /** Oturum numarası, token veya şifre özeti: rakam içeren 24 ve üstü ya da 40 ve üstü bitişik karakter. */
    private static final Pattern UZUN_KOD = Pattern.compile("(?<![\\w-])(?:(?=[\\w-]*\\d)[\\w-]{24,}|[\\w-]{40,})");

    private final Path dosya;

    public UygulamaLogu(Path dosya) { this.dosya = dosya; }

    /** Handler her beklenmeyen hatayı "...: YÖNTEM /yol" ve yığın iziyle yazar (NFR-06). Aynı yolun son hatası döner. */
    public String hata(String yontem, String yol) {
        List<String> bulunan = List.of();
        var satirlar = oku();
        for (int i = 0; i < satirlar.size(); i++) {
            if (satirlar.get(i).endsWith(": " + yontem + " " + yol)) bulunan = ayrinti(satirlar.subList(i + 1, satirlar.size()));
        }
        return temizle(String.join("\n", bulunan));
    }

    /** NFR-01.2: Yapay zekâya ve rapora giden metinden e-posta, şifre ve token silinir. */
    public static String temizle(String metin) {
        metin = EPOSTA.matcher(metin).replaceAll("[gizli]");
        metin = BEARER.matcher(metin).replaceAll("$1[gizli]");
        metin = GIZLI_ALAN.matcher(metin).replaceAll("$1[gizli]");
        return UZUN_KOD.matcher(metin).replaceAll("[gizli]");
    }

    /** Sonraki log kaydına kadar: hata mesajları ve yığın izinden yalnız bizim kodumuz. */
    private static List<String> ayrinti(List<String> sonrakiler) {
        var ayrinti = new ArrayList<String>();
        for (String satir : sonrakiler) {
            if (KAYIT_BASI.matcher(satir).matches() || ayrinti.size() == EN_COK_SATIR) break;
            String kisa = satir.strip();
            boolean cerceveSatiri = kisa.startsWith("at ") && !kisa.contains("com.yazilimtasarim");
            if (!kisa.isEmpty() && !kisa.startsWith("...") && !cerceveSatiri) ayrinti.add(kisa);
        }
        return ayrinti;
    }

    private List<String> oku() {
        if (dosya == null || !Files.isRegularFile(dosya)) return List.of();
        try {
            return new String(Files.readAllBytes(dosya), StandardCharsets.UTF_8).lines().toList();
        } catch (IOException e) {
            return List.of();
        }
    }
}
