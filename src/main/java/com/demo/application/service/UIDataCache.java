package com.demo.application.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import com.demo.application.security.SecurityLog;
import com.demo.application.security.UserIdentity;
import com.demo.application.security.VaadinSessionSecurityContextHolder;
import com.demo.application.ui.view.DataSet;
import com.vaadin.flow.server.VaadinServlet;
import com.vaadin.flow.server.VaadinServletService;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;

import jakarta.annotation.PostConstruct;

/**
 * Application-scoped (per-UI) bean that holds per-UI state such as the active
 * data set and provides authentication helper methods.
 */
@SpringComponent
@UIScope
public class UIDataCache {

    private static final Logger LOGGER = LoggerFactory
            .getLogger(UIDataCache.class);

    @Value("${spring.datasource.url:}")
    private String dataSourceUrl;

    private transient AppDataCache appDataCache;

    public UIDataCache(AppDataCache appDataCache) {
        this.appDataCache = appDataCache;
    }

    @PostConstruct
    void init() {
        boolean datasourceConfigured = dataSourceUrl != null
                && !dataSourceUrl.trim().isEmpty();

        // Ensure a valid authentication context exists before the MainView
        // attaches. Without this, MainView.attach() would have to handle
        // auth initialization itself — mixing UI setup with security concerns.
        ensureAuthenticationInitialized();

        LOGGER.info("ui_init: datasourceConfigured={}, currentUser={}",
                datasourceConfigured, getCurrentUsername());
    }

    /**
     * Ensures that a valid authentication context exists. If a real
     * (non-anonymous) authentication is already present, it is preserved.
     * Otherwise, a guest authentication is established silently.
     */
    private void ensureAuthenticationInitialized() {
        Authentication existingAuth = VaadinSessionSecurityContextHolder
                .getAuthentication();
        boolean hasRealAuth = existingAuth != null
                && !(existingAuth instanceof AnonymousAuthenticationToken);
        if (!hasRealAuth) {
            Authentication guestAuth = new AnonymousAuthenticationToken(
                    "demo-key", UserIdentity.GUEST_USER_ID,
                    AuthorityUtils.createAuthorityList("ROLE_GUEST"));
            VaadinSessionSecurityContextHolder.setAuthentication(guestAuth);
            SecurityLog.syncMdcFromAuthentication(guestAuth);
            LOGGER.debug("auth_initialized: defaulting to Guest");
        }
    }

    public AppDataCache getAppDataCache() {
        if (appDataCache == null) {
            VaadinServletService service = (VaadinServletService) VaadinServletService
                    .getCurrent();
            if (service == null) {
                throw new IllegalStateException(
                        "app_data_cache_unavailable: no current VaadinServletService");
            }
            VaadinServlet servlet = service.getServlet();
            WebApplicationContext context = WebApplicationContextUtils
                    .getWebApplicationContext(servlet.getServletContext());
            if (context == null) {
                throw new IllegalStateException(
                        "app_data_cache_unavailable: no Spring WebApplicationContext");
            }
            appDataCache = context.getBean(AppDataCache.class);
            LOGGER.debug("app_data_cache_rehydrated_after_deserialization");
        }
        return appDataCache;
    }

    /**
     * The active {@link DataSet} shared across all views in this UI instance.
     * When the user switches data set in any view, every view that is
     * subsequently opened will display the same data source.
     */
    private DataSet activeDataSet = DataSet.MOCK;

    /**
     * Returns the active {@link DataSet} for this UI.
     *
     * @return the current data set selection
     */
    public DataSet getActiveDataSet() {
        return activeDataSet;
    }

    /**
     * Stores the active {@link DataSet} so that all views in this UI share the
     * same data source.
     *
     * @param dataSet
     *            the data set to remember
     */
    public void setActiveDataSet(DataSet dataSet) {
        activeDataSet = dataSet;
    }

    /**
     * Checks whether a real user (not guest) is currently logged in by
     * inspecting the Spring Security context stored in the Vaadin session.
     *
     * @return {@code true} if the current user is authenticated
     */
    public boolean isLoggedIn() {
        Authentication authentication = VaadinSessionSecurityContextHolder
                .getAuthentication();
        if (authentication == null) {
            return false;
        }
        Object principal = authentication.getPrincipal();
        if (principal == null) {
            return false;
        }
        String username = principal.toString();
        return username != null && !username.trim().isEmpty()
                && !UserIdentity.GUEST_USER_ID.equals(username.trim());
    }

    /**
     * Checks whether the currently authenticated user has the ADMIN role by
     * inspecting the Spring Security authorities stored in the Vaadin session.
     *
     * @return {@code true} if the current user has {@code ROLE_ADMIN}
     */
    public boolean isAdmin() {
        Authentication authentication = VaadinSessionSecurityContextHolder
                .getAuthentication();
        if (authentication == null) {
            return false;
        }
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if ("ROLE_ADMIN".equals(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the username of the currently authenticated user, or {@code null}
     * if no user is authenticated.
     *
     * @return the current username, or {@code null}
     */
    public String getCurrentUsername() {
        Authentication authentication = VaadinSessionSecurityContextHolder
                .getAuthentication();
        if (authentication == null) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal == null) {
            return null;
        }
        String username = principal.toString();
        if (username == null || username.trim().isEmpty()
                || UserIdentity.GUEST_USER_ID.equals(username.trim())) {
            return null;
        }
        return username.trim();
    }

    /**
     * Restores authentication from Vaadin session and syncs MDC for the current
     * request. Must be called from a Vaadin lifecycle phase where the session
     * is locked (for example MainView.attach()).
     */
    public void restoreSecurityContextForCurrentRequest() {
        VaadinServletService currentService = (VaadinServletService) VaadinServletService
                .getCurrent();
        if (currentService == null) {
            LOGGER.debug("security_context_restore_skipped: "
                    + "no current VaadinService");
            return;
        }
        VaadinSessionSecurityContextHolder.restoreSecurityContext();
        SecurityLog.syncMdcFromAuthentication(
                VaadinSessionSecurityContextHolder.getAuthentication());
    }
}
