package com.demo.application.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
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
}