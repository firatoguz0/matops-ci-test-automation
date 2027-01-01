package com.yazilimtasarim.backend.app.http.controllers.appeal;

import com.yazilimtasarim.backend.app.http.requests.appeal.*;
import com.yazilimtasarim.backend.app.services.appeal.AppealService;
import com.yazilimtasarim.backend.app.http.requests.FormRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;
import static com.yazilimtasarim.backend.app.http.requests.FormRequest.id;
import static com.yazilimtasarim.backend.app.security.middleware.Authenticate.user;
import static org.springframework.web.servlet.function.ServerResponse.*;

@Component
public class AppealController {
    private final AppealService appeals;
    private final FormRequest input;

    public AppealController(AppealService appeals, FormRequest input) {
        this.appeals = appeals;
        this.input = input;
    }

    public ServerResponse store(ServerRequest r) {
        var body = input.read(r, StoreAppealRequest.class);
        return status(201).body(appeals.create(user(r), id(r), body.aciklama()));
    }

    public ServerResponse index(ServerRequest r) {
        return ok().body(appeals.list(user(r), id(r)));
    }

    public ServerResponse tournament(ServerRequest r) {
        return ok().body(appeals.listByTournament(user(r), id(r)));
    }

    public ServerResponse mine(ServerRequest r) {
        return ok().body(appeals.mine(user(r), id(r)));
    }

    public ServerResponse forward(ServerRequest r) {
        return ok().body(appeals.forward(user(r), id(r)));
    }

    public ServerResponse decide(ServerRequest r) {
        var body = input.read(r, DecisionRequest.class);
        return ok().body(appeals.decide(user(r), id(r), body.karar()));
    }
}
