package com.yazilimtasarim.backend.app.events.tournament;

import com.yazilimtasarim.backend.app.http.resources.appeal.AppealResource;
import com.yazilimtasarim.backend.app.http.resources.match.MatchResource;
import com.yazilimtasarim.backend.app.http.resources.round.RoundResource;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class TournamentPublisher {
    public record StandingsChanged(String olay, long turnuvaId, RoundResource durum, MatchResource mac) {}
    public record AppealChanged(String olay, long turnuvaId, AppealResource itiraz) {}
    public record RefereeRemoved(long turnuvaId, long hakemId) {}

    private final ApplicationEventPublisher publisher;

    public TournamentPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void standings(String type, RoundResource state) {
        score(type, null, state);
    }

    public void score(String type, MatchResource game, RoundResource state) {
        publisher.publishEvent(new StandingsChanged(type, state.turnuvaId(), state, game));
    }

    public void appeal(String type, long tournament, AppealResource appeal) {
        publisher.publishEvent(new AppealChanged(type, tournament, appeal));
    }

    public void refereeRemoved(long tournament, long referee) {
        publisher.publishEvent(new RefereeRemoved(tournament, referee));
    }
}
