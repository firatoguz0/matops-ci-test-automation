package com.yazilimtasarim.backend.app.services.match;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.models.match.*;
import com.yazilimtasarim.backend.app.repositories.match.MatchRepository;

public record EnterScoreCommand(MatchRepository matches, Match match, long actor) implements ScoreCommand {
    @Override
    public void execute(Outcome outcome) {
        if (!outcome.playable()) throw ApiException.invalid("BEYAZ, SIYAH veya BERABERE seçin.");
        if (match.outcome() == outcome) return;
        if (match.outcome() != Outcome.OYNANMADI) throw ApiException.conflict("Önce mevcut sonucu geri alın.");
        matches.change(match, actor, "GIRIS", outcome);
    }

    @Override
    public void undo() {
        var latest = matches.history(match.id()).stream().findFirst()
                .orElseThrow(() -> ApiException.conflict("Geri alınacak sonuç yok."));
        if (!latest.action().equals("GIRIS") || latest.revision() != match.revision()
                || latest.after() != match.outcome()) {
            throw ApiException.conflict("Yalnızca son masa hakemi girişi geri alınabilir.");
        }
        matches.change(match, actor, "GERI_AL", latest.before());
    }
}
