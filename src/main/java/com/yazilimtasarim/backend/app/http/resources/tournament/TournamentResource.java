package com.yazilimtasarim.backend.app.http.resources.tournament;

import com.yazilimtasarim.backend.app.models.tournament.Pairing;
import com.yazilimtasarim.backend.app.models.tournament.Tournament;
import com.yazilimtasarim.backend.app.models.tournament.TournamentStatus;
import java.time.LocalDate;
import java.util.Set;

public record TournamentResource(Long id, Long organizatorId, String ad, String tempo,
        Pairing eslestirmeTuru, Integer turSayisi, Integer minElo, Integer maxElo,
        TournamentStatus durum, Long basHakemId, Set<Long> masaHakemiIdleri,
        LocalDate baslangicTarihi) {
    public static TournamentResource from(Tournament t) {
        return new TournamentResource(t.getId(), t.getOrganizerId(), t.getName(), t.getTempo(),
                t.getPairing(), t.getRoundCount(), t.getMinElo(), t.getMaxElo(),
                t.getStatus(), t.getChiefId(), t.getArbiterIds(), t.getStartsOn());
    }
}
