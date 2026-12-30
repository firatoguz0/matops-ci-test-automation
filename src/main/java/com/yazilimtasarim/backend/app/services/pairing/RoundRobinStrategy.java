package com.yazilimtasarim.backend.app.services.pairing;

import com.yazilimtasarim.backend.app.models.round.Seed;
import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.models.tournament.Pairing;
import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class RoundRobinStrategy implements PairingStrategy {
    @Override
    public Pairing type() { return Pairing.DONER; }

    @Override
    public List<Board> pair(List<Seed> seeds, History history, int round) {
        List<Long> ring = new ArrayList<>();
        for (Seed s : seeds) ring.add(s.playerId());
        // Tek sayıda oyuncu varsa sabit konum boş kalır.
        if (ring.size() % 2 == 1) ring.add(0, null);
        if (round < 1 || round >= ring.size()) throw ApiException.conflict("Döner fikstür tamamlandı.");
        Collections.rotate(ring.subList(1, ring.size()), round - 1);
        List<Board> boards = new ArrayList<>();
        for (int i = 0; i < ring.size() / 2; i++) {
            Long a = ring.get(i), b = ring.get(ring.size() - 1 - i);
            if (a == null) boards.add(new Board(b, null));
            else if ((i == 0 ? round : i) % 2 == 1) boards.add(new Board(a, b));
            else boards.add(new Board(b, a));
        }
        // Masa numarası listedeki sıradır. BAY sona alınır ki gerçek maçlar Masa 1'den başlasın.
        if (ring.get(0) == null) Collections.rotate(boards, -1);
        return boards;
    }
}
