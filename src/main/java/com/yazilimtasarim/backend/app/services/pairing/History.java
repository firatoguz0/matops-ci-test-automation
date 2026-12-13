package com.yazilimtasarim.backend.app.services.pairing;

import com.yazilimtasarim.backend.app.models.match.Match;
import java.util.*;

// Puanlar yarım puan biriminde, renk dengesi beyaz sayısı eksi siyah sayısıdır.
public class History {
    private final Map<Long, Integer> scores = new HashMap<>();
    private final Map<Long, Integer> colors = new HashMap<>();
    private final Map<Long, Integer> last = new HashMap<>();
    private final Set<Long> byes = new HashSet<>();
    private final Map<Long, Set<Long>> opponents = new HashMap<>();

    public History(List<Match> matches) {
        for (Match m : matches) {
            long white = m.white();
            if (m.black() == null) {
                byes.add(white);
                scores.merge(white, 2, Integer::sum);
                continue;
            }
            long black = m.black();
            opponents.computeIfAbsent(white, k -> new HashSet<>()).add(black);
            opponents.computeIfAbsent(black, k -> new HashSet<>()).add(white);
            colors.merge(white, 1, Integer::sum);
            colors.merge(black, -1, Integer::sum);
            last.put(white, 1);
            last.put(black, -1);
            switch (m.outcome()) {
                case BEYAZ -> scores.merge(white, 2, Integer::sum);
                case SIYAH -> scores.merge(black, 2, Integer::sum);
                case BERABERE -> {
                    scores.merge(white, 1, Integer::sum);
                    scores.merge(black, 1, Integer::sum);
                }
                default -> { }
            }
        }
    }

    public boolean played(long a, long b) { return opponents.getOrDefault(a, Set.of()).contains(b); }
    public boolean hadBye(long player) { return byes.contains(player); }
    public int points(long player) { return scores.getOrDefault(player, 0); }

    private int whitePreference(long id) {
        return -2 * colors.getOrDefault(id, 0) - last.getOrDefault(id, 0);
    }

    Board orient(long a, long b) {
        return whitePreference(a) >= whitePreference(b) ? new Board(a, b) : new Board(b, a);
    }
}
