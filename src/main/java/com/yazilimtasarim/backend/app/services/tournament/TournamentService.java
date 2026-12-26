package com.yazilimtasarim.backend.app.services.tournament;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.http.requests.tournament.TournamentRequest;
import com.yazilimtasarim.backend.app.http.resources.tournament.TournamentResource;
import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.app.models.auth.User;
import com.yazilimtasarim.backend.app.models.tournament.Tournament;
import com.yazilimtasarim.backend.app.repositories.auth.UserRepository;
import com.yazilimtasarim.backend.app.repositories.registration.RegistrationRepository;
import com.yazilimtasarim.backend.app.repositories.tournament.TournamentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class TournamentService {
    private final TournamentRepository tournaments;
    private final RegistrationRepository registrations;
    private final UserRepository users;

    public TournamentService(TournamentRepository tournaments, RegistrationRepository registrations,
                             UserRepository users) {
        this.tournaments = tournaments;
        this.registrations = registrations;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<TournamentResource> list() {
        return tournaments.findAll().stream().map(TournamentResource::from).toList();
    }

    @Transactional(readOnly = true)
    public TournamentResource show(long id) {
        return TournamentResource.from(tournaments.findOrFail(id));
    }

    public TournamentResource create(User actor, TournamentRequest request) {
        actor.require(Role.ORGANIZATOR);
        Tournament tournament = new Tournament.Builder(actor.getId())
                .details(request.ad(), request.tempo())
                .format(request.eslestirmeTuru(), request.turSayisi())
                .elo(request.minElo(), request.maxElo())
                .build();
        return TournamentResource.from(tournaments.save(tournament));
    }

    public TournamentResource update(User actor, long id, TournamentRequest request) {
        Tournament tournament = tournaments.lockOrFail(id);
        tournament.requireOwner(actor);
        configure(tournament, request);
        if (registrations.findByTournamentIdOrderById(id).stream()
                .anyMatch(r -> !tournament.accepts(r.getPlayer().getElo()))) {
            throw ApiException.conflict("Yeni Elo aralığı mevcut bir başvuruyu dışarıda bırakıyor.");
        }
        return TournamentResource.from(tournament);
    }

    private void configure(Tournament t, TournamentRequest r) {
        t.configure(r.ad(), r.tempo(), r.eslestirmeTuru(), r.turSayisi(), r.minElo(), r.maxElo());
    }

    public TournamentResource assign(User actor, long id, long refereeId) {
        Tournament tournament = tournaments.lockOrFail(id);
        tournament.requireOwner(actor);
        tournament.assign(users.findById(refereeId).orElseThrow(() -> ApiException.missing("Hakem")));
        return TournamentResource.from(tournament);
    }
}
