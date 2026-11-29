package com.bridgelabz.fundoo_notes_backend.repository;

import com.bridgelabz.fundoo_notes_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Provides database operations for the User entity using Spring Data JPA.
 * Extends JpaRepository to support CRUD operations and defines custom methods such as finding users by email.
 */

// uc3: create user entity and user repository
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

}
