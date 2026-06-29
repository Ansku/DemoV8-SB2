package com.demo.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Arrays;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;

import com.demo.application.data.User;
import com.demo.application.data.User.Role;
import com.demo.application.security.UserIdentity;
import com.demo.application.service.AppDataCache;
import com.demo.application.service.MessageService;
import com.demo.application.service.ProductDataService;
import com.demo.application.service.UIDataCache;
import com.demo.application.service.UserService;
import com.demo.application.ui.MainView;
import com.demo.application.ui.view.AboutView;
import com.demo.application.ui.view.CategoryView;
import com.demo.application.ui.view.HelloView;
import com.demo.application.ui.view.MockAboutView;
import com.demo.application.ui.view.MockCategoryView;
import com.demo.application.ui.view.MockProductView;
import com.demo.application.ui.view.MockUserManagementView;
import com.demo.application.ui.view.ProductView;
import com.demo.application.ui.view.UserManagementView;
import com.vaadin.browserless.BrowserlessTest;
import com.vaadin.browserless.internal.Routes;
import com.vaadin.featurepack.ui.HorizontalLayout;
import com.vaadin.featurepack.ui.Label;
import com.vaadin.featurepack.util.V8Utils;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;

/**
 * UI unit tests (browserless tests for application logic) for {@link MainView}.
 */
public class MainViewTest extends BrowserlessTest {

    /**
     * Disable Flow {@code @Route} auto-discovery for this test. Without this
     * override, {@link BrowserlessTest} scans the classpath for
     * {@code @Route}-annotated classes and {@code MockVaadin.setup(...)} then
     * navigates to the empty path, which causes Flow to instantiate
     * {@link MainView} via {@code DefaultInstantiator}/{@code ReflectTools}.
     * That instantiation fails because {@code MainView} only has a constructor
     * that takes a {@link UIDataCache} argument (provided by Spring in
     * production) and not a public no-arg constructor.
     * <p>
     * Returning empty routes prevents the navigation step. The test then mounts
     * the manually-built {@code MainView} directly via
     * {@link V8Utils#setContent(Component, Component)}.
     */
    @Override
    protected Routes discoverRoutes() {
        return new Routes();
    }

    private UI ui;
    private UIDataCache uiDataCache;
    private AppDataCache appDataCache;
    private UserService userService;
    private User guestUser;
    private MainView mainView;

    @BeforeEach
    public void setUp() {
        ui = UI.getCurrent();
        ProductDataService productDataService = mock(ProductDataService.class);
        userService = mock(UserService.class);
        uiDataCache = mock(UIDataCache.class);
        appDataCache = mock(AppDataCache.class);

        when(uiDataCache.getAppDataCache()).thenReturn(appDataCache);
        when(appDataCache.getProductDataService())
                .thenReturn(productDataService);
        when(appDataCache.getUserService()).thenReturn(userService);
        when(appDataCache.getMessageService())
                .thenReturn(mock(MessageService.class));

        guestUser = new User(0L, "Guest", "", Role.GUEST);

        when(userService.getAllUsers()).thenReturn(Arrays.asList(guestUser));
        when(userService.verifyPassword(anyString(), any(User.class)))
                .thenReturn(true);
        when(userService.findByUsername(anyString()))
                .thenReturn(java.util.Optional.of(guestUser));

        // Default to Guest identity for UI unit tests.
        SecurityContextHolder.getContext()
                .setAuthentication(new AnonymousAuthenticationToken("test-key",
                        UserIdentity.GUEST_USER_ID,
                        AuthorityUtils.createAuthorityList("ROLE_GUEST")));

        mainView = createTestMainView();
        V8Utils.setContent(ui, mainView);
    }

    @AfterEach
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    public void attach_buildsNavigationAndShowsHelloByDefault() {
        HorizontalLayout navBar = $(HorizontalLayout.class).id("main-nav");
        assertNotNull(navBar);
        assertEquals(7, navBar.getComponentCount(),
                "Expected nav bar to contain version + 5 buttons + login layout");

        Label versionLabel = $(Label.class).id("nav-version");
        assertEquals("V25 / SB4", versionLabel.getValue());

        Label userLabel = $(Label.class).id("nav-user");
        assertEquals("User: Guest (GUEST)", userLabel.getValue());

        Div subViewContent = $(Div.class).id("subview-content");
        assertSingleSubviewOfType(subViewContent, HelloView.class);

        assertNotNull($(Button.class).id("nav-login"));
    }

    @Test
    public void clickingNavigationButtons_swapsSubviewContent() {
        Div subViewContent = $(Div.class).id("subview-content");

        test($(Button.class).id("nav-categories")).click();
        assertSingleSubviewOfType(subViewContent, CategoryView.class);

        test($(Button.class).id("nav-about")).click();
        assertSingleSubviewOfType(subViewContent, AboutView.class);

        test($(Button.class).id("nav-products")).click();
        assertSingleSubviewOfType(subViewContent, ProductView.class);

        test($(Button.class).id("nav-hello")).click();
        assertSingleSubviewOfType(subViewContent, HelloView.class);
    }

    @Test
    public void usersButton_hiddenForGuest() {
        Button usersBtn = mainView.getUsersBtn();
        assertNotNull(usersBtn, "Users button should exist in nav bar");
        assertFalse(usersBtn.isVisible(),
                "Users button should be hidden for Guest");
    }

    @Test
    public void usersButton_hiddenForRegularUser() {
        // Simulate a regular USER login via Spring Security context
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(
                        "johndoe", "password",
                        AuthorityUtils.createAuthorityList("ROLE_USER")));
        // The mocked UIDataCache must report the same user the security
        // context holds (in production it reads from the security context).
        when(uiDataCache.getCurrentUsername()).thenReturn("johndoe");

        // Re-create the MainView so it picks up the new security context
        mainView = createTestMainView();
        V8Utils.setContent(ui, mainView);

        Button usersBtn = mainView.getUsersBtn();
        assertNotNull(usersBtn, "Users button should exist in nav bar");
        assertFalse(usersBtn.isVisible(),
                "Users button should be hidden for regular USER");
    }

    @Test
    public void usersButton_visibleForAdmin() {
        // Simulate an ADMIN login via Spring Security context
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(
                        "admin", "password",
                        AuthorityUtils.createAuthorityList("ROLE_ADMIN")));
        // The mocked UIDataCache must report the same user the security
        // context holds (in production it reads from the security context).
        when(uiDataCache.getCurrentUsername()).thenReturn("admin");

        // Re-create the MainView so it picks up the new security context
        mainView = createTestMainView();
        V8Utils.setContent(ui, mainView);

        Button usersBtn = mainView.getUsersBtn();
        assertNotNull(usersBtn, "Users button should exist in nav bar");
        assertTrue(usersBtn.isVisible(),
                "Users button should be visible for ADMIN");
    }

    private MainView createTestMainView() {
        return new TestMainView(uiDataCache);
    }

    /**
     * Named, accessible subclass used by the tests. Must be a top-level or
     * {@code public static} nested class (not an anonymous inner class) so that
     * {@code BrowserlessTest}'s @Route auto-discovery / ServiceLoader step can
     * load it without "service type not accessible to unnamed module" errors.
     */
    public static class TestMainView extends MainView {

        private final UIDataCache uiDataCache;

        public TestMainView(UIDataCache uiDataCache) {
            super(uiDataCache);
            this.uiDataCache = uiDataCache;
        }

        @Override
        protected ProductView createProductView() {
            return new MockProductView(uiDataCache);
        }

        @Override
        protected CategoryView createCategoryView() {
            return new MockCategoryView(uiDataCache);
        }

        @Override
        protected UserManagementView createUserManagementView() {
            return new MockUserManagementView(uiDataCache);
        }

        @Override
        protected AboutView createAboutView() {
            return new MockAboutView(uiDataCache);
        }
    }

    private void assertSingleSubviewOfType(Div container,
            Class<? extends Component> expectedType) {
        assertEquals(1, container.getComponentCount());
        Component onlyComponent = container.getComponentAt(0);
        assertTrue(expectedType.isInstance(onlyComponent),
                "Expected content to be " + expectedType.getSimpleName()
                        + " but was " + onlyComponent.getClass().getName());
    }
}
