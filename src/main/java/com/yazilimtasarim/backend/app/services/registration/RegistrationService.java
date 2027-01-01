package com.yazilimtasarim.backend.app.services.registration;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.http.resources.registration.RegistrationResource;
import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.app.models.auth.User;
import com.yazilimtasarim.backend.app.models.registration.Registration;
import com.yazilimtasarim.backend.app.models.tournament.Tournament;
import com.yazilimtasarim.backend.app.repositories.registration.RegistrationRepository;
import com.yazilimtasarim.backend.app.repositories.tournament.TournamentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class RegistrationService {
    private final TournamentRepository tournaments;
    private final RegistrationRepository registrations;

    public RegistrationService(TournamentRepository tournaments, RegistrationRepository registrations) {
        this.tournaments = tournaments;
        this.registrations = registrations;
    }

    @Transactional(readOnly = true)
    public List<RegistrationResource> list(User actor, long tournamentId) {
        tournaments.findOrFail(tournamentId).requireOwner(actor);
        return registrations.findByTournamentIdOrderById(tournamentId).stream()
                .map(RegistrationResource::from).toList();
    }

    /** Oyuncunun kendi başvurusu. Oyuncu istekten değil oturumdan alınır, başkasının başvurusu görülemez. */
    @Transactional(readOnly = true)
    public RegistrationResource mine(User actor, long tournamentId) {
        actor.require(Role.OYUNCU);
        tournaments.findOrFail(tournamentId);
        return registrations.findByTournamentIdAndPlayerId(tournamentId, actor.getId())
                .map(RegistrationResource::from).orElseThrow(() -> ApiException.missing("Başvuru"));
    }

    public RegistrationResource apply(User actor, long tournamentId) {
        actor.require(Role.OYUNCU);
        Tournament tournament = tournaments.lockOrFail(tournamentId);
        tournament.requireDraft();
        if (!tournament.accepts(actor.getElo())) {
            throw ApiException.invalid("Elo puanınız turnuva aralığının dışında.");
        }
        if (registrations.existsByTournamentIdAndPlayerId(tournamentId, actor.getId())) {
            throw ApiException.conflict("Bu turnuvaya zaten başvurdunuz.");
        }
        return RegistrationResource.from(registrations.save(new Registration(tournamentId, actor)));
    }

    /** Başvuru silinir, oyuncu yeniden başvurabilir. Başlamış turnuvadan başvuru çekilmez, turnuvadan çekilinir. */
    public void withdraw(User actor, long tournamentId) {
        actor.require(Role.OYUNCU);
        Tournament tournament = tournaments.lockOrFail(tournamentId);
        Registration registration = registrations.findByTournamentIdAndPlayerId(tournamentId, actor.getId())
                .orElseThrow(() -> ApiException.missing("Başvuru"));
        tournament.requireDraft();
        registrations.delete(registration);
    }

    public RegistrationResource approve(User actor, long registrationId) {
        actor.require(Role.ORGANIZATOR);
        Registration registration = registrations.findById(registrationId)
                .orElseThrow(() -> ApiException.missing("Başvuru"));
        Tournament tournament = tournaments.lockOrFail(registration.getTournamentId());
        tournament.requireOwner(actor);
        tournament.requireDraft();
        registration.approve();
        return RegistrationResource.from(registration);
    }
}
