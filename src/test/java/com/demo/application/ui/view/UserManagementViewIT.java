package com.demo.application.ui.view;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.vaadin.flow.component.button.testbench.ButtonElement;
import com.vaadin.flow.component.grid.testbench.GridElement;

/**
 * E2E tests for UserManagementView.
 *
 * Requirements covered:
 *   R304  [functional · converged · Bel 3.49] — admin sees users grid
 *   R14   [functional · Bel 1.99]              — non-admin sees access denied
 *   R671  [functional · Bel 1.90]              — delete button absent for self
 */
class UserManagementViewIT extends AbstractE2ETest {

    /**
     * R304 — Given user.has_role_admin, When user.list, Then vaadin.render_grid.
     *
     * Admin navigates to User Management and sees the users grid with rows.
     */
    @Test
    void adminUser_seesUsersGrid() {
        loginAs("Admin");
        navigateTo("nav-users");

        GridElement grid = $(GridElement.class).id("users-grid");
        assertNotNull(grid, "Users grid should be present");
        assertTrue(grid.isDisplayed(), "Users grid should be displayed");
        assertTrue(grid.getRowCount() > 0, "Users grid should have at least one row");
    }

    /**
     * R14 — Given user.lacks_admin_role, When navigation.restrict_view,
     *        Then deny.access_to_user_management_view.
     *
     * The nav-users button is setVisible(false) for non-admins — it is
     * absent from the DOM entirely. The users grid is therefore unreachable.
     */
    @Test
    void nonAdminUser_cannotAccessUsersView() {
        loginAs("User0");

        // nav-users button not rendered for non-admin
        assertFalse(elementExistsById("nav-users"), "nav-users button should not exist for non-admin");

        // Users grid is also not in the DOM
        assertFalse(elementExistsById("users-grid"), "Users grid should not exist for non-admin");
    }

    /**
     * R671 — Given actor.is_target_user, When user.delete,
     *         Then reject.self_deletion.
     *
     * The delete button for the currently logged-in admin is disabled
     * (self-deletion prevention).
     */
    @Test
    void adminUser_cannotDeleteSelf() {
        loginAs("Admin");
        navigateTo("nav-users");

        GridElement grid = $(GridElement.class).id("users-grid");
        assertTrue(grid.getRowCount() > 0, "Grid should have rows");

        // Find the row for "Admin" and check its delete button is disabled
        boolean foundDisabledDelete = false;
        for (int i = 0; i < grid.getRowCount(); i++) {
            String rowText = grid.getRow(i).getText();
            if (rowText.contains("Admin")) {
                // The delete button in this row should be disabled
                try {
                    ButtonElement deleteBtn = grid.getRow(i)
                            .$(ButtonElement.class).first();
                    assertFalse(deleteBtn.isEnabled(), "Delete button for self should be disabled");
                    foundDisabledDelete = true;
                } catch (Exception e) {
                    // No button found — also acceptable (button not rendered)
                    foundDisabledDelete = true;
                }
                break;
            }
        }
        assertTrue(foundDisabledDelete, "Should have found the Admin row");
    }
}
