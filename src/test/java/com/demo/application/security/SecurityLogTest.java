package com.demo.application.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;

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

    // --- openUserScope ---

    @Test
    public void openUserScope_setsUserContextAndRestoresPreviousOnClose() {
        SecurityLog.putUserContext("PreviousUser");
        String previousTs = MDC.get("ts");

        try (SecurityLog.UserScope scope = SecurityLog.openUserScope("ScopedUser")) {
            assertEquals("ScopedUser", MDC.get("userId"));
            assertNotNull(MDC.get("ts"));
        }

        assertEquals("PreviousUser", MDC.get("userId"));
        assertEquals(previousTs, MDC.get("ts"));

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
    public void openUserScope_withNoPreviousContext_clearsMdcOnClose() {
        SecurityLog.clearUserContext();

        try (SecurityLog.UserScope scope = SecurityLog.openUserScope("ScopedUser")) {
            assertEquals("ScopedUser", MDC.get("userId"));
            assertNotNull(MDC.get("ts"));
        }
    }

    @Test
    public void openUserScope_closeIsIdempotent() {
        SecurityLog.putUserContext("PreviousUser");

        SecurityLog.UserScope scope = SecurityLog.openUserScope("ScopedUser");
        scope.close();
        // second close should not restore again or throw
        SecurityLog.putUserContext("SomeoneElse");
        scope.close();

        assertEquals("SomeoneElse", MDC.get("userId"));

        SecurityLog.clearUserContext();
    }

    // --- syncMdcFromAuthentication ---

    @Test
    public void syncMdcFromAuthentication_nullAuthentication_fallsBackToGuest() {
        SecurityLog.syncMdcFromAuthentication(null);
        try {
            assertEquals("Guest", MDC.get("userId"));
            assertNotNull(MDC.get("ts"));
        } finally {
            SecurityLog.clearUserContext();
        }
    }

    @Test
    public void syncMdcFromAuthentication_nullPrincipal_fallsBackToGuest() {
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(null);

        SecurityLog.syncMdcFromAuthentication(authentication);
        try {
            assertEquals("Guest", MDC.get("userId"));
            assertNotNull(MDC.get("ts"));
        } finally {
            SecurityLog.clearUserContext();
        }
    }

    @Test
    public void syncMdcFromAuthentication_blankPrincipal_fallsBackToGuest() {
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn("   ");

        SecurityLog.syncMdcFromAuthentication(authentication);
        try {
            assertEquals("Guest", MDC.get("userId"));
            assertNotNull(MDC.get("ts"));
        } finally {
            SecurityLog.clearUserContext();
        }
    }

    @Test
    public void syncMdcFromAuthentication_withPrincipal_setsTrimmedUserId() {
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn("  Alice  ");

        SecurityLog.syncMdcFromAuthentication(authentication);
        try {
            assertEquals("Alice", MDC.get("userId"));
            assertNotNull(MDC.get("ts"));
        } finally {
            SecurityLog.clearUserContext();
        }
    }

    @Test
    public void syncMdcFromAuthentication_withLongPrincipal_truncatesTo64Characters() {
        StringBuilder longName = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            longName.append('a');
        }
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(longName.toString());

        SecurityLog.syncMdcFromAuthentication(authentication);
        try {
            assertEquals(64, MDC.get("userId").length());
            assertNotNull(MDC.get("ts"));
        } finally {
            SecurityLog.clearUserContext();
        }
    }
}
