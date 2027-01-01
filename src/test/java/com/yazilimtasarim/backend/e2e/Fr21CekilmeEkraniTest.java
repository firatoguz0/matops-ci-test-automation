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
@Tag("FR-21")
@DisplayName("FR-21 Çekilme ekranı")
class Fr21CekilmeEkraniTest extends TarayiciTesti {
    private final String ad = benzersiz("Kış Kupası");

    @Test
    @DisplayName("FR-21.1: Oyuncu onaylı başvurusunu geri çeker, yeniden başvurunca onay bekler")
    void basvuruGeriCekilir() {
        var ada = kayitliOyuncu("Ada", 1800);
        HazirTurnuva.kurulum(api).ad(ad).oyuncu(hesap(ada)).kur();
        var turnuva = GirisSayfasi.ac(tarayici, adres).girisYap(ada).turnuvayaGir(ad);
        assertThat(turnuva.basvuruDurumu()).isEqualTo("Onaylandı");

        turnuva.basvuruyuGeriCek();
        turnuva.basvur();

        assertThat(turnuva.basvuruDurumu()).isEqualTo("Onay bekliyor");
    }

    @Test
    @DisplayName("FR-21.3: Oyuncu önce vazgeçer, sonra çekilir; rakibi kazanır, adının yanında Çekildi yazar")
    void oyuncuCekilir() {
        var cem = kayitliOyuncu("Cem", 1600);
        HazirTurnuva.kurulum(api).ad(ad).oyuncu("Ada", 1800).oyuncu("Bora", 1700).oyuncu(hesap(cem))
                .oyuncu("Deniz", 1500).baslat();
        var turnuva = GirisSayfasi.ac(tarayici, adres).girisYap(cem).turnuvayaGir(ad);

        assertThat(turnuva.cekilmektenVazgec()).contains("rakibiniz kazanır", "geri alınamaz");
        assertThat(turnuva.sonuc("Cem")).isEqualTo("Bekleniyor");
        turnuva.cekil();

        assertThat(turnuva.puan("Ada")).isEqualTo("1");
        assertThat(turnuva.sonuc("Cem")).isNotEqualTo("Bekleniyor");
        assertThat(turnuva.siralama()).containsExactly("1. Ada", "2. Bora", "3. Cem Siz Çekildi", "4. Deniz");
    }

    @Test
    @DisplayName("FR-21.7, FR-21.6: Baş hakem gelmeyen oyuncuyu çeker, tek oyuncu kalınca turnuvayı bitirir")
    void basHakemCekerVeBitirir() {
        var basHakem = kayitli("Bilge", Role.BAS_HAKEM);
        HazirTurnuva.kurulum(api).ad(ad).basHakem(hesap(basHakem)).oyuncu("Ada", 1800).oyuncu("Bora", 1700).baslat();
        var bora = GirisSayfasi.ac(tarayici, adres).girisYap(basHakem).turnuvayaGir(ad).oyuncuyaGir("Bora");

        bora.turnuvadanCek();

        assertThat(bora.ad()).isEqualTo("Bora Çekildi");
        assertThat(bora.maclar().get(0)).contains("Ada", "Kaybetti");
        var turnuva = bora.turnuvayaDon();
        assertThat(turnuva.turDurumu()).contains("en az iki oyuncu", "bitirebilirsiniz");
        assertThat(turnuva.turBaslatmaVarMi()).isFalse();
        turnuva.bitir();
    }
}
