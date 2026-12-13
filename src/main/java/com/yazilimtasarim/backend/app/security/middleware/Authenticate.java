package com.yazilimtasarim.backend.app.security.middleware;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.models.auth.User;
import com.yazilimtasarim.backend.app.services.auth.TokenService;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.*;

@Component
public class Authenticate implements HandlerFilterFunction<ServerResponse, ServerResponse> {
    private static final String USER = "matops.user";
    private final TokenService tokens;

    public Authenticate(TokenService tokens) {
        this.tokens = tokens;
    }

    @Override
    public ServerResponse filter(ServerRequest request, HandlerFunction<ServerResponse> next) throws Exception {
        var user = tokens.authenticate(request.headers().firstHeader(HttpHeaders.AUTHORIZATION));
        request.attributes().put(USER, user);
        return next.handle(request);
    }

    public static User user(ServerRequest request) {
        return (User) request.attribute(USER).orElseThrow(ApiException::forbidden);
    }
}
