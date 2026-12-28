package com.yazilimtasarim.backend.e2e;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.TarayiciTesti;
import com.yazilimtasarim.backend.e2e.sayfalar.GirisSayfasi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openqa.selenium.JavascriptExecutor;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("e2e")
@Tag("FR-05")
@DisplayName("FR-05 Turnuva listesi ve detayı")
class Fr05TurnuvaListesiTest extends TarayiciTesti {

    @ParameterizedTest(name = "FR-05.1: Turnuva yokken {0} kendi mesajını görür")
    @CsvSource({
            "ORGANIZATOR, Henüz turnuva yok. İlk turnuvayı siz oluşturun.",
            "OYUNCU, Henüz turnuva yok. Bir turnuva açılınca buradan başvurabilirsiniz.",
            "MASA_HAKEMI, Henüz turnuva yok. Atandığınız turnuvalar burada görünür."
    })
    void bosListeRoleGoreMesajVerir(Role rol, String mesaj) {
        var kisi = rol == Role.OYUNCU ? kayitliOyuncu("Ada") : kayitli("Ada", rol);
        var giris = GirisSayfasi.ac(tarayici, adres);
        listeyiBosGoster();

        var liste = giris.girisYap(kisi);

        assertThat(liste.bosListeMesaji()).isEqualTo(mesaj);
    }

    @Test
    @DisplayName("FR-05.3: Detay açıkken sayfa yenilenince aynı turnuva açılır")
    void yenileyinceAyniTurnuvaAcilir() {
        var oya = kayitli("Oya", Role.ORGANIZATOR);
        String ad = benzersiz("Kış Kupası");
        turnuvaAc(oya, ad);
        var turnuva = GirisSayfasi.ac(tarayici, adres).girisYap(oya).turnuvayaGir(ad);

        tarayici.navigate().refresh();

        assertThat(turnuva.acilmasiniBekle().ad()).isEqualTo(ad);
    }

    /**
     * Diğer testler turnuva açtığı için veritabanı boş kalmaz. Bu yüzden yalnız liste isteğinin yanıtı tarayıcıda
     * boş listeyle değiştirilir, giriş gibi diğer istekler sunucuya gider. Sayfa yenilenince etkisi biter.
     */
    private void listeyiBosGoster() {
        ((JavascriptExecutor) tarayici).executeScript("""
                const gercek = window.fetch;
                window.fetch = (adres, ayar) => adres === '/api/turnuvalar' && ayar.method === 'GET'
                    ? Promise.resolve(new Response('[]', { headers: { 'Content-Type': 'application/json' } }))
                    : gercek(adres, ayar);
                """);
    }
}
