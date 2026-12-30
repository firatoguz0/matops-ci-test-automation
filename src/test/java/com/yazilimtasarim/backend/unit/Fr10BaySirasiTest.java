package com.yazilimtasarim.backend.unit;

import com.yazilimtasarim.backend.app.models.round.Seed;
import com.yazilimtasarim.backend.app.services.pairing.Board;
import com.yazilimtasarim.backend.app.services.pairing.DutchStrategy;
import com.yazilimtasarim.backend.app.services.pairing.History;
import com.yazilimtasarim.backend.app.services.pairing.PairingStrategy;
import com.yazilimtasarim.backend.app.services.pairing.RoundRobinStrategy;
import java.util.List;
import java.util.stream.LongStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("unit")
@Tag("FR-10")
@DisplayName("FR-10 BAY'ın sırası")
class Fr10BaySirasiTest {

    /** Masa numarası listedeki sıradır, bu yüzden BAY sonda olunca gerçek maçlar Masa 1'den başlar. */
    private List<Board> eslestir(PairingStrategy yontem, int oyuncuSayisi, int tur) {
        var oyuncular = LongStream.rangeClosed(1, oyuncuSayisi)
                .mapToObj(i -> new Seed(i, (int) i, "Oyuncu " + i, 2000)).toList();
        return yontem.pair(oyuncular, new History(List.of()), tur);
    }

    @Test
    @DisplayName("FR-10.10: Hollanda sisteminde BAY son sıradadır")
    void hollandadaBaySondadir() {
        assertThat(eslestir(new DutchStrategy(), 5, 1))
                .containsExactly(new Board(1, 3L), new Board(2, 4L), new Board(5, null));
    }

    @Test
    @DisplayName("FR-10.10: Döner sistemde BAY son sıradadır, eşleşmeler ve renkler fikstüre uyar")
    void donerSistemdeBaySondadir() {
        var yontem = new RoundRobinStrategy();
        assertThat(eslestir(yontem, 5, 1))
                .containsExactly(new Board(1, 4L), new Board(3, 2L), new Board(5, null));
        assertThat(eslestir(yontem, 5, 2))
                .containsExactly(new Board(5, 3L), new Board(2, 1L), new Board(4, null));
    }

    @ParameterizedTest(name = "{0} oyuncu")
    @ValueSource(ints = {3, 7, 11})
    @DisplayName("FR-10.10: Döner sistemin her turunda yalnız son sıra BAY'dır")
    void donerSisteminHerTurundaBaySondadir(int oyuncuSayisi) {
        for (int tur = 1; tur <= oyuncuSayisi; tur++) {
            var masalar = eslestir(new RoundRobinStrategy(), oyuncuSayisi, tur);
            assertThat(masalar.get(masalar.size() - 1).black()).as("%d. tur, son sıra", tur).isNull();
            assertThat(masalar.subList(0, masalar.size() - 1)).as("%d. tur, maçlar", tur)
                    .allMatch(masa -> masa.black() != null);
        }
    }
}
