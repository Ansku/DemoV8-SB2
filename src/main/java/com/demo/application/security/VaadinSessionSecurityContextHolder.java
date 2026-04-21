package com.demo.application.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import com.vaadin.flow.server.VaadinSession;

/**
 * Bridges Spring Security's thread-local {@link SecurityContextHolder} with
 * Vaadin's session-scoped {@link VaadinSession}.
 * <p>
 * When {@code @Push} is enabled, Vaadin processes UI events on WebSocket
 * threads that do <em>not</em> carry the Spring Security context from the
 * original HTTP session. This class stores the {@link Authentication} in the
 * {@code VaadinSession} (which <em>is</em> available on every push thread) and
 * restores it into the thread-local {@code SecurityContextHolder} at the
 * beginning of each request.
 *
 * <h3>Usage</h3>
 * <ul>
 * <li>Call {@link #setAuthentication(Authentication)} whenever the
 * authentication changes (login / logout).</li>
 * <li>Call {@link #restoreSecurityContext()} early in each request / push
 * message (e.g. from a {@code RequestHandler} registered in {@code UI.init}).
 * </li>
 * </ul>
 */
public final class VaadinSessionSecurityContextHolder {

    private static final Logger LOGGER = LoggerFactory
            .getLogger(VaadinSessionSecurityContextHolder.class);

    /**
     * Session attribute key used to store the {@link Authentication}.
     */
    private static final String SESSION_AUTH_KEY = "demo.security.authentication";

    private VaadinSessionSecurityContextHolder() {
        // utility class
    }

    /**
     * Stores the given authentication in both the current thread's
     * {@link SecurityContextHolder} and in the {@link VaadinSession}.
     *
     * @param authentication
     *            the authentication to store (may be {@code null} to clear)
     */
    public static void setAuthentication(Authentication authentication) {
        SecurityContextHolder.getContext().setAuthentication(authentication);

        VaadinSession session = VaadinSession.getCurrent();
        if (session != null) {
            session.setAttribute(SESSION_AUTH_KEY, authentication);
        } else {
            LOGGER.debug(
                    "vaadin_session_auth_store_skipped: no current VaadinSession");
        }
    }

    /**
     * Restores the {@link Authentication} from the {@link VaadinSession} into
     * the current thread's {@link SecurityContextHolder}.
     * <p>
     * When {@code @Push} is active, request threads (including WebSocket
     * threads) may carry stale or anonymous authentication from Spring
     * Security's filter chain. The VaadinSession-stored authentication is
     * always preferred because it reflects the most recent login/logout action.
     */
    public static void restoreSecurityContext() {
        VaadinSession session = VaadinSession.getCurrent();
        if (session == null) {
            return;
        }

        Authentication stored = (Authentication) session
                .getAttribute(SESSION_AUTH_KEY);
        if (stored != null) {
            SecurityContextHolder.getContext().setAuthentication(stored);
            LOGGER.debug(
                    "vaadin_session_auth_restored: principal={}",
                    stored.getPrincipal());
        }
    }

    /**
     * Returns the {@link Authentication} stored in the {@link VaadinSession},
     * or falls back to the thread-local {@link SecurityContextHolder} if no
     * VaadinSession is available (e.g. in unit tests).
     *
     * @return the current authentication, or {@code null} if none is set
     */
    public static Authentication getAuthentication() {
        VaadinSession session = VaadinSession.getCurrent();
        if (session != null) {
            Authentication stored = (Authentication) session
                    .getAttribute(SESSION_AUTH_KEY);
            if (stored != null) {
                return stored;
            }
        }
        // Fallback for unit tests or contexts without a VaadinSession.
        return SecurityContextHolder.getContext().getAuthentication();
    }
}
