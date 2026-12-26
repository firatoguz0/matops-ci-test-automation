package com.yazilimtasarim.backend.app.http.controllers.developer;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.http.requests.FormRequest;
import com.yazilimtasarim.backend.app.http.requests.developer.DeveloperLoginRequest;
import com.yazilimtasarim.backend.app.services.developer.DeveloperService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.*;
import java.net.InetAddress;
import java.util.Set;
import static org.springframework.web.servlet.function.ServerResponse.ok;

@Component
@Profile("local")
public class DeveloperController {
    private final DeveloperService service;
    private final FormRequest input;
    public DeveloperController(DeveloperService service, FormRequest input) {
        this.service = service;
        this.input = input;
    }

    private void local(ServerRequest r) {
        try {
            if (!InetAddress.getByName(r.servletRequest().getRemoteAddr()).isLoopbackAddress()
                    || !Set.of("localhost", "127.0.0.1", "[::1]", "::1").contains(r.uri().getHost()))
                throw ApiException.forbidden();
            String origin = r.headers().firstHeader("Origin");
            String expected = r.uri().getScheme() + "://" + r.uri().getRawAuthority();
            if (origin != null && !origin.equals(expected)) throw ApiException.forbidden();
            if ("cross-site".equals(r.headers().firstHeader("Sec-Fetch-Site")))
                throw ApiException.forbidden();
        } catch (java.net.UnknownHostException ex) {
            throw ApiException.forbidden();
        }
    }

    public ServerResponse accounts(ServerRequest r) {
        local(r);
        return ok().header("Cache-Control", "no-store").body(service.accounts());
    }

    public ServerResponse login(ServerRequest r) {
        local(r);
        var body = input.read(r, DeveloperLoginRequest.class);
        return ok().header("Cache-Control", "no-store").body(service.login(body.kullaniciId()));
    }
}
