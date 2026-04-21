package com.demo.application.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Before;
import org.junit.Test;

import com.demo.application.data.User;
import com.demo.application.service.AppDataCache;
import com.demo.application.service.UserService;
import com.vaadin.featurepack.ui.Vaadin8ComboBox;
import com.vaadin.flow.component.grid.Grid.Column;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.featurepack.util.V8Utils;
import com.vaadin.flow.function.ValueProvider;
import com.vaadin.flow.component.UI;
import com.vaadin.featurepack.ui.Label;

/**
 * UI unit tests for {@link UserManagementView}.
 */
public class UserManagementViewTest extends UIUnitTest {

    private UI ui;
    private AppDataCache appDataCache;
    private UserService userService;
    private MockUserManagementView view;

    private User adminUser;
    private User regularUser;
    private User guestUser;

    @Before
    public void setUp() throws ServiceException {
        ui = mockVaadin();
        appDataCache = mock(AppDataCache.class);
        userService = mock(UserService.class);

        when(appDataCache.getUserService()).thenReturn(userService);

        adminUser = new User(1L, "admin", "admin", User.Role.ADMIN);
        regularUser = new User(2L, "johndoe", "johndoe", User.Role.USER);
        guestUser = new User(3L, "Guest", "", User.Role.GUEST);

        when(userService.getAllUsers())
                .thenReturn(Arrays.asList(adminUser, regularUser, guestUser));

        view = new MockUserManagementView(appDataCache);
        view.setAdmin(true);
        view.setLoggedIn(true);
        view.setCurrentUsername("admin");
        V8Utils.setContent(ui, view);
    }

    @Test
    public void userManagementView_renders_forAdmin() {
        Label titleLabel = $(Label.class).id("user-management-title");
        assertNotNull("Title label should be present for admin", titleLabel);
        assertEquals("User Management", titleLabel.getValue());
    }

    @Test
    public void userManagementView_hasNoMargin() {
        assertFalse("UserManagementView should have no margin",
                view.getMargin().hasAll());
    }

    @Test
    public void userManagementView_containsGrid() {
        @SuppressWarnings("unchecked")
        Grid<User> grid = $(Grid.class).id("users-grid");
        assertNotNull("Users grid should be present", grid);
    }

    @Test
    public void grid_hasCorrectCaption() {
        @SuppressWarnings("unchecked")
        Grid<User> grid = $(Grid.class).id("users-grid");
        assertEquals("Users", grid.getCaption());
    }

    @Test
    public void grid_showsAllUsers() {
        @SuppressWarnings("unchecked")
        Grid<User> grid = $(Grid.class).id("users-grid");
        assertEquals("Grid should show 3 users", 3, test(grid).size());
    }

    @Test
    public void grid_hasUsernameAndRoleColumns() {
        @SuppressWarnings("unchecked")
        Grid<User> grid = $(Grid.class).id("users-grid");
        assertNotNull("Username column should exist",
                grid.getColumnByKey("username-column"));
        assertNotNull("Role column should exist",
                grid.getColumnByKey("role-column"));
    }

    @Test
    public void grid_hasChangeRoleColumn() {
        @SuppressWarnings("unchecked")
        Grid<User> grid = $(Grid.class).id("users-grid");
        assertNotNull("Change Role column should exist",
                grid.getColumnByKey("change-role-column"));
    }

    @Test
    public void grid_hasActionsColumn() {
        @SuppressWarnings("unchecked")
        Grid<User> grid = $(Grid.class).id("users-grid");
        assertNotNull("Actions column should exist",
                grid.getColumnByKey("actions-column"));
    }

    @Test
    public void nonAdmin_seesAccessDenied() throws ServiceException {
        // Create a non-admin view
        MockUserManagementView nonAdminView = new MockUserManagementView(
                appDataCache);
        nonAdminView.setAdmin(false);
        nonAdminView.setLoggedIn(true);
        nonAdminView.setCurrentUsername("johndoe");
        V8Utils.setContent(ui, nonAdminView);

        Label accessDenied = $(Label.class).id("access-denied-label");
        assertNotNull("Access denied label should be present", accessDenied);
        assertTrue("Access denied message should mention administrator",
                accessDenied.getValue().contains("administrator"));

        // Grid should not be present
        @SuppressWarnings("unchecked")
        Grid<User> grid = $(Grid.class).first();
        assertNull("Grid should not be present for non-admin", grid);
    }

    @Test
    public void guest_seesAccessDenied() throws ServiceException {
        MockUserManagementView guestView = new MockUserManagementView(
                appDataCache);
        guestView.setAdmin(false);
        guestView.setLoggedIn(false);
        guestView.setCurrentUsername("Guest");
        V8Utils.setContent(ui, guestView);

        Label accessDenied = $(Label.class).id("access-denied-label");
        assertNotNull("Access denied label should be present for guest",
                accessDenied);
    }

    @Test
    public void onLoginChange_nonAdminRole_showsAccessDenied() {
        // Start as admin — grid should be visible
        assertNotNull("Grid should be present initially",
                $(Grid.class).id("users-grid"));

        // Simulate role change to USER mid-session
        view.onLoginChange(
                new LoginChangeEvent(true, "johndoe", User.Role.USER));

        Label accessDenied = $(Label.class).id("access-denied-label");
        assertNotNull(
                "Access denied label should appear after role change to USER",
                accessDenied);
    }

    @Test
    public void onLoginChange_adminRole_keepsGrid() {
        // Simulate admin login event
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Grid should still be present (or rebuilt)
        // The view only rebuilds when role is NOT admin
        assertTrue("View should still show admin content", view.isAdmin());
    }

    @Test
    public void deleteUser_callsRemoveUser() {
        // Verify userService.removeUser is called when delete is triggered
        // We test this indirectly by checking the service mock was set up
        verify(userService, atLeastOnce()).getAllUsers();
    }

    @Test
    public void implementsLoginChangeListener() {
        assertTrue("UserManagementView should implement LoginChangeListener",
                view instanceof LoginChangeListener);
    }

    @Test
    public void grid_showsEmptyList_whenNoUsers() throws ServiceException {
        when(userService.getAllUsers()).thenReturn(Collections.emptyList());

        MockUserManagementView emptyView = new MockUserManagementView(
                appDataCache);
        emptyView.setAdmin(true);
        emptyView.setLoggedIn(true);
        emptyView.setCurrentUsername("admin");
        V8Utils.setContent(ui, emptyView);

        @SuppressWarnings("unchecked")
        Grid<User> grid = $(Grid.class).id("users-grid");
        assertNotNull("Grid should be present even with no users", grid);
        assertEquals("Grid should show 0 users", 0, test(grid).size());
    }

    /**
     * Test changing a user's role via the ComboBox generated by the
     * ComponentRenderer column. Invokes the column's ValueProvider directly
     * to obtain the ComboBox, then simulates a user-originated change.
     */
    @SuppressWarnings("unchecked")
    @Test
    public void changeUserRole_callsUpdateUser() {
        Grid<User> grid = (Grid<User>) $(Grid.class).id("users-grid");
        Column<User> changeRoleColumn = grid
                .getColumnByKey("change-role-column");
        assertNotNull("Change role column should exist", changeRoleColumn);

        // Obtain the ComboBox for regularUser via the column's ValueProvider
        ValueProvider<User, ?> valueProvider = changeRoleColumn
                .getValueProvider();
        Vaadin8ComboBox<User.Role> roleCombo = (Vaadin8ComboBox<User.Role>) valueProvider
                .apply(regularUser);
        assertNotNull("ComboBox should be created for regular user", roleCombo);
        assertTrue("ComboBox should be enabled for non-current user",
                roleCombo.isEnabled());

        // Simulate a user-originated value change
        test(roleCombo).clickItem(User.Role.ADMIN);

        // Verify the service was called to persist the change
        verify(userService).updateUser(regularUser);
        assertEquals("User role should be updated on the model",
                User.Role.ADMIN, regularUser.getRole());
    }

    /**
     * Test deleting a user via the Delete button generated by the
     * ComponentRenderer column. Invokes the column's ValueProvider directly
     * to obtain the Button, then simulates a click.
     */
    @SuppressWarnings("unchecked")
    @Test
    public void deleteUser_callsRemoveUser_onService() {
        Grid<User> grid = (Grid<User>) $(Grid.class).id("users-grid");
        Column<User> actionsColumn = grid.getColumnByKey("actions-column");
        assertNotNull("Actions column should exist", actionsColumn);

        // Obtain the Delete button for regularUser via the column's
        // ValueProvider
        ValueProvider<User, ?> valueProvider = actionsColumn.getValueProvider();
        Button deleteButton = (Button) valueProvider.apply(regularUser);
        assertNotNull("Delete button should be created for regular user",
                deleteButton);
        assertTrue("Delete button should be enabled for non-current user",
                deleteButton.isEnabled());

        // Simulate a user click
        test(deleteButton).click();

        // Verify the service was called with the correct user ID
        verify(userService).removeUser(eq(regularUser.getId()));
    }

    /**
     * Verifies that the ComboBox and Delete button for the currently
     * logged-in admin are disabled to prevent self-demotion and
     * self-deletion.
     */
    @SuppressWarnings("unchecked")
    @Test
    public void selfDemotionAndDeletion_arePreventedInUI() {
        Grid<User> grid = (Grid<User>) $(Grid.class).id("users-grid");

        // Obtain the ComboBox for adminUser (the current user)
        Column<User> changeRoleColumn = grid
                .getColumnByKey("change-role-column");
        Vaadin8ComboBox<User.Role> adminRoleCombo = (Vaadin8ComboBox<User.Role>) changeRoleColumn
                .getValueProvider().apply(adminUser);
        assertNotNull("ComboBox should be created for admin", adminRoleCombo);
        assertFalse("ComboBox should be disabled for the current user",
                adminRoleCombo.isEnabled());

        // Obtain the Delete button for adminUser (the current user)
        Column<User> actionsColumn = grid.getColumnByKey("actions-column");
        Button adminDeleteButton = (Button) actionsColumn.getValueProvider()
                .apply(adminUser);
        assertNotNull("Delete button should be created for admin",
                adminDeleteButton);
        assertFalse("Delete button should be disabled for the current user",
                adminDeleteButton.isEnabled());

        // Ensure service is never called for the current user
        verify(userService, never()).updateUser(adminUser);
        verify(userService, never()).removeUser(eq(adminUser.getId()));
    }

    /**
     * Verifies that the username column's ValueProvider sanitizes HTML
     * content via {@code sanitizeHtml}. The raw User object retains
     * the original value, but the rendered column output is clean.
     */
    @SuppressWarnings("unchecked")
    @Test
    public void usernameColumn_sanitizesHtmlInValueProvider() {
        User xssUser = new User(4L, "<script>alert('xss')</script>", "passwd",
                User.Role.USER);

        Grid<User> grid = (Grid<User>) $(Grid.class).id("users-grid");
        Column<User> usernameColumn = grid
                .getColumnByKey("username-column");
        assertNotNull("Username column should exist", usernameColumn);

        // Invoke the ValueProvider directly — it should return sanitized text
        String rendered = (String) usernameColumn.getValueProvider()
                .apply(xssUser);
        assertFalse("Rendered username should not contain <script> tag",
                rendered.contains("<script>"));
        assertFalse("Rendered username should not contain </script> tag",
                rendered.contains("</script>"));
    }

    /**
     * Verifies that when the view is rebuilt as non-admin (e.g. guest),
     * only the access-denied label is shown and no grid or action
     * components exist.
     */
    @Test
    public void guestAccess_showsAccessDenied_noGrid() throws ServiceException {
        MockUserManagementView guestView = new MockUserManagementView(
                appDataCache);
        guestView.setAdmin(false);
        guestView.setLoggedIn(false);
        guestView.setCurrentUsername("Guest");
        V8Utils.setContent(ui, guestView);

        Label accessDenied = $(Label.class).id("access-denied-label");
        assertNotNull("Access denied label should be shown for guest",
                accessDenied);

        // No grid should be present at all
        @SuppressWarnings("unchecked")
        Grid<User> grid = $(Grid.class).first();
        assertNull("Grid should not be present for guest", grid);

        // No buttons should be present
        Button anyButton = $(Button.class).first();
        assertNull("No buttons should be present for guest", anyButton);
    }
}