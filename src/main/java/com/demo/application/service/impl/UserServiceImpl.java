package com.demo.application.service.impl;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.demo.application.data.User;
import com.demo.application.repository.UserRepository;
import com.demo.application.service.UserService;

/**
 * Implementation of {@link UserService} that uses a Spring Data JPA repository
 * for persistence and Spring Security's {@link PasswordEncoder} for password
 * hashing.
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Random random;
    private boolean slow = false;

    private static final Logger LOGGER = LoggerFactory
            .getLogger(UserServiceImpl.class);

    public UserServiceImpl(UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${backend.mode:}") String backendMode) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        random = new Random();
        if ("slow".equals(backendMode)) {
            slow = true;
        }
    }

    @Override
    @Transactional
    public User updateUser(User user) {
        Objects.requireNonNull(user, "User must not be null");
        Objects.requireNonNull(user.getUsername(), "Username must not be null");
        LOGGER.info("user_persisting: userId={}", user.getId());
        randomWait(2);
        User existingUser = userRepository.findByUsername(user.getUsername());
        if (existingUser != null && !existingUser.equals(user)) {
            throw new IllegalArgumentException(
                    "User with the same username already exists");
        }
        if (existingUser == null) {
            return userRepository.save(user);
        } else {
            existingUser.setUsername(user.getUsername());
            existingUser.setPasswd(user.getPasswd());
            existingUser.setRole(user.getRole());
            return userRepository.save(existingUser);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        Objects.requireNonNull(username, "Username must not be null");
        LOGGER.info("user_find_by_username");
        randomWait(1);
        User user = userRepository.findByUsername(username);
        Long userId = user != null ? user.getId() : null;
        LOGGER.info("user_find_by_username_result: userId={}", userId);
        return Optional.ofNullable(user);
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserById(Long userId) {
        Objects.requireNonNull(userId, "User ID must not be null");
        LOGGER.info("user_fetch_by_id: userId={}", userId);
        randomWait(1);
        return userRepository.findById(userId).orElse(null);
    }

    @Override
    @Transactional
    public void removeUser(Long userId) {
        Objects.requireNonNull(userId, "User ID must not be null");
        LOGGER.info("user_delete: userId={}", userId);
        randomWait(1);
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            throw new IllegalArgumentException(
                    "User to be deleted not found: " + userId);
        }
        userRepository.delete(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        LOGGER.info("users_fetch_all");
        randomWait(3);
        return userRepository.findAll();
    }

    /** {@inheritDoc} */
    @Override
    public String encodePassword(String rawPassword) {
        Objects.requireNonNull(rawPassword, "Raw password must not be null");
        return passwordEncoder.encode(rawPassword);
    }

    /** {@inheritDoc} */
    @Override
    public boolean verifyPassword(String rawPassword, User user) {
        Objects.requireNonNull(rawPassword, "Raw password must not be null");
        Objects.requireNonNull(user, "User must not be null");
        String storedHash = user.getPasswd();
        if (storedHash == null || storedHash.isEmpty()) {
            LOGGER.warn(
                    "password_verify_failed: userId={}, reason=no_stored_hash",
                    user.getId());
            return false;
        }
        boolean matches = passwordEncoder.matches(rawPassword, storedHash);
        if (!matches) {
            LOGGER.warn("password_verify_failed: userId={}", user.getId());
        }
        return matches;
    }

    private void randomWait(int count) {
        if (!slow) {
            return;
        }
        int wait = 10 + random.nextInt(20);
        try {
            Thread.sleep(wait * (long) count);
        } catch (InterruptedException e) {
            // NOP
        }
    }

}
