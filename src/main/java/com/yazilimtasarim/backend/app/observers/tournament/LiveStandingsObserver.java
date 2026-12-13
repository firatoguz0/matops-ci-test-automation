package com.yazilimtasarim.backend.app.observers.tournament;

import com.yazilimtasarim.backend.app.events.tournament.TournamentPublisher.StandingsChanged;
import com.yazilimtasarim.backend.app.services.live.TournamentSocket;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class LiveStandingsObserver {
    private final TournamentSocket socket;

    public LiveStandingsObserver(TournamentSocket socket) { this.socket = socket; }

    @TransactionalEventListener
    public void updated(StandingsChanged event) {
        socket.broadcast(event.turnuvaId(), event, false);
    }
}
