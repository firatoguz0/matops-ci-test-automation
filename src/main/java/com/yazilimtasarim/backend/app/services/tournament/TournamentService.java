package com.yazilimtasarim.backend.app.services.tournament;

import com.yazilimtasarim.backend.app.events.tournament.TournamentPublisher;
import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.http.requests.tournament.TournamentRequest;
import com.yazilimtasarim.backend.app.http.resources.tournament.RefereeResource;
import com.yazilimtasarim.backend.app.http.resources.tournament.TournamentResource;
import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.app.models.auth.User;
import com.yazilimtasarim.backend.app.models.tournament.Tournament;
import com.yazilimtasarim.backend.app.repositories.auth.UserRepository;
import com.yazilimtasarim.backend.app.repositories.registration.RegistrationRepository;
import com.yazilimtasarim.backend.app.repositories.tournament.TournamentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class TournamentService {
    private final TournamentRepository tournaments;
    private final RegistrationRepository registrations;
    private final UserRepository users;
    private final TournamentPublisher events;

    public TournamentService(TournamentRepository tournaments, RegistrationRepository registrations,
                             UserRepository users, TournamentPublisher events) {
        this.tournaments = tournaments;
        this.registrations = registrations;
        this.users = users;
        this.events = events;
    }

    @Transactional(readOnly = true)
    public List<TournamentResource> list() {
        return tournaments.findAll().stream().map(TournamentResource::from).toList();
    }

    @Transactional(readOnly = true)
    public List<TournamentResource> own(User actor) {
        return tournaments.findOfUser(actor.getId()).stream().map(TournamentResource::from).toList();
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
                .startsOn(request.baslangicTarihi(), Tournament.today())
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

    /** Yalnız taslak silinir. Başlamış turnuvanın maçları ve puanları kaybolmaz. */
    public void delete(User actor, long id) {
        Tournament tournament = tournaments.lockOrFail(id);
        tournament.requireOwner(actor);
        tournament.requireDraft();
        registrations.deleteByTournamentId(id);
        tournaments.delete(tournament);
    }

    private void configure(Tournament t, TournamentRequest r) {
        t.configure(r.ad(), r.tempo(), r.eslestirmeTuru(), r.turSayisi(), r.minElo(), r.maxElo());
        t.schedule(r.baslangicTarihi(), Tournament.today());
    }

    /** Organizatörün atayabileceği hakemler. Sıralama Java'dadır, H2 ve MySQL Türkçe harfleri farklı sıralayabilir. */
    @Transactional(readOnly = true)
    public List<RefereeResource> referees(User actor) {
        actor.require(Role.ORGANIZATOR);
        return sorted(users.findByRoleIn(List.of(Role.BAS_HAKEM, Role.MASA_HAKEMI)));
    }

    /** Bitmemiş hiçbir turnuvada görevi olmayan hakemler. */
    @Transactional(readOnly = true)
    public List<RefereeResource> availableReferees(User actor) {
        actor.require(Role.ORGANIZATOR);
        return sorted(users.findAvailable(List.of(Role.BAS_HAKEM, Role.MASA_HAKEMI)));
    }

    /** Turnuvanın atanmış hakemleri. Turnuva bilgileri gibi, giriş yapan herkese açıktır. */
    @Transactional(readOnly = true)
    public List<RefereeResource> assigned(long id) {
        Tournament tournament = tournaments.findOrFail(id);
        var ids = new ArrayList<>(tournament.getArbiterIds());
        if (tournament.getChiefId() != null) ids.add(tournament.getChiefId());
        return sorted(users.findAllById(ids));
    }

    private static List<RefereeResource> sorted(List<User> referees) {
        var names = Collator.getInstance(Locale.forLanguageTag("tr-TR"));
        return referees.stream()
                .sorted(Comparator.comparing(User::getName, names).thenComparing(User::getId))
                .map(RefereeResource::from).toList();
    }

    public TournamentResource assign(User actor, long id, long refereeId) {
        Tournament tournament = tournaments.lockOrFail(id);
        tournament.requireOwner(actor);
        tournament.assign(availableReferee(refereeId, id));
        return TournamentResource.from(tournament);
    }

    public TournamentResource unassign(User actor, long id, long refereeId) {
        Tournament tournament = tournaments.lockOrFail(id);
        tournament.requireOwner(actor);
        tournament.unassign(refereeId);
        events.refereeRemoved(id, refereeId);
        return TournamentResource.from(tournament);
    }

    public TournamentResource replace(User actor, long id, long refereeId, long nextId) {
        Tournament tournament = tournaments.lockOrFail(id);
        tournament.requireOwner(actor);
        tournament.replace(refereeId, availableReferee(nextId, id));
        events.refereeRemoved(id, refereeId);
        return TournamentResource.from(tournament);
    }

    /** Hakemin satırı kilitlenir: iki turnuva onu aynı anda isterse ikincisi bekler ve meşgul olduğunu görür. */
    private User availableReferee(long id, long tournamentId) {
        User referee = users.findForUpdateById(id).orElseThrow(() -> ApiException.missing("Hakem"));
        if (users.isBusyOutside(id, tournamentId)) {
            throw ApiException.conflict("Bu hakem bitmemiş başka bir turnuvada görevli.");
        }
        return referee;
    }
}
