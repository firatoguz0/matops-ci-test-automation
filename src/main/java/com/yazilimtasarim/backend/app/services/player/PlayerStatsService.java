package com.yazilimtasarim.backend.app.services.player;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.http.resources.player.PlayerStatsResource;
import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.app.models.auth.User;
import com.yazilimtasarim.backend.app.models.match.Match;
import com.yazilimtasarim.backend.app.models.match.PlayerStats;
import com.yazilimtasarim.backend.app.models.tournament.Tournament;
import com.yazilimtasarim.backend.app.repositories.auth.UserRepository;
import com.yazilimtasarim.backend.app.repositories.match.MatchRepository;
import com.yazilimtasarim.backend.app.repositories.tournament.TournamentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import java.util.*;
import java.util.stream.Collectors;

/** Oyuncunun bütün turnuvalardaki sonuçları. */
@Service
public class PlayerStatsService {
    private final UserRepository users;
    private final MatchRepository matches;
    private final TournamentRepository tournaments;

    public PlayerStatsService(UserRepository users, MatchRepository matches, TournamentRepository tournaments) {
        this.users = users;
        this.matches = matches;
        this.tournaments = tournaments;
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public PlayerStatsResource show(User actor, long playerId) {
        users.findById(playerId).filter(u -> u.getRole() == Role.OYUNCU)
                .orElseThrow(() -> ApiException.missing("Oyuncu"));
        var played = matches.ofPlayer(playerId).stream().filter(m -> m.outcome().playable()).toList();
        var byTournament = played.stream().collect(Collectors.groupingBy(Match::tournamentId));
        var visible = new HashSet<>(byTournament.keySet());
        visible.retainAll(visibleTo(actor));
        var rows = tournaments.findAllById(visible).stream()
                .sorted(Comparator.comparing(Tournament::getId).reversed())
                .map(t -> PlayerStatsResource.Row.from(t, PlayerStats.of(playerId, byTournament.get(t.getId())))).toList();
        return PlayerStatsResource.from(playerId, PlayerStats.of(playerId, played), rows);
    }

    /** Puan durumunu görebildiği turnuvalar. Başlamış turnuvadaki her oyuncunun ilk turda maçı veya BAY'ı vardır. */
    private Set<Long> visibleTo(User actor) {
        return actor.getRole() == Role.OYUNCU
                ? matches.ofPlayer(actor.getId()).stream().map(Match::tournamentId).collect(Collectors.toSet())
                : tournaments.findOfUser(actor.getId()).stream().map(Tournament::getId).collect(Collectors.toSet());
    }
}
