package com.demo.application.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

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

        assertEquals(source.getId(), copy.getId(), "Copy should have same id as source");
        assertEquals(source.getUsername(), copy.getUsername(), "Copy should have same username as source");
        assertEquals(source.getPasswd(), copy.getPasswd(), "Copy should have same password as source");
        assertEquals(source.getRole(), copy.getRole(), "Copy should have same role as source");
        assertEquals(source.getVersion(), copy.getVersion(), "Copy should have same version as source");
    }

    @Test
    public void copyConstructor_rejectsNullUser() {
        assertThrows(NullPointerException.class, () -> new User(null));
    }
}
