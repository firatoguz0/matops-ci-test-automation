package com.yazilimtasarim.backend.app.http.resources.tournament;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.app.models.auth.User;

/** Hakem seçme listesinin satırı. UserResource'tan ayrıdır, çünkü e-posta burada görünmemelidir. */
public record RefereeResource(Long id, String ad, Role rol) {
    public static RefereeResource from(User user) {
        return new RefereeResource(user.getId(), user.getName(), user.getRole());
    }
}
