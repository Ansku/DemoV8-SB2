package com.demo.application.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link UserIdentity}.
 */
public class UserIdentityTest {

    @Test
    public void guest_createsUnauthenticatedGuestIdentity() {
        UserIdentity identity = UserIdentity.guest();

        assertEquals(UserIdentity.GUEST_USER_ID, identity.getUserId(), "Guest user id should match constant");
        assertEquals("Guest", identity.getDisplayName(), "Guest display name should be Guest");
        assertFalse(identity.isAuthenticated(), "Guest should not be authenticated");
    }

    @Test
    public void authenticated_createsAuthenticatedIdentityWithGivenValues() {
        UserIdentity identity = UserIdentity.authenticated("user-1", "Alice");

        assertEquals("user-1", identity.getUserId(), "User id should match constructor argument");
        assertEquals("Alice", identity.getDisplayName(), "Display name should match constructor argument");
        assertTrue(identity.isAuthenticated(), "Authenticated identity should report authenticated");
    }

    @Test
    public void authenticated_rejectsNullUserId() {
        assertThrows(NullPointerException.class,
                () -> UserIdentity.authenticated(null, "Alice"));
    }

    @Test
    public void authenticated_rejectsNullDisplayName() {
        assertThrows(NullPointerException.class,
                () -> UserIdentity.authenticated("user-1", null));
    }
}
