package com.yazilimtasarim.backend.app.http.controllers.match;

import com.yazilimtasarim.backend.app.http.requests.match.ScoreRequest;
import com.yazilimtasarim.backend.app.services.tournament.TournamentFacade;
import com.yazilimtasarim.backend.app.http.requests.FormRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;
import static com.yazilimtasarim.backend.app.http.requests.FormRequest.id;
import static com.yazilimtasarim.backend.app.security.middleware.Authenticate.user;
import static org.springframework.web.servlet.function.ServerResponse.*;

@Component
public class MatchController {
    private final TournamentFacade tournament;
    private final FormRequest input;

    public MatchController(TournamentFacade tournament, FormRequest input) {
        this.tournament = tournament;
        this.input = input;
    }

    public ServerResponse start(ServerRequest r) {
        return status(201).body(tournament.start(user(r), id(r), FormRequest.number(r, "turNo")));
    }

    public ServerResponse standings(ServerRequest r) {
        return ok().body(tournament.standings(user(r), id(r)));
    }

    public ServerResponse finish(ServerRequest r) {
        return ok().body(tournament.finish(user(r), id(r)));
    }

    public ServerResponse withdraw(ServerRequest r) {
        return ok().body(tournament.withdraw(user(r), id(r)));
    }

    public ServerResponse withdrawPlayer(ServerRequest r) {
        return ok().body(tournament.withdrawPlayer(user(r), id(r), id(r, "oyuncuId")));
    }

    public ServerResponse index(ServerRequest r) {
        return ok().body(tournament.games(user(r), id(r)));
    }

    public ServerResponse score(ServerRequest r) {
        return ok().body(tournament.score(user(r), id(r), input.read(r, ScoreRequest.class)));
    }

    public ServerResponse undo(ServerRequest r) {
        return ok().body(tournament.undo(user(r), id(r), FormRequest.number(r, "surum")));
    }

    public ServerResponse correct(ServerRequest r) {
        return ok().body(tournament.correct(user(r), id(r), input.read(r, ScoreRequest.class)));
    }

    public ServerResponse history(ServerRequest r) {
        return ok().body(tournament.history(user(r), id(r)));
    }
}
