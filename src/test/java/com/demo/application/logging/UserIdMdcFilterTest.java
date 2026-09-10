package com.demo.application.logging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicReference;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;

import com.demo.application.security.UserIdentity;

/**
 * Unit tests for {@link UserIdMdcFilter}.
 * <p>
 * Verifies that MDC {@code userId} is correctly set during request processing
 * and always cleared afterwards, regardless of success or failure.
 */
public class UserIdMdcFilterTest {

    private UserIdMdcFilter filter;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    public void setUp() {
        filter = new UserIdMdcFilter();
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        SecurityContextHolder.clearContext();
        MDC.clear();
    }

    @AfterEach
    public void tearDown() {
        SecurityContextHolder.clearContext();
        MDC.clear();
    }

    // --- MDC userId during request ---

    @Test
    public void doFilter_authenticatedUser_setsMdcUserId()
            throws IOException, ServletException {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("alice", "secret",
                        AuthorityUtils.createAuthorityList("ROLE_USER")));

        AtomicReference<String> capturedUserId = new AtomicReference<>();
        FilterChain chain = capturingChain(capturedUserId);

        filter.doFilter(request, response, chain);

        assertEquals("alice", capturedUserId.get(),
                "MDC userId during request should be the principal");
    }

    @Test
    public void doFilter_anonymousUser_setsMdcToGuestPrincipal()
            throws IOException, ServletException {
        SecurityContextHolder.getContext().setAuthentication(
                new AnonymousAuthenticationToken("key",
                        UserIdentity.GUEST_USER_ID,
                        AuthorityUtils.createAuthorityList("ROLE_GUEST")));

        AtomicReference<String> capturedUserId = new AtomicReference<>();
        FilterChain chain = capturingChain(capturedUserId);

        filter.doFilter(request, response, chain);

        assertEquals("Guest", capturedUserId.get(),
                "MDC userId for anonymous token should be Guest");
    }

    @Test
    public void doFilter_noAuthentication_setsMdcToGuest()
            throws IOException, ServletException {
        // SecurityContextHolder has no authentication set

        AtomicReference<String> capturedUserId = new AtomicReference<>();
        FilterChain chain = capturingChain(capturedUserId);

        filter.doFilter(request, response, chain);

        assertEquals("Guest", capturedUserId.get(),
                "MDC userId should be Guest when no auth");
    }

    @Test
    public void doFilter_nullPrincipal_setsMdcToGuest()
            throws IOException, ServletException {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(null, "secret"));

        AtomicReference<String> capturedUserId = new AtomicReference<>();
        FilterChain chain = capturingChain(capturedUserId);

        filter.doFilter(request, response, chain);

        assertEquals("Guest", capturedUserId.get(),
                "MDC userId should be Guest when principal is null");
    }

    @Test
    public void doFilter_emptyPrincipal_setsMdcToGuest()
            throws IOException, ServletException {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("   ", "secret"));

        AtomicReference<String> capturedUserId = new AtomicReference<>();
        FilterChain chain = capturingChain(capturedUserId);

        filter.doFilter(request, response, chain);

        assertEquals("Guest", capturedUserId.get(),
                "MDC userId should be Guest when principal is blank");
    }

    // --- MDC cleanup after request ---

    @Test
    public void doFilter_clearsMdcAfterSuccessfulRequest()
            throws IOException, ServletException {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("alice", "secret",
                        AuthorityUtils.createAuthorityList("ROLE_USER")));

        FilterChain chain = noOpChain();

        filter.doFilter(request, response, chain);

        assertNull(MDC.get("userId"),
                "MDC userId must be cleared after request");
        assertNull(MDC.get("ts"), "MDC ts must be cleared after request");
    }

    @Test
    public void doFilter_clearsMdcAfterRuntimeException() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("alice", "secret",
                        AuthorityUtils.createAuthorityList("ROLE_USER")));

        FilterChain chain = throwingChain(
                new RuntimeException("simulated error"));

        RuntimeException expected = assertThrows(RuntimeException.class,
                () -> filter.doFilter(request, response, chain),
                "Expected RuntimeException to propagate");
        assertEquals("simulated error", expected.getMessage());

        assertNull(MDC.get("userId"),
                "MDC userId must be cleared even after exception");
        assertNull(MDC.get("ts"),
                "MDC ts must be cleared even after exception");
    }

    @Test
    public void doFilter_clearsMdcAfterServletException() {
        FilterChain chain = throwingServletExceptionChain(
                new ServletException("servlet error"));

        ServletException expected = assertThrows(ServletException.class,
                () -> filter.doFilter(request, response, chain),
                "Expected ServletException to propagate");
        assertEquals("servlet error", expected.getMessage());

        assertNull(MDC.get("userId"),
                "MDC userId must be cleared even after ServletException");
    }

    // --- Long userId truncation ---

    @Test
    public void doFilter_longPrincipal_truncatedTo64Chars()
            throws IOException, ServletException {
        // Create a principal longer than 64 characters
        StringBuilder longName = new StringBuilder();
        for (int index = 0; index < 70; index++) {
            longName.append('A');
        }
        String longPrincipal = longName.toString();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(longPrincipal,
                        "secret",
                        AuthorityUtils.createAuthorityList("ROLE_USER")));

        AtomicReference<String> capturedUserId = new AtomicReference<>();
        FilterChain chain = capturingChain(capturedUserId);

        filter.doFilter(request, response, chain);

        assertEquals(64, capturedUserId.get().length(),
                "Long userId should be truncated to 64 chars");
        assertEquals(longPrincipal.substring(0, 64), capturedUserId.get(),
                "Truncated value should be first 64 chars");
    }

    @Test
    public void doFilter_principalExactly64Chars_notTruncated()
            throws IOException, ServletException {
        StringBuilder exactName = new StringBuilder();
        for (int index = 0; index < 64; index++) {
            exactName.append('B');
        }
        String exactPrincipal = exactName.toString();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(exactPrincipal,
                        "secret",
                        AuthorityUtils.createAuthorityList("ROLE_USER")));

        AtomicReference<String> capturedUserId = new AtomicReference<>();
        FilterChain chain = capturingChain(capturedUserId);

        filter.doFilter(request, response, chain);

        assertEquals(exactPrincipal, capturedUserId.get(),
                "64-char userId should not be truncated");
    }

    // --- Principal trimming ---

    @Test
    public void doFilter_principalWithWhitespace_trimmed()
            throws IOException, ServletException {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("  alice  ",
                        "secret",
                        AuthorityUtils.createAuthorityList("ROLE_USER")));

        AtomicReference<String> capturedUserId = new AtomicReference<>();
        FilterChain chain = capturingChain(capturedUserId);

        filter.doFilter(request, response, chain);

        assertEquals("alice", capturedUserId.get(),
                "MDC userId should be trimmed");
    }

    // --- Helper methods ---

    /**
     * Creates a FilterChain that captures the MDC userId during execution.
     */
    private static FilterChain capturingChain(
            final AtomicReference<String> capturedUserId) {
        return new FilterChain() {
            @Override
            public void doFilter(ServletRequest request,
                    ServletResponse response) {
                capturedUserId.set(MDC.get("userId"));
            }
        };
    }

    /**
     * Creates a FilterChain that does nothing.
     */
    private static FilterChain noOpChain() {
        return new FilterChain() {
            @Override
            public void doFilter(ServletRequest request,
                    ServletResponse response) {
                // no-op
            }
        };
    }

    /**
     * Creates a FilterChain that throws a RuntimeException.
     */
    private static FilterChain throwingChain(
            final RuntimeException exception) {
        return new FilterChain() {
            @Override
            public void doFilter(ServletRequest request,
                    ServletResponse response) {
                throw exception;
            }
        };
    }

    /**
     * Creates a FilterChain that throws a ServletException.
     */
    private static FilterChain throwingServletExceptionChain(
            final ServletException exception) {
        return new FilterChain() {
            @Override
            public void doFilter(ServletRequest request,
                    ServletResponse response) throws ServletException {
                throw exception;
            }
        };
    }
}
