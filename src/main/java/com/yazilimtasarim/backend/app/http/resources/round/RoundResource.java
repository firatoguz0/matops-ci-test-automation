package com.yazilimtasarim.backend.app.http.resources.round;

import com.yazilimtasarim.backend.app.http.resources.match.MatchResource;
import com.yazilimtasarim.backend.app.models.tournament.TournamentStatus;
import java.util.List;

public record RoundResource(long turnuvaId, TournamentStatus durum, int turNo, Integer turSayisi,
                            List<StandingResource> puanDurumu, List<MatchResource> maclar) {}
