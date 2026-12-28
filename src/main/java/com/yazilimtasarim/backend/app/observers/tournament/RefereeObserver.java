package com.yazilimtasarim.backend.app.observers.tournament;

import com.yazilimtasarim.backend.app.events.tournament.TournamentPublisher.AppealChanged;
import com.yazilimtasarim.backend.app.events.tournament.TournamentPublisher.RefereeRemoved;
import com.yazilimtasarim.backend.app.services.live.TournamentSocket;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class RefereeObserver {
    private final TournamentSocket socket;

    public RefereeObserver(TournamentSocket socket) { this.socket = socket; }

    @TransactionalEventListener
    public void updated(AppealChanged event) {
        socket.broadcast(event.turnuvaId(), event, true);
    }

    // Yetki yalnız abone olurken denetlenir. Görevi biten hakem, bağlantısı açık kalırsa itirazları görmeye devam ederdi.
    @TransactionalEventListener
    public void removed(RefereeRemoved event) {
        socket.disconnect(event.turnuvaId(), event.hakemId());
    }
}
