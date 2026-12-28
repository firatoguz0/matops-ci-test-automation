package com.yazilimtasarim.backend.app.services.live;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.app.models.auth.User;
import com.yazilimtasarim.backend.app.services.auth.TokenService;
import com.yazilimtasarim.backend.app.services.tournament.TournamentFacade;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Component
public class TournamentSocket extends TextWebSocketHandler {
    private record Subscribe(long turnuvaId, String token) {}
    private record Client(WebSocketSession session, long tournamentId, long userId, String digest, boolean referee) {}

    private final Map<String, Client> clients = new ConcurrentHashMap<>();
    // Abonelik ve gönderim tek sırada, istekten ayrı yürür. Sonuç giren istek, veritabanı
    // bağlantısını bırakmadan ikinci bir bağlantı beklemez.
    private final ExecutorService queue = Executors.newSingleThreadExecutor(r -> new Thread(r, "canli-yayin"));
    private final TokenService tokens;
    private final TournamentFacade tournaments;
    private final ObjectMapper json;

    public TournamentSocket(TokenService tokens, TournamentFacade tournaments, ObjectMapper json) {
        this.tokens = tokens;
        this.tournaments = tournaments;
        this.json = json;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        session.setTextMessageSizeLimit(2048);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws IOException {
        if (clients.containsKey(session.getId())) {
            close(session, CloseStatus.POLICY_VIOLATION);
            return;
        }
        try {
            Subscribe request = json.readValue(message.getPayload(), Subscribe.class);
            if (request == null || request.token() == null || request.turnuvaId() <= 0) {
                close(session, CloseStatus.BAD_DATA);
                return;
            }
            var user = tokens.authenticate("Bearer " + request.token());
            queue.execute(() -> subscribe(session, request, user));
        } catch (ApiException ex) {
            close(session, CloseStatus.POLICY_VIOLATION);
        } catch (com.fasterxml.jackson.core.JsonProcessingException ex) {
            close(session, CloseStatus.BAD_DATA);
        }
    }

    // Sırada bekleyen eski olaylar bu aboneliğin önünde kalır. Abone, ilk tablodan sonra eski bir olay almaz.
    private void subscribe(WebSocketSession session, Subscribe request, User user) {
        try {
            if (clients.containsKey(session.getId())) {
                close(session, CloseStatus.POLICY_VIOLATION);
                return;
            }
            var view = tournaments.standings(user, request.turnuvaId());
            if (!session.isOpen()) return;
            boolean official = user.getRole() == Role.BAS_HAKEM || user.getRole() == Role.MASA_HAKEMI;
            var out = new ConcurrentWebSocketSessionDecorator(session, 5000, 1024 * 1024);
            var client = new Client(out, request.turnuvaId(), user.getId(), TokenService.digest(request.token()), official);
            clients.put(session.getId(), client);
            out.sendMessage(new TextMessage(json.writeValueAsString(Map.of(
                    "olay", "ABONE", "turnuvaId", request.turnuvaId(), "durum", view))));
        } catch (ApiException ex) {
            close(session, CloseStatus.POLICY_VIOLATION);
        } catch (IOException | RuntimeException ex) {
            close(session, CloseStatus.SERVER_ERROR);
        }
    }

    public void broadcast(long id, Object event, boolean officialsOnly) {
        queue.execute(() -> send(id, event, officialsOnly));
    }

    /** Kullanıcının bu turnuvadaki canlı bağlantılarını keser. Aynı sıradan geçer, bekleyen abonelik de yakalanır. */
    public void disconnect(long id, long userId) {
        queue.execute(() -> {
            for (Client client : clients.values()) {
                if (client.tournamentId() == id && client.userId() == userId) {
                    close(client.session(), CloseStatus.POLICY_VIOLATION);
                }
            }
        });
    }

    private void send(long id, Object event, boolean officialsOnly) {
        for (Client client : clients.values()) {
            if (client.tournamentId() != id || (officialsOnly && !client.referee())) continue;
            try {
                if (!tokens.active(client.digest())) {
                    close(client.session(), CloseStatus.POLICY_VIOLATION);
                    continue;
                }
                client.session().sendMessage(new TextMessage(json.writeValueAsString(event)));
            } catch (IOException | RuntimeException ex) {
                close(client.session(), CloseStatus.SERVER_ERROR);
            }
        }
    }

    // Uygulama kapanırken sıradaki olayların gönderilmesi için kısa bir süre tanır.
    @PreDestroy
    void stop() throws InterruptedException {
        queue.shutdown();
        if (!queue.awaitTermination(5, TimeUnit.SECONDS)) queue.shutdownNow();
    }

    private void close(WebSocketSession session, CloseStatus status) {
        clients.remove(session.getId());
        try {
            session.close(status);
        } catch (IOException ignored) {
            // Bağlantı zaten kesilmiş olabilir.
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        clients.remove(session.getId());
    }
}
