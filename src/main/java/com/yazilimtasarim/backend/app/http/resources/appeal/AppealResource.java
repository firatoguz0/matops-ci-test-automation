package com.yazilimtasarim.backend.app.http.resources.appeal;

import com.yazilimtasarim.backend.app.models.appeal.Appeal;

public record AppealResource(long id, long macId, long hakemId, String aciklama,
                             Appeal.Status durum, String karar, Long kararVerenId) {
    public static AppealResource from(Appeal a) {
        return new AppealResource(a.id(), a.matchId(), a.submittedBy(), a.description(),
                a.status(), a.decision(), a.decidedBy());
    }
}
