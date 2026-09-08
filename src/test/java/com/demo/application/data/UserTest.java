package com.demo.application.data;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import com.demo.application.data.User.Role;

/**
 * Unit tests for {@link User}.
 */
public class UserTest {

    @Test
    public void copyConstructor_copiesAllFieldsFromSourceUser() {
        User source = new User(1L, "alice1", "hashedpw", Role.ADMIN);
        source.setVersion(3L);

        User copy = new User(source);

        assertEquals("Copy should have same id as source", source.getId(), copy.getId());
        assertEquals("Copy should have same username as source", source.getUsername(),
                copy.getUsername());
        assertEquals("Copy should have same password as source", source.getPasswd(),
                copy.getPasswd());
        assertEquals("Copy should have same role as source", source.getRole(), copy.getRole());
        assertEquals("Copy should have same version as source", source.getVersion(),
                copy.getVersion());
    }

    @Test(expected = NullPointerException.class)
    public void copyConstructor_rejectsNullUser() {
        new User(null);
    }
}
