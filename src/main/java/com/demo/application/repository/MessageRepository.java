package com.demo.application.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demo.application.data.Message;

/**
 * Repository interface for {@link Message} entity. Spring Data JPA will provide
 * the implementation at runtime based on the method signatures defined here, as
 * well as basic CRUD operations.
 */
@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    /**
     * Returns all messages ordered by date descending (latest first).
     */
    public List<Message> findAllByOrderByDateStampDesc();

    /**
     * Returns the most recent message by date.
     */
    public Message findFirstByOrderByDateStampDesc();
}
