package com.demo.application.service;

import java.util.Collection;

import com.demo.application.data.Message;

/**
 * Service interface for retrieving and updating messages.
 */
public interface MessageService {

    /**
     * Saves a new message to the database from a raw text string.
     * <p>
     * Creates a new {@link Message} entity with the given text and the current
     * timestamp, then persists it.
     *
     * @param message
     *            the message text, must not be {@code null}
     * @return the newly saved message
     */
    Message updateMessage(String message);

    /**
     * Saves or updates the given message entity in the database.
     *
     * @param message
     *            the message entity to be saved, must not be {@code null}
     * @return the saved message
     */
    Message updateMessage(Message message);

    /**
     * Retrieves the most recent message from the database.
     *
     * @return the last {@link Message} ordered by date descending, or
     *         {@code null} if no messages exist
     */
    Message getLastMessage();

    /**
     * Retrieves all messages from the database.
     *
     * @return an unmodifiable collection of all messages
     */
    Collection<Message> getMessages();
}
