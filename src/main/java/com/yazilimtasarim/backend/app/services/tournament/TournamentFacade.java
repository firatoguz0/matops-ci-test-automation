package com.yazilimtasarim.backend.app.services.tournament;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.http.requests.match.ScoreRequest;
import com.yazilimtasarim.backend.app.http.resources.match.*;
import com.yazilimtasarim.backend.app.http.resources.round.RoundResource;
import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.app.models.auth.User;
import com.yazilimtasarim.backend.app.models.match.*;
import com.yazilimtasarim.backend.app.models.registration.Registration;
import com.yazilimtasarim.backend.app.models.tournament.Tournament;
import com.yazilimtasarim.backend.app.repositories.match.MatchRepository;
import com.yazilimtasarim.backend.app.repositories.registration.RegistrationRepository;
import com.yazilimtasarim.backend.app.repositories.round.RoundRepository;
import com.yazilimtasarim.backend.app.repositories.tournament.TournamentRepository;
import com.yazilimtasarim.backend.app.services.match.EnterScoreCommand;
import com.yazilimtasarim.backend.app.services.round.RoundService;
import com.yazilimtasarim.backend.app.repositories.appeal.AppealRepository;
import com.yazilimtasarim.backend.app.events.tournament.TournamentPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import java.util.List;

@Service
@Transactional(isolation = Isolation.READ_COMMITTED)
public class TournamentFacade {
    private final TournamentRepository tournaments;
    private final MatchRepository matches;
    private final RoundRepository rounds;
    private final RoundService play;
    private final AppealRepository appeals;
    private final RegistrationRepository registrations;
    private final TournamentPublisher events;

    public TournamentFacade(TournamentRepository tournaments, MatchRepository matches,
                            RoundRepository rounds, RoundService play, AppealRepository appeals,
                            RegistrationRepository registrations, TournamentPublisher events) {
        this.appeals = appeals;
        this.registrations = registrations;
        this.events = events;
        this.tournaments = tournaments;
        this.matches = matches;
        this.rounds = rounds;
        this.play = play;
    }

    public RoundResource start(User actor, long id, Integer expected) {
        Tournament t = tournaments.lockOrFail(id);
        t.requireChief(actor);
        play.start(t, expected);
        var state = play.standings(t);
        events.standings("TUR_BASLADI", state);
        return state;
    }

    public RoundResource finish(User actor, long id) {
        var t = tournaments.lockOrFail(id);
        t.requireChief(actor);
        t.getStatus().requirePlay();
        if (rounds.current(id) == 0 || matches.list(id).stream().anyMatch(m -> m.outcome() == Outcome.OYNANMADI)) {
            throw ApiException.conflict("Önce tüm maçların sonuçlarını girin.");
        }
        if (appeals.hasPending(id)) throw ApiException.conflict("Önce açık itirazları karara bağlayın.");
        t.finish();
        var state = play.standings(t);
        events.standings("TURNUVA_BITTI", state);
        return state;
    }

    /** Oyuncu kendisi çekilir. */
    public RoundResource withdraw(User actor, long id) {
        actor.require(Role.OYUNCU);
        var t = tournaments.lockOrFail(id);
        registrations.findByTournamentIdAndPlayerId(id, actor.getId()).filter(Registration::isApproved)
                .orElseThrow(ApiException::forbidden);
        return withdrawn(t, actor.getId(), actor);
    }

    /** Baş hakem gelmeyen oyuncuyu çeker. */
    public RoundResource withdrawPlayer(User actor, long id, long playerId) {
        var t = tournaments.lockOrFail(id);
        t.requireChief(actor);
        return withdrawn(t, playerId, actor);
    }

    private RoundResource withdrawn(Tournament t, long playerId, User actor) {
        play.withdraw(t, playerId, actor.getId());
        var state = play.standings(t);
        events.standings("OYUNCU_CEKILDI", state);
        return state;
    }

    private Tournament visible(User actor, long id) {
        Tournament t = tournaments.findOrFail(id);
        switch (actor.getRole()) {
            case ORGANIZATOR -> t.requireOwner(actor);
            case OYUNCU -> {
                if (rounds.seeds(id).stream().noneMatch(s -> s.playerId() == actor.getId())) {
                    throw ApiException.forbidden();
                }
            }
            default -> t.requireOfficial(actor);
        }
        return t;
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public RoundResource standings(User actor, long id) {
        return play.standings(visible(actor, id));
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public List<MatchResource> games(User actor, long id) {
        visible(actor, id);
        return matches.list(id).stream().map(MatchResource::from).toList();
    }

    // Kilit beklenirken sonuç değişmiş olabilir. Maçı kilitten sonra yeniden oku.
    private Match writable(User actor, long id, boolean correction, Integer version) {
        Tournament t = tournaments.lockOrFail(matches.find(id).tournamentId());
        if (correction) t.requireChief(actor);
        else t.requireArbiter(actor);
        t.getStatus().requirePlay();
        Match game = matches.find(id);
        if (game.black() == null) throw ApiException.conflict("BAY maçı değiştirilemez.");
        if (!correction && game.round() != rounds.current(t.getId())) {
            throw ApiException.conflict("Geçmiş turu yalnızca baş hakem düzeltebilir.");
        }
        if (version != null && version != game.revision()) throw ApiException.conflict("Maç sürümü değişti.");
        return game;
    }

    public MatchResource score(User actor, long id, ScoreRequest input) {
        var game = writable(actor, id, false, input.surum());
        new EnterScoreCommand(matches, game, actor.getId()).execute(input.sonuc());
        return updated(game, "SONUC_GIRILDI");
    }

    public MatchResource undo(User actor, long id, Integer version) {
        var game = writable(actor, id, false, version);
        new EnterScoreCommand(matches, game, actor.getId()).undo();
        return updated(game, "SONUC_GERI_ALINDI");
    }

    public MatchResource correct(User actor, long id, ScoreRequest input) {
        var game = writable(actor, id, true, input.surum());
        if (input.surum() == null) throw ApiException.invalid("Düzeltme için güncel surum gerekli.");
        if (!input.sonuc().playable()) throw ApiException.invalid("BEYAZ, SIYAH veya BERABERE seçin.");
        if (!game.outcome().playable()) throw ApiException.conflict("Henüz sonuç girilmedi.");
        if (game.outcome() != input.sonuc()) matches.change(game, actor.getId(), "DUZELTME", input.sonuc());
        return updated(game, "SONUC_DUZELTILDI");
    }

    private MatchResource updated(Match before, String type) {
        var current = MatchResource.from(matches.find(before.id()));
        if (current.surum() != before.revision()) {
            events.score(type, current, play.standings(tournaments.findOrFail(before.tournamentId())));
        }
        return current;
    }

    @Transactional(readOnly = true)
    public List<ScoreResource> history(User actor, long id) {
        tournaments.findOrFail(matches.find(id).tournamentId()).requireOfficial(actor);
        return matches.history(id).stream().map(ScoreResource::from).toList();
    }
}
