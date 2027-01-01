package com.yazilimtasarim.backend.routes;

import com.yazilimtasarim.backend.app.exceptions.Handler;
import com.yazilimtasarim.backend.app.http.controllers.appeal.AppealController;
import com.yazilimtasarim.backend.app.http.controllers.match.MatchController;
import com.yazilimtasarim.backend.app.http.controllers.auth.AuthController;
import com.yazilimtasarim.backend.app.http.controllers.player.PlayerController;
import com.yazilimtasarim.backend.app.http.controllers.registration.RegistrationController;
import com.yazilimtasarim.backend.app.http.controllers.tournament.TournamentController;
import com.yazilimtasarim.backend.app.security.middleware.Authenticate;
import com.yazilimtasarim.backend.app.services.live.TournamentSocket;
import com.yazilimtasarim.backend.app.http.controllers.report.ReportController;
import com.yazilimtasarim.backend.app.http.controllers.developer.DeveloperController;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.web.socket.config.annotation.*;
import org.springframework.context.annotation.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.*;
import org.springframework.web.servlet.function.*;
import java.util.*;
import static org.springframework.web.servlet.function.RouterFunctions.route;
import static org.springframework.web.servlet.function.RequestPredicates.path;
import static org.springframework.web.servlet.function.ServerResponse.ok;

@Configuration
public class ApiRoutes {
    @Configuration
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    @EnableWebSocket
    static class LiveRoutes implements WebSocketConfigurer {
        private final TournamentSocket socket;

        LiveRoutes(TournamentSocket socket) { this.socket = socket; }

        @Override
        public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
            registry.addHandler(socket, "/ws");
        }
    }

    @Bean
    RouterFunction<ServerResponse> routes(AuthController auth, TournamentController tournaments,
                                          RegistrationController registrations, MatchController matches,
                                          AppealController appeals, ReportController reports, PlayerController players,
                                          Authenticate authenticate,
                                          ObjectProvider<DeveloperController> developer,
                                          @Value("${matops.surum:yerel}") String version) {
        var secured = route()
                .GET("/api/ben", auth::profile)
                .PUT("/api/ben", auth::update)
                .GET("/api/ben/turnuvalar", tournaments::own)
                .PUT("/api/ben/sifre", auth::changePassword)
                .POST("/api/cikis", auth::logout)

                .GET("/api/oyuncular/{id}/istatistik", players::stats)
                .GET("/api/hakemler", tournaments::referees)
                .GET("/api/turnuvalar", tournaments::index)
                .POST("/api/turnuvalar", tournaments::store)
                .GET("/api/turnuvalar/{id}", tournaments::show)
                .PUT("/api/turnuvalar/{id}", tournaments::update)
                .DELETE("/api/turnuvalar/{id}", tournaments::destroy)
                .GET("/api/turnuvalar/{id}/hakemler", tournaments::assigned)
                .POST("/api/turnuvalar/{id}/hakemler", tournaments::assign)
                .PUT("/api/turnuvalar/{id}/hakemler/{hakemId}", tournaments::replace)
                .DELETE("/api/turnuvalar/{id}/hakemler/{hakemId}", tournaments::unassign)

                .POST("/api/turnuvalar/{id}/kayitlar", registrations::store)
                .GET("/api/turnuvalar/{id}/kayitlar", registrations::index)
                .GET("/api/turnuvalar/{id}/kayitlar/ben", registrations::mine)
                .DELETE("/api/turnuvalar/{id}/kayitlar/ben", registrations::withdraw)
                .PATCH("/api/kayitlar/{id}", registrations::approve)

                .POST("/api/turnuvalar/{id}/turlar", matches::start)
                .GET("/api/turnuvalar/{id}/durum", matches::standings)
                .GET("/api/turnuvalar/{id}/maclar", matches::index)
                .POST("/api/turnuvalar/{id}/cekil", matches::withdraw)
                .POST("/api/turnuvalar/{id}/oyuncular/{oyuncuId}/cekil", matches::withdrawPlayer)
                .POST("/api/turnuvalar/{id}/bitir", matches::finish)
                .GET("/api/turnuvalar/{id}/rapor", reports::show)
                .PUT("/api/maclar/{id}/sonuc", matches::score)
                .POST("/api/maclar/{id}/geri-al", matches::undo)
                .PATCH("/api/maclar/{id}/sonuc", matches::correct)
                .GET("/api/maclar/{id}/gecmis", matches::history)

                .POST("/api/maclar/{id}/itirazlar", appeals::store)
                .GET("/api/maclar/{id}/itirazlar", appeals::index)
                .GET("/api/turnuvalar/{id}/itirazlar", appeals::tournament)
                .GET("/api/turnuvalar/{id}/itirazlar/ben", appeals::mine)
                .POST("/api/itirazlar/{id}/ilet", appeals::forward)
                .PUT("/api/itirazlar/{id}/karar", appeals::decide)
                .filter(authenticate)
                .build();

        RouterFunction<ServerResponse> local = r -> Optional.empty();
        if (developer.getIfAvailable() != null) {
            var controller = developer.getObject();
            local = route().GET("/api/dev/hesaplar", controller::accounts)
                    .POST("/api/dev/giris", controller::login).build();
        }
        var api = route()
                .GET("/", r -> home())
                .GET("/api-test", r -> ok().contentType(MediaType.TEXT_HTML)
                        .body(new ClassPathResource("api-test.html")))
                .GET("/api/durum", r -> ok().body(Map.of("durum", "AKTIF", "proje", "MatOps", "surum", version)))
                .POST("/api/kayit", auth::register)
                .POST("/api/giris", auth::login)
                .add(local).add(secured).build();

        return route().add(api)
                .route(path("/api/**"), r -> unmatched(api, r))
                .filter(new Handler())
                .build();
    }

    /** Pakette arayüz varsa onu, yoksa API sayfasını açar. Saklanmaz, yeni sürüm hemen görünür. */
    private ServerResponse home() {
        var page = new ClassPathResource("static/index.html");
        if (!page.exists()) return ServerResponse.temporaryRedirect(java.net.URI.create("/api-test")).build();
        return ok().contentType(MediaType.TEXT_HTML).cacheControl(CacheControl.noCache()).body(page);
    }

    private ServerResponse unmatched(RouterFunction<ServerResponse> api, ServerRequest request) {
        var allowed = new LinkedHashSet<HttpMethod>();
        for (var method : List.of(HttpMethod.GET, HttpMethod.POST, HttpMethod.PUT, HttpMethod.PATCH, HttpMethod.DELETE)) {
            if (api.route(ServerRequest.from(request).method(method).build()).isPresent()) allowed.add(method);
        }
        if (allowed.isEmpty()) return Handler.error(HttpStatus.NOT_FOUND, "API yolu bulunamadı.");
        return ServerResponse.status(HttpStatus.METHOD_NOT_ALLOWED).allow(allowed)
                .body(Map.of("status", 405, "message", "HTTP yöntemi desteklenmiyor.", "errors", Map.of()));
    }
}
