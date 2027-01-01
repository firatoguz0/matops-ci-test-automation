package com.yazilimtasarim.backend.agent.yapayzeka;

import com.fasterxml.jackson.databind.JsonNode;

/** Agent hangi servisle konuştuğunu bilmez, yalnız bu arayüzü görür. Testlerde yerine sahte bir servis konur. */
@FunctionalInterface
public interface YapayZeka {
    /** yedekNedeni: önceki modeller neden cevap vermedi. Asıl model cevap verdiyse boştur. */
    record Cevap(String model, JsonNode icerik, String yedekNedeni) {
        public Cevap(String model, JsonNode icerik) { this(model, icerik, ""); }

        /** Raporda görünen ad. */
        public String yazan() {
            return yedekNedeni.isEmpty() ? model : model + " (yedek). Asıl model cevap vermedi: " + yedekNedeni;
        }
    }

    /** Servis cevap veremedi. Agent bu yüzden kalmaz, onaylı senaryolarla sürer (AI-07.2). */
    class Hata extends RuntimeException {
        public Hata(String mesaj) { super(mesaj); }
    }

    /** Cevabın içeriği verilen JSON şemasına uyar. */
    Cevap sor(String soru, JsonNode sema);
}
