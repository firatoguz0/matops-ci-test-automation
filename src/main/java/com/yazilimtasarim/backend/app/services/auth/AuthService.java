package com.yazilimtasarim.backend.app.services.auth;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.http.requests.auth.LoginRequest;
import com.yazilimtasarim.backend.app.http.requests.auth.RegisterRequest;
import com.yazilimtasarim.backend.app.http.resources.auth.LoginResource;
import com.yazilimtasarim.backend.app.http.resources.auth.UserResource;
import com.yazilimtasarim.backend.app.models.auth.User;
import com.yazilimtasarim.backend.app.repositories.auth.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Locale;

@Service
public class AuthService {
    private final UserRepository users;
    private final TokenService tokens;
    private final Pbkdf2PasswordEncoder passwords = Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();

    public AuthService(UserRepository users, TokenService tokens) {
        this.users = users;
        this.tokens = tokens;
    }

    public UserResource register(RegisterRequest input) {
        String email = input.email().toLowerCase(Locale.ROOT);
        if (users.findByEmail(email).isPresent()) throw ApiException.conflict("Bu e-posta zaten kayıtlı.");
        var user = new User(input.ad(), email, passwords.encode(input.sifre()), input.rol(), input.elo());
        return UserResource.from(users.save(user));
    }

    public LoginResource login(LoginRequest input) {
        User user = users.findByEmail(input.email().toLowerCase(Locale.ROOT))
                .filter(u -> passwords.matches(input.sifre(), u.getPasswordHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "E-posta veya şifre hatalı."));
        return tokens.issue(user);
    }
}
