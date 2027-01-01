package com.yazilimtasarim.backend.agent.yapayzeka;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * Servisleri sırayla dener, ilk cevap vereni kullanır. Cevap vermeyen servisi bu çalıştırmada bir daha beklemez:
 * günlük hak azdır ve her bekleme dakikalar sürebilir.
 */
public class YedekliYapayZeka implements YapayZeka {
    private final List<YapayZeka> servisler;
    private final List<Hata> hatalar = new ArrayList<>();

    public YedekliYapayZeka(List<YapayZeka> servisler) { this.servisler = new ArrayList<>(servisler); }

    /** Modelleri ayarlar.properties dosyasından kurar. Anahtar yoksa her soruda bunu söyleyen bir servis döner. */
    public static YapayZeka ayarlardan(String anahtar) {
        if (anahtar == null || anahtar.isBlank()) {
            return (soru, sema) -> { throw new Hata("GEMINI_API_KEY tanımlı değil"); };
        }
        var ayarlar = new Properties();
        try (var dosya = YedekliYapayZeka.class.getResourceAsStream("/agent/ayarlar.properties")) {
            ayarlar.load(dosya);
        } catch (IOException e) {
            throw new IllegalStateException("Agent ayarları okunamadı", e);
        }
        var sure = Duration.ofSeconds(Long.parseLong(ayarlar.getProperty("sureSaniye")));
        return new YedekliYapayZeka(Arrays.stream(ayarlar.getProperty("modeller").split(","))
                .<YapayZeka>map(model -> new GeminiAdaptoru(ayarlar.getProperty("adres"), model, anahtar.strip(),
                        ayarlar.getProperty("dusunme"), sure))
                .toList());
    }

    @Override
    public Cevap sor(String soru, JsonNode sema) {
        while (!servisler.isEmpty()) {
            try {
                var cevap = servisler.get(0).sor(soru, sema);
                return new Cevap(cevap.model(), cevap.icerik(), nedenler());
            } catch (Hata e) {
                hatalar.add(e);
                servisler.remove(0);
            }
        }
        throw new Hata(nedenler());
    }

    private String nedenler() {
        return hatalar.stream().map(Hata::getMessage).collect(Collectors.joining("; "));
    }
}
