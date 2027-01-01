package com.yazilimtasarim.backend.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.yazilimtasarim.backend.destek.ApiIstemcisi;
import com.yazilimtasarim.backend.destek.ApiIstemcisi.Hesap;
import com.yazilimtasarim.backend.destek.ApiIstemcisi.Yanit;
import java.util.Map;

/** Denemeye hazır bir turnuva: kişilerin hesapları ve {mac} gibi yer tutucuların gerçek numaraları. */
public record HazirDurum(ApiIstemcisi api, Map<Kisi, Hesap> hesaplar, Map<String, Long> numaralar) {

    /** Yer tutucuları doldurup isteği gönderir. GIRISSIZ'in hesabı yoktur, isteği oturumsuz gider. */
    public Yanit gonder(Kisi kisi, String yontem, String yol, JsonNode govde) {
        return api.gonder(yontem, gercekYol(yol).replaceFirst("^/api", ""), hesaplar.get(kisi), doldur(govde));
    }

    /** Yer tutucuların yerine numaralar konmuş yol. Uygulama logunda böyle görünür. */
    public String gercekYol(String yol) {
        for (var numara : numaralar.entrySet()) yol = yol.replace(numara.getKey(), numara.getValue().toString());
        return yol;
    }

    /** "{surum}" gibi bir metnin yerine sayı koyar. Diğer alanlar aynı kalır. */
    private JsonNode doldur(JsonNode govde) {
        if (govde == null || !govde.isObject()) return null;
        ObjectNode dolu = govde.deepCopy();
        govde.properties().forEach(alan -> {
            var numara = numaralar.get(alan.getValue().asText());
            if (numara != null) dolu.put(alan.getKey(), numara);
        });
        return dolu;
    }
}
