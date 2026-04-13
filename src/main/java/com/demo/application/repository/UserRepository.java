package com.demo.application.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demo.application.data.User;

/**
 * Repository interface for {@link User} entity. Spring Data JPA will provide
 * the implementation at runtime based on the method signatures defined here, as
 * well as basic CRUD operations.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    /**
     * Finds a user by their unique username. Should return at most one user if
     * uniqueness is enforced.
     *
     * @param username
     *            the username of the user
     * @return the user with the specified username, or null if not found
     */
    public User findByUsername(String username);
}
