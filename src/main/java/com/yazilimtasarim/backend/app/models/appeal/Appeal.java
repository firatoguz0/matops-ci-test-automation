package com.yazilimtasarim.backend.app.models.appeal;

public record Appeal(long id, long matchId, long submittedBy, String description, Status status,
                     String decision, Long decidedBy) {
    public enum Status { ACIK, BAS_HAKEMDE, COZULDU }
}
