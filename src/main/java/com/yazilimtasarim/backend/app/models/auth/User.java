package com.yazilimtasarim.backend.app.models.auth;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "matops_users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String email;
    private String passwordHash;
    @Enumerated(EnumType.STRING) @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "user_role")
    private Role role;
    private Integer elo;

    protected User() {}

    public User(String name, String email, String passwordHash, Role role, Integer elo) {
        checkElo(role, elo);
        this.name = name.strip();
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.elo = elo;
    }

    private static void checkElo(Role role, Integer elo) {
        if ((role == Role.OYUNCU) != (elo != null)) {
            throw ApiException.invalid("Elo yalnızca oyuncular için zorunludur. Diğer roller için göndermeyin.");
        }
    }

    public void update(String name, Integer elo) {
        checkElo(role, elo);
        this.name = name.strip();
        this.elo = elo;
    }

    public void changePassword(String passwordHash) { this.passwordHash = passwordHash; }

    public void require(Role required) {
        if (role != required) throw ApiException.forbidden();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole() { return role; }
    public Integer getElo() { return elo; }
}
