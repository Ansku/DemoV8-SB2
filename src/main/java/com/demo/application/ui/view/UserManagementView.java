package com.demo.application.ui.view;

import static com.demo.application.util.SanitizationUtil.sanitizeHtml;

import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;

import com.demo.application.data.User;
import com.demo.application.security.VaadinSessionSecurityContextHolder;
import com.demo.application.service.AppDataCache;
import com.demo.application.service.UIDataCache;
import com.demo.application.service.UserService;
import com.demo.application.ui.AppDataBroadcaster;
import com.demo.application.ui.AppDataBroadcaster.DataChangeListener;
import com.demo.application.ui.AppDataBroadcaster.EntityType;
import com.vaadin.featurepack.ui.Label;
import com.vaadin.featurepack.ui.Vaadin8ComboBox;
import com.vaadin.featurepack.ui.VerticalLayout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.Notification.Position;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.data.renderer.ComponentRenderer;

/**
 * Admin-only user management view that displays a Grid of all users and allows
 * administrators to edit user roles and delete users. Non-admin users are shown
 * an access-denied message (defense-in-depth).
 */
public class UserManagementView extends VerticalLayout
        implements LoginChangeListener {

    private static final Logger LOGGER = LoggerFactory
            .getLogger(UserManagementView.class);

    /**
     * Listener registered with the {@link AppDataBroadcaster} to receive
     * cross-UI data change notifications. Stored as a field so the same
     * instance can be unregistered on detach.
     */
    private final AppDataBroadcaster.DataChangeListener broadcastListener = new DataChangeListener() {
        @Override
        public void onDataChanged(EntityType... changedTypes) {
            // This listener is only registered for user changes, so no need
            // to check the types.
            onUserDataChanged();
        }

        @Override
        public List<EntityType> registeredTypes() {
            return Arrays.asList(EntityType.USER);
        }
    };

    private transient final AppDataCache appDataCache;
    private transient final UserService userService;
    private transient final UIDataCache uiDataCache;

    private Grid<User> grid;
    private Label accessDeniedLabel;
    private VerticalLayout contentLayout;

    /**
     * Creates a new UserManagementView.
     *
     * @param uiDataCache
     *            the shared UI data cache
     */
    public UserManagementView(UIDataCache uiDataCache) {
        super();
        setMargin(false);

        this.uiDataCache = uiDataCache;
        appDataCache = uiDataCache.getAppDataCache();
        userService = appDataCache.getUserService();
    }

    @Override
    public void attach() {
        buildView();
        AppDataBroadcaster.register(broadcastListener);
    }

    @Override
    public void detach() {
        AppDataBroadcaster.unregister(broadcastListener);
    }

    private void buildView() {
        removeAll();

        if (!isAdmin()) {
            LOGGER.warn("user_management_access_denied: user is not admin");
            accessDeniedLabel = new Label(
                    "Access Denied. You must be an administrator to view this page.");
            accessDeniedLabel.setId("access-denied-label");
            add(accessDeniedLabel);
            return;
        }

        LOGGER.info("user_management_view_opened");

        contentLayout = new VerticalLayout();
        contentLayout.setMargin(false);

        Label titleLabel = new Label("User Management");
        titleLabel.setId("user-management-title");

        Label gridTitle = new Label("Users");
        gridTitle.setId("grid-title");

        grid = new Grid<>();
        grid.setId("users-grid");
        grid.setSizeFull();

        grid.addColumn(user -> sanitizeHtml(user.getUsername()))
                .setHeader("Username").setKey("username-column")
                .setResizable(true);

        grid.addColumn(
                user -> user.getRole() != null ? user.getRole().toString() : "")
                .setHeader("Role").setKey("role-column").setResizable(true);

        grid.addColumn(new ComponentRenderer<Vaadin8ComboBox<User.Role>, User>(
                user -> createRoleComboBox(user))).setHeader("Change Role")
                .setKey("change-role-column");
        grid.addColumn(new ComponentRenderer<Button, User>(
                user -> createDeleteButton(user))).setHeader("Actions")
                .setKey("actions-column");

        contentLayout.add(titleLabel, gridTitle, grid);
        add(contentLayout);

        refreshGrid();
    }

    /**
     * Creates a ComboBox for changing a user's role. Self-demotion is prevented
     * by disabling the combo box for the currently logged-in admin.
     *
     * @param user
     *            the user whose role can be changed
     * @return the role change ComboBox
     */
    private Vaadin8ComboBox<User.Role> createRoleComboBox(User user) {
        Vaadin8ComboBox<User.Role> roleCombo = new Vaadin8ComboBox<>();
        roleCombo.setItems(Arrays.asList(User.Role.USER, User.Role.ADMIN));
        roleCombo.setClearButtonVisible(false);
        roleCombo.setValue(user.getRole());
        roleCombo.setWidth("120px");

        // Prevent self-demotion
        if (isCurrentUser(user)) {
            roleCombo.setEnabled(false);
            roleCombo.setTooltipText("You cannot change your own role");
        }

        roleCombo.addValueChangeListener(event -> {
            if (event.isFromClient()) {
                User.Role newRole = event.getValue();
                if (newRole == null) {
                    return;
                }
                try {
                    user.setRole(newRole);
                    userService.updateUser(user);
                    LOGGER.info(
                            "user_role_changed: targetUserId={}, newRole={}",
                            user.getId(), newRole);
                    Notification
                            .show("Role updated for "
                                    + sanitizeHtml(user.getUsername()), 5000,
                                    Position.BOTTOM_END)
                            .addThemeVariants(NotificationVariant.INFO);

                    // Refresh the shared cache and broadcast to all UIs
                    appDataCache.refreshUsers();
                } catch (Exception ex) {
                    LOGGER.error(
                            "user_role_change_failed: targetUserId={}, error={}",
                            user.getId(), ex.getMessage());
                    Notification
                            .show("Failed to update role: " + ex.getMessage())
                            .addThemeVariants(NotificationVariant.ERROR);
                    refreshGrid();
                }
            }
        });

        return roleCombo;
    }

    /**
     * Creates a delete button for a user row. Self-deletion is prevented by
     * disabling the button for the currently logged-in admin.
     *
     * @param user
     *            the user to delete
     * @return the delete button
     */
    private Button createDeleteButton(User user) {
        Button deleteButton = new Button("Delete");
        deleteButton.addClassName("danger");

        // Prevent self-deletion
        if (isCurrentUser(user)) {
            deleteButton.setEnabled(false);
            deleteButton.setTooltipText("You cannot delete your own account");
        }

        deleteButton.addClickListener(event -> {
            if (!isAdmin()) {
                Notification.show("Access denied.")
                        .addThemeVariants(NotificationVariant.ERROR);
                return;
            }
            try {
                String deletedUsername = sanitizeHtml(user.getUsername());
                userService.removeUser(user.getId());
                LOGGER.info("user_deleted: targetUserId={}, username={}",
                        user.getId(), deletedUsername);
                Notification
                        .show("User '" + deletedUsername + "' deleted.", 5000,
                                Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.INFO);

                // Refresh the shared cache and broadcast to all UIs
                appDataCache.refreshUsers();
            } catch (Exception ex) {
                LOGGER.error("user_delete_failed: targetUserId={}, error={}",
                        user.getId(), ex.getMessage());
                Notification.show("Failed to delete user: " + ex.getMessage())
                        .addThemeVariants(NotificationVariant.ERROR);
                refreshGrid();
            }
        });

        return deleteButton;
    }

    /**
     * Refreshes the Grid with the latest user data from the service.
     */
    private void refreshGrid() {
        if (grid != null) {
            List<User> users = userService.getAllUsers();
            grid.setItems(users);
        }
    }

    /**
     * Checks whether the given user is the currently logged-in user.
     *
     * @param user
     *            the user to check
     * @return {@code true} if the user matches the current session user
     */
    private boolean isCurrentUser(User user) {
        if (user == null || user.getUsername() == null) {
            return false;
        }
        return user.getUsername().equals(getCurrentUsername());
    }

    /**
     * Returns the username of the currently logged-in user from the session
     * security context. Can be overridden in tests.
     *
     * @return the current username, or {@code null} if not authenticated
     */
    protected String getCurrentUsername() {
        Authentication authentication = VaadinSessionSecurityContextHolder
                .getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            return null;
        }
        return authentication.getPrincipal().toString();
    }

    /**
     * Checks whether the current user has the ADMIN role. Can be overridden in
     * tests where no {@link UIDataCache} is available.
     *
     * @return {@code true} if the current user is an admin
     */
    protected boolean isAdmin() {
        if (uiDataCache != null) {
            return uiDataCache.isAdmin();
        }
        return false;
    }

    /**
     * Checks whether a real user (not guest) is currently logged in. Can be
     * overridden in tests where no {@link UIDataCache} is available.
     *
     * @return {@code true} if the current user is authenticated
     */
    protected boolean isLoggedIn() {
        if (uiDataCache != null) {
            return uiDataCache.isLoggedIn();
        }
        return false;
    }

    public void onUserDataChanged() {
        final UI ui = getUI().orElse(null);
        if (ui == null) {
            return;
        }
        ui.access(() -> {
            List<User> dbUsers = appDataCache.getUsers();
            grid.setItems(dbUsers);
            refreshGrid();
            LOGGER.info(
                    "user_management_view_refreshed_via_broadcast: userCount={}",
                    dbUsers.size());
        });
    }

    /** {@inheritDoc} */
    @Override
    public void onLoginChange(LoginChangeEvent event) {
        LOGGER.info("login_change: loggedIn={}, username={}, role={}",
                event.isLoggedIn(), event.getUsername(), event.getRole());
        if (event.getRole() != User.Role.ADMIN) {
            // Role was revoked mid-session — rebuild the view to show access
            // denied
            buildView();
        }
    }
}
