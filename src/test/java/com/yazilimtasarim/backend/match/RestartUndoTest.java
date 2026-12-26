package com.yazilimtasarim.backend.match;

import com.yazilimtasarim.backend.app.http.requests.match.ScoreRequest;
import com.yazilimtasarim.backend.app.models.match.*;
import com.yazilimtasarim.backend.app.repositories.auth.UserRepository;
import com.yazilimtasarim.backend.app.repositories.match.MatchRepository;
import com.yazilimtasarim.backend.app.services.tournament.TournamentFacade;
import com.yazilimtasarim.backend.BackendApplication;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
class RestartUndoTest {
    private ConfigurableApplicationContext open(String url) {
        return new SpringApplicationBuilder(BackendApplication.class).web(WebApplicationType.NONE)
                .run("--spring.datasource.url="+url, "--spring.main.banner-mode=off");
    }

    @Test
    void undoRehydratesFromCommittedHistoryInFreshApplication() {
        String url = "jdbc:h2:mem:"+UUID.randomUUID()+";MODE=MySQL;DB_CLOSE_DELAY=-1";
        try (var app = open(url)) {
            var db = app.getBean(JdbcTemplate.class);
            db.update("""
                    INSERT INTO matops_users(id,name,email,password_hash,user_role,elo) VALUES
                    (1,'Org','o@example.org','inactive','ORGANIZATOR',NULL),
                    (2,'Hakem','h@example.org','inactive','MASA_HAKEMI',NULL),
                    (3,'Ada','a@example.org','inactive','OYUNCU',1500),
                    (4,'Can','c@example.org','inactive','OYUNCU',1400)
                    """);
            db.update("""
                    INSERT INTO tournaments(id,organizer_id,name,tempo,round_count,pairing,status)
                    VALUES(1,1,'Kupa','10',1,'HOLLANDA','DEVAM')
                    """);
            db.update("INSERT INTO tournament_arbiters VALUES(1,2)");
            db.update("INSERT INTO registrations(tournament_id,player_id,approved) VALUES(1,3,true),(1,4,true)");
            db.update("INSERT INTO tournament_seeds VALUES(1,3,1,'Ada',1500),(1,4,2,'Can',1400)");
            db.update("INSERT INTO tournament_rounds(tournament_id,round_no) VALUES(1,1)");
            var matches = app.getBean(MatchRepository.class);
            matches.create(1,1,1,3,4L);
            var game = matches.find(1);
            var actor = app.getBean(UserRepository.class).findById(2L).orElseThrow();
            app.getBean(TournamentFacade.class).score(actor,game.id(),
                    new ScoreRequest(Outcome.BEYAZ,0));
        }
        try (var app = open(url)) {
            var actor = app.getBean(UserRepository.class).findById(2L).orElseThrow();
            var facade = app.getBean(TournamentFacade.class);
            assertThat(facade.undo(actor,1,1).sonuc()).isEqualTo(Outcome.OYNANMADI);
            assertThat(facade.history(actor,1)).hasSize(2);
        }
    }
}
