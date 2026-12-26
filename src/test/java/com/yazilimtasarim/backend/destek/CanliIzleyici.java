package com.yazilimtasarim.backend.destek;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/** Bir turnuvayı WebSocket ile canlı izler ve gelen olayları sırayla biriktirir. */
public class CanliIzleyici implements WebSocket.Listener, AutoCloseable {
    private final ObjectMapper json = new ObjectMapper();
    private final BlockingQueue<String> olaylar = new LinkedBlockingQueue<>();
    private final StringBuilder parca = new StringBuilder();
    private final WebSocket baglanti;

    CanliIzleyici(String adres, long turnuvaId, String token) {
        try {
            baglanti = HttpClient.newHttpClient().newWebSocketBuilder().buildAsync(URI.create(adres), this)
                    .get(5, TimeUnit.SECONDS);
            baglanti.sendText(json.writeValueAsString(Map.of("turnuvaId", turnuvaId, "token", token)), true).join();
        } catch (Exception e) {
            throw new IllegalStateException("Canlı yayına bağlanılamadı", e);
        }
    }

    /** Sıradaki olayı bekler. Bağlantı koparsa olay adı KOPTU_ ve kapanış kodu olur. */
    public JsonNode sonrakiOlay() throws Exception {
        String metin = olaylar.poll(10, TimeUnit.SECONDS);
        if (metin == null) throw new AssertionError("10 saniye içinde canlı olay gelmedi");
        return json.readTree(metin);
    }

    @Override
    public CompletionStage<?> onText(WebSocket ws, CharSequence veri, boolean son) {
        parca.append(veri);
        if (son) {
            olaylar.add(parca.toString());
            parca.setLength(0);
        }
        ws.request(1);
        return null;
    }

    @Override
    public CompletionStage<?> onClose(WebSocket ws, int kod, String neden) {
        olaylar.add("{\"olay\":\"KOPTU_" + kod + "\"}");
        return null;
    }

    @Override
    public void close() { baglanti.abort(); }
}
