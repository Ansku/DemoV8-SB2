package com.demo.application.ui.view;

import com.demo.application.data.User;
import com.demo.application.service.AppDataCache;

/**
 * Mock implementation of UserManagementView for testing purposes. Fakes login
 * and admin handling to depend only on LoginChangeEvents to allow testing of
 * role-dependent features without requiring actual authentication.
 */
public class MockUserManagementView extends UserManagementView {

    private boolean loggedIn = false;
    private boolean admin = false;
    private String currentUsername = "Guest";

    public MockUserManagementView(AppDataCache appDataCache) {
        super(appDataCache);
    }

    @Override
    public void onLoginChange(LoginChangeEvent event) {
        loggedIn = event.isLoggedIn();
        admin = event.getRole() == User.Role.ADMIN;
        currentUsername = event.getUsername();
        super.onLoginChange(event);
    }

    @Override
    public boolean isLoggedIn() {
        return loggedIn;
    }

    @Override
    public boolean isAdmin() {
        return admin;
    }

    @Override
    protected String getCurrentUsername() {
        return currentUsername;
    }

    /**
     * Sets the admin flag directly for test setup (e.g. before attach).
     *
     * @param admin
     *            whether the mock user is an admin
     */
    public void setAdmin(boolean admin) {
        this.admin = admin;
    }

    /**
     * Sets the logged-in flag directly for test setup (e.g. before attach).
     *
     * @param loggedIn
     *            whether the mock user is logged in
     */
    public void setLoggedIn(boolean loggedIn) {
        this.loggedIn = loggedIn;
    }

    /**
     * Sets the current username directly for test setup.
     *
     * @param username
     *            the username to use
     */
    public void setCurrentUsername(String username) {
        currentUsername = username;
    }
}
