package com.demo.application.ui.view;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import com.vaadin.testbench.elements.ButtonElement;
import com.vaadin.testbench.elements.GridElement;

/**
 * E2E tests for UserManagementView.
 *
 * Requirements covered:
 *   R304  [functional · converged · Bel 3.49] — admin sees users grid
 *   R14   [functional · Bel 1.99]              — non-admin sees access denied
 *   R671  [functional · Bel 1.90]              — delete button absent for self
 */
public class UserManagementViewIT extends AbstractE2ETest {

    /**
     * R304 — Given user.has_role_admin, When user.list, Then vaadin.render_grid.
     *
     * Admin navigates to User Management and sees the users grid with rows.
     */
    @Test
    public void adminUser_seesUsersGrid() {
        loginAs("Admin");
        navigateTo("nav-users");

        GridElement grid = $(GridElement.class).id("users-grid");
        assertNotNull("Users grid should be present", grid);
        assertTrue("Users grid should be displayed", grid.isDisplayed());
        assertTrue("Users grid should have at least one row",
                grid.getRowCount() > 0);
    }

    /**
     * R14 — Given user.lacks_admin_role, When navigation.restrict_view,
     *        Then deny.access_to_user_management_view.
     *
     * The nav-users button is setVisible(false) for non-admins — it is
     * absent from the DOM entirely. The users grid is therefore unreachable.
     */
    @Test
    public void nonAdminUser_cannotAccessUsersView() {
        loginAs("User0");

        // nav-users button not rendered for non-admin
        assertFalse("nav-users button should not exist for non-admin",
                elementExistsById("nav-users"));

        // Users grid is also not in the DOM
        assertFalse("Users grid should not exist for non-admin",
                elementExistsById("users-grid"));
    }

    /**
     * R671 — Given actor.is_target_user, When user.delete,
     *         Then reject.self_deletion.
     *
     * The delete button for the currently logged-in admin is disabled
     * (self-deletion prevention).
     */
    @Test
    public void adminUser_cannotDeleteSelf() {
        loginAs("Admin");
        navigateTo("nav-users");

        GridElement grid = $(GridElement.class).id("users-grid");
        assertTrue("Grid should have rows", grid.getRowCount() > 0);

        // Find the row for "Admin" and check its delete button is disabled
        boolean foundDisabledDelete = false;
        for (int i = 0; i < grid.getRowCount(); i++) {
            String rowText = grid.getRow(i).getText();
            if (rowText.contains("Admin")) {
                // The delete button in this row should be disabled
                try {
                    ButtonElement deleteBtn = grid.getRow(i)
                            .$(ButtonElement.class).first();
                    assertFalse("Delete button for self should be disabled",
                            deleteBtn.isEnabled());
                    foundDisabledDelete = true;
                } catch (Exception e) {
                    // No button found — also acceptable (button not rendered)
                    foundDisabledDelete = true;
                }
                break;
            }
        }
        assertTrue("Should have found the Admin row", foundDisabledDelete);
    }
}
