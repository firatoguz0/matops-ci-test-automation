package com.yazilimtasarim.backend.destek;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/** Uygulamayı gerçek bir portta açar. Ayarları TournamentFlowTest ile aynıdır, Spring yeniden açılmaz. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = "server.address=127.0.0.1")
public abstract class EntegrasyonTesti {
    @LocalServerPort private int port;
    protected ApiIstemcisi api;

    @BeforeEach
    void istemciyiHazirla() { api = new ApiIstemcisi("http://127.0.0.1:" + port); }

    protected CanliIzleyici izle(HazirTurnuva turnuva, ApiIstemcisi.Hesap kim) {
        return new CanliIzleyici("ws://127.0.0.1:" + port + "/ws", turnuva.id(), kim.token());
    }
}
