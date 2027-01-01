package com.yazilimtasarim.backend.app.http.controllers.auth;

import com.yazilimtasarim.backend.app.http.requests.auth.LoginRequest;
import com.yazilimtasarim.backend.app.http.requests.auth.PasswordRequest;
import com.yazilimtasarim.backend.app.http.requests.auth.ProfileRequest;
import com.yazilimtasarim.backend.app.http.requests.auth.RegisterRequest;
import com.yazilimtasarim.backend.app.http.resources.auth.UserResource;
import com.yazilimtasarim.backend.app.http.requests.FormRequest;
import com.yazilimtasarim.backend.app.services.auth.AuthService;
import com.yazilimtasarim.backend.app.services.auth.TokenService;
import com.yazilimtasarim.backend.app.security.middleware.Authenticate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.*;
import static org.springframework.web.servlet.function.ServerResponse.*;

@Component
public class AuthController {
    private final AuthService auth;
    private final FormRequest input;
    private final TokenService tokens;

    public AuthController(AuthService auth, FormRequest input, TokenService tokens) {
        this.auth = auth;
        this.input = input;
        this.tokens = tokens;
    }

    public ServerResponse register(ServerRequest request) {
        return status(201).body(auth.register(input.read(request, RegisterRequest.class)));
    }

    public ServerResponse login(ServerRequest request) {
        return ok().header("Cache-Control", "no-store").body(auth.login(input.read(request, LoginRequest.class)));
    }

    public ServerResponse profile(ServerRequest request) {
        return ok().body(UserResource.from(Authenticate.user(request)));
    }

    public ServerResponse update(ServerRequest request) {
        return ok().body(auth.update(Authenticate.user(request), input.read(request, ProfileRequest.class)));
    }

    public ServerResponse changePassword(ServerRequest request) {
        auth.changePassword(Authenticate.user(request), request.headers().firstHeader("Authorization"),
                input.read(request, PasswordRequest.class));
        return noContent().build();
    }

    public ServerResponse logout(ServerRequest request) {
        tokens.revoke(request.headers().firstHeader("Authorization"));
        return noContent().build();
    }
}
