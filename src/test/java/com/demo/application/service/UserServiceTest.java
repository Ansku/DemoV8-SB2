package com.demo.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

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

    @Test
    public void updateUser_savesNewUserWhenNoneExists() {
        User user = new User(null, "newuser", "hash", Role.USER);
        when(userRepository.findByUsername("newuser")).thenReturn(null);
        when(userRepository.save(user)).thenReturn(user);

        User result = userService.updateUser(user);

        assertEquals(user, result, "New user should be saved as-is");
        verify(userRepository).save(user);
    }

    @Test
    public void updateUser_updatesExistingUserWithMatchingId() {
        User existingUser = new User(1L, "olduser", "oldhash", Role.USER);
        User updatedUser = new User(1L, "newuser", "newhash", Role.ADMIN);
        when(userRepository.findByUsername("newuser")).thenReturn(existingUser);
        when(userRepository.save(existingUser)).thenReturn(existingUser);

        User result = userService.updateUser(updatedUser);

        assertEquals("newuser", result.getUsername(),
                "Existing user's username should be updated");
        assertEquals("newhash", result.getPasswd(),
                "Existing user's password should be updated");
        assertEquals(Role.ADMIN, result.getRole(),
                "Existing user's role should be updated");
    }

    @Test
    public void updateUser_throwsWhenUsernameBelongsToDifferentUser() {
        User existingUser = new User(2L, "newuser", "hash", Role.USER);
        User updatedUser = new User(1L, "newuser", "hash", Role.USER);
        when(userRepository.findByUsername("newuser")).thenReturn(existingUser);

        assertThrows(IllegalArgumentException.class,
                () -> userService.updateUser(updatedUser));
    }

    @Test
    public void findByUsername_returnsUserWhenFound() {
        User user = new User(1L, "someuser", "hash", Role.USER);
        when(userRepository.findByUsername("someuser")).thenReturn(user);

        Optional<User> result = userService.findByUsername("someuser");

        assertTrue(result.isPresent(),
                "User should be present when found by repository");
        assertEquals(user, result.get(),
                "Returned user should match the repository result");
    }

    @Test
    public void findByUsername_returnsEmptyWhenNotFound() {
        when(userRepository.findByUsername("missing")).thenReturn(null);

        Optional<User> result = userService.findByUsername("missing");

        assertFalse(result.isPresent(),
                "Optional should be empty when repository returns null");
    }

    @Test
    public void getUserById_returnsUserWhenFound() {
        User user = new User(1L, "someuser", "hash", Role.USER);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        User result = userService.getUserById(1L);

        assertEquals(user, result,
                "Should return the user found by the repository");
    }

    @Test
    public void getUserById_returnsNullWhenNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        User result = userService.getUserById(99L);

        assertNull(result, "Should return null when the repository finds nothing");
    }

    @Test
    public void removeUser_deletesUserWhenFound() {
        User user = new User(1L, "someuser", "hash", Role.USER);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.removeUser(1L);

        verify(userRepository, times(1)).delete(user);
    }

    @Test
    public void removeUser_throwsWhenUserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> userService.removeUser(99L));
    }

    @Test
    public void getAllUsers_returnsAllUsersFromRepository() {
        List<User> users = Arrays.asList(new User(1L, "user1", "hash", Role.USER),
                new User(2L, "user2", "hash", Role.ADMIN));
        when(userRepository.findAll()).thenReturn(users);

        List<User> result = userService.getAllUsers();

        assertEquals(users, result,
                "Should return the list provided by the repository");
    }

    @Test
    public void randomWait_sleepsWhenBackendModeIsSlow() {
        UserService slowUserService = new UserServiceImpl(userRepository,
                passwordEncoder, "slow");
        List<User> users = Arrays.asList(new User(1L, "user1", "hash", Role.USER));
        when(userRepository.findAll()).thenReturn(users);

        List<User> result = slowUserService.getAllUsers();

        assertEquals(users, result,
                "Slow backend mode should still return the repository's result");
    }

    @Test
    public void randomWait_catchesInterruptedExceptionWhenSleepIsInterrupted() {
        UserService slowUserService = new UserServiceImpl(userRepository,
                passwordEncoder, "slow");
        List<User> users = Arrays.asList(new User(1L, "user1", "hash", Role.USER));
        when(userRepository.findAll()).thenReturn(users);

        // Setting the interrupt flag before the call makes Thread.sleep()
        // inside randomWait() throw InterruptedException immediately.
        Thread.currentThread().interrupt();
        List<User> result = slowUserService.getAllUsers();

        assertEquals(users, result,
                "Result should still be returned after the interrupted sleep is caught");
        assertFalse(Thread.interrupted(),
                "Thread.sleep() should have cleared the interrupted flag");
    }
}
