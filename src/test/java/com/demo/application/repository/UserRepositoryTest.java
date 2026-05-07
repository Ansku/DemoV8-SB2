package com.demo.application.repository;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.demo.application.data.User;

/**
 * Regression tests for {@link UserRepository}.
 */
public class UserRepositoryTest extends AbstractJpaTest {

    private static final Logger LOGGER = LoggerFactory
            .getLogger(UserRepositoryTest.class);

    @Autowired
    private UserRepository userRepository;

    @Test
    public void findByUsername_shouldFindUserReturnedByFindAll_exactCase() {
        // read back all users and pick one existing username
        List<User> allUsers = userRepository.findAll();
        assertTrue(allUsers != null && !allUsers.isEmpty(),
                "Expected at least one user");

        User referenceUser = allUsers.get(4);
        String username = referenceUser.getUsername();

        // lookup by the exact same username string must succeed
        User resolvedUser = userRepository.findByUsername(username);

        LOGGER.info("test_find_by_username: {}, length={}, resolved={}",
                username, username != null ? username.length() : null,
                resolvedUser != null);

        assertNotNull(resolvedUser,
                "findByUsername() didn't resolve "
                        + "a username returned by findAll(): '" + username
                        + "'");
    }
}