package com.yazilimtasarim.backend.app.models.registration;

import com.yazilimtasarim.backend.app.models.auth.User;
import jakarta.persistence.*;

@Entity
@Table(name = "registrations")
public class Registration {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long tournamentId;
    @ManyToOne(optional = false)
    private User player;
    private boolean approved;

    protected Registration() {}

    public Registration(Long tournamentId, User player) {
        this.tournamentId = tournamentId;
        this.player = player;
    }

    public void approve() { approved = true; }
    public Long getId() { return id; }
    public Long getTournamentId() { return tournamentId; }
    public User getPlayer() { return player; }
    public boolean isApproved() { return approved; }
}
