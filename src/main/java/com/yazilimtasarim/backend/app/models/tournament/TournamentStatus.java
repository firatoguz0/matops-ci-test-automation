package com.yazilimtasarim.backend.app.models.tournament;

import com.yazilimtasarim.backend.app.exceptions.ApiException;

public enum TournamentStatus {
    TASLAK {
        @Override public void requireDraft() {}
        @Override public TournamentStatus startRound() { return DEVAM; }
    },
    DEVAM {
        @Override public void requirePlay() {}
        @Override public TournamentStatus startRound() { return DEVAM; }
        @Override public TournamentStatus finish() { return BITTI; }
    },
    BITTI {
        @Override public TournamentStatus startRound() {
            throw ApiException.conflict("Biten turnuvaya tur eklenemez.");
        }
    };

    public void requireDraft() {
        throw ApiException.conflict("Bu işlem yalnızca taslak turnuvada yapılabilir.");
    }

    public void requirePlay() {
        throw ApiException.conflict("Bu işlem yalnızca devam eden turnuvada yapılabilir.");
    }

    public abstract TournamentStatus startRound();

    public TournamentStatus finish() {
        throw ApiException.conflict("Yalnız devam eden turnuva bitirilebilir.");
    }
}
