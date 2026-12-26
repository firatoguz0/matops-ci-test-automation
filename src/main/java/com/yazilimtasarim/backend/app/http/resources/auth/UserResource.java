package com.yazilimtasarim.backend.app.http.resources.auth;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.app.models.auth.User;

public record UserResource(Long id, String ad, String email, Role rol, Integer elo) {
    public static UserResource from(User user) {
        return new UserResource(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.getElo());
    }
}
