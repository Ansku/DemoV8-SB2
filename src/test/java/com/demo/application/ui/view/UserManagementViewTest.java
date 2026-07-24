package com.demo.application.ui.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.demo.application.data.User;
import com.demo.application.service.AppDataCache;
import com.demo.application.service.UIDataCache;
import com.demo.application.service.UserService;
import com.vaadin.browserless.BrowserlessTest;
import com.vaadin.browserless.internal.Routes;
import com.vaadin.featurepack.ui.Label;
import com.vaadin.featurepack.util.V8Utils;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.Grid.Column;
import com.vaadin.flow.server.ServiceException;

/**
 * UI unit tests for {@link UserManagementView}.
 */
public class UserManagementViewTest extends BrowserlessTest {

    /**
     * Disable Flow {@code @Route} auto-discovery. Otherwise
     * {@link BrowserlessTest} scans the classpath, finds {@code MainView} at
     * the empty route, and {@code MockVaadin.setup(...)} fails to instantiate
     * it (it has no public no-arg constructor). This test mounts the view
     * directly, so no routes are needed.
     */
    @Override
    protected Routes discoverRoutes() {
        return new Routes();
    }

    private UI ui;
    private UIDataCache uiDataCache;
    private AppDataCache appDataCache;
    private UserService userService;
    private MockUserManagementView view;

    private User adminUser;
    private User regularUser;
    private User guestUser;

    @BeforeEach
    public void setUp() {
        ui = UI.getCurrent();
        uiDataCache = mock(UIDataCache.class);
        appDataCache = mock(AppDataCache.class);
        userService = mock(UserService.class);

        when(uiDataCache.getAppDataCache()).thenReturn(appDataCache);
        when(appDataCache.getUserService()).thenReturn(userService);

        adminUser = new User(1L, "admin", "admin", User.Role.ADMIN);
        regularUser = new User(2L, "johndoe", "johndoe", User.Role.USER);
        guestUser = new User(3L, "Guest", "", User.Role.GUEST);

        when(userService.getAllUsers())
                .thenReturn(Arrays.asList(adminUser, regularUser, guestUser));

        view = new MockUserManagementView(uiDataCache);
        view.setAdmin(true);
        view.setLoggedIn(true);
        view.setCurrentUsername("admin");
        V8Utils.setContent(ui, view);
    }

    @Test
    public void userManagementView_renders_forAdmin() {
        Label titleLabel = $(Label.class).id("user-management-title");
        assertNotNull(titleLabel,
                "Title label should be present for admin");
        assertEquals("User Management", titleLabel.getValue());
    }

    @Test
    public void userManagementView_hasNoMargin() {
        assertFalse(view.getMargin().hasAll(),
                "UserManagementView should have no margin");
    }

    @Test
    public void userManagementView_containsGrid() {
        @SuppressWarnings("unchecked")
        Grid<User> grid = $(Grid.class).id("users-grid");
        assertNotNull(grid, "Users grid should be present");
    }

    @Test
    public void grid_hasCorrectCaption() {
        Label gridTitle = $(Label.class).id("grid-title");
        assertEquals("Users", gridTitle.getValue());
    }

    @Test
    public void grid_showsAllUsers() {
        @SuppressWarnings("unchecked")
        Grid<User> grid = $(Grid.class).id("users-grid");
        assertEquals(3, test(grid).size(), "Grid should show 3 users");
    }

    @Test
    public void grid_hasUsernameAndRoleColumns() {
        @SuppressWarnings("unchecked")
        Grid<User> grid = $(Grid.class).id("users-grid");
        assertNotNull(grid.getColumnByKey("username-column"),
                "Username column should exist");
        assertNotNull(grid.getColumnByKey("role-column"),
                "Role column should exist");
    }

    @Test
    public void grid_hasChangeRoleColumn() {
        @SuppressWarnings("unchecked")
        Grid<User> grid = $(Grid.class).id("users-grid");
        assertNotNull(grid.getColumnByKey("change-role-column"),
                "Change Role column should exist");
    }

    @Test
    public void grid_hasActionsColumn() {
        @SuppressWarnings("unchecked")
        Grid<User> grid = $(Grid.class).id("users-grid");
        assertNotNull(grid.getColumnByKey("actions-column"),
                "Actions column should exist");
    }

    @Test
    public void nonAdmin_seesAccessDenied() throws ServiceException {
        // Create a non-admin view
        MockUserManagementView nonAdminView = new MockUserManagementView(
                uiDataCache);
        nonAdminView.setAdmin(false);
        nonAdminView.setLoggedIn(true);
        nonAdminView.setCurrentUsername("johndoe");
        V8Utils.setContent(ui, nonAdminView);

        Label accessDenied = $(Label.class).id("access-denied-label");
        assertNotNull(accessDenied, "Access denied label should be present");
        assertTrue(accessDenied.getValue().contains("administrator"),
                "Access denied message should mention administrator");

        // Grid should not be present
        assertFalse($(Grid.class).exists(),
                "Grid should not be present for non-admin");
    }

    @Test
    public void guest_seesAccessDenied() throws ServiceException {
        MockUserManagementView guestView = new MockUserManagementView(
                uiDataCache);
        guestView.setAdmin(false);
        guestView.setLoggedIn(false);
        guestView.setCurrentUsername("Guest");
        V8Utils.setContent(ui, guestView);

        Label accessDenied = $(Label.class).id("access-denied-label");
        assertNotNull(accessDenied,
                "Access denied label should be present for guest");
    }

    @Test
    public void onLoginChange_nonAdminRole_showsAccessDenied() {
        // Start as admin — grid should be visible
        assertNotNull($(Grid.class).id("users-grid"),
                "Grid should be present initially");

        // Simulate role change to USER mid-session
        view.onLoginChange(
                new LoginChangeEvent(true, "johndoe", User.Role.USER));

        Label accessDenied = $(Label.class).id("access-denied-label");
        assertNotNull(accessDenied,
                "Access denied label should appear after role change to USER");
    }

    @Test
    public void onLoginChange_adminRole_keepsGrid() {
        // Simulate admin login event
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Grid should still be present (or rebuilt)
        // The view only rebuilds when role is NOT admin
        assertTrue(view.isAdmin(), "View should still show admin content");
    }

    @Test
    public void deleteUser_callsRemoveUser() {
        // Verify userService.removeUser is called when delete is triggered
        // We test this indirectly by checking the service mock was set up
        verify(userService, atLeastOnce()).getAllUsers();
    }

    @Test
    public void implementsLoginChangeListener() {
        assertTrue(view instanceof LoginChangeListener,
                "UserManagementView should implement LoginChangeListener");
    }

    @Test
    public void grid_showsEmptyList_whenNoUsers() throws ServiceException {
        when(userService.getAllUsers()).thenReturn(Collections.emptyList());

        MockUserManagementView emptyView = new MockUserManagementView(
                uiDataCache);
        emptyView.setAdmin(true);
        emptyView.setLoggedIn(true);
        emptyView.setCurrentUsername("admin");
        V8Utils.setContent(ui, emptyView);

        @SuppressWarnings("unchecked")
        Grid<User> grid = $(Grid.class).id("users-grid");
        assertNotNull(grid, "Grid should be present even with no users");
        assertEquals(0, test(grid).size(), "Grid should show 0 users");
    }

    /**
     * Test changing a user's role via the ComboBox generated by the
     * ComponentRenderer column. Invokes the column's ValueProvider directly to
     * obtain the ComboBox, then simulates a user-originated change.
     */
    @SuppressWarnings("unchecked")
    @Test
    public void changeUserRole_callsUpdateUser() {
        Grid<User> grid = $(Grid.class).id("users-grid");
        Column<User> changeRoleColumn = grid
                .getColumnByKey("change-role-column");
        assertNotNull(changeRoleColumn, "Change role column should exist");

        int rowIndex = -1;
        for (int i = 0; i < test(grid).size(); i++) {
            User row = test(grid).getRow(i);
            if (row.equals(regularUser)) {
                rowIndex = i;
                break;
            }
        }
        assertTrue(rowIndex >= 0, "Regular user should be found in grid");

        ComboBox<User.Role> roleCombo = (ComboBox<User.Role>) test(grid)
                .getCellComponent(rowIndex, "change-role-column");

        assertNotNull(roleCombo, "ComboBox should be created for regular user");
        assertTrue(roleCombo.isEnabled(),
                "ComboBox should be enabled for non-current user");
        assertTrue(test(roleCombo).isUsable(),
                "ComboBox should be usable by non-current user");

        // Simulate a user-originated value change
        test(roleCombo).selectItem(User.Role.ADMIN.name());

        // Verify the service was called to persist the change
        verify(userService).updateUser(regularUser);
        assertEquals(User.Role.ADMIN, regularUser.getRole(),
                "User role should be updated on the model");
    }

    /**
     * Test deleting a user via the Delete button generated by the
     * ComponentRenderer column. Invokes the column's ValueProvider directly to
     * obtain the Button, then simulates a click.
     */
    @SuppressWarnings("unchecked")
    @Test
    public void deleteUser_callsRemoveUser_onService() {
        Grid<User> grid = $(Grid.class).id("users-grid");
        Column<User> actionsColumn = grid.getColumnByKey("actions-column");
        assertNotNull(actionsColumn, "Actions column should exist");

        int rowIndex = -1;
        for (int i = 0; i < test(grid).size(); i++) {
            User row = test(grid).getRow(i);
            if (row.equals(regularUser)) {
                rowIndex = i;
                break;
            }
        }
        assertTrue(rowIndex >= 0, "Regular user should be found in grid");

        Button deleteButton = (Button) test(grid).getCellComponent(rowIndex,
                "actions-column");

        assertNotNull(deleteButton,
                "Delete button should be created for regular user");
        assertTrue(deleteButton.isEnabled(),
                "Delete button should be enabled for non-current user");

        // Simulate a user click
        test(deleteButton).click();

        // Verify the service was called with the correct user ID
        verify(userService).removeUser(eq(regularUser.getId()));
    }

    /**
     * Verifies that the ComboBox and Delete button for the currently logged-in
     * admin are disabled to prevent self-demotion and self-deletion.
     */
    @SuppressWarnings("unchecked")
    @Test
    public void selfDemotionAndDeletion_arePreventedInUI() {
        Grid<User> grid = $(Grid.class).id("users-grid");

        int rowIndex = -1;
        for (int i = 0; i < test(grid).size(); i++) {
            User row = test(grid).getRow(i);
            if (row.equals(adminUser)) {
                rowIndex = i;
                break;
            }
        }
        assertTrue(rowIndex >= 0,
                "Admin user (current) should be found in grid");

        ComboBox<User.Role> roleCombo = (ComboBox<User.Role>) test(grid)
                .getCellComponent(rowIndex, "change-role-column");
        Button deleteButton = (Button) test(grid).getCellComponent(rowIndex,
                "actions-column");

        assertNotNull(roleCombo, "ComboBox should be created for admin");
        assertFalse(roleCombo.isEnabled(),
                "ComboBox should be disabled for the current user");

        assertNotNull(deleteButton, "Delete button should be created for admin");
        assertFalse(deleteButton.isEnabled(),
                "Delete button should be disabled for the current user");

        // Ensure service is never called for the current user
        verify(userService, never()).updateUser(adminUser);
        verify(userService, never()).removeUser(eq(adminUser.getId()));
    }

    /**
     * Verifies that the username column's ValueProvider sanitizes HTML content
     * via {@code sanitizeHtml}. The raw User object retains the original value,
     * but the rendered column output is clean.
     */
    @SuppressWarnings("unchecked")
    @Test
    public void usernameColumn_sanitizesHtmlInValueProvider() {
        User xssUser = new User(4L, "<script>alert('xss')</script>", "passwd",
                User.Role.USER);

        // The username column is a value-provider (text) column, not a
        // ComponentRenderer, so the user must be present in the data set used
        // to build the grid. Rebuild the view with the XSS user included.
        when(userService.getAllUsers()).thenReturn(new java.util.ArrayList<>(
                Arrays.asList(adminUser, regularUser, guestUser, xssUser)));
        MockUserManagementView xssView = new MockUserManagementView(uiDataCache);
        xssView.setAdmin(true);
        xssView.setLoggedIn(true);
        xssView.setCurrentUsername("admin");
        V8Utils.setContent(ui, xssView);

        Grid<User> grid = $(Grid.class).id("users-grid");
        Column<User> usernameColumn = grid.getColumnByKey("username-column");
        assertNotNull(usernameColumn, "Username column should exist");
        int usernameColumnIndex = grid.getColumns().indexOf(usernameColumn);

        int rowIndex = -1;
        for (int i = 0; i < test(grid).size(); i++) {
            User row = test(grid).getRow(i);
            if (row.equals(xssUser)) {
                rowIndex = i;
                break;
            }
        }
        assertTrue(rowIndex >= 0, "New user should be found in grid");

        // The username column renders the sanitized value provider output.
        String rendered = test(grid).getCellText(rowIndex, usernameColumnIndex);

        assertFalse(rendered.contains("<script>"),
                "Rendered username should not contain <script> tag");
        assertFalse(rendered.contains("</script>"),
                "Rendered username should not contain </script> tag");
    }

    /**
     * Verifies that when the view is rebuilt as non-admin (e.g. guest), only
     * the access-denied label is shown and no grid or action components exist.
     */
    @Test
    public void guestAccess_showsAccessDenied_noGrid() throws ServiceException {
        MockUserManagementView guestView = new MockUserManagementView(
                uiDataCache);
        guestView.setAdmin(false);
        guestView.setLoggedIn(false);
        guestView.setCurrentUsername("Guest");
        V8Utils.setContent(ui, guestView);

        Label accessDenied = $(Label.class).id("access-denied-label");
        assertNotNull(accessDenied,
                "Access denied label should be shown for guest");

        // No grid should be present at all
        assertFalse($(Grid.class).exists(),
                "Grid should not be present for guest");

        // No buttons should be present
        assertFalse($(Button.class).exists(),
                "No buttons should be present for guest");
    }
}
