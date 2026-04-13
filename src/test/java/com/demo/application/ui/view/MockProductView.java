package com.demo.application.ui.view;

import com.demo.application.service.AppDataCache;

/**
 * Mock implementation of ProductView for testing purposes. Fakes login handling
 * to depend only on LoginChangeEvents to allow testing of login-dependent
 * features without requiring actual authentication. Also provides a local
 * {@link DataSet} store so that {@link com.demo.application.ui.AppUI AppUI} is
 * not needed.
 */
public class MockProductView extends ProductView {
    private boolean loggedIn = false;
    private boolean admin = false;
    private String currentUsername;
    private DataSet rememberedDataSet = DataSet.MOCK;

    public MockProductView(AppDataCache appDataCache) {
        super(appDataCache);
    }

    @Override
    public void onLoginChange(LoginChangeEvent event) {
        loggedIn = event.isLoggedIn();
        admin = event.isLoggedIn()
                && event.getRole() == com.demo.application.data.User.Role.ADMIN;
        currentUsername = event.isLoggedIn() ? event.getUsername() : null;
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

    @Override
    protected DataSet getRememberedDataSet() {
        return rememberedDataSet;
    }

    @Override
    protected void setRememberedDataSet(DataSet dataSet) {
        rememberedDataSet = dataSet;
    }
}
