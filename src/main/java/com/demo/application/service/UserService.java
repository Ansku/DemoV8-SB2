package com.demo.application.service;

import java.util.List;
import java.util.Optional;

import com.demo.application.data.User;

public interface UserService {

    /**
     * Finds a user by their unique username.
     *
     * @param username
     *            the username to search for
     * @return Optional containing the user if found, empty otherwise
     */
    public Optional<User> findByUsername(String username);

    public User updateUser(User user);

    /**
     * Encodes a raw password using the configured password encoder (BCrypt).
     * <p>
     * Callers should use this method to hash a plaintext password before
     * setting it on a {@link User} entity.
     *
     * @param rawPassword
     *            the plaintext password to encode
     * @return the encoded (hashed) password
     */
    public String encodePassword(String rawPassword);

    /**
     * Verifies a raw password against a user's stored (hashed) password.
     *
     * @param rawPassword
     *            the plaintext password to verify
     * @param user
     *            the user whose stored hash should be checked
     * @return {@code true} if the raw password matches the stored hash,
     *         {@code false} otherwise
     */
    public boolean verifyPassword(String rawPassword, User user);

    /**
     * Retrieves all users from the database.
     *
     * @return a list of all users
     */
    public List<User> getAllUsers();

    /**
     * Retrieves a user by their unique ID.
     *
     * @param userId
     *            the ID of the user to retrieve
     * @return the User with the given ID, or {@code null} if no such user
     *         exists
     */
    public User getUserById(Long userId);

    /**
     * Deletes the user with the specified ID from the database.
     *
     * @param userId
     *            the ID of the user to delete
     * @throws IllegalArgumentException
     *             if no user with the given ID exists
     */
    public void removeUser(Long userId);

}
