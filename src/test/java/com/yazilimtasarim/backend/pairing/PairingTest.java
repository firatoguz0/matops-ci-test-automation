package com.yazilimtasarim.backend.pairing;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.models.match.*;
import com.yazilimtasarim.backend.app.models.round.Seed;
import com.yazilimtasarim.backend.app.services.pairing.*;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.*;
import java.util.stream.IntStream;
import static org.assertj.core.api.Assertions.*;

@Tag("unit")
class PairingTest {
    private final PairingStrategy dutch = new DutchStrategy();

    private List<Seed> seeds(int n) {
        return IntStream.rangeClosed(1,n).mapToObj(i -> new Seed(i,i,"P"+i,2000-i)).toList();
    }

    @Test
    void dutchSplitsEightAndSwapsRepeatedOpponents() {
        var first = dutch.pair(seeds(8), new History(List.of()), 1);
        assertThat(first).containsExactly(new Board(1,5L), new Board(2,6L), new Board(3,7L), new Board(4,8L));
        var games = first.stream().map(b -> new Match(1,1,1,1,b.white(),b.black(),Outcome.BERABERE,1)).toList();
        var history = new History(games);
        for (Board b : dutch.pair(seeds(8),history,2)) {
            assertThat(history.played(b.white(),b.black())).isFalse();
            assertThat(b.white()).isGreaterThan(4);
            assertThat(b.black()).isLessThanOrEqualTo(4);
        }
    }

    @Test
    void oddScoreGroupFloatsIntoNextGroup() {
        var history = new History(List.of(
                new Match(1,1,1,1,1,4L,Outcome.BEYAZ,1),
                new Match(2,1,1,2,2,5L,Outcome.BEYAZ,1),
                new Match(3,1,1,3,3,6L,Outcome.BEYAZ,1)));
        var boards = dutch.pair(seeds(6),history,2);
        assertThat(boards).hasSize(4);
        assertThat(boards.stream().filter(b -> history.points(b.white()) != history.points(b.black())).count()).isOne();
        for (Board board : boards) assertThat(history.played(board.white(),board.black())).isFalse();
    }

    @Test
    void dutchByeRotatesAndExhaustionFails() {
        var games = new ArrayList<Match>();
        var byes = new HashSet<Long>();
        for (int r=1; r<=3; r++) {
            var previous = new History(games);
            var boards = dutch.pair(seeds(3),previous,r);
            assertThat(boards).hasSize(2);
            for (Board b : boards) {
                if (b.black() == null) assertThat(byes.add(b.white())).isTrue();
                else assertThat(previous.played(b.white(),b.black())).isFalse();
                games.add(new Match(1,1,r,1,b.white(),b.black(),b.black()==null ? Outcome.BAY : Outcome.BEYAZ,1));
            }
        }
        assertThat(byes).hasSize(3);
        assertThatThrownBy(() -> dutch.pair(seeds(3),new History(games),4)).isInstanceOf(ApiException.class);
        var exhausted = new History(List.of(new Match(1,1,1,1,1,2L,Outcome.SIYAH,1)));
        assertThatThrownBy(() -> dutch.pair(seeds(2),exhausted,2)).isInstanceOf(ApiException.class);
    }

    @ParameterizedTest
    @ValueSource(ints={2,3,4,5,8,11,16})
    void roundRobinIsCompleteAndColorBalanced(int n) {
        var strategy = new RoundRobinStrategy();
        var pairs = new HashSet<Set<Long>>();
        var byes = new HashSet<Long>();
        var balance = new HashMap<Long,Integer>();
        for (int r=1; r<= (n%2==0 ? n-1 : n); r++) {
            Set<Long> seen = new HashSet<>();
            for (Board board : strategy.pair(seeds(n), new History(List.of()),r)) {
                assertThat(seen.add(board.white())).isTrue();
                if (board.black() == null) {
                    assertThat(byes.add(board.white())).isTrue();
                } else {
                    assertThat(seen.add(board.black())).isTrue();
                    assertThat(pairs.add(Set.of(board.white(), board.black()))).isTrue();
                    balance.merge(board.white(),1,Integer::sum);
                    balance.merge(board.black(),-1,Integer::sum);
                }
            }
            assertThat(seen).hasSize(n);
        }
        assertThat(pairs).hasSize(n*(n-1)/2);
        assertThat(byes).hasSize(n%2==0 ? 0 : n);
        assertThat(balance.values()).allMatch(v -> Math.abs(v)<=1);
    }
}
