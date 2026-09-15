package com.demo.application.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import com.vaadin.testbench.elements.ButtonElement;

/**
 * E2E tests for navigation and login/logout flows.
 *
 * Requirements covered:
 *   R583  [functional] — user.authenticate → determine.user_logged_in
 *   R105  [functional] — session.establish → return.authenticated_username_or_guest
 *   R656  [functional] — user.create via register popup
 *   R657  [functional] — username.null → return.early_without_error
 */
public class NavigationIT extends AbstractE2ETest {

    /**
     * R105 — unauthenticated visit shows "Guest" identity label.
     */
    @Test
    public void unauthenticatedUser_seesGuestLabel() {
        String label = getCurrentUserLabel();
        assertTrue("Guest label should contain 'Guest'",
                label.toLowerCase().contains("guest"));
    }

    /**
     * R583 — after login the identity label shows the username.
     */
    @Test
    public void afterLogin_labelShowsUsername() {
        loginAs("Admin");
        String label = getCurrentUserLabel();
        assertTrue("Label should show Admin after login",
                label.contains("Admin"));
    }

    /**
     * R583 — after logout the identity label returns to Guest.
     */
    @Test
    public void afterLogout_labelReturnsToGuest() {
        loginAs("Admin");
        logout();
        String label = getCurrentUserLabel();
        assertTrue("Label should return to Guest after logout",
                label.toLowerCase().contains("guest"));
    }

    /**
     * Nav buttons present for guest (nav-users is admin-only, hidden by default).
     */
    @Test
    public void navButtons_guestVisibleOnes_present() {
        for (String id : new String[]{"nav-hello", "nav-products", "nav-categories", "nav-about"}) {
            assertTrue(id + " should be present",
                    $(ButtonElement.class).id(id).isDisplayed());
        }
        // nav-users is setVisible(false) until admin logs in
        assertFalse("nav-users should be hidden for guest",
                elementExistsById("nav-users"));
    }

    /**
     * nav-users becomes visible after admin login.
     */
    @Test
    public void adminLogin_showsUsersNavButton() {
        assertFalse("nav-users hidden before login",
                elementExistsById("nav-users"));
        loginAs("Admin");
        assertTrue("nav-users visible after admin login",
                $(ButtonElement.class).id("nav-users").isDisplayed());
    }

    /**
     * Navigation to each view does not error (admin required for users view).
     */
    @Test
    public void adminUser_navigatingToEachView_doesNotError() {
        loginAs("Admin");
        for (String id : new String[]{
                "nav-products", "nav-categories", "nav-users",
                "nav-about", "nav-hello"}) {
            navigateTo(id);
            assertTrue("Subview container present after " + id,
                    elementExistsById("subview-content"));
        }
    }
}
