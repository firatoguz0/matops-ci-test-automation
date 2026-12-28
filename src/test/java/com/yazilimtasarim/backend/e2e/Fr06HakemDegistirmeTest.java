package com.yazilimtasarim.backend.e2e;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import com.yazilimtasarim.backend.destek.TarayiciTesti;
import com.yazilimtasarim.backend.e2e.sayfalar.GirisSayfasi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("e2e")
@Tag("FR-06")
@DisplayName("FR-06 Hakem çıkarma ve değiştirme ekranı")
class Fr06HakemDegistirmeTest extends TarayiciTesti {

    @Test
    @DisplayName("FR-06.5: Organizatör yanlış atadığı baş hakemi çıkarır ve yerine başkasını atar")
    void taslaktaCikarilir() {
        var oya = kayitli("Oya", Role.ORGANIZATOR);
        var yanlis = kayitli(benzersiz("Yanlış"), Role.BAS_HAKEM);
        var dogru = kayitli(benzersiz("Doğru"), Role.BAS_HAKEM);
        String ad = benzersiz("Kış Kupası");
        turnuvaAc(oya, ad);
        var turnuva = GirisSayfasi.ac(tarayici, adres).girisYap(oya).turnuvayaGir(ad);
        turnuva.basHakemAta(yanlis.ad());

        turnuva.basHakemiCikar(yanlis.ad());
        turnuva.basHakemAta(dogru.ad());

        assertThat(turnuva.basHakem()).contains(dogru.ad());
    }

    @Test
    @DisplayName("FR-06.6: Turnuva sürerken gelmeyen masa hakeminin yerine başkası geçer")
    void surerkenDegistirilir() {
        var oya = kayitli("Oya", Role.ORGANIZATOR);
        var gelmeyen = kayitli(benzersiz("Gelmeyen"), Role.MASA_HAKEMI);
        var yedek = kayitli(benzersiz("Yedek"), Role.MASA_HAKEMI);
        String ad = benzersiz("Kış Kupası");
        HazirTurnuva.kurulum(api).ad(ad).organizator(hesap(oya)).masaHakemi(hesap(gelmeyen))
                .oyuncu("Ada", 1600).oyuncu("Bora", 1500).baslat();
        var turnuva = GirisSayfasi.ac(tarayici, adres).girisYap(oya).turnuvayaGir(ad);
        assertThat(turnuva.masaHakemi()).contains(gelmeyen.ad());

        turnuva.masaHakeminiDegistir(gelmeyen.ad(), yedek.ad());

        assertThat(turnuva.masaHakemi()).contains(yedek.ad());
    }
}
