package com.demo.application.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demo.application.data.Draft;
import com.demo.application.data.User;

/**
 * Repository interface for {@link Draft} entity. Spring Data JPA will provide
 * the implementation at runtime based on the method signatures defined here, as
 * well as basic CRUD operations.
 */
@Repository
public interface DraftRepository extends JpaRepository<Draft, Long> {
    /**
     * Finds all drafts associated with the given user.
     *
     * @param user
     *            the user whose drafts to find
     * @return a list of drafts belonging to the specified user, never
     *         {@code null}
     */
    List<Draft> findByUser(User user);
}
