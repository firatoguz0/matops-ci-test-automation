package com.yazilimtasarim.backend.developer;

import com.fasterxml.jackson.databind.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.*;
import org.springframework.test.web.servlet.MockMvc;
import java.nio.file.*;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class DeveloperApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    private static final Path FILE = temp();
    private String password;
    private final List<JsonNode> users = new ArrayList<>();

    static Path temp() {
        try { return Files.createTempFile("matops-dev-test-", ".json"); }
        catch (java.io.IOException e) { throw new IllegalStateException(e); }
    }

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry r) {
        r.add("matops.dev.accounts-file", FILE::toString);
    }

    @BeforeEach
    void accounts() throws Exception {
        password = UUID.randomUUID().toString();
        for (var role : List.of("ORGANIZATOR", "BAS_HAKEM", "MASA_HAKEMI", "OYUNCU")) {
            var body = new HashMap<String,Object>(Map.of("ad","Yerel Test",
                    "email",UUID.randomUUID()+"@example.test","rol",role,"sifre",password));
            if (role.equals("OYUNCU")) body.put("elo",1600);
            String response=mvc.perform(post("/api/kayit").contentType("application/json")
                    .content(json.writeValueAsString(body))).andExpect(status().isCreated())
                    .andReturn().getResponse().getContentAsString();
            users.add(json.readTree(response));
        }
        Files.writeString(FILE,json.writeValueAsString(Map.of("hesaplar",users,
                "sifre",password,"turnuvalar",Map.of())));
    }

    @AfterAll
    static void cleanup() throws Exception { Files.deleteIfExists(FILE); }

    @Test
    void listsSeedAccountsAndAuthenticatesEachRoleWithNormalPermissions() throws Exception {
        String response=mvc.perform(get("/api/dev/hesaplar")).andExpect(status().isOk())
                .andExpect(header().string("Cache-Control","no-store"))
                .andReturn().getResponse().getContentAsString();
        assertThat(json.readTree(response).path("hesaplar")).hasSize(4);
        assertThat(response).doesNotContain(password,"passwordHash","sifre");
        for (JsonNode user : users) {
            var login=mvc.perform(post("/api/dev/giris").contentType("application/json")
                    .content("{\"kullaniciId\":"+user.path("id")+"}"))
                    .andExpect(status().isOk()).andReturn().getResponse();
            JsonNode data=json.readTree(login.getContentAsString());
            assertThat(data.path("kullanici").path("rol")).isEqualTo(user.path("rol"));
            String token=data.path("token").asText();
            mvc.perform(get("/api/ben").header("Authorization","Bearer "+token))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(user.path("id").asLong()));
            if (!user.path("rol").asText().equals("ORGANIZATOR")) {
                mvc.perform(post("/api/turnuvalar").header("Authorization","Bearer "+token)
                        .contentType("application/json").content("""
                        {"ad":"Yetki","tempo":"15+10","eslestirmeTuru":"HOLLANDA","turSayisi":2}
                        """)).andExpect(status().isForbidden());
            }
            mvc.perform(post("/api/cikis").header("Authorization","Bearer "+token))
                    .andExpect(status().isNoContent());
        }
    }

    @Test
    void rejectsRemoteAndCrossOriginAccessAndUnlistedAccounts() throws Exception {
        mvc.perform(get("/api/dev/hesaplar").with(r->{r.setRemoteAddr("192.0.2.1");return r;}))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/dev/hesaplar").header("Host","other.test"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/dev/giris").header("Origin","https://other.test")
                .contentType("application/json").content("{\"kullaniciId\":1}"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/dev/giris").header("Sec-Fetch-Site","cross-site")
                .contentType("application/json").content("{\"kullaniciId\":1}"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/dev/giris").contentType("application/json")
                .content("{\"kullaniciId\":9223372036854775807}")).andExpect(status().isForbidden());
        mvc.perform(post("/api/dev/giris").contentType("application/json")
                .content("{\"kullaniciId\":0}")).andExpect(status().isUnprocessableEntity());
    }
}
