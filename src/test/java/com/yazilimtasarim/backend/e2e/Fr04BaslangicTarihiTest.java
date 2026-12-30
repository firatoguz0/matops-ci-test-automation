package com.yazilimtasarim.backend.e2e;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.app.models.tournament.Tournament;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import com.yazilimtasarim.backend.destek.TarayiciTesti;
import com.yazilimtasarim.backend.e2e.sayfalar.GirisSayfasi;
import com.yazilimtasarim.backend.e2e.sayfalar.TurnuvalarSayfasi;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("e2e")
@Tag("FR-04")
@Tag("FR-10")
@DisplayName("FR-04 Başlangıç tarihi ekranları")
class Fr04BaslangicTarihiTest extends TarayiciTesti {
    private final LocalDate gelecekHafta = Tournament.today().plusDays(7);
    private final String yazisi = gelecekHafta.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("tr")));

    @Test
    @DisplayName("FR-04.8: Organizatörün seçtiği tarih turnuva sayfasında ve listede yazar")
    void secilenTarihGorunur() {
        var oya = kayitli("Oya", Role.ORGANIZATOR);
        String ad = benzersiz("Bahar Kupası");

        var turnuva = GirisSayfasi.ac(tarayici, adres).girisYap(oya).yeniTurnuva()
                .hollanda(ad, "15+10", 3).tarih(gelecekHafta).kaydet();

        assertThat(turnuva.tarih()).isEqualTo(yazisi);
        tarayici.get(adres + "/#/");
        assertThat(new TurnuvalarSayfasi(tarayici).acilmasiniBekle().tarih(ad)).isEqualTo(yazisi);
    }

    @Test
    @DisplayName("FR-10.11: Baş hakem, günü gelmeyen turnuvada turu başlatamaz ve hangi gün başlayacağını görür")
    void gunuGelmeyenTurnuvaBaslatilamaz() {
        var baran = kayitli("Baran", Role.BAS_HAKEM);
        String ad = benzersiz("Bahar Kupası");
        HazirTurnuva.kurulum(api).ad(ad).basHakem(hesap(baran)).tarih(gelecekHafta)
                .oyuncu("Ada", 1600).oyuncu("Bora", 1500).kur();

        var turnuva = GirisSayfasi.ac(tarayici, adres).girisYap(baran).turnuvayaGir(ad);

        assertThat(turnuva.baslamaGunu()).contains(yazisi);
        assertThat(turnuva.turBaslatilabilirMi()).isFalse();
    }
}
