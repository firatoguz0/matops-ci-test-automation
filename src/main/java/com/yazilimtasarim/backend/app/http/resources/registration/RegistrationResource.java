package com.yazilimtasarim.backend.app.http.resources.registration;

import com.yazilimtasarim.backend.app.models.registration.Registration;

public record RegistrationResource(Long id, Long turnuvaId, Long oyuncuId, String ad, int elo, boolean onaylandi) {
    public static RegistrationResource from(Registration registration) {
        var player = registration.getPlayer();
        return new RegistrationResource(registration.getId(), registration.getTournamentId(),
                player.getId(), player.getName(), player.getElo(), registration.isApproved());
    }
}
