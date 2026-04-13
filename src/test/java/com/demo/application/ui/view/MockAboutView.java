package com.demo.application.ui.view;

import com.demo.application.data.User;
import com.demo.application.service.AppDataCache;

/**
 * Mock implementation of AboutView for testing purposes. Fakes login handling
 * to depend only on LoginChangeEvents to allow testing of login-dependent
 * features without requiring actual authentication.
 */
public class MockAboutView extends AboutView {
    private boolean loggedIn = false;
    private boolean admin = false;

    public MockAboutView(AppDataCache appDataCache) {
        super(appDataCache);
    }

    @Override
    public void onLoginChange(LoginChangeEvent event) {
        loggedIn = event.isLoggedIn();
        admin = event.isLoggedIn()
                && event.getRole() == User.Role.ADMIN;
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
}
