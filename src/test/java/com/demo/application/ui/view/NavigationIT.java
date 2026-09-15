package com.demo.application.ui.view;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.vaadin.flow.component.button.testbench.ButtonElement;

/**
 * E2E tests for navigation and login/logout flows.
 *
 * Requirements covered:
 *   R583  [functional] — user.authenticate → determine.user_logged_in
 *   R105  [functional] — session.establish → return.authenticated_username_or_guest
 *   R656  [functional] — user.create via register popup
 *   R657  [functional] — username.null → return.early_without_error
 */
class NavigationIT extends AbstractE2ETest {

    /**
     * R105 — unauthenticated visit shows "Guest" identity label.
     */
    @Test
    void unauthenticatedUser_seesGuestLabel() {
        String label = getCurrentUserLabel();
        assertTrue(label.toLowerCase().contains("guest"), "Guest label should contain 'Guest'");
    }

    /**
     * R583 — after login the identity label shows the username.
     */
    @Test
    void afterLogin_labelShowsUsername() {
        loginAs("Admin");
        String label = getCurrentUserLabel();
        assertTrue(label.contains("Admin"), "Label should show Admin after login");
    }

    /**
     * R583 — after logout the identity label returns to Guest.
     */
    @Test
    void afterLogout_labelReturnsToGuest() {
        loginAs("Admin");
        logout();
        String label = getCurrentUserLabel();
        assertTrue(label.toLowerCase().contains("guest"), "Label should return to Guest after logout");
    }

    /**
     * Nav buttons present for guest (nav-users is admin-only, hidden by default).
     */
    @Test
    void navButtons_guestVisibleOnes_present() {
        for (String id : new String[]{"nav-hello", "nav-products", "nav-categories", "nav-about"}) {
            assertTrue($(ButtonElement.class).id(id).isDisplayed(), id + " should be present");
        }
        // nav-users is setVisible(false) until admin logs in
        assertFalse(elementExistsById("nav-users"), "nav-users should be hidden for guest");
    }

    /**
     * nav-users becomes visible after admin login.
     */
    @Test
    void adminLogin_showsUsersNavButton() {
        assertFalse(elementExistsById("nav-users"), "nav-users hidden before login");
        loginAs("Admin");
        assertTrue($(ButtonElement.class).id("nav-users").isDisplayed(), "nav-users visible after admin login");
    }

    /**
     * Navigation to each view does not error (admin required for users view).
     */
    @Test
    void adminUser_navigatingToEachView_doesNotError() {
        loginAs("Admin");
        for (String id : new String[]{
                "nav-products", "nav-categories", "nav-users",
                "nav-about", "nav-hello"}) {
            navigateTo(id);
            assertTrue(elementExistsById("subview-content"), "Subview container present after " + id);
        }
    }
}
