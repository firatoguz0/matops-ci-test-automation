package com.yazilimtasarim.backend.app.http.controllers.registration;

import com.yazilimtasarim.backend.app.http.requests.FormRequest;
import com.yazilimtasarim.backend.app.http.requests.registration.ApproveRegistrationRequest;
import com.yazilimtasarim.backend.app.services.registration.RegistrationService;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import static com.yazilimtasarim.backend.app.http.requests.FormRequest.id;
import static com.yazilimtasarim.backend.app.security.middleware.Authenticate.user;
import static org.springframework.web.servlet.function.ServerResponse.*;

@Component
public class RegistrationController {
    private final RegistrationService registrations;
    private final FormRequest input;

    public RegistrationController(RegistrationService registrations, FormRequest input) {
        this.registrations = registrations;
        this.input = input;
    }

    public ServerResponse index(ServerRequest request) {
        return ok().body(registrations.list(user(request), id(request)));
    }

    public ServerResponse mine(ServerRequest request) {
        return ok().body(registrations.mine(user(request), id(request)));
    }

    public ServerResponse store(ServerRequest request) {
        return status(201).body(registrations.apply(user(request), id(request)));
    }

    public ServerResponse withdraw(ServerRequest request) {
        registrations.withdraw(user(request), id(request));
        return noContent().build();
    }

    public ServerResponse approve(ServerRequest request) {
        input.read(request, ApproveRegistrationRequest.class);
        return ok().body(registrations.approve(user(request), id(request)));
    }
}
