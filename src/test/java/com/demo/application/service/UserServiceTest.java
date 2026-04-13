package com.demo.application.service;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

import org.junit.Before;
import org.junit.Test;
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

    @Before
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

        assertTrue("Password should match the hash",
                userService.verifyPassword(raw, user));
    }

    @Test
    public void verifyPassword_rejectsWrongPassword() {
        String hash = userService.encodePassword("admin");
        User user = new User(1L, "Admin", hash, Role.ADMIN);

        assertFalse("Wrong password should not match",
                userService.verifyPassword("wrong", user));
    }

    @Test
    public void verifyPassword_rejectsEmptyStoredHash() {
        User user = new User(1L, "Admin", "", Role.ADMIN);

        assertFalse("Empty stored hash should not match",
                userService.verifyPassword("admin", user));
    }

    @Test
    public void verifyPassword_rejectsNullStoredHash() {
        User user = new User(1L, "Admin", null, Role.ADMIN);

        assertFalse("Null stored hash should not match",
                userService.verifyPassword("admin", user));
    }

    @Test(expected = NullPointerException.class)
    public void verifyPassword_rejectsNullRawPassword() {
        User user = new User(1L, "Admin", "hash", Role.ADMIN);
        userService.verifyPassword(null, user);
    }

    @Test(expected = NullPointerException.class)
    public void verifyPassword_rejectsNullUser() {
        userService.verifyPassword("admin", null);
    }

    @Test
    public void encodePassword_producesVerifiableHash() {
        String raw = "user0";
        String hash = userService.encodePassword(raw);

        assertTrue("Encoded password should be verifiable with matches()",
                passwordEncoder.matches(raw, hash));
    }

    @Test
    public void encodePassword_differentCallsProduceDifferentHashes() {
        String raw = "password";
        String hash1 = userService.encodePassword(raw);
        String hash2 = userService.encodePassword(raw);

        // BCrypt uses random salt, so two encodes of the same input differ
        assertFalse("Two BCrypt hashes of the same input should differ",
                hash1.equals(hash2));
        assertTrue("Both hashes should still verify against the raw password",
                passwordEncoder.matches(raw, hash1)
                        && passwordEncoder.matches(raw, hash2));
    }
}
