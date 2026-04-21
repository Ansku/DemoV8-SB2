package com.demo.application;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Arrays;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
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
import com.vaadin.flow.component.button.Button;
import com.vaadin.featurepack.util.V8Utils;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.UI;
import com.vaadin.featurepack.ui.HorizontalLayout;
import com.vaadin.featurepack.ui.Label;

/**
 * UI unit tests (browserless tests for application logic) for {@link MainView}.
 */
public class MainViewTest extends UIUnitTest {

    private UI ui;
    private AppDataCache appDataCache;
    private UserService userService;
    private User guestUser;
    private MainView mainView;

    @Before
    public void setUp() throws ServiceException {
        ui = mockVaadin();
        ProductDataService productDataService = mock(ProductDataService.class);
        userService = mock(UserService.class);
        appDataCache = mock(AppDataCache.class);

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

    @After
    @Override
    public void tearDown() {
        try {
            SecurityContextHolder.clearContext();
        } finally {
            super.tearDown();
        }
    }

    @Test
    public void attach_buildsNavigationAndShowsHelloByDefault() {
        HorizontalLayout navBar = $(HorizontalLayout.class).id("main-nav");
        assertNotNull(navBar);
        assertEquals(
                "Expected nav bar to contain version + 5 buttons + login layout",
                7, navBar.getComponentCount());

        Label versionLabel = $(Label.class).id("nav-version");
        assertEquals("V8 / SB2", versionLabel.getValue());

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
        Button usersBtn = $(Button.class).id("nav-users");
        assertNotNull("Users button should exist in nav bar", usersBtn);
        assertFalse("Users button should be hidden for Guest",
                usersBtn.isVisible());
    }

    @Test
    public void usersButton_hiddenForRegularUser() {
        // Simulate a regular USER login via Spring Security context
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(
                        "johndoe", "password",
                        AuthorityUtils.createAuthorityList("ROLE_USER")));

        // Re-create the MainView so it picks up the new security context
        mainView = createTestMainView();
        V8Utils.setContent(ui, mainView);

        Button usersBtn = $(Button.class).id("nav-users");
        assertNotNull("Users button should exist in nav bar", usersBtn);
        assertFalse("Users button should be hidden for regular USER",
                usersBtn.isVisible());
    }

    @Test
    public void usersButton_visibleForAdmin() {
        // Simulate an ADMIN login via Spring Security context
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(
                        "admin", "password",
                        AuthorityUtils.createAuthorityList("ROLE_ADMIN")));

        // Re-create the MainView so it picks up the new security context
        mainView = createTestMainView();
        V8Utils.setContent(ui, mainView);

        Button usersBtn = $(Button.class).id("nav-users");
        assertNotNull("Users button should exist in nav bar", usersBtn);
        assertTrue("Users button should be visible for ADMIN",
                usersBtn.isVisible());
    }

    private MainView createTestMainView() {
        return new MainView(appDataCache) {
            @Override
            protected ProductView createProductView() {
                return new MockProductView(appDataCache);
            }

            @Override
            protected CategoryView createCategoryView() {
                return new MockCategoryView(appDataCache);
            }

            @Override
            protected UserManagementView createUserManagementView() {
                return new MockUserManagementView(appDataCache);
            }

            @Override
            protected AboutView createAboutView() {
                return new MockAboutView(appDataCache);
            }
        };
    }

    private void assertSingleSubviewOfType(Div container,
            Class<? extends Component> expectedType) {
        assertEquals(1, container.getComponentCount());
        Component onlyComponent = container.getComponentAt(0);
        assertTrue(
                "Expected content to be " + expectedType.getSimpleName()
                        + " but was " + onlyComponent.getClass().getName(),
                expectedType.isInstance(onlyComponent));
    }
}
