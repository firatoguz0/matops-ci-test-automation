package com.yazilimtasarim.backend.e2e;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import com.yazilimtasarim.backend.destek.TarayiciTesti;
import com.yazilimtasarim.backend.e2e.sayfalar.GirisSayfasi;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("e2e")
@Tag("FR-14")
@DisplayName("FR-14 Puan durumu ekranı")
class Fr14PuanDurumuTest extends TarayiciTesti {

    @Test
    @DisplayName("FR-14.4: Aranan oyuncu turnuvadaki gerçek sırasıyla görünür")
    void arananOyuncuGercekSirasiylaGorunur() {
        var oya = kayitli("Oya", Role.ORGANIZATOR);
        String ad = benzersiz("Kış Kupası");
        HazirTurnuva.kurulum(api).ad(ad).organizator(hesap(oya)).oyuncu("Ada", 1800).oyuncu("Bora", 1700)
                .oyuncu("Işık", 1600).oyuncu("Mert", 1500).baslat();
        var turnuva = GirisSayfasi.ac(tarayici, adres).girisYap(oya).turnuvayaGir(ad);
        assertThat(turnuva.siralama()).containsExactly("1. Ada", "2. Bora", "3. Işık", "4. Mert");

        turnuva.oyuncuAra("isik");
        assertThat(turnuva.siralama()).containsExactly("3. Işık");
        assertThat(turnuva.aramaSonucu()).isEqualTo("1 oyuncu bulundu.");
        turnuva.oyuncuAra("Zeynep");
        assertThat(turnuva.aramaSonucu()).isEqualTo("Bu adla oyuncu bulunamadı.");
    }

    @Test
    @DisplayName("FR-14.5: Oyuncunun kendi satırında \"Siz\" yazar, diğerlerinde yazmaz")
    void oyuncuKendiSatiriniGorur() {
        var ada = kayitliOyuncu("Ada", 1600);
        String ad = benzersiz("Kış Kupası");
        var hazir = HazirTurnuva.kurulum(api).ad(ad).oyuncu("Bora", 1700).kur();
        var basvuru = api.basarili("POST", hazir.yol() + "/kayitlar", hesap(ada), null);
        api.basarili("PATCH", "/kayitlar/" + basvuru.get("id"), hazir.organizator(), Map.of("onaylandi", true));
        hazir.turBaslat();

        var turnuva = GirisSayfasi.ac(tarayici, adres).girisYap(ada).turnuvayaGir(ad);

        assertThat(turnuva.siralama()).containsExactly("1. Bora", "2. Ada Siz");
    }
}
