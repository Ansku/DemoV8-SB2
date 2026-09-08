package com.demo.application.ui.view;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import com.demo.application.data.User;

/**
 * Tests for {@link LoginChangeEvent}.
 */
public class LoginChangeEventTest {

    @Test
    public void toString_containsLoggedInUsernameAndRole() {
        LoginChangeEvent event = new LoginChangeEvent(true, "admin",
                User.Role.ADMIN);

        assertEquals("Unexpected string representation",
                "LoginChangeEvent[loggedIn=true, username=admin, role=ADMIN]",
                event.toString());
    }

    @Test
    public void toString_reflectsLoggedOutGuestState() {
        LoginChangeEvent event = new LoginChangeEvent(false, "guest",
                User.Role.GUEST);

        assertEquals("Unexpected string representation",
                "LoginChangeEvent[loggedIn=false, username=guest, role=GUEST]",
                event.toString());
    }
}
