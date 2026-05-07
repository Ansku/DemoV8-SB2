package com.demo.application.logging;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.demo.application.security.SecurityLog;
import com.demo.application.security.UserIdentity;

/**
 * Populates SLF4J MDC with a {@code userId} for the duration of a single HTTP
 * request.
 * <p>
 * Important: MDC is thread-local and application servers reuse threads.
 * Therefore this filter <strong>must</strong> clear MDC in a {@code finally}
 * block to prevent user context leaking into unrelated requests.
 * <p>
 * This application uses Spring Security as the source of identity. When there
 * is no authenticated user, this filter falls back to {@code Guest}.
 */
public class UserIdMdcFilter implements Filter {

    private static final Logger LOGGER = LoggerFactory
            .getLogger(UserIdMdcFilter.class);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
            FilterChain chain) throws IOException, ServletException {

        String userId = resolveUserId(request);

        SecurityLog.putUserContext(userId);
        try {
            chain.doFilter(request, response);
        } catch (RuntimeException exception) {
            // Avoid logging sensitive details; keep it structured and useful.
            LOGGER.error("request_failed: errorType={}",
                    exception.getClass().getSimpleName());
            throw exception;
        } finally {
            SecurityLog.clearUserContext();
        }
    }

    private static String resolveUserId(ServletRequest request) {
        Authentication authentication = SecurityContextHolder.getContext()
                .getAuthentication();

        if (authentication == null) {
            return UserIdentity.GUEST_USER_ID;
        }

        Object principal = authentication.getPrincipal();
        if (principal == null) {
            return UserIdentity.GUEST_USER_ID;
        }

        // Keep it simple and stable for MDC: prefer the principal's string
        // form.
        String userId = principal.toString();
        if (userId == null || userId.trim().isEmpty()) {
            return UserIdentity.GUEST_USER_ID;
        }

        // Avoid accidental log injection / huge user ids.
        String trimmed = userId.trim();
        if (trimmed.length() > 64) {
            return trimmed.substring(0, 64);
        }
        return trimmed;
    }
}
