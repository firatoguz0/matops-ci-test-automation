package com.yazilimtasarim.backend.e2e;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.app.models.tournament.TournamentStatus;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import com.yazilimtasarim.backend.destek.TarayiciTesti;
import com.yazilimtasarim.backend.e2e.sayfalar.GirisSayfasi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("e2e")
@Tag("FR-05")
@DisplayName("FR-05 Turnuva arama")
class Fr05TurnuvaAramaTest extends TarayiciTesti {
    /** İki turnuvanın da adında geçer. Arama bununla daraltılır, başka testlerin turnuvaları karışmaz. */
    private final String ek = benzersiz("").strip();
    private final String guz = "Güz Şenliği " + ek;
    private final String bahar = "Bahar Kupası " + ek;

    @Test
    @DisplayName("FR-05.4: Türkçe harf ve büyük harf kullanmadan arayınca da turnuva bulunur")
    void adiylaBulunur() {
        var oya = kayitli("Oya", Role.ORGANIZATOR);
        turnuvaAc(oya, guz);
        turnuvaAc(oya, bahar);
        var liste = GirisSayfasi.ac(tarayici, adres).girisYap(kayitliOyuncu("Ada"));

        liste.ara(ek);
        assertThat(liste.gorunenler()).containsExactlyInAnyOrder(guz, bahar);
        liste.ara("guz senligi " + ek);
        assertThat(liste.gorunenler()).containsExactly(guz);
        assertThat(liste.aramaSonucu()).isEqualTo("1 turnuva bulundu.");
    }

    @Test
    @DisplayName("FR-05.4: Arama, durum filtresiyle birlikte çalışır")
    void durumFiltresiyleBirlikteCalisir() {
        var oya = kayitli("Oya", Role.ORGANIZATOR);
        turnuvaAc(oya, guz);
        HazirTurnuva.kurulum(api).ad(bahar).oyuncu("Ada", 1600).oyuncu("Bora", 1500).baslat();
        var liste = GirisSayfasi.ac(tarayici, adres).girisYap(oya);

        liste.ara(ek);
        liste.durumaGoreGoster(TournamentStatus.DEVAM);

        assertThat(liste.gorunenler()).containsExactly(bahar);
    }

    @Test
    @DisplayName("FR-05.4: Aranan adda turnuva yoksa bunu söyler")
    void bulunamayincaSoyler() {
        var oya = kayitli("Oya", Role.ORGANIZATOR);
        turnuvaAc(oya, guz);
        var liste = GirisSayfasi.ac(tarayici, adres).girisYap(oya);

        liste.ara("Yaz Kupası " + ek);

        assertThat(liste.gorunenler()).isEmpty();
        assertThat(liste.aramaSonucu()).isEqualTo("Bu adla turnuva bulunamadı.");
    }
}
