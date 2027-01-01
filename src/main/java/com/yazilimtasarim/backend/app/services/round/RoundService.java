package com.yazilimtasarim.backend.app.services.round;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.http.resources.match.MatchResource;
import com.yazilimtasarim.backend.app.http.resources.round.*;
import com.yazilimtasarim.backend.app.models.auth.User;
import com.yazilimtasarim.backend.app.models.match.*;
import com.yazilimtasarim.backend.app.models.registration.Registration;
import com.yazilimtasarim.backend.app.models.round.Seed;
import com.yazilimtasarim.backend.app.models.tournament.*;
import com.yazilimtasarim.backend.app.repositories.match.MatchRepository;
import com.yazilimtasarim.backend.app.repositories.registration.RegistrationRepository;
import com.yazilimtasarim.backend.app.repositories.round.RoundRepository;
import com.yazilimtasarim.backend.app.services.pairing.*;
import org.springframework.stereotype.Service;
import java.text.Collator;
import java.util.*;

@Service
public class RoundService {
    private final RoundRepository rounds;
    private final MatchRepository matches;
    private final RegistrationRepository registrations;
    private final Map<Pairing, PairingStrategy> strategies;

    public RoundService(RoundRepository rounds, MatchRepository matches, RegistrationRepository registrations,
                        List<PairingStrategy> strategies) {
        this.rounds = rounds;
        this.matches = matches;
        this.registrations = registrations;
        this.strategies = byType(strategies);
    }

    // Her yöntemin tam bir stratejisi olmalı. Yoksa hata tur başlarken değil, uygulama açılırken çıkar.
    private static Map<Pairing, PairingStrategy> byType(List<PairingStrategy> strategies) {
        var result = new EnumMap<Pairing, PairingStrategy>(Pairing.class);
        for (var strategy : strategies) {
            if (result.put(strategy.type(), strategy) != null) {
                throw new IllegalStateException("Birden fazla eşleştirme stratejisi var: " + strategy.type());
            }
        }
        for (var pairing : Pairing.values()) {
            if (!result.containsKey(pairing)) throw new IllegalStateException("Eşleştirme stratejisi yok: " + pairing);
        }
        return result;
    }

    private List<Seed> approved(long id) {
        var names = Collator.getInstance(Locale.forLanguageTag("tr-TR"));
        names.setStrength(Collator.SECONDARY);
        var players = registrations.findByTournamentIdOrderById(id).stream()
                .filter(Registration::isApproved).map(Registration::getPlayer)
                .sorted(Comparator.comparing(User::getElo).reversed()
                        .thenComparing(User::getName, names).thenComparing(User::getId)).toList();
        List<Seed> seeds = new ArrayList<>();
        for (User p : players) seeds.add(new Seed(p.getId(), seeds.size()+1, p.getName(), p.getElo()));
        return seeds;
    }

    public void start(Tournament t, Integer expected) {
        long id = t.getId();
        int number = rounds.current(id) + 1;
        if (expected != null && expected != number) throw ApiException.conflict("Sıradaki tur numarası " + number);
        var previous = matches.list(id);
        if (previous.stream().anyMatch(m -> m.outcome() == Outcome.OYNANMADI)) {
            throw ApiException.conflict("Önce devam eden turdaki tüm sonuçları girin.");
        }

        var seeds = number == 1 ? approved(id) : rounds.seeds(id);
        t.requireStartDay(Tournament.today());
        var withdrawn = rounds.withdrawn(id);
        var active = seeds.stream().filter(s -> !withdrawn.contains(s.playerId())).toList();
        if (!withdrawn.isEmpty() && active.size() < 2) {
            throw ApiException.conflict("Yeni tur için en az iki oyuncu kalmalı. Turnuvayı bitirebilirsiniz.");
        }
        var players = t.getPairing().keepsWithdrawn() ? seeds : active;
        t.startRound(number, players.size());
        var history = new History(previous);
        var boards = strategies.get(t.getPairing()).pair(players, history, number);
        validate(players, boards, history);
        if (number == 1) seeds.forEach(s -> rounds.seed(id, s));
        rounds.start(id, number);
        int index = 0;
        for (Board b : boards) {
            // Masada oynayacak kimse yoksa maç açılmaz. Çekilen oyuncu BAY puanı da almaz.
            if (withdrawn.contains(b.white()) && (b.black() == null || withdrawn.contains(b.black()))) continue;
            matches.create(id, number, ++index, b.white(), b.black());
        }
        forfeit(id, withdrawn, t.getChiefId());
    }

    /** Oyuncuyu turnuvadan çeker. Puanı ve girilmiş sonuçları kalır (BR-11). */
    public void withdraw(Tournament t, long playerId, long actor) {
        long id = t.getId();
        t.getStatus().requirePlay();
        if (rounds.seeds(id).stream().noneMatch(s -> s.playerId() == playerId)) throw ApiException.missing("Oyuncu");
        if (rounds.withdrawn(id).contains(playerId)) throw ApiException.conflict("Oyuncu turnuvadan zaten çekildi.");
        rounds.withdraw(id, playerId);
        forfeit(id, Set.of(playerId), actor);
    }

    /** Çekilenlerin oynanmamış maçlarını rakipleri kazanır. Yoksa sonuç beklenir, sonraki tur açılamazdı. */
    private void forfeit(long id, Set<Long> withdrawn, long actor) {
        for (Match m : matches.list(id)) {
            if (m.outcome() != Outcome.OYNANMADI) continue;
            if (withdrawn.contains(m.white())) matches.change(m, actor, "CEKILDI", Outcome.SIYAH);
            else if (withdrawn.contains(m.black())) matches.change(m, actor, "CEKILDI", Outcome.BEYAZ);
        }
    }

    private void validate(List<Seed> seeds, List<Board> boards, History history) {
        var waiting = new HashSet<Long>();
        seeds.forEach(s -> waiting.add(s.playerId()));
        int byes = 0;
        for (Board b : boards) {
            if (!waiting.remove(b.white())) throw ApiException.conflict("Oyuncu birden fazla masaya atanamaz.");
            if (b.black() == null) {
                byes++;
                if (history.hadBye(b.white())) throw ApiException.conflict("BAY tekrarı yapılamaz.");
            } else if (!waiting.remove(b.black()) || history.played(b.white(), b.black())) {
                throw ApiException.conflict("Geçersiz veya tekrar eden eşleşme.");
            }
        }
        if (!waiting.isEmpty() || byes != seeds.size() % 2) throw ApiException.conflict("Eksik eşleşme.");
    }

    public RoundResource standings(Tournament t) {
        var games = matches.list(t.getId());
        var history = new History(games);
        var withdrawn = rounds.withdrawn(t.getId());
        var table = rounds.seeds(t.getId()).stream()
                .map(s -> new StandingResource(s.playerId(), s.name(), s.elo(), s.number(),
                        history.points(s.playerId()) / 2.0, withdrawn.contains(s.playerId())))
                .sorted(Comparator.comparingDouble(StandingResource::puan).reversed()
                        .thenComparingInt(StandingResource::baslangicSirasi)).toList();
        int number = rounds.current(t.getId());
        var current = games.stream().filter(m -> m.round() == number).map(MatchResource::from).toList();
        return new RoundResource(t.getId(), t.getStatus(), number, t.getRoundCount(), table, current);
    }
}
