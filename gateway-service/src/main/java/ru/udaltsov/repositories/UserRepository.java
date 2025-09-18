package ru.udaltsov.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.udaltsov.entities.gateway.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}
