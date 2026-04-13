package com.demo.application.ui.view;

import java.io.Serializable;

/**
 * Listener interface for receiving {@link LoginChangeEvent} notifications when
 * the application's login state changes.
 * <p>
 * Views that need to react to login/logout (e.g. show or hide UI elements for
 * authenticated users) should implement this interface.
 */
@FunctionalInterface
public interface LoginChangeListener extends Serializable {

    /**
     * Called when the login state changes.
     *
     * @param event
     *            the event describing the new login state
     */
    public void onLoginChange(LoginChangeEvent event);
}
