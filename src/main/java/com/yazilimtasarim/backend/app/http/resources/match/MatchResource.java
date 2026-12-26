package com.yazilimtasarim.backend.app.http.resources.match;

import com.yazilimtasarim.backend.app.models.match.*;

public record MatchResource(long id, long turnuvaId, int turNo, int masaNo, long beyazId,
                            Long siyahId, Outcome sonuc, int surum) {
    public static MatchResource from(Match m) {
        return new MatchResource(m.id(), m.tournamentId(), m.round(), m.board(),
                m.white(), m.black(), m.outcome(), m.revision());
    }
}
