package com.yazilimtasarim.backend.app.services.pairing;

import com.yazilimtasarim.backend.app.models.round.Seed;
import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.models.tournament.Pairing;
import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class DutchStrategy implements PairingStrategy {
    @Override
    public Pairing type() { return Pairing.HOLLANDA; }

    @Override
    public List<Board> pair(List<Seed> seeds, History history, int round) {
        var order = Comparator.comparingInt((Seed s) -> history.points(s.playerId())).reversed()
                .thenComparingInt(Seed::number);
        List<Long> ranked = seeds.stream().sorted(order).map(Seed::playerId).toList();
        Search search = new Search(history);
        if (ranked.size() % 2 == 0) {
            if (search.match(ranked)) return search.boards;
        } else {
            for (int i = ranked.size() - 1; i >= 0; i--) {
                var rest = new ArrayList<>(ranked);
                long bye = rest.remove(i);
                if (!history.hadBye(bye) && search.match(rest)) {
                    search.boards.add(new Board(bye, null));
                    return search.boards;
                }
            }
        }
        throw ApiException.conflict("Rakip veya BAY tekrarı olmadan eşleştirme yapılamıyor.");
    }

    private static final class Search {
        final History history;
        final List<Board> boards = new ArrayList<>();
        final Set<List<Long>> failed = new HashSet<>();
        int budget = 100_000;

        Search(History history) { this.history = history; }

        boolean match(List<Long> remaining) {
            if (remaining.isEmpty()) return true;
            if (failed.contains(remaining)) return false;
            if (--budget < 0) throw ApiException.conflict("Eşleştirme arama sınırına ulaşıldı. Tur açılmadı.");
            long first = remaining.get(0);
            // Tek kalan oyuncuyu sıradaki puan grubunun başına geçir.
            int groupScore = history.points(remaining.get(1));
            int end = 2;
            while (end < remaining.size() && history.points(remaining.get(end)) == groupScore) end++;
            int half = end / 2;
            // Önce alt yarı, sonra grup içi değişimler ve gerekirse alt puan grupları.
            for (int i = half; i < end; i++) if (tryPair(remaining, first, i)) return true;
            for (int i = half - 1; i >= 1; i--) if (tryPair(remaining, first, i)) return true;
            for (int i = end; i < remaining.size(); i++) if (tryPair(remaining, first, i)) return true;
            failed.add(remaining);
            return false;
        }

        boolean tryPair(List<Long> remaining, long first, int index) {
            long second = remaining.get(index);
            if (history.played(first, second)) return false;
            var rest = new ArrayList<>(remaining);
            rest.remove(index);
            rest.remove(0);
            boards.add(history.orient(first, second));
            if (match(rest)) return true;
            boards.remove(boards.size() - 1);
            return false;
        }
    }
}
