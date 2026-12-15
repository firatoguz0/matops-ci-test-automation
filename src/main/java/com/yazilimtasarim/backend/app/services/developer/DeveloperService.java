package com.yazilimtasarim.backend.app.services.developer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.http.requests.auth.LoginRequest;
import com.yazilimtasarim.backend.app.http.resources.auth.LoginResource;
import com.yazilimtasarim.backend.app.http.resources.auth.UserResource;
import com.yazilimtasarim.backend.app.repositories.auth.UserRepository;
import com.yazilimtasarim.backend.app.services.auth.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import java.nio.file.Path;
import java.io.IOException;
import java.util.*;

@Service
@Profile("local")
public class DeveloperService {
    private final ObjectMapper json;
    private final UserRepository users;
    private final AuthService auth;
    private final Path file;

    public DeveloperService(ObjectMapper json, UserRepository users, AuthService auth,
                            @Value("${matops.dev.accounts-file:config/matops-test.json}") String file) {
        this.json = json;
        this.users = users;
        this.auth = auth;
        this.file = Path.of(file);
    }

    private JsonNode seed() {
        try {
            JsonNode data = json.readTree(file.toFile());
            if (!data.path("hesaplar").isArray() || !data.path("sifre").isTextual())
                throw ApiException.conflict("Yerel seed dosyası geçersiz.");
            return data;
        } catch (IOException e) {
            throw ApiException.conflict("Önce yerel seeder'ı çalıştırın.");
        }
    }

    private UserResource account(JsonNode seed, long id) {
        for (JsonNode row : seed.path("hesaplar")) {
            if (row.path("id").asLong() == id) {
                var user = users.findById(id).orElseThrow(ApiException::forbidden);
                if (!user.getEmail().equals(row.path("email").asText())
                        || !user.getRole().name().equals(row.path("rol").asText()))
                    throw ApiException.forbidden();
                return UserResource.from(user);
            }
        }
        throw ApiException.forbidden();
    }

    public Map<String, Object> accounts() {
        JsonNode data = seed();
        var accounts = new ArrayList<UserResource>();
        for (JsonNode row : data.path("hesaplar")) accounts.add(account(data, row.path("id").asLong()));
        var tournaments = new ArrayList<Map<String, Object>>();
        data.path("turnuvalar").fields().forEachRemaining(entry ->
                tournaments.add(Map.of("id", entry.getValue().path("id").asLong(), "sistem", entry.getKey())));
        return Map.of("hesaplar", accounts, "turnuvalar", tournaments);
    }

    public LoginResource login(long id) {
        JsonNode data = seed();
        var user = account(data, id);
        return auth.login(new LoginRequest(user.email(), data.path("sifre").asText()));
    }
}
