package com.demo.application.security;

import static com.demo.application.security.VaadinSessionSecurityContextHolder.SESSION_AUTH_KEY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.vaadin.flow.server.VaadinSession;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Unit tests for {@link VaadinSessionSecurityContextHolder}.
 * <p>
 * Most of these tests run without a real {@link VaadinSession}, exercising
 * the fallback paths that use {@link SecurityContextHolder} directly. The
 * VaadinSession-based paths are covered with a mocked {@link VaadinSession}
 * set via {@link VaadinSession#setCurrent}.
 */
public class VaadinSessionSecurityContextHolderTest {

    @BeforeEach
    public void setUp() {
        SecurityContextHolder.clearContext();
        // Ensure no VaadinSession leaks in from a previously run test.
        VaadinSession.setCurrent(null);
    }

    @AfterEach
    public void tearDown() {
        SecurityContextHolder.clearContext();
        VaadinSession.setCurrent(null);
    }

    // --- setAuthentication ---

    @Test
    public void setAuthentication_storesInSecurityContextHolder() {
        Authentication auth = new UsernamePasswordAuthenticationToken(
                "alice", "secret",
                AuthorityUtils.createAuthorityList("ROLE_USER"));

        VaadinSessionSecurityContextHolder.setAuthentication(auth);

        assertSame(auth,
                SecurityContextHolder.getContext().getAuthentication(),
                "Authentication should be in SecurityContextHolder");
    }

    @Test
    public void setAuthentication_withNull_clearsSecurityContextHolder() {
        // Pre-populate
        Authentication auth = new UsernamePasswordAuthenticationToken(
                "alice", "secret",
                AuthorityUtils.createAuthorityList("ROLE_USER"));
        SecurityContextHolder.getContext().setAuthentication(auth);

        VaadinSessionSecurityContextHolder.setAuthentication(null);

        assertNull(SecurityContextHolder.getContext().getAuthentication(),
                "Authentication should be cleared");
    }

    @Test
    public void setAuthentication_withAnonymous_storesAnonymousToken() {
        Authentication guestAuth = new AnonymousAuthenticationToken(
                "demo-key", UserIdentity.GUEST_USER_ID,
                AuthorityUtils.createAuthorityList("ROLE_GUEST"));

        VaadinSessionSecurityContextHolder.setAuthentication(guestAuth);

        Authentication stored = SecurityContextHolder.getContext()
                .getAuthentication();
        assertNotNull(stored, "Anonymous auth should be stored");
        assertEquals("Guest", stored.getPrincipal());
    }

    @Test
    public void setAuthentication_noVaadinSession_doesNotThrow() {
        // VaadinSession.getCurrent() returns null in plain unit tests.
        // setAuthentication should handle this gracefully (log debug, no NPE).
        Authentication auth = new UsernamePasswordAuthenticationToken(
                "bob", "secret",
                AuthorityUtils.createAuthorityList("ROLE_ADMIN"));

        VaadinSessionSecurityContextHolder.setAuthentication(auth);

        // Verify it still stored in SecurityContextHolder
        assertSame(auth,
                SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    public void setAuthentication_withVaadinSession_storesInSessionAttribute() {
        Authentication auth = new UsernamePasswordAuthenticationToken(
                "frank", "secret",
                AuthorityUtils.createAuthorityList("ROLE_USER"));
        VaadinSession session = mock(VaadinSession.class);
        VaadinSession.setCurrent(session);

        VaadinSessionSecurityContextHolder.setAuthentication(auth);

        verify(session).setAttribute(SESSION_AUTH_KEY, auth);
    }

    // --- getAuthentication ---

    @Test
    public void getAuthentication_fallsBackToSecurityContextHolder() {
        // No VaadinSession → should fall back to SecurityContextHolder
        Authentication auth = new UsernamePasswordAuthenticationToken(
                "charlie", "secret",
                AuthorityUtils.createAuthorityList("ROLE_USER"));
        SecurityContextHolder.getContext().setAuthentication(auth);

        Authentication result = VaadinSessionSecurityContextHolder
                .getAuthentication();

        assertSame(auth, result,
                "Should fall back to SecurityContextHolder");
    }

    @Test
    public void getAuthentication_returnsNullWhenNothingSet() {
        // No VaadinSession, no SecurityContext auth
        Authentication result = VaadinSessionSecurityContextHolder
                .getAuthentication();

        assertNull(result, "Should return null when nothing is set");
    }

    @Test
    public void getAuthentication_afterSetAuthentication_returnsStoredAuth() {
        Authentication auth = new UsernamePasswordAuthenticationToken(
                "diana", "secret",
                AuthorityUtils.createAuthorityList("ROLE_USER"));
        VaadinSessionSecurityContextHolder.setAuthentication(auth);

        Authentication result = VaadinSessionSecurityContextHolder
                .getAuthentication();

        assertSame(auth, result, "Should return the auth that was set");
    }

    @Test
    public void getAuthentication_withVaadinSessionStoredAuth_returnsStoredAuthDirectly() {
        // A VaadinSession with a stored Authentication should be preferred
        // over whatever is in the thread-local SecurityContextHolder.
        Authentication sessionAuth = new UsernamePasswordAuthenticationToken(
                "frank", "secret",
                AuthorityUtils.createAuthorityList("ROLE_USER"));
        Authentication threadLocalAuth = new UsernamePasswordAuthenticationToken(
                "someone-else", "secret",
                AuthorityUtils.createAuthorityList("ROLE_ADMIN"));
        SecurityContextHolder.getContext()
                .setAuthentication(threadLocalAuth);

        VaadinSession session = mock(VaadinSession.class);
        when(session.getAttribute(SESSION_AUTH_KEY)).thenReturn(sessionAuth);
        VaadinSession.setCurrent(session);

        Authentication result = VaadinSessionSecurityContextHolder
                .getAuthentication();

        assertSame(sessionAuth, result,
                "Should return the auth stored in the VaadinSession");
    }

    // --- restoreSecurityContext ---

    @Test
    public void restoreSecurityContext_noVaadinSession_doesNotThrow() {
        // Should be a no-op when no VaadinSession is available
        SecurityContextHolder.getContext().setAuthentication(null);

        VaadinSessionSecurityContextHolder.restoreSecurityContext();

        // SecurityContextHolder should remain unchanged (null)
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    public void restoreSecurityContext_noVaadinSession_preservesExistingAuth() {
        // If SecurityContextHolder already has auth, restoreSecurityContext
        // with no VaadinSession should not disturb it.
        Authentication auth = new UsernamePasswordAuthenticationToken(
                "existing", "secret",
                AuthorityUtils.createAuthorityList("ROLE_USER"));
        SecurityContextHolder.getContext().setAuthentication(auth);

        VaadinSessionSecurityContextHolder.restoreSecurityContext();

        assertSame(auth,
                SecurityContextHolder.getContext().getAuthentication(),
                "Existing auth should not be disturbed");
    }

    @Test
    public void restoreSecurityContext_withStoredAuth_restoresIntoSecurityContextHolder() {
        Authentication stored = new UsernamePasswordAuthenticationToken(
                "eve", "secret",
                AuthorityUtils.createAuthorityList("ROLE_USER"));
        VaadinSession session = mock(VaadinSession.class);
        when(session.getAttribute(SESSION_AUTH_KEY)).thenReturn(stored);
        VaadinSession.setCurrent(session);

        VaadinSessionSecurityContextHolder.restoreSecurityContext();

        assertSame(stored,
                SecurityContextHolder.getContext().getAuthentication(),
                "Stored authentication should be restored");
    }

    @Test
    public void restoreSecurityContext_sessionWithoutStoredAuth_doesNotChangeSecurityContextHolder() {
        VaadinSession session = mock(VaadinSession.class);
        when(session.getAttribute(SESSION_AUTH_KEY)).thenReturn(null);
        VaadinSession.setCurrent(session);

        VaadinSessionSecurityContextHolder.restoreSecurityContext();

        assertNull(SecurityContextHolder.getContext().getAuthentication(),
                "No authentication should be set when nothing is stored");
    }

    // --- setAuthentication + getAuthentication round-trip ---

    @Test
    public void setAndGet_roundTrip_differentUsers() {
        // Set user "alice"
        Authentication alice = new UsernamePasswordAuthenticationToken(
                "alice", "secret",
                AuthorityUtils.createAuthorityList("ROLE_USER"));
        VaadinSessionSecurityContextHolder.setAuthentication(alice);
        assertSame(alice,
                VaadinSessionSecurityContextHolder.getAuthentication());

        // Switch to "bob"
        Authentication bob = new UsernamePasswordAuthenticationToken(
                "bob", "secret",
                AuthorityUtils.createAuthorityList("ROLE_ADMIN"));
        VaadinSessionSecurityContextHolder.setAuthentication(bob);
        assertSame(bob,
                VaadinSessionSecurityContextHolder.getAuthentication());

        // Logout (set anonymous)
        Authentication guest = new AnonymousAuthenticationToken(
                "demo-key", UserIdentity.GUEST_USER_ID,
                AuthorityUtils.createAuthorityList("ROLE_GUEST"));
        VaadinSessionSecurityContextHolder.setAuthentication(guest);
        assertSame(guest,
                VaadinSessionSecurityContextHolder.getAuthentication());
    }
}