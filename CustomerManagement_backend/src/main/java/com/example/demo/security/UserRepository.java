package com.example.demo.security;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

// interface, not class
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}
