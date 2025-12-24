package com.webdev.connect.repository;

import com.webdev.connect.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    /**
     * Find a user by email address.
     * Commonly used for login/authentication.
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if a user already exists with the given email.
     * Useful for signup validation.
     */
    boolean existsByEmail(String email);
}