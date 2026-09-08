package com.demo.application.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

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

    @Test
    public void updateUser_savesNewUserWhenNoneExists() {
        User user = new User(null, "newuser", "hash", Role.USER);
        when(userRepository.findByUsername("newuser")).thenReturn(null);
        when(userRepository.save(user)).thenReturn(user);

        User result = userService.updateUser(user);

        assertEquals("New user should be saved as-is", user, result);
        verify(userRepository).save(user);
    }

    @Test
    public void updateUser_updatesExistingUserWithMatchingId() {
        User existingUser = new User(1L, "olduser", "oldhash", Role.USER);
        User updatedUser = new User(1L, "newuser", "newhash", Role.ADMIN);
        when(userRepository.findByUsername("newuser")).thenReturn(existingUser);
        when(userRepository.save(existingUser)).thenReturn(existingUser);

        User result = userService.updateUser(updatedUser);

        assertEquals("Existing user's username should be updated", "newuser",
                result.getUsername());
        assertEquals("Existing user's password should be updated", "newhash",
                result.getPasswd());
        assertEquals("Existing user's role should be updated", Role.ADMIN,
                result.getRole());
    }

    @Test(expected = IllegalArgumentException.class)
    public void updateUser_throwsWhenUsernameBelongsToDifferentUser() {
        User existingUser = new User(2L, "newuser", "hash", Role.USER);
        User updatedUser = new User(1L, "newuser", "hash", Role.USER);
        when(userRepository.findByUsername("newuser")).thenReturn(existingUser);

        userService.updateUser(updatedUser);
    }

    @Test
    public void findByUsername_returnsUserWhenFound() {
        User user = new User(1L, "someuser", "hash", Role.USER);
        when(userRepository.findByUsername("someuser")).thenReturn(user);

        Optional<User> result = userService.findByUsername("someuser");

        assertTrue("User should be present when found by repository",
                result.isPresent());
        assertEquals("Returned user should match the repository result", user,
                result.get());
    }

    @Test
    public void findByUsername_returnsEmptyWhenNotFound() {
        when(userRepository.findByUsername("missing")).thenReturn(null);

        Optional<User> result = userService.findByUsername("missing");

        assertFalse("Optional should be empty when repository returns null",
                result.isPresent());
    }

    @Test
    public void getUserById_returnsUserWhenFound() {
        User user = new User(1L, "someuser", "hash", Role.USER);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        User result = userService.getUserById(1L);

        assertEquals("Should return the user found by the repository", user,
                result);
    }

    @Test
    public void getUserById_returnsNullWhenNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        User result = userService.getUserById(99L);

        assertNull("Should return null when the repository finds nothing",
                result);
    }

    @Test
    public void removeUser_deletesUserWhenFound() {
        User user = new User(1L, "someuser", "hash", Role.USER);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.removeUser(1L);

        verify(userRepository, times(1)).delete(user);
    }

    @Test(expected = IllegalArgumentException.class)
    public void removeUser_throwsWhenUserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        userService.removeUser(99L);
    }

    @Test
    public void getAllUsers_returnsAllUsersFromRepository() {
        List<User> users = Arrays.asList(new User(1L, "user1", "hash", Role.USER),
                new User(2L, "user2", "hash", Role.ADMIN));
        when(userRepository.findAll()).thenReturn(users);

        List<User> result = userService.getAllUsers();

        assertEquals("Should return the list provided by the repository", users,
                result);
    }

    @Test
    public void randomWait_sleepsWhenBackendModeIsSlow() {
        UserService slowUserService = new UserServiceImpl(userRepository,
                passwordEncoder, "slow");
        List<User> users = Arrays.asList(new User(1L, "user1", "hash", Role.USER));
        when(userRepository.findAll()).thenReturn(users);

        List<User> result = slowUserService.getAllUsers();

        assertEquals(
                "Slow backend mode should still return the repository's result",
                users, result);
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

        assertEquals(
                "Result should still be returned after the interrupted sleep is caught",
                users, result);
        assertFalse("Thread.sleep() should have cleared the interrupted flag",
                Thread.interrupted());
    }
}
