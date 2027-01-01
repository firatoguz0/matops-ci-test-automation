package com.yazilimtasarim.backend.e2e;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.HazirTurnuva;
import com.yazilimtasarim.backend.destek.TarayiciTesti;
import com.yazilimtasarim.backend.e2e.sayfalar.GirisSayfasi;
import com.yazilimtasarim.backend.e2e.sayfalar.TurnuvaSayfasi;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WindowType;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("e2e")
@Tag("FR-17")
@DisplayName("FR-17 İtiraz ekranı")
class Fr17ItirazEkraniTest extends TarayiciTesti {
    private Kullanici masaHakemi, basHakem;
    private String ad;
    private HazirTurnuva hazir;

    @BeforeEach
    void ilkTurAcilir() {
        masaHakemi = kayitli("Mine", Role.MASA_HAKEMI);
        basHakem = kayitli("Baran", Role.BAS_HAKEM);
        ad = benzersiz("Kış Kupası");
        hazir = HazirTurnuva.kurulum(api).ad(ad).masaHakemi(hesap(masaHakemi)).basHakem(hesap(basHakem))
                .oyuncu("Ada", 1800).oyuncu("Bora", 1700).baslat();
    }

    @Test
    @DisplayName("FR-17.5: Masa hakemi itirazı baş hakeme iletir, baş hakemin kararı iki ekranda da yazar")
    void iletilenItirazaBasHakemKararVerir() {
        var masaEkrani = sayfayiAc(masaHakemi);
        String masaSekmesi = tarayici.getWindowHandle();
        masaEkrani.itirazAc("Ada", "Saat durdu");
        masaEkrani.itirazDurumuBekle("Saat durdu", "Açık");
        masaEkrani.itirazIlet("Saat durdu");
        masaEkrani.itirazDurumuBekle("Saat durdu", "Baş hakemde");
        assertThat(masaEkrani.itirazaKararVerilebilirMi()).isFalse();

        // Oturum sekmeye özeldir, baş hakem ikinci sekmede girer.
        tarayici.switchTo().newWindow(WindowType.TAB);
        var basEkrani = sayfayiAc(basHakem);
        basEkrani.itirazaKararVer("Saat durdu", "Saat değiştirildi");
        basEkrani.itirazDurumuBekle("Saat durdu", "Karar verildi");
        assertThat(basEkrani.itiraz("Saat durdu")).contains("Saat değiştirildi");

        tarayici.switchTo().window(masaSekmesi);
        masaEkrani.itirazDurumuBekle("Saat durdu", "Karar verildi");
        assertThat(masaEkrani.itiraz("Saat durdu")).contains("Saat değiştirildi");
        assertThat(masaEkrani.sonuc("Ada")).isEqualTo("Bekleniyor");
    }

    @Test
    @DisplayName("FR-16.2: İtiraz karar beklerken baş hakem turnuvayı bitiremez, karar verilince bitirebilir")
    void acikItirazBitirmeyiEngeller() {
        hazir.sonucGir("BEYAZ");
        var itiraz = api.basarili("POST", hazir.ilkMacYolu() + "/itirazlar", hazir.masaHakemi(), Map.of("aciklama", "Saat durdu"));
        var sayfa = sayfayiAc(basHakem);
        assertThat(sayfa.turDurumu()).contains("1 itiraz karar bekliyor");
        assertThat(sayfa.bitirilebilirMi()).isFalse();

        api.basarili("PUT", "/itirazlar/" + itiraz.get("id") + "/karar", hazir.masaHakemi(), Map.of("karar", "Sonuç geçerli"));
        sayfa.itirazDurumuBekle("Saat durdu", "Karar verildi");
        assertThat(sayfa.bitirilebilirMi()).isTrue();
    }

    @Test
    @DisplayName("FR-17.7: Oyuncu kendi maçındaki itirazı ve kararını görür, işlem yapamaz")
    void oyuncuKendiItiraziniGorur() {
        var can = kayitliOyuncu("Can", 1800);
        ad = benzersiz("Oyuncu Kupası");
        // İlk turda Can ile Nil, Derya ile Su oynar.
        hazir = HazirTurnuva.kurulum(api).ad(ad).oyuncu(hesap(can)).oyuncu("Derya", 1700).oyuncu("Nil", 1600)
                .oyuncu("Su", 1500).baslat();
        var sayfa = sayfayiAc(can);
        sayfa.puanBekle("Can", "0");
        assertThat(sayfa.itirazVarMi()).isFalse();

        for (var mac : hazir.maclar()) {
            boolean caninMaci = mac.get("beyazId").asLong() == hazir.oyuncular().get(0).id()
                    || mac.get("siyahId").asLong() == hazir.oyuncular().get(0).id();
            var itiraz = api.basarili("POST", "/maclar/" + mac.get("id") + "/itirazlar", hazir.masaHakemi(),
                    Map.of("aciklama", caninMaci ? "Saat durdu" : "Başka masanın itirazı"));
            if (caninMaci) {
                api.basarili("PUT", "/itirazlar/" + itiraz.get("id") + "/karar", hazir.masaHakemi(),
                        Map.of("karar", "Saat değiştirildi"));
            }
        }
        tarayici.navigate().refresh();

        sayfa.itirazDurumuBekle("Saat durdu", "Karar verildi");
        assertThat(sayfa.itirazlar()).singleElement().asString().contains("Can", "Saat değiştirildi");
        assertThat(sayfa.itirazaKararVerilebilirMi()).isFalse();
    }

    private TurnuvaSayfasi sayfayiAc(Kullanici kisi) {
        return GirisSayfasi.ac(tarayici, adres).girisYap(kisi).turnuvayaGir(ad);
    }
}
