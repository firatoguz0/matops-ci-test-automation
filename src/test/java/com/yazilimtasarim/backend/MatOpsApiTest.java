package com.yazilimtasarim.backend;

import com.fasterxml.jackson.databind.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.util.*;
import java.util.concurrent.*;
import java.util.regex.Pattern;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MatOpsApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired JdbcTemplate sql;

    record Account(long id, String token) {}
    private Account owner, other, chief, arbiter, player;
    private final String password = UUID.randomUUID().toString();
    private static final String TOURNAMENT = """
            {"ad":"Kış Kupası","tempo":"15+10","turSayisi":4,"eslestirmeTuru":"HOLLANDA","minElo":1400,"maxElo":1800}
            """;

    private JsonNode call(String method, String path, Account actor, String body, int status) throws Exception {
        var req = request(HttpMethod.valueOf(method), "/api" + path);
        if (actor != null) req.header("Authorization", "Bearer " + actor.token());
        if (body != null) req.contentType(MediaType.APPLICATION_JSON).content(body);
        var res = mvc.perform(req).andReturn().getResponse();
        assertThat(res.getStatus()).as("%s %s", method, path).isEqualTo(status);
        JsonNode json = mapper.readTree(res.getContentAsByteArray());
        if (status >= 400) {
            assertThat(json.path("status").asInt()).isEqualTo(status);
            assertThat(json.path("message").asText()).isNotBlank();
            assertThat(json.path("errors").isObject()).isTrue();
        }
        return json;
    }

    private Account register(String role, Integer elo) throws Exception {
        return register(role, elo, "Deniz");
    }

    private Account register(String role, Integer elo, String name) throws Exception {
        String email = UUID.randomUUID() + "@example.org";
        var fields = new HashMap<String,Object>(Map.of("ad",name,"email",email,"sifre",password,"rol",role));
        if (elo != null) fields.put("elo", elo);
        String input = mapper.writeValueAsString(fields);
        var user = call("POST","/kayit",null,input,201);
        assertThat(user.has("passwordHash")).isFalse();
        var result = call("POST","/giris",null,mapper.writeValueAsString(Map.of("email",email,"sifre",password)),200);
        return new Account(user.get("id").asLong(), result.get("token").asText());
    }

    @BeforeAll
    void accounts() throws Exception {
        owner = register("ORGANIZATOR",null);
        other = register("ORGANIZATOR",null);
        player = register("OYUNCU",1400);
    }

    /** Bitmemiş turnuvadaki hakem başka turnuvaya atanamaz (FR-06.13), her test kendi hakemlerini kullanır. */
    @BeforeEach
    void referees() throws Exception {
        chief = register("BAS_HAKEM",null);
        arbiter = register("MASA_HAKEMI",null);
    }

    private String create() throws Exception {
        var t = call("POST","/turnuvalar",owner,TOURNAMENT,201);
        assertThat(t.get("durum").asText()).isEqualTo("TASLAK");
        return "/turnuvalar/" + t.get("id");
    }

    @Test
    void tokenRequiredAndRevocable() throws Exception {
        call("GET","/turnuvalar",null,null,401);
        call("GET","/ben",new Account(0,"invalid"),null,401);
        var user = register("OYUNCU",1500);
        var profile = call("GET","/ben",user,null,200);
        assertThat(profile.get("id").asLong()).isEqualTo(user.id());
        call("POST","/giris",null,"{\"email\":"+profile.get("email")+",\"sifre\":\"wrong\"}",401);
        call("POST","/cikis",user,null,204);
        call("GET","/ben",user,null,401);
    }

    @Test
    void onlyOwnerCanAssignAndApprove() throws Exception {
        String t = create();
        call("POST","/turnuvalar",player,TOURNAMENT,403);
        String ref = "{\"hakemId\":"+chief.id()+"}";
        call("POST",t+"/hakemler",other,ref,403);
        call("POST",t+"/hakemler",owner,"{\"hakemId\":"+player.id()+"}",422);
        call("POST",t+"/hakemler",owner,ref,200);
        call("POST",t+"/hakemler",owner,ref,409);
        call("POST",t+"/hakemler",owner,"{\"hakemId\":"+arbiter.id()+"}",200);
        var detail = call("GET",t,player,null,200);
        assertThat(detail.get("basHakemId").asLong()).isEqualTo(chief.id());
        assertThat(detail.get("masaHakemiIdleri").get(0).asLong()).isEqualTo(arbiter.id());
        call("POST",t+"/kayitlar",chief,null,403);
        var entry = call("POST",t+"/kayitlar",player,null,201);
        assertThat(entry.get("onaylandi").asBoolean()).isFalse();
        call("POST",t+"/kayitlar",player,null,409);
        call("GET",t+"/kayitlar",other,null,403);
        String approval = "/kayitlar/"+entry.get("id");
        String body = "{\"onaylandi\":true}";
        for (Account actor : List.of(player,chief,arbiter,other)) call("PATCH",approval,actor,body,403);
        call("PATCH",approval,owner,body,200);
        assertThat(call("GET",t+"/kayitlar",owner,null,200).get(0).get("onaylandi").asBoolean()).isTrue();
    }

    @Test
    void inclusiveEloAndRollback() throws Exception {
        String t = create();
        call("POST",t+"/kayitlar",register("OYUNCU",1399),null,422);
        call("POST",t+"/kayitlar",register("OYUNCU",1801),null,422);
        call("POST",t+"/kayitlar",register("OYUNCU",1800),null,201);
        call("PUT",t,owner,TOURNAMENT.replace("1800","1700"),409);
        assertThat(call("GET",t,owner,null,200).get("maxElo").asInt()).isEqualTo(1800);
        call("PUT",t,other,TOURNAMENT,403);
        call("PUT",t,owner,TOURNAMENT.replace("1400","1200"),200);
    }

    @Test
    void closedStatesRejectWrites() throws Exception {
        String t = create();
        var entry = call("POST",t+"/kayitlar",player,null,201);
        for (String state : List.of("DEVAM","BITTI")) {
            sql.update("update tournaments set status=? where id=?",state,entry.get("turnuvaId").asLong());
            call("POST",t+"/kayitlar",player,null,409);
            call("POST",t+"/hakemler",owner,"{\"hakemId\":"+chief.id()+"}",409);
            call("PATCH","/kayitlar/"+entry.get("id"),owner,"{\"onaylandi\":true}",409);
            call("PUT",t,owner,TOURNAMENT,409);
            assertThat(call("GET",t,player,null,200).get("durum").asText()).isEqualTo(state);
        }
    }

    @Test
    void malformedAndInvalidRequests() throws Exception {
        call("POST","/turnuvalar",owner,TOURNAMENT.replace("1400","2000"),422);
        call("POST","/turnuvalar",owner,"{",400);
        call("POST","/turnuvalar",owner,"{\"durum\":\"BITTI\"}",400);
        call("POST","/turnuvalar",owner,"{}",422);
        call("GET","/turnuvalar/x",owner,null,400);
        call("GET","/turnuvalar/9999",owner,null,404);
        call("GET","/bilinmeyen",null,null,404);
        call("DELETE","/turnuvalar",owner,null,405);
        call("POST","/giris",null,null,415);
        call("POST","/kayit",null,"{}",422);
    }

    @Test
    void testPage() throws Exception {
        String html = mvc.perform(request(HttpMethod.GET,"/api-test")).andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        String routes = Files.readString(Path.of("src/main/java/com/yazilimtasarim/backend/routes/ApiRoutes.java"));
        var expected = Pattern.compile("\\.(GET|POST|PUT|PATCH|DELETE)\\(\"(/api/[^\"]+)\"")
                .matcher(routes).results().filter(m -> !m.group(2).startsWith("/api/dev/"))
                .map(m -> m.group(1)+" "+m.group(2)).toList();
        var visible = Pattern.compile("(?m)^add\\('[^']+','[^']+','(GET|POST|PUT|PATCH|DELETE)','(/api/[^']+)'")
                .matcher(html).results().map(m -> m.group(1)+" "+m.group(2)).toList();
        assertThat(visible).isNotEmpty().containsExactlyInAnyOrderElementsOf(expected);
        assertThat(html).contains("'WS','/ws'", "İstek alanları", "Yanıt alanları", "Hesaba geç")
                .doesNotContain("localStorage", "sessionStorage");
        mvc.perform(request(HttpMethod.GET,"/config/matops-test.json")).andExpect(status().isNotFound());
        mvc.perform(request(HttpMethod.GET,"/api/dev/hesaplar")).andExpect(status().isNotFound());
        mvc.perform(request(HttpMethod.POST,"/api/dev/giris")).andExpect(status().isNotFound());
        mvc.perform(request(HttpMethod.GET,"/")).andExpect(status().isTemporaryRedirect())
                .andExpect(header().string("Location", "/api-test"));
    }

    private String setupTournament(String json, Account... players) throws Exception {
        String t = "/turnuvalar/" + call("POST","/turnuvalar",owner,json,201).get("id");
        for (var referee : List.of(chief,arbiter)) {
            call("POST",t+"/hakemler",owner,"{\"hakemId\":"+referee.id()+"}",200);
        }
        for (var p : players) {
            var entry = call("POST",t+"/kayitlar",p,null,201);
            call("PATCH","/kayitlar/"+entry.get("id"),owner,"{\"onaylandi\":true}",200);
        }
        return t;
    }

    private static final String WHITE = "{\"sonuc\":\"BEYAZ\"}";
    private static final String BLACK = "{\"sonuc\":\"SIYAH\"}";

    @Test
    void seedsScoresUndoCorrectionAndPermissions() throws Exception {
        var a = register("OYUNCU",1600,"Ada");
        var b = register("OYUNCU",1600,"Bora");
        var c = register("OYUNCU",1750,"Can");
        String t = setupTournament(TOURNAMENT,player,b,a,c);
        var pending = register("OYUNCU",1800);
        call("POST",t+"/kayitlar",pending,null,201);
        call("POST",t+"/turlar",owner,null,403);
        call("POST",t+"/turlar",register("BAS_HAKEM",null),null,403);
        var first = call("POST",t+"/turlar?turNo=1",chief,null,201);
        assertThat(first.get("durum").asText()).isEqualTo("DEVAM");
        var table = first.get("puanDurumu");
        assertThat(table.findValuesAsText("ad")).containsExactly("Can","Ada","Bora","Deniz");
        assertThat(table.findValuesAsText("baslangicSirasi")).containsExactly("1","2","3","4");
        call("GET",t+"/durum",pending,null,403);
        call("GET",t+"/maclar",other,null,403);
        call("PUT",t,owner,TOURNAMENT,409);
        call("POST",t+"/turlar",chief,null,409);
        String m = "/maclar/"+first.at("/maclar/0/id");
        String second = "/maclar/"+first.at("/maclar/1/id");
        for (var unauthorized : List.of(chief,player,register("MASA_HAKEMI",null))) {
            call("PUT",m+"/sonuc",unauthorized,WHITE,403);
        }
        call("PUT",m+"/sonuc",arbiter,WHITE,200);
        call("PUT",m+"/sonuc",arbiter,WHITE,200);
        call("PUT",m+"/sonuc",arbiter,BLACK,409);
        assertThat(call("GET",m+"/gecmis",chief,null,200)).hasSize(1);
        call("POST",m+"/geri-al?surum=1",arbiter,null,200);
        call("POST",m+"/geri-al",arbiter,null,409);
        assertThat(call("GET",t+"/durum",a,null,200).at("/puanDurumu/0/puan").asDouble()).isZero();
        call("PUT",m+"/sonuc",arbiter,WHITE,200);
        call("POST",m+"/geri-al?surum=1",arbiter,null,409);
        call("POST",t+"/turlar",chief,null,409);
        call("PUT",second+"/sonuc",arbiter,"{\"sonuc\":\"BERABERE\"}",200);
        call("POST",t+"/turlar?turNo=1",chief,null,409);
        var next = call("POST",t+"/turlar?turNo=2",chief,null,201);
        call("POST",m+"/geri-al",arbiter,null,409);
        String correction = "{\"sonuc\":\"SIYAH\",\"surum\":3}";
        call("PATCH",m+"/sonuc",arbiter,correction,403);
        call("PATCH",m+"/sonuc",chief,correction,200);
        call("PATCH",m+"/sonuc",chief,correction,409);
        var updated = call("GET",t+"/durum",player,null,200);
        assertThat(updated.get("maclar")).isEqualTo(next.get("maclar"));
        assertThat(updated.at("/puanDurumu/0/ad").asText()).isEqualTo("Bora");
        assertThat(updated.get("puanDurumu").findValuesAsText("puan")).containsExactly("1.0","0.5","0.5","0.0");
        var log = call("GET",m+"/gecmis",arbiter,null,200);
        assertThat(log.findValuesAsText("islem")).containsExactly("DUZELTME","GIRIS","GERI_AL","GIRIS");
        assertThat(log.at("/0/eskiSonuc").asText()).isEqualTo("BEYAZ");
        assertThat(log.at("/0/yeniSonuc").asText()).isEqualTo("SIYAH");
        assertThat(call("GET",t+"/maclar",owner,null,200)).hasSize(4);
    }

    @Test
    void roundRobinByeAndLimit() throws Exception {
        String t = setupTournament("{\"ad\":\"Lig\",\"tempo\":\"10+0\",\"eslestirmeTuru\":\"DONER\"}",
                player,register("OYUNCU",1550),register("OYUNCU",1600));
        var byes = new HashSet<Long>();
        for (int r=1; r<=3; r++) {
            var round = call("POST",t+"/turlar",chief,null,201);
            assertThat(round.get("turSayisi").asInt()).isEqualTo(3);
            for (var match : round.get("maclar")) {
                String url = "/maclar/"+match.get("id")+"/sonuc";
                if (match.get("siyahId").isNull()) {
                    assertThat(byes.add(match.get("beyazId").asLong())).isTrue();
                    call("PUT",url,arbiter,WHITE,409);
                } else call("PUT",url,arbiter,"{\"sonuc\":\"BERABERE\"}",200);
            }
        }
        assertThat(byes).hasSize(3);
        call("POST",t+"/turlar",chief,null,409);
        assertThat(call("GET",t+"/durum",player,null,200).get("puanDurumu").findValuesAsText("puan"))
                .containsExactly("2.0","2.0","2.0");
    }

    @Test
    void appealEscalationAndReadOnlyTournament() throws Exception {
        String t = setupTournament(TOURNAMENT,player,register("OYUNCU",1500));
        var round = call("POST",t+"/turlar",chief,null,201);
        String path = "/maclar/"+round.at("/maclar/0/id");
        String description = "{\"aciklama\":\"Saat durdu\"}";
        String decision = "{\"karar\":\"Saat değiştirildi\"}";
        call("POST",path+"/itirazlar",player,description,403);
        var appeal = call("POST",path+"/itirazlar",arbiter,description,201);
        call("POST",path+"/itirazlar",arbiter,description,409);
        String url = "/itirazlar/"+appeal.get("id");
        call("GET",path+"/itirazlar",player,null,403);
        call("POST",url+"/ilet",arbiter,null,200);
        call("PUT",url+"/karar",arbiter,decision,403);
        call("PUT",url+"/karar",chief,decision,200);
        call("PUT",url+"/karar",chief,decision,409);
        assertThat(call("GET",path+"/itirazlar",chief,null,200).at("/0/durum").asText()).isEqualTo("COZULDU");
        sql.update("UPDATE tournaments SET status='BITTI' WHERE id=?",round.get("turnuvaId").asLong());
        call("PUT",path+"/sonuc",arbiter,WHITE,409);
        call("POST",path+"/itirazlar",arbiter,description,409);
        call("GET",t+"/durum",player,null,200);
    }

    @Test
    void concurrentScoresOnlyCommitOnceAndImpossibleRoundRollsBack() throws Exception {
        String t = setupTournament(TOURNAMENT,player,register("OYUNCU",1500));
        var first = call("POST",t+"/turlar",chief,null,201);
        String path = "/maclar/"+first.at("/maclar/0/id");
        var pool = Executors.newFixedThreadPool(2);
        var start = new CyclicBarrier(2);
        try {
            var results = new ArrayList<Future<Integer>>();
            for (String body : List.of(WHITE,BLACK)) {
                results.add(pool.submit(() -> {
                    start.await(5,TimeUnit.SECONDS);
                    return mvc.perform(request(HttpMethod.PUT,"/api"+path+"/sonuc")
                            .header("Authorization","Bearer "+arbiter.token())
                            .contentType(MediaType.APPLICATION_JSON).content(body)).andReturn().getResponse().getStatus();
                }));
            }
            assertThat(List.of(results.get(0).get(10,TimeUnit.SECONDS),results.get(1).get(10,TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(200,409);
        } finally {
            pool.shutdownNow();
        }
        assertThat(call("GET",path+"/gecmis",chief,null,200)).hasSize(1);
        call("POST",t+"/turlar",chief,null,409);
        assertThat(call("GET",t+"/durum",player,null,200).get("turNo").asInt()).isEqualTo(1);
    }
}
