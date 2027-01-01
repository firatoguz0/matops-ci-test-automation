package com.yazilimtasarim.backend.app.http.controllers.player;

import com.yazilimtasarim.backend.app.services.player.PlayerStatsService;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;
import static com.yazilimtasarim.backend.app.http.requests.FormRequest.id;
import static com.yazilimtasarim.backend.app.security.middleware.Authenticate.user;
import static org.springframework.web.servlet.function.ServerResponse.ok;

@Component
public class PlayerController {
    private final PlayerStatsService stats;

    public PlayerController(PlayerStatsService stats) { this.stats = stats; }

    public ServerResponse stats(ServerRequest request) {
        return ok().body(stats.show(user(request), id(request)));
    }
}
