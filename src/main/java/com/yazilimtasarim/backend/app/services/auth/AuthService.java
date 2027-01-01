package com.yazilimtasarim.backend.app.services.auth;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.http.requests.auth.LoginRequest;
import com.yazilimtasarim.backend.app.http.requests.auth.PasswordRequest;
import com.yazilimtasarim.backend.app.http.requests.auth.ProfileRequest;
import com.yazilimtasarim.backend.app.http.requests.auth.RegisterRequest;
import com.yazilimtasarim.backend.app.http.resources.auth.LoginResource;
import com.yazilimtasarim.backend.app.http.resources.auth.UserResource;
import com.yazilimtasarim.backend.app.models.auth.User;
import com.yazilimtasarim.backend.app.repositories.auth.UserRepository;
import com.yazilimtasarim.backend.app.repositories.tournament.TournamentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;

@Service
public class AuthService {
    private final UserRepository users;
    private final TokenService tokens;
    private final TournamentRepository tournaments;
    private final Pbkdf2PasswordEncoder passwords = Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();

    public AuthService(UserRepository users, TokenService tokens, TournamentRepository tournaments) {
        this.users = users;
        this.tokens = tokens;
        this.tournaments = tournaments;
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

    /** Başlamış turnuvalar etkilenmez, oyuncuların adı ve Elo'su ilk turda ayrıca kaydedilir. */
    @Transactional
    public UserResource update(User actor, ProfileRequest input) {
        User user = users.findById(actor.getId()).orElseThrow(() -> ApiException.missing("Kullanıcı"));
        user.update(input.ad(), input.elo());
        // Yoksa oyuncu düşük Elo'yla başvurup sonra yükseltebilirdi (FR-19.2).
        if (input.elo() != null && tournaments.findDraftsOfPlayer(user.getId()).stream()
                .anyMatch(t -> !t.accepts(input.elo()))) {
            throw ApiException.conflict("Yeni Elo puanınız, başvurduğunuz bir turnuvanın aralığı dışında.");
        }
        return UserResource.from(user);
    }

    /** Eski şifre yanlışsa 422 döner. 401 oturumun bittiği anlamına gelir ve arayüz girişe dönerdi. */
    @Transactional
    public void changePassword(User actor, String header, PasswordRequest input) {
        User user = users.findById(actor.getId()).orElseThrow(() -> ApiException.missing("Kullanıcı"));
        if (!passwords.matches(input.eskiSifre(), user.getPasswordHash())) {
            throw ApiException.invalid("Eski şifreniz hatalı.");
        }
        user.changePassword(passwords.encode(input.yeniSifre()));
        tokens.revokeOthers(user, header);
    }
}
