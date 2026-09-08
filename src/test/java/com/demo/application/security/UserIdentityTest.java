package com.demo.application.security;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Unit tests for {@link UserIdentity}.
 */
public class UserIdentityTest {

    @Test
    public void guest_createsUnauthenticatedGuestIdentity() {
        UserIdentity identity = UserIdentity.guest();

        assertEquals("Guest user id should match constant", UserIdentity.GUEST_USER_ID,
                identity.getUserId());
        assertEquals("Guest display name should be Guest", "Guest", identity.getDisplayName());
        assertFalse("Guest should not be authenticated", identity.isAuthenticated());
    }

    @Test
    public void authenticated_createsAuthenticatedIdentityWithGivenValues() {
        UserIdentity identity = UserIdentity.authenticated("user-1", "Alice");

        assertEquals("User id should match constructor argument", "user-1", identity.getUserId());
        assertEquals("Display name should match constructor argument", "Alice",
                identity.getDisplayName());
        assertTrue("Authenticated identity should report authenticated", identity.isAuthenticated());
    }

    @Test(expected = NullPointerException.class)
    public void authenticated_rejectsNullUserId() {
        UserIdentity.authenticated(null, "Alice");
    }

    @Test(expected = NullPointerException.class)
    public void authenticated_rejectsNullDisplayName() {
        UserIdentity.authenticated("user-1", null);
    }
}
