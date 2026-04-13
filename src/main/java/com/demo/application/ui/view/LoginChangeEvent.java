package com.demo.application.ui.view;

import java.io.Serializable;
import java.util.Objects;

import com.demo.application.data.User;

/**
 * Event fired when the login state of the application changes, e.g. when a
 * user logs in or out.
 */
public class LoginChangeEvent implements Serializable {

    private final boolean loggedIn;
    private final String username;
    private final User.Role role;

    /**
     * Creates a new login change event.
     *
     * @param loggedIn
     *            {@code true} if the user is now logged in, {@code false} if
     *            the user has logged out (guest)
     * @param username
     *            the current username after the change (never {@code null})
     * @param role
     *            the current user role after the change (never {@code null})
     */
    public LoginChangeEvent(boolean loggedIn, String username, User.Role role) {
        this.loggedIn = loggedIn;
        this.username = Objects.requireNonNull(username,
                "username must not be null");
        this.role = Objects.requireNonNull(role, "role must not be null");
    }

    /**
     * Returns whether the user is now logged in.
     *
     * @return {@code true} if logged in, {@code false} if guest
     */
    public boolean isLoggedIn() {
        return loggedIn;
    }

    /**
     * Returns the current username after the login state change.
     *
     * @return the username (never {@code null})
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the current user role after the login state change.
     *
     * @return the role (never {@code null})
     */
    public User.Role getRole() {
        return role;
    }

    @Override
    public String toString() {
        return "LoginChangeEvent[loggedIn=" + loggedIn + ", username="
                + username + ", role=" + role + "]";
    }
}
