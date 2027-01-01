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
@DisplayName("FR-06 Hakem seçenekleri")
class Fr06HakemMusaitlikTest extends TarayiciTesti {

    @Test
    @DisplayName("FR-06.12: Başka turnuvada görevli hakem seçeneklerde yoktur, müsait olan vardır")
    void mesgulHakemSeceneklerdeYoktur() {
        var oya = kayitli("Oya", Role.ORGANIZATOR);
        var mesgul = kayitli(benzersiz("Meşgul"), Role.MASA_HAKEMI);
        var musait = kayitli(benzersiz("Müsait"), Role.MASA_HAKEMI);
        HazirTurnuva.kurulum(api).masaHakemi(hesap(mesgul)).kur();
        String ad = benzersiz("Kış Kupası");
        turnuvaAc(oya, ad);

        var turnuva = GirisSayfasi.ac(tarayici, adres).girisYap(oya).turnuvayaGir(ad);

        assertThat(turnuva.masaHakemiSecenekleri(musait.ad()))
                .noneMatch(secenek -> secenek.contains(mesgul.ad()));
    }

    @Test
    @DisplayName("FR-06.14: Boşa çıkan hakem, liste yenilenince seçeneklere gelir ve atanır")
    void bosaCikanHakemYenileninceGorunur() {
        var oya = kayitli("Oya", Role.ORGANIZATOR);
        var mesgul = kayitli(benzersiz("Meşgul"), Role.MASA_HAKEMI);
        var digerTurnuva = HazirTurnuva.kurulum(api).masaHakemi(hesap(mesgul)).kur();
        String ad = benzersiz("Kış Kupası");
        turnuvaAc(oya, ad);
        var turnuva = GirisSayfasi.ac(tarayici, adres).girisYap(oya).turnuvayaGir(ad);

        api.basarili("DELETE", digerTurnuva.yol(), digerTurnuva.organizator(), null);
        turnuva.masaHakemleriniYenile();
        turnuva.masaHakemiAta(mesgul.ad());

        assertThat(turnuva.masaHakemi()).contains(mesgul.ad());
    }
}
