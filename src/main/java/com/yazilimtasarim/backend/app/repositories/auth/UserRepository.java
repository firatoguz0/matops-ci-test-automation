package com.yazilimtasarim.backend.app.repositories.auth;

import com.yazilimtasarim.backend.app.models.auth.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}
