package com.yazilimtasarim.backend.app.http.controllers.tournament;

import com.yazilimtasarim.backend.app.http.requests.FormRequest;
import com.yazilimtasarim.backend.app.http.requests.tournament.AssignRefereeRequest;
import com.yazilimtasarim.backend.app.http.requests.tournament.TournamentRequest;
import com.yazilimtasarim.backend.app.services.tournament.TournamentService;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.*;
import static com.yazilimtasarim.backend.app.http.requests.FormRequest.id;
import static com.yazilimtasarim.backend.app.security.middleware.Authenticate.user;
import static org.springframework.web.servlet.function.ServerResponse.*;

@Component
public class TournamentController {
    private final TournamentService tournaments;
    private final FormRequest input;

    public TournamentController(TournamentService tournaments, FormRequest input) {
        this.tournaments = tournaments;
        this.input = input;
    }

    public ServerResponse index(ServerRequest request) {
        return ok().body(tournaments.list());
    }

    public ServerResponse own(ServerRequest request) {
        return ok().body(tournaments.own(user(request)));
    }

    public ServerResponse show(ServerRequest request) {
        return ok().body(tournaments.show(id(request)));
    }

    public ServerResponse store(ServerRequest request) {
        return status(201).body(tournaments.create(user(request), input.read(request, TournamentRequest.class)));
    }

    public ServerResponse update(ServerRequest request) {
        return ok().body(tournaments.update(user(request), id(request), input.read(request, TournamentRequest.class)));
    }

    public ServerResponse destroy(ServerRequest request) {
        tournaments.delete(user(request), id(request));
        return noContent().build();
    }

    /** ?musait=true verilirse yalnız atanabilecek olanlar döner. */
    public ServerResponse referees(ServerRequest request) {
        boolean available = request.param("musait").map(Boolean::parseBoolean).orElse(false);
        return ok().body(available ? tournaments.availableReferees(user(request)) : tournaments.referees(user(request)));
    }

    public ServerResponse assigned(ServerRequest request) {
        return ok().body(tournaments.assigned(id(request)));
    }

    public ServerResponse assign(ServerRequest request) {
        var assignment = input.read(request, AssignRefereeRequest.class);
        return ok().body(tournaments.assign(user(request), id(request), assignment.hakemId()));
    }

    public ServerResponse unassign(ServerRequest request) {
        return ok().body(tournaments.unassign(user(request), id(request), id(request, "hakemId")));
    }

    public ServerResponse replace(ServerRequest request) {
        var next = input.read(request, AssignRefereeRequest.class);
        return ok().body(tournaments.replace(user(request), id(request), id(request, "hakemId"), next.hakemId()));
    }
}
