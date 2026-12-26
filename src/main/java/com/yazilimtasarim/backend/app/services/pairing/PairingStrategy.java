package com.yazilimtasarim.backend.app.services.pairing;

import com.yazilimtasarim.backend.app.models.round.Seed;
import java.util.List;

public interface PairingStrategy {
    List<Board> pair(List<Seed> seeds, History history, int round);
}
