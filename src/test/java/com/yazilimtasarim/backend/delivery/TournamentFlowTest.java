package com.yazilimtasarim.backend.delivery;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = "server.address=127.0.0.1")
class TournamentFlowTest {
    @LocalServerPort int port;
    @Autowired ObjectMapper mapper;
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private record Account(long id, String token) {}

    private HttpResponse<byte[]> request(String method, String path, Account actor, Object body, int expected) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+"/api"+path))
                .timeout(Duration.ofSeconds(15));
        if (actor != null) builder.header("Authorization","Bearer "+actor.token());
        if (body != null) builder.header("Content-Type","application/json");
        var response = client.send(builder.method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofByteArray(mapper.writeValueAsBytes(body))).build(),
                HttpResponse.BodyHandlers.ofByteArray());
        assertThat(response.statusCode()).as("%s %s",method,path).isEqualTo(expected);
        if (expected >= 400) {
            var error = mapper.readTree(response.body());
            assertThat(error.path("status").asInt()).isEqualTo(expected);
            assertThat(error.path("message").asText()).isNotBlank();
            assertThat(error.path("errors").isObject()).isTrue();
        }
        return response;
    }

    private JsonNode api(String method, String path, Account actor, Object body, int expected) throws Exception {
        return mapper.readTree(request(method,path,actor,body,expected).body());
    }

    private Account signup(String name, String role, int elo) throws Exception {
        var login = Map.of("email",UUID.randomUUID()+"@example.test","sifre",UUID.randomUUID().toString());
        var fields = new HashMap<String,Object>(login);
        fields.put("ad",name);
        fields.put("rol",role);
        if (elo > 0) fields.put("elo",elo);
        var user = api("POST","/kayit",null,fields,201);
        var token = api("POST","/giris",null,login,200).get("token").asText();
        return new Account(user.get("id").asLong(),token);
    }

    private class Feed implements WebSocket.Listener, AutoCloseable {
        private final BlockingQueue<String> events = new LinkedBlockingQueue<>();
        private final StringBuilder buffer = new StringBuilder();
        private final WebSocket socket;

        Feed(Account actor, long id) throws Exception {
            socket = client.newWebSocketBuilder().buildAsync(URI.create("ws://127.0.0.1:"+port+"/ws"),this)
                    .get(5,TimeUnit.SECONDS);
            socket.sendText(mapper.writeValueAsString(Map.of("turnuvaId",id,"token",actor.token())),true).join();
        }

        @Override public CompletionStage<?> onText(WebSocket socket, CharSequence data, boolean last) {
            buffer.append(data);
            if (last) {
                events.add(buffer.toString());
                buffer.setLength(0);
            }
            socket.request(1);
            return null;
        }

        @Override public CompletionStage<?> onClose(WebSocket ws, int code, String reason) {
            events.add("{\"olay\":\"CLOSED_"+code+"\"}");
            return null;
        }

        JsonNode next(String type) throws Exception {
            String text = events.poll(5,TimeUnit.SECONDS);
            assertThat(text).as("WebSocket %s",type).isNotNull();
            var data = mapper.readTree(text);
            assertThat(data.path("olay").asText()).isEqualTo(type);
            return data;
        }

        @Override public void close() { socket.abort(); }
    }

    @Test
    void playThroughWithPrivateEventsAndReports() throws Exception {
        var org = signup("Kulüp","ORGANIZATOR",0);
        var chief = signup("Baş hakem","BAS_HAKEM",0);
        var arbiter = signup("Masa","MASA_HAKEMI",0);
        var a = signup("Çağrı Öztürk","OYUNCU",1850);
        var b = signup("İpek Şen","OYUNCU",1600);
        var outsider = signup("Başka hakem","BAS_HAKEM",0);
        var setup = Map.of("ad","İzmir Kış Kupası","tempo","15+10","eslestirmeTuru","HOLLANDA","turSayisi",1);
        long id = api("POST","/turnuvalar",org,setup,201).get("id").asLong();
        String t = "/turnuvalar/"+id;
        for (var ref : List.of(chief,arbiter)) api("POST",t+"/hakemler",org,Map.of("hakemId",ref.id()),200);
        for (var p : List.of(a,b)) {
            var entry = api("POST",t+"/kayitlar",p,null,201);
            api("PATCH","/kayitlar/"+entry.get("id"),org,Map.of("onaylandi",true),200);
        }
        api("POST",t+"/bitir",chief,null,409);
        try (var judges = new Feed(chief,id); var denied = new Feed(outsider,id)) {
            denied.next("CLOSED_1008");
            judges.next("ABONE");
            var round = api("POST",t+"/turlar?turNo=1",chief,null,201);
            judges.next("TUR_BASLADI");
            String m = "/maclar/"+round.at("/maclar/0/id");
            api("POST",t+"/bitir",chief,null,409);
            api("GET",t+"/rapor",org,null,409);
            var score = Map.of("sonuc","BEYAZ","surum",0);
            var appeal = Map.of("aciklama","Saat itirazı");
            try (var player = new Feed(a,id); var revoked = new Feed(b,id)) {
                player.next("ABONE");
                revoked.next("ABONE");
                request("POST","/cikis",b,null,204);
                api("PUT",m+"/sonuc",arbiter,score,200);
                judges.next("SONUC_GIRILDI");
                revoked.next("CLOSED_1008");
                var live = player.next("SONUC_GIRILDI").get("durum");
                assertThat(live).isEqualTo(api("GET",t+"/durum",a,null,200));
                assertThat(live.at("/puanDurumu/0/puan").asDouble()).isEqualTo(1);
                var dispute = api("POST",m+"/itirazlar",arbiter,appeal,201);
                String url = "/itirazlar/"+dispute.get("id");
                assertThat(judges.next("ITIRAZ_ACILDI").get("itiraz")).isEqualTo(dispute);
                api("POST",url+"/ilet",arbiter,null,200);
                judges.next("ITIRAZ_ILETILDI");
                api("POST",t+"/bitir",chief,null,409);
                api("PUT",url+"/karar",chief,Map.of("karar","Sonuç geçerli"),200);
                judges.next("ITIRAZ_COZULDU");
                api("POST",t+"/bitir",org,null,403);
                api("POST",t+"/bitir",outsider,null,403);
                var result = api("POST",t+"/bitir",chief,null,200);
                assertThat(result.path("durum").asText()).isEqualTo("BITTI");
                // Oyuncunun bir sonraki mesajı özel itirazlardan hiçbiri olamaz.
                player.next("TURNUVA_BITTI");
                judges.next("TURNUVA_BITTI");
            }
            api("POST",t+"/turlar",chief,null,409);
            api("POST",t+"/bitir",chief,null,409);
            api("POST",m+"/geri-al",arbiter,null,409);
            api("PUT",m+"/sonuc",arbiter,score,409);
            api("PATCH",m+"/sonuc",chief,Map.of("sonuc","SIYAH","surum",1),409);
            api("POST",m+"/itirazlar",arbiter,appeal,409);
            api("PUT",t,org,setup,409);
            api("GET",t+"/rapor",chief,null,403);
            api("GET",t+"/rapor",a,null,403);
            api("GET",t+"/rapor?format=txt",org,null,422);
            for (String ext : List.of("pdf","csv")) {
                var file = request("GET",t+"/rapor?format="+ext,org,null,200);
                assertThat(file.headers().firstValue("Content-Disposition").orElseThrow()).contains("attachment","."+ext);
                assertThat(file.headers().firstValue("Content-Type").orElseThrow())
                        .startsWith(ext.equals("pdf") ? "application/pdf" : "text/csv");
                String content;
                if (ext.equals("pdf")) {
                    try (var pdf = Loader.loadPDF(file.body())) {
                        content = new PDFTextStripper().getText(pdf);
                    }
                } else content = new String(file.body(),StandardCharsets.UTF_8);
                assertThat(content).contains("İzmir Kış Kupası","Çağrı Öztürk","İpek Şen","Puan","Beyaz","1-0",ext.equals("pdf") ? "1.0" : "1,0");
            }
        }
    }
}
