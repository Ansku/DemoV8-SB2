package com.demo.application.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.demo.application.data.User;
import com.demo.application.data.User.Role;
import com.demo.application.repository.UserRepository;
import com.demo.application.service.impl.UserServiceImpl;

/**
 * Unit tests for {@link UserService}, focusing on password encoding and
 * verification.
 */
public class UserServiceTest {

    private UserService userService;
    private PasswordEncoder passwordEncoder;
    private UserRepository userRepository;

    @BeforeEach
    public void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        userRepository = mock(UserRepository.class);
        userService = new UserServiceImpl(userRepository, passwordEncoder, "");
    }

    @Test
    public void verifyPassword_matchesEncodedPassword() {
        String raw = "admin";
        String hash = userService.encodePassword(raw);
        User user = new User(1L, "Admin", hash, Role.ADMIN);

        assertTrue(userService.verifyPassword(raw, user),
                "Password should match the hash");
    }

    @Test
    public void verifyPassword_rejectsWrongPassword() {
        String hash = userService.encodePassword("admin");
        User user = new User(1L, "Admin", hash, Role.ADMIN);

        assertFalse(userService.verifyPassword("wrong", user),
                "Wrong password should not match");
    }

    @Test
    public void verifyPassword_rejectsEmptyStoredHash() {
        User user = new User(1L, "Admin", "", Role.ADMIN);

        assertFalse(userService.verifyPassword("admin", user),
                "Empty stored hash should not match");
    }

    @Test
    public void verifyPassword_rejectsNullStoredHash() {
        User user = new User(1L, "Admin", null, Role.ADMIN);

        assertFalse(userService.verifyPassword("admin", user),
                "Null stored hash should not match");
    }

    @Test
    public void verifyPassword_rejectsNullRawPassword() {
        User user = new User(1L, "Admin", "hash", Role.ADMIN);
        assertThrows(NullPointerException.class,
                () -> userService.verifyPassword(null, user));
    }

    @Test
    public void verifyPassword_rejectsNullUser() {
        assertThrows(NullPointerException.class,
                () -> userService.verifyPassword("admin", null));
    }

    @Test
    public void encodePassword_producesVerifiableHash() {
        String raw = "user0";
        String hash = userService.encodePassword(raw);

        assertTrue(passwordEncoder.matches(raw, hash),
                "Encoded password should be verifiable with matches()");
    }

    @Test
    public void encodePassword_differentCallsProduceDifferentHashes() {
        String raw = "password";
        String hash1 = userService.encodePassword(raw);
        String hash2 = userService.encodePassword(raw);

        // BCrypt uses random salt, so two encodes of the same input differ
        assertFalse(hash1.equals(hash2),
                "Two BCrypt hashes of the same input should differ");
        assertTrue(passwordEncoder.matches(raw, hash1)
                && passwordEncoder.matches(raw, hash2),
                "Both hashes should still verify against the raw password");
    }
}