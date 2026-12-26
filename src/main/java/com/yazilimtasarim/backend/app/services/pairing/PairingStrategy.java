package com.yazilimtasarim.backend.app.services.pairing;

import com.yazilimtasarim.backend.app.models.round.Seed;
import com.yazilimtasarim.backend.app.models.tournament.Pairing;
import java.util.List;

public interface PairingStrategy {
    /** Bu stratejinin uyguladığı yöntem. */
    Pairing type();

    List<Board> pair(List<Seed> seeds, History history, int round);
}
