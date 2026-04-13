package com.demo.application.security;

import java.io.Serializable;
import java.util.Objects;

/**
 * Immutable user identity for the currently active UI/session.
 * <p>
 * This demo application does not implement real authentication. By default, the
 * user is treated as an unauthenticated "Guest".
 */
public final class UserIdentity implements Serializable {

    /**
     * Constant identifier used when the application has no authenticated user.
     */
    public static final String GUEST_USER_ID = "Guest";

    private final String userId;
    private final String displayName;
    private final boolean authenticated;

    private UserIdentity(String userId, String displayName,
            boolean authenticated) {
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.displayName = Objects.requireNonNull(displayName,
                "displayName must not be null");
        this.authenticated = authenticated;
    }

    /**
     * Creates the default unauthenticated Guest identity.
     *
     * @return a guest identity
     */
    public static UserIdentity guest() {
        return new UserIdentity(GUEST_USER_ID, "Guest", false);
    }

    /**
     * Creates an authenticated user identity.
     *
     * @param userId
     *            stable application-specific user identifier
     * @param displayName
     *            user-friendly display name
     * @return an authenticated identity
     */
    public static UserIdentity authenticated(String userId, String displayName) {
        return new UserIdentity(userId, displayName, true);
    }

    public String getUserId() {
        return userId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isAuthenticated() {
        return authenticated;
    }
}