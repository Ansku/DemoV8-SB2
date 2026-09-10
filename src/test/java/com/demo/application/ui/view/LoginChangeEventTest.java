package com.demo.application.ui.view;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.demo.application.data.User;

/**
 * Tests for {@link LoginChangeEvent}.
 */
public class LoginChangeEventTest {

    @Test
    public void toString_containsLoggedInUsernameAndRole() {
        LoginChangeEvent event = new LoginChangeEvent(true, "admin",
                User.Role.ADMIN);

        assertEquals("LoginChangeEvent[loggedIn=true, username=admin, role=ADMIN]", event.toString(), "Unexpected string representation");
    }

    @Test
    public void toString_reflectsLoggedOutGuestState() {
        LoginChangeEvent event = new LoginChangeEvent(false, "guest",
                User.Role.GUEST);

        assertEquals("LoginChangeEvent[loggedIn=false, username=guest, role=GUEST]", event.toString(), "Unexpected string representation");
    }
}
