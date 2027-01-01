package com.yazilimtasarim.backend.app.services.appeal;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.events.tournament.TournamentPublisher;
import com.yazilimtasarim.backend.app.http.resources.appeal.AppealResource;
import com.yazilimtasarim.backend.app.models.appeal.Appeal;
import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.app.models.auth.User;
import com.yazilimtasarim.backend.app.models.tournament.Tournament;
import com.yazilimtasarim.backend.app.repositories.appeal.AppealRepository;
import com.yazilimtasarim.backend.app.repositories.match.MatchRepository;
import com.yazilimtasarim.backend.app.repositories.round.RoundRepository;
import com.yazilimtasarim.backend.app.repositories.tournament.TournamentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import java.util.List;

@Service
@Transactional(isolation = Isolation.READ_COMMITTED)
public class AppealService {
    private final TournamentRepository tournaments;
    private final MatchRepository matches;
    private final RoundRepository rounds;
    private final AppealRepository appeals;
    private final TournamentPublisher events;

    public AppealService(TournamentRepository tournaments, MatchRepository matches,
                         RoundRepository rounds, AppealRepository appeals, TournamentPublisher events) {
        this.events = events;
        this.tournaments = tournaments;
        this.matches = matches;
        this.rounds = rounds;
        this.appeals = appeals;
    }

    @Transactional(readOnly = true)
    public List<AppealResource> list(User actor, long matchId) {
        tournaments.findOrFail(matches.find(matchId).tournamentId()).requireOfficial(actor);
        return appeals.list(matchId).stream().map(AppealResource::from).toList();
    }

    /** Turnuvanın bütün turlarındaki itirazlar. Geçmiş turda kalan açık itiraz da görünür, o kapanmadan turnuva bitmez. */
    @Transactional(readOnly = true)
    public List<AppealResource> listByTournament(User actor, long tournamentId) {
        tournaments.findOrFail(tournamentId).requireOfficial(actor);
        return appeals.listByTournament(tournamentId).stream().map(AppealResource::from).toList();
    }

    /** Oyuncunun kendi maçlarındaki itirazlar. Başkasının maçındaki itiraz listeye girmez. */
    @Transactional(readOnly = true)
    public List<AppealResource> mine(User actor, long tournamentId) {
        actor.require(Role.OYUNCU);
        tournaments.findOrFail(tournamentId);
        return appeals.listByPlayer(tournamentId, actor.getId()).stream().map(AppealResource::from).toList();
    }

    public AppealResource create(User actor, long matchId, String description) {
        var game = matches.find(matchId);
        var t = tournaments.lockOrFail(game.tournamentId());
        t.requireArbiter(actor);
        t.getStatus().requirePlay();
        if (game.black() == null || game.round() != rounds.current(t.getId())) {
            throw ApiException.conflict("İtiraz yalnızca güncel turdaki gerçek bir maç için açılabilir.");
        }
        String text = description.strip();
        if (appeals.list(matchId).stream().anyMatch(a -> a.submittedBy() == actor.getId() && a.description().equals(text))) {
            throw ApiException.conflict("Aynı itiraz zaten kaydedildi.");
        }
        return updated(t, appeals.create(matchId, actor.getId(), text), "ITIRAZ_ACILDI");
    }

    private Tournament lock(long id) {
        long matchId = appeals.find(id).matchId();
        return tournaments.lockOrFail(matches.find(matchId).tournamentId());
    }

    public AppealResource forward(User actor, long id) {
        var t = lock(id);
        t.requireArbiter(actor);
        t.getStatus().requirePlay();
        var a = appeals.find(id);
        if (a.status() != Appeal.Status.ACIK) throw ApiException.conflict("Yalnız açık itiraz iletilebilir.");
        return updated(t, appeals.forward(id), "ITIRAZ_ILETILDI");
    }

    public AppealResource decide(User actor, long id, String decision) {
        var t = lock(id);
        t.requireOfficial(actor);
        t.getStatus().requirePlay();
        var a = appeals.find(id);
        switch (a.status()) {
            case ACIK -> t.requireArbiter(actor);
            case BAS_HAKEMDE -> t.requireChief(actor);
            case COZULDU -> throw ApiException.conflict("Karar verilmiş.");
        }
        return updated(t, appeals.decide(id, actor.getId(), decision.strip()), "ITIRAZ_COZULDU");
    }

    private AppealResource updated(Tournament t, Appeal appeal, String type) {
        var resource = AppealResource.from(appeal);
        events.appeal(type, t.getId(), resource);
        return resource;
    }
}
