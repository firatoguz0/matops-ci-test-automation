package com.yazilimtasarim.backend.app.repositories.auth;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.app.models.auth.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    List<User> findByRoleIn(Collection<Role> roles);
}
