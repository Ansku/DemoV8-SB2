package com.demo.application.security;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.Test;
import org.slf4j.MDC;

/**
 * Unit tests for {@link SecurityLog}.
 */
public class SecurityLogTest {

    @Test
    public void putAndClearUserContext_setsMdcFields() {
        SecurityLog.putUserContext("Guest");
        try {
            assertEquals("Guest", MDC.get("userId"));
            assertNotNull(MDC.get("ts"));
        } finally {
            SecurityLog.clearUserContext();
        }

        assertEquals(null, MDC.get("userId"));
        assertEquals(null, MDC.get("ts"));
    }

    @Test
    public void putNullUserContext_fallsBackToGuest() {
        SecurityLog.putUserContext(null);
        try {
            assertEquals("Guest", MDC.get("userId"));
            assertNotNull(MDC.get("ts"));
        } finally {
            SecurityLog.clearUserContext();
        }

        assertEquals(null, MDC.get("userId"));
        assertEquals(null, MDC.get("ts"));
    }

    @Test
    public void putUserContextForNonExistingUser_allowed() {
        // user that is not in the database
        SecurityLog.putUserContext("UserX");
        try {
            // SecruityLog should not care
            assertEquals("UserX", MDC.get("userId"));
            assertNotNull(MDC.get("ts"));
        } finally {
            SecurityLog.clearUserContext();
        }

        assertEquals(null, MDC.get("userId"));
        assertEquals(null, MDC.get("ts"));
    }

    // --- UserScope ---

    @Test
    public void openUserScope_closeRestoresPreviousMdcValues() {
        MDC.put("userId", "PreviousUser");
        MDC.put("ts", "PreviousTs");

        SecurityLog.UserScope scope = SecurityLog.openUserScope("NewUser");
        assertEquals("NewUser", MDC.get("userId"));

        scope.close();

        assertEquals("PreviousUser", MDC.get("userId"));
        assertEquals("PreviousTs", MDC.get("ts"));

        SecurityLog.clearUserContext();
    }

    @Test
    public void openUserScope_closeRemovesMdcWhenNoPreviousValues() {
        SecurityLog.clearUserContext();

        SecurityLog.UserScope scope = SecurityLog.openUserScope("NewUser");
        assertEquals("NewUser", MDC.get("userId"));

        scope.close();

        assertEquals(null, MDC.get("userId"));
        assertEquals(null, MDC.get("ts"));
    }

    @Test
    public void userScope_closeCalledTwice_secondCallIsNoOp() {
        MDC.put("userId", "PreviousUser");
        MDC.put("ts", "PreviousTs");

        SecurityLog.UserScope scope = SecurityLog.openUserScope("NewUser");
        scope.close();

        // simulate a later thread reusing the MDC before a stray second close
        MDC.put("userId", "SomeOtherUser");

        scope.close();

        // second close() must be a no-op and must not touch current MDC state
        assertEquals("SomeOtherUser", MDC.get("userId"));

        SecurityLog.clearUserContext();
    }

    @Test
    public void openUserScope_usableInTryWithResources() {
        SecurityLog.clearUserContext();

        try (SecurityLog.UserScope scope = SecurityLog.openUserScope("NewUser")) {
            assertEquals("NewUser", MDC.get("userId"));
            assertNotNull(scope);
        }

        assertEquals(null, MDC.get("userId"));
        assertEquals(null, MDC.get("ts"));
    }
}
