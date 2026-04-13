package com.demo.application.security;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;

/**
 * Small helper for consistent structured security logging.
 */
public final class SecurityLog {

    private static final Logger LOGGER = LoggerFactory
            .getLogger(SecurityLog.class);

    private SecurityLog() {
        // utility
    }

    /**
     * Puts user context into MDC for the current thread.
     * <p>
     * Note: MDC is thread-local and threads are typically reused by the
     * container. Always clear/restore the context when the work completes.
     * Prefer {@link #openUserScope(String)} to avoid leaks.
     *
     * @param userId
     *            user identifier (use {@code Guest} when unknown)
     */
    public static void putUserContext(String userId) {
        MDC.put("userId", userId != null ? userId : UserIdentity.GUEST_USER_ID);
        MDC.put("ts", Instant.now().toString());
    }

    /**
     * Opens an MDC scope for the given user.
     * <p>
     * This is the preferred API because it restores any previous MDC values (if
     * present) and prevents context leaking across reused container threads.
     *
     * <pre>
     * try (SecurityLog.UserScope scope = SecurityLog.openUserScope(userId)) {
     *     LOGGER.info("something");
     * }
     * </pre>
     *
     * @param userId
     *            user identifier (use {@code Guest} when unknown)
     * @return a scope that restores the previous values when closed
     */
    public static UserScope openUserScope(String userId) {
        String previousUserId = MDC.get("userId");
        String previousTs = MDC.get("ts");

        putUserContext(userId);
        return new UserScope(previousUserId, previousTs);
    }

    /**
     * Reads the user identity from the given {@link Authentication} and updates
     * MDC accordingly.
     * <p>
     * This is intended for use in centralized request interceptors (e.g. a
     * Vaadin {@code RequestHandler}) so that individual business code does not
     * need to manage MDC manually.
     *
     * @param authentication
     *            the current authentication (may be {@code null})
     */
    public static void syncMdcFromAuthentication(
            Authentication authentication) {
        String userId = UserIdentity.GUEST_USER_ID;
        if (authentication != null) {
            Object principal = authentication.getPrincipal();
            if (principal != null) {
                String value = principal.toString();
                if (value != null && !value.trim().isEmpty()) {
                    String trimmed = value.trim();
                    if (trimmed.length() > 64) {
                        trimmed = trimmed.substring(0, 64);
                        LOGGER.warn("User ID too long; "
                                + "truncated to 64 characters");
                    }
                    userId = trimmed;
                }
            }
        }
        putUserContext(userId);
    }

    /**
     * Clears user context from MDC.
     */
    public static void clearUserContext() {
        MDC.remove("userId");
        MDC.remove("ts");
    }

    /**
     * AutoCloseable MDC scope.
     */
    public static final class UserScope implements AutoCloseable {

        private final String previousUserId;
        private final String previousTs;
        private boolean closed;

        private UserScope(String previousUserId, String previousTs) {
            this.previousUserId = previousUserId;
            this.previousTs = previousTs;
        }

        @Override
        public void close() {
            if (closed) {
                return;
            }
            closed = true;

            if (previousUserId == null) {
                MDC.remove("userId");
            } else {
                MDC.put("userId", previousUserId);
            }

            if (previousTs == null) {
                MDC.remove("ts");
            } else {
                MDC.put("ts", previousTs);
            }
        }
    }
}
