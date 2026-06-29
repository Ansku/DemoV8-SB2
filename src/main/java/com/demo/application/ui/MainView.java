package com.demo.application.ui;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;

import com.demo.application.data.User;
import com.demo.application.security.SecurityLog;
import com.demo.application.security.UserIdentity;
import com.demo.application.security.VaadinSessionSecurityContextHolder;
import com.demo.application.service.UIDataCache;
import com.demo.application.service.UserService;
import com.demo.application.ui.view.AboutView;
import com.demo.application.ui.view.CategoryView;
import com.demo.application.ui.view.HelloView;
import com.demo.application.ui.view.LoginChangeEvent;
import com.demo.application.ui.view.LoginChangeListener;
import com.demo.application.ui.view.ProductView;
import com.demo.application.ui.view.UserManagementView;
import com.vaadin.featurepack.ui.Alignment;
import com.vaadin.featurepack.ui.HorizontalLayout;
import com.vaadin.featurepack.ui.Label;
import com.vaadin.featurepack.ui.Vaadin8ComboBox;
import com.vaadin.featurepack.ui.VerticalLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.popover.Popover;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;

@SpringComponent
@UIScope
@Route
@AnonymousAllowed
public class MainView extends VerticalLayout {

    private static final Logger LOGGER = LoggerFactory
            .getLogger(MainView.class);

    private static final String CUSTOM_BG = "custom-bg";

    private transient final UserService userService;
    private transient final UIDataCache uiDataCache;

    private Label userLabel;

    private Button loginToggle;

    private Popover loginPopup;

    private Button registerButton;

    private Popover registerPopup;

    private Vaadin8ComboBox<String> usernameSelect;

    private Component currentView;

    private Button usersBtn;

    public MainView(UIDataCache uiDataCache) {
        super();
        // VerticalLayout:
        // setMargin(true) and setSpacing(true) on by default
        // full width by default

        // a bit darker background so that borderless fields can be white
        setStyleName(CUSTOM_BG);

        this.uiDataCache = uiDataCache;
        userService = uiDataCache.getAppDataCache().getUserService();
    }

    @Override
    public void attach() {
        // Ensure the security context is properly initialized for the current
        // request.
        if (uiDataCache != null) {
            uiDataCache.restoreSecurityContextForCurrentRequest();
        }
        removeAll();
        init();
        refreshLoginStatus();
    }

    protected void init() {
        // quick-n-dirty navigation bar
        final HorizontalLayout navBar = new HorizontalLayout();
        // HorizontalLayout:
        // setMargin(false) and setSpacing(true) on by default
        // undefined width by default
        navBar.setId("main-nav");
        navBar.setWidthFull();

        // sub-view content container below the nav bar
        // single element content expected, no need for bells and whistles
        final Div subViewContent = new Div();
        subViewContent.setId("subview-content");
        subViewContent.setWidthFull(); // every layer must be full width

        // nav bar contents and sub-view content initialization logic,
        // random view names
        Label versionLabel = new Label("V25 / SB4");
        versionLabel.setId("nav-version");

        Button helloBtn = new Button("Hello",
                e -> showView(new HelloView(), subViewContent));
        helloBtn.setId("nav-hello");
        Button aboutBtn = new Button("About",
                e -> showView(createAboutView(), subViewContent));
        aboutBtn.setId("nav-about");
        Button categoryBtn = new Button("Categories",
                e -> showView(createCategoryView(), subViewContent));
        categoryBtn.setId("nav-categories");
        Button productBtn = new Button("Products",
                e -> showView(createProductView(), subViewContent));
        productBtn.setId("nav-products");

        usersBtn = new Button("Users",
                e -> showView(createUserManagementView(), subViewContent));
        usersBtn.setId("nav-users");
        usersBtn.setVisible(false); // hidden until admin logs in

        HorizontalLayout loginLayout = createLoginLayout();
        loginLayout.setId("nav-login-layout");

        // build the main view
        navBar.add(versionLabel, helloBtn, aboutBtn, categoryBtn, productBtn,
                usersBtn, loginLayout);
        navBar.setComponentAlignment(versionLabel, Alignment.MIDDLE_LEFT);
        navBar.setComponentAlignment(loginLayout, Alignment.MIDDLE_RIGHT);
        navBar.setExpandRatio(loginLayout, 1.0f);

        add(navBar, subViewContent);

        // show initial sub-view
        showView(new HelloView(), subViewContent);
    }

    protected ProductView createProductView() {
        return new ProductView(uiDataCache);
    }

    protected CategoryView createCategoryView() {
        return new CategoryView(uiDataCache);
    }

    protected UserManagementView createUserManagementView() {
        return new UserManagementView(uiDataCache);
    }

    protected AboutView createAboutView() {
        return new AboutView(uiDataCache);
    }

    /**
     * Checks whether a real user (not guest) is currently logged in. Delegates
     * to {@link UIDataCache} in production; falls back to the security context
     * directly when no {@link UIDataCache} is available (e.g. in unit tests).
     *
     * @return {@code true} if the current user is not a guest
     */
    private boolean isLoggedIn() {
        if (uiDataCache != null) {
            return uiDataCache.isLoggedIn();
        }
        // Fallback for unit tests where the UI is not an UIDataCache
        String username = getCurrentUsername();
        return username != null && !UserIdentity.GUEST_USER_ID.equals(username);
    }

    /**
     * Creates the login area for the navigation bar. Contains a user label and
     * a single button. When logged out, the button opens a {@link Popover} with
     * a username selector and Login/Cancel actions. When logged in, the button
     * directly logs the user out.
     *
     * @return the login area layout
     */
    private HorizontalLayout createLoginLayout() {
        userLabel = new Label(getUserText());
        userLabel.setId("nav-user");

        loginPopup = new Popover(createLoginPopupContent());
        loginPopup.setId("nav-login-popup");
        // loginPopup.setHideOnMouseOut(false);

        loginToggle = new Button();
        loginToggle.setId("nav-login");
        loginToggle.addClickListener(click -> {
            if (isLoggedIn()) {
                // Logged in: button logs out directly
                loginGuest();
                refreshLoginStatus();
            } else {
                // Logged out (guest): button opens login popup
                loginPopup.open();
            }
        });

        registerPopup = new Popover(createRegisterPopupContent());
        registerPopup.setId("nav-register-popup");
        // registerPopup.setHideOnMouseOut(false);

        registerButton = new Button("Register");
        registerButton.setId("nav-register");
        registerButton.addClickListener(click -> {
            registerPopup.open();
        });

        HorizontalLayout loginArea = new HorizontalLayout(userLabel, loginPopup,
                registerPopup, loginToggle, registerButton);
        loginArea.setComponentAlignment(userLabel, Alignment.MIDDLE_LEFT);
        loginArea.setComponentAlignment(loginToggle, Alignment.MIDDLE_LEFT);
        loginArea.setComponentAlignment(registerButton, Alignment.MIDDLE_LEFT);
        return loginArea;
    }

    private Component createLoginPopupContent() {
        if (isLoggedIn()) {
            // Logged in: button logs out directly
            loginGuest();
            refreshLoginStatus();
            new Text("Logged out.");
        }
        VerticalLayout popupContent = new VerticalLayout();
        popupContent.setMargin(true);
        popupContent.setSpacing(true);

        // Popup content (persists across open/close)
        usernameSelect = new Vaadin8ComboBox<>();
        usernameSelect.setId("nav-login-username");
        usernameSelect.setClearButtonVisible(true);
        usernameSelect.setPlaceholder("Select user");
        usernameSelect.setWidth("160px");
        usernameSelect.setItems(loadAllUsernames());

        Button popupLoginButton = new Button("Login");
        popupLoginButton.setId("nav-popup-login");

        Button popupCancelButton = new Button("Cancel");
        popupCancelButton.setId("nav-popup-cancel");

        HorizontalLayout popupButtons = new HorizontalLayout(popupLoginButton,
                popupCancelButton);

        popupContent.add(usernameSelect, popupButtons);

        // Login button logic
        popupLoginButton.addClickListener(click -> {
            String selected = usernameSelect.getValue();
            if (selected == null || selected.trim().isEmpty()) {
                // NO-OP
                return;
            }

            String previousUserId = getCurrentUsername();
            User resolvedUser = resolveExistingUser(selected);

            if (resolvedUser == null) {
                // Keep behavior deterministic: don't "invent" a user.
                LOGGER.warn(
                        "user_switch_rejected: not found, "
                                + "previous userId={}, attempted username={}",
                        previousUserId, safeForLog(selected));
                refreshLoginStatus();
                return;
            }

            // Verify password (currently username.toLowerCase(), matching
            // the convention used during registration).
            if (userService != null && !userService.verifyPassword(
                    selected.trim().toLowerCase(), resolvedUser)) {
                LOGGER.warn(
                        "user_login_rejected: password mismatch, "
                                + "previous userId={}, attempted username={}",
                        previousUserId, safeForLog(selected));
                refreshLoginStatus();
                return;
            }

            String resolvedUserId = resolvedUser.getUsername();
            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    resolvedUserId, "N/A", AuthorityUtils.createAuthorityList(
                            "ROLE_" + resolvedUser.getRole().name()));
            VaadinSessionSecurityContextHolder
                    .setAuthentication(authentication);
            SecurityLog.syncMdcFromAuthentication(authentication);

            LOGGER.info(
                    "user_switch_attempt: "
                            + "previous userId={}, target username={}",
                    previousUserId, safeForLog(selected));

            usernameSelect.setValue(null);
            loginPopup.close();
            refreshLoginStatus();
        });

        // Cancel button logic: reset contents and close popup
        popupCancelButton.addClickListener(click -> {
            usernameSelect.setValue(null);
            loginPopup.close();
        });

        return popupContent;
    }

    /**
     * Creates the content for the registration popup. Contains a username text
     * field with live validation and Save/Cancel buttons. When a new user is
     * successfully created, the registration popup closes and the login popup
     * opens with the new username pre-selected.
     *
     * @return the registration popup content component
     */
    private Component createRegisterPopupContent() {
        VerticalLayout popupContent = new VerticalLayout();
        popupContent.setMargin(true);
        popupContent.setSpacing(true);

        TextField newUsernameField = new TextField("Username");
        newUsernameField.setId("nav-register-username");
        newUsernameField.setPlaceholder("Enter new username");
        newUsernameField.setWidth("200px");
        newUsernameField.setMaxLength(20);

        Label validationLabel = new Label();
        validationLabel.setId("nav-register-validation");
        validationLabel.setVisible(false);
        validationLabel.addClassName("v-label-failure");

        Button saveButton = new Button("Save");
        saveButton.setId("nav-register-save");
        saveButton.setEnabled(false);

        Button cancelButton = new Button("Cancel");
        cancelButton.setId("nav-register-cancel");

        HorizontalLayout popupButtons = new HorizontalLayout(saveButton,
                cancelButton);

        popupContent.add(newUsernameField, validationLabel, popupButtons);

        // Live validation on value change
        newUsernameField.addValueChangeListener(event -> {
            String value = event.getValue();
            String error = validateNewUsername(value);
            if (error != null) {
                validationLabel.setValue(error);
                validationLabel.setVisible(true);
                saveButton.setEnabled(false);
            } else {
                validationLabel.setVisible(false);
                saveButton.setEnabled(true);
            }
        });

        // Save button logic: create user and open login popup
        saveButton.addClickListener(click -> {
            String username = newUsernameField.getValue();
            if (username == null) {
                return;
            }
            username = username.trim();

            // Re-validate before saving
            String error = validateNewUsername(username);
            if (error != null) {
                validationLabel.setValue(error);
                validationLabel.setVisible(true);
                saveButton.setEnabled(false);
                return;
            }

            try {
                User newUser = new User();
                newUser.setUsername(username);
                newUser.setPasswd(
                        userService.encodePassword(username.toLowerCase()));
                newUser.setRole(User.Role.USER);
                userService.updateUser(newUser);

                LOGGER.info("user_registered: username={}",
                        safeForLog(username));

                // Reset registration popup
                newUsernameField.clear();
                validationLabel.setVisible(false);
                saveButton.setEnabled(false);
                registerPopup.close();

                // Refresh login popup ComboBox and pre-select the new user
                usernameSelect.setItems(loadAllUsernames());
                usernameSelect.setValue(username);
                loginPopup.open();

                Notification
                        .show("User '" + username
                                + "' registered successfully. Please log in.",
                                5000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.INFO);
            } catch (IllegalArgumentException ex) {
                LOGGER.warn("user_registration_failed: username={}, reason={}",
                        safeForLog(username), ex.getMessage());
                validationLabel
                        .setValue("Registration failed: " + ex.getMessage());
                validationLabel.setVisible(true);
                saveButton.setEnabled(false);
            }
        });

        // Cancel button logic: reset and close popup
        cancelButton.addClickListener(click -> {
            newUsernameField.clear();
            validationLabel.setVisible(false);
            saveButton.setEnabled(false);
            registerPopup.close();
        });

        return popupContent;
    }

    /**
     * Validates a new username for registration against entity constraints and
     * uniqueness.
     *
     * @param username
     *            the candidate username
     * @return an error message if validation fails, or {@code null} if valid
     */
    private String validateNewUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return "Username is required";
        }
        String trimmed = username.trim();
        if (trimmed.length() < 5) {
            return "Username must be at least 5 characters";
        }
        if (trimmed.length() > 20) {
            return "Username must be at most 20 characters";
        }
        User existing = resolveExistingUser(trimmed);
        if (existing != null) {
            return "Username is already in use";
        }
        return null;
    }

    private String getUserText() {
        String username = getCurrentUsername();
        User.Role role = getCurrentUserRole();
        if (username == null || username.trim().isEmpty()) {
            username = UserIdentity.GUEST_USER_ID;
        }
        if (role == null) {
            role = User.Role.GUEST;
        }
        return "User: " + username + " (" + role + ")";
    }

    private User resolveExistingUser(String username) {
        if (userService == null) {
            return null;
        }
        String trimmed = username != null ? username.trim() : "";
        if (trimmed.isEmpty()) {
            return null;
        }
        return userService.findByUsername(trimmed).orElse(null);
    }

    private User.Role getCurrentUserRole() {
        String username = getCurrentUsername();
        if (username == null || UserIdentity.GUEST_USER_ID.equals(username)) {
            return User.Role.GUEST;
        }
        // Extract role from Spring Security authorities first
        Authentication authentication = VaadinSessionSecurityContextHolder
                .getAuthentication();
        if (authentication != null) {
            for (GrantedAuthority authority : authentication.getAuthorities()) {
                String auth = authority.getAuthority();
                if (auth != null && auth.startsWith("ROLE_")) {
                    String roleName = auth.substring("ROLE_".length());
                    try {
                        return User.Role.valueOf(roleName);
                    } catch (IllegalArgumentException ignored) {
                        // Unknown role in authorities — fall through
                    }
                }
            }
        }
        // Fallback: resolve from the repository
        User resolved = resolveExistingUser(username);
        if (resolved == null) {
            return User.Role.GUEST;
        }
        return resolved.getRole();
    }

    /**
     * Returns the username of the currently authenticated user. Delegates to
     * {@link UIDataCache} in production; falls back to the security context
     * directly when no {@link UIDataCache} is available (e.g. in unit tests).
     *
     * @return the current username, or {@link UserIdentity#GUEST_USER_ID}
     */
    private String getCurrentUsername() {
        if (uiDataCache != null) {
            String username = uiDataCache.getCurrentUsername();
            return username != null ? username : UserIdentity.GUEST_USER_ID;
        }
        // Fallback for unit tests where the UI is not a UIDataCache
        Authentication authentication = VaadinSessionSecurityContextHolder
                .getAuthentication();
        if (authentication == null) {
            LOGGER.debug("get_current_username_fallback: authentication=null");
            return UserIdentity.GUEST_USER_ID;
        }
        Object principal = authentication.getPrincipal();
        if (principal == null) {
            LOGGER.debug("get_current_username_fallback: principal=null");
            return UserIdentity.GUEST_USER_ID;
        }
        String value = principal.toString();
        if (value == null || value.trim().isEmpty()) {
            LOGGER.debug("get_current_username_fallback: principal=empty");
            return UserIdentity.GUEST_USER_ID;
        }
        return value.trim();
    }

    private static String safeForLog(String value) {
        // This is not proper input sanitization, just a quick way to avoid log
        // pollution in case of unexpected input.
        if (value == null) {
            return "null";
        }
        String trimmed = value.trim();
        if (trimmed.length() > 32) {
            return trimmed.substring(0, 32) + "...";
        }
        return trimmed;
    }

    private String loginGuest() {
        String previousUserId = getCurrentUsername();

        // Use anonymous authentication to represent Guest.
        Authentication guestAuth = new AnonymousAuthenticationToken("demo-key",
                UserIdentity.GUEST_USER_ID,
                AuthorityUtils.createAuthorityList("ROLE_GUEST"));
        VaadinSessionSecurityContextHolder.setAuthentication(guestAuth);
        SecurityLog.syncMdcFromAuthentication(guestAuth);

        LOGGER.info("user_logout: previous userId={}", previousUserId);
        return getUserText();
    }

    private void refreshLoginStatus() {
        if (userLabel != null && loginToggle != null
                && registerButton != null) {
            userLabel.setValue(getUserText());

            if (isLoggedIn()) {
                loginToggle.setText("Logout");
                registerButton.setVisible(false);
            } else {
                loginToggle.setText("Login");
                registerButton.setVisible(true);
            }

            // Show Users nav button only for admins
            if (usersBtn != null) {
                usersBtn.setVisible(getCurrentUserRole() == User.Role.ADMIN);
            }
        }
        fireLoginChangeEvent();
    }

    /**
     * Fires a {@link LoginChangeEvent} to the current subview if it implements
     * {@link LoginChangeListener}.
     */
    private void fireLoginChangeEvent() {
        if (currentView instanceof LoginChangeListener) {
            String username = getCurrentUsername();
            boolean loggedIn = isLoggedIn();
            User.Role role = getCurrentUserRole();
            LoginChangeEvent event = new LoginChangeEvent(loggedIn, username,
                    role);
            ((LoginChangeListener) currentView).onLoginChange(event);
            LOGGER.debug(
                    "login_change_event_fired: loggedIn={}, username={}, role={}",
                    loggedIn, username, role);
        }
    }

    private void showView(Component view, Div subViewContent) {
        subViewContent.removeAll();
        subViewContent.add(view);
        currentView = view;
    }

    private List<String> loadAllUsernames() {
        List<String> usernames = new ArrayList<>();
        if (userService == null) {
            return usernames;
        }
        for (User user : userService.getAllUsers()) {
            if (user != null && user.getUsername() != null
                    && !user.getUsername().trim().isEmpty()) {
                usernames.add(user.getUsername().trim());
            }
        }
        return usernames;
    }

    /**
     * for test only
     * @return
     */
    public Button getUsersBtn() {
        return usersBtn;
    }
}
