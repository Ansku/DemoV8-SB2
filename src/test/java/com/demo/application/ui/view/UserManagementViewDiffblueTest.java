package com.demo.application.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.anyFloat;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.demo.application.data.User;
import com.demo.application.data.User.Role;
import com.demo.application.repository.CategoryRepository;
import com.demo.application.repository.DraftRepository;
import com.demo.application.repository.MessageRepository;
import com.demo.application.repository.ProductRepository;
import com.demo.application.repository.UserRepository;
import com.demo.application.service.AppDataCache;
import com.demo.application.service.MessageService;
import com.demo.application.service.ProductDataService;
import com.demo.application.service.UserService;
import com.demo.application.service.impl.MessageServiceImpl;
import com.demo.application.service.impl.ProductDataServiceImpl;
import com.demo.application.service.impl.UserServiceImpl;
import com.demo.application.ui.AppUI;
import com.demo.application.ui.MainView;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import com.vaadin.server.Sizeable;
import com.vaadin.server.Sizeable.Unit;
import com.vaadin.shared.ui.orderedlayout.VerticalLayoutState;
import com.vaadin.ui.AbsoluteLayout;
import com.vaadin.ui.AbstractOrderedLayout;
import com.vaadin.ui.HasComponents;
import com.vaadin.ui.HasComponents.ComponentDetachListener;
import org.junit.Test;
import org.junit.experimental.categories.Category;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@ContextConfiguration(classes = {UserManagementView.class, AppDataCache.class})
@RunWith(SpringJUnit4ClassRunner.class)
public class UserManagementViewDiffblueTest {
  @Autowired private AppDataCache appDataCache;

  @MockBean private MessageService messageService;

  @MockBean private ProductDataService productDataService;

  @Autowired private UserManagementView userManagementView;

  @MockBean private UserService userService;

  /**
   * Test {@link UserManagementView#UserManagementView(AppDataCache)}.
   *
   * <ul>
   *   <li>Then calls {@link AppDataCache#getUserService()}.
   * </ul>
   *
   * <p>Method under test: {@link UserManagementView#UserManagementView(AppDataCache)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void UserManagementView.<init>(AppDataCache)"})
  public void testNewUserManagementView_thenCallsGetUserService() {
    // Arrange
    AppDataCache appDataCache = mock(AppDataCache.class);
    UserRepository userRepository = mock(UserRepository.class);
    UserServiceImpl userServiceImpl =
        new UserServiceImpl(
            userRepository, Argon2PasswordEncoder.defaultsForSpringSecurity_v5_2(), "Backend Mode");
    when(appDataCache.getUserService()).thenReturn(userServiceImpl);

    // Act
    UserManagementView actualUserManagementView = new UserManagementView(appDataCache);

    // Assert
    verify(appDataCache).getUserService();
    assertEquals("", actualUserManagementView.getDescription());
    assertEquals("", actualUserManagementView.getStyleName());
    assertEquals("v-verticallayout", actualUserManagementView.getPrimaryStyleName());
    assertNull(actualUserManagementView.getErrorHandler());
    assertNull(actualUserManagementView.getComponentError());
    assertNull(actualUserManagementView.getErrorMessage());
    assertNull(actualUserManagementView.getIcon());
    assertNull(actualUserManagementView.getParent());
    assertNull(actualUserManagementView.getUI());
    assertNull(actualUserManagementView.getData());
    assertNull(actualUserManagementView.getCurrentUsername());
    assertNull(actualUserManagementView.getCaption());
    assertNull(actualUserManagementView.getDebugId());
    assertNull(actualUserManagementView.getId());
    assertNull(actualUserManagementView.getLocale());
    assertEquals(-1.0f, actualUserManagementView.getHeight(), 0.0f);
    assertEquals(0, actualUserManagementView.getComponentCount());
    assertEquals(100.0f, actualUserManagementView.getWidth(), 0.0f);
    assertEquals(Unit.PERCENTAGE, actualUserManagementView.getWidthUnits());
    assertEquals(Unit.PIXELS, actualUserManagementView.getHeightUnits());
    assertFalse(actualUserManagementView.isAttached());
    assertFalse(actualUserManagementView.isCaptionAsHtml());
    assertFalse(actualUserManagementView.isConnectorEnabled());
    assertFalse(actualUserManagementView.isResponsive());
    assertFalse(actualUserManagementView.getComponentIterator().hasNext());
    assertTrue(actualUserManagementView.isEnabled());
    assertTrue(actualUserManagementView.isVisible());
    assertTrue(actualUserManagementView.isSpacing());
    assertTrue(actualUserManagementView.getExtensions().isEmpty());
    Class<VerticalLayoutState> expectedStateType = VerticalLayoutState.class;
    assertEquals(expectedStateType, actualUserManagementView.getStateType());
    assertSame(
        AbstractOrderedLayout.ALIGNMENT_DEFAULT,
        actualUserManagementView.getDefaultComponentAlignment());
  }

  /**
   * Test {@link UserManagementView#UserManagementView(AppDataCache)}.
   *
   * <ul>
   *   <li>When {@link AppDataCache}.
   * </ul>
   *
   * <p>Method under test: {@link UserManagementView#UserManagementView(AppDataCache)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void UserManagementView.<init>(AppDataCache)"})
  public void testNewUserManagementView_whenAppDataCache() {
    // Arrange and Act
    UserManagementView actualUserManagementView = new UserManagementView(appDataCache);

    // Assert
    assertEquals("", actualUserManagementView.getDescription());
    assertEquals("", actualUserManagementView.getStyleName());
    assertEquals("v-verticallayout", actualUserManagementView.getPrimaryStyleName());
    assertNull(actualUserManagementView.getErrorHandler());
    assertNull(actualUserManagementView.getComponentError());
    assertNull(actualUserManagementView.getErrorMessage());
    assertNull(actualUserManagementView.getIcon());
    assertNull(actualUserManagementView.getParent());
    assertNull(actualUserManagementView.getUI());
    assertNull(actualUserManagementView.getData());
    assertNull(actualUserManagementView.getCurrentUsername());
    assertNull(actualUserManagementView.getCaption());
    assertNull(actualUserManagementView.getDebugId());
    assertNull(actualUserManagementView.getId());
    assertNull(actualUserManagementView.getLocale());
    assertEquals(-1.0f, actualUserManagementView.getHeight(), 0.0f);
    assertEquals(0, actualUserManagementView.getComponentCount());
    assertEquals(100.0f, actualUserManagementView.getWidth(), 0.0f);
    assertEquals(Unit.PERCENTAGE, actualUserManagementView.getWidthUnits());
    assertEquals(Unit.PIXELS, actualUserManagementView.getHeightUnits());
    assertFalse(actualUserManagementView.isAttached());
    assertFalse(actualUserManagementView.isCaptionAsHtml());
    assertFalse(actualUserManagementView.isConnectorEnabled());
    assertFalse(actualUserManagementView.isResponsive());
    assertFalse(actualUserManagementView.getComponentIterator().hasNext());
    assertTrue(actualUserManagementView.isEnabled());
    assertTrue(actualUserManagementView.isVisible());
    assertTrue(actualUserManagementView.isSpacing());
    assertTrue(actualUserManagementView.getExtensions().isEmpty());
    Class<VerticalLayoutState> expectedStateType = VerticalLayoutState.class;
    assertEquals(expectedStateType, actualUserManagementView.getStateType());
    assertSame(
        AbstractOrderedLayout.ALIGNMENT_DEFAULT,
        actualUserManagementView.getDefaultComponentAlignment());
  }

  /**
   * Test {@link UserManagementView#getCurrentUsername()}.
   *
   * <p>Method under test: {@link UserManagementView#getCurrentUsername()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"java.lang.String UserManagementView.getCurrentUsername()"})
  public void testGetCurrentUsername() {
    // Arrange
    ProductDataServiceImpl productDataService =
        new ProductDataServiceImpl(
            mock(ProductRepository.class),
            mock(CategoryRepository.class),
            mock(DraftRepository.class),
            mock(UserRepository.class));
    UserRepository userRepository = mock(UserRepository.class);
    UserServiceImpl userService =
        new UserServiceImpl(
            userRepository, Argon2PasswordEncoder.defaultsForSpringSecurity_v5_2(), "Backend Mode");
    MessageServiceImpl messageService = new MessageServiceImpl(mock(MessageRepository.class));

    AppDataCache appDataCache = new AppDataCache(productDataService, userService, messageService);

    // Act and Assert
    assertNull(new UserManagementView(appDataCache).getCurrentUsername());
  }

  /**
   * Test {@link UserManagementView#onLoginChange(LoginChangeEvent)}.
   *
   * <ul>
   *   <li>Given {@link User.Role#ADMIN}.
   *   <li>Then calls {@link LoginChangeEvent#getRole()}.
   * </ul>
   *
   * <p>Method under test: {@link UserManagementView#onLoginChange(LoginChangeEvent)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void UserManagementView.onLoginChange(LoginChangeEvent)"})
  public void testOnLoginChange_givenAdmin_thenCallsGetRole() {
    // Arrange
    AbsoluteLayout absoluteLayout = mock(AbsoluteLayout.class);
    ProductDataServiceImpl productDataService =
        new ProductDataServiceImpl(
            mock(ProductRepository.class),
            mock(CategoryRepository.class),
            mock(DraftRepository.class),
            mock(UserRepository.class));
    UserRepository userRepository = mock(UserRepository.class);
    UserServiceImpl userService =
        new UserServiceImpl(
            userRepository, Argon2PasswordEncoder.defaultsForSpringSecurity_v5_2(), "Backend Mode");
    MessageServiceImpl messageService = new MessageServiceImpl(mock(MessageRepository.class));

    AppDataCache appDataCache = new AppDataCache(productDataService, userService, messageService);
    when(absoluteLayout.getUI()).thenReturn(new AppUI(new MainView(appDataCache)));
    when(absoluteLayout.getHeightUnits()).thenReturn(Unit.PIXELS);
    when(absoluteLayout.getParent()).thenReturn(new HelloView());
    doNothing().when(absoluteLayout).setParent(Mockito.<HasComponents>any());
    doNothing().when(absoluteLayout).setHeight(anyFloat(), Mockito.<Unit>any());
    ProductDataServiceImpl productDataService2 =
        new ProductDataServiceImpl(
            mock(ProductRepository.class),
            mock(CategoryRepository.class),
            mock(DraftRepository.class),
            mock(UserRepository.class));
    UserRepository userRepository2 = mock(UserRepository.class);
    UserServiceImpl userService2 =
        new UserServiceImpl(
            userRepository2,
            Argon2PasswordEncoder.defaultsForSpringSecurity_v5_2(),
            "Backend Mode");
    MessageServiceImpl messageService2 = new MessageServiceImpl(mock(MessageRepository.class));

    AppDataCache appDataCache2 =
        new AppDataCache(productDataService2, userService2, messageService2);

    UserManagementView userManagementView = new UserManagementView(appDataCache2);
    userManagementView.addComponentDetachListener(mock(ComponentDetachListener.class));
    userManagementView.addComponentsAndExpand(absoluteLayout);

    LoginChangeEvent event = mock(LoginChangeEvent.class);
    when(event.getRole()).thenReturn(Role.ADMIN);
    when(event.isLoggedIn()).thenReturn(true);
    when(event.getUsername()).thenReturn("janedoe");

    // Act
    userManagementView.onLoginChange(event);

    // Assert
    verify(event, atLeast(1)).getRole();
    verify(event).getUsername();
    verify(event).isLoggedIn();
    verify(absoluteLayout).getUI();
    verify(absoluteLayout).getHeightUnits();
    verify(absoluteLayout, atLeast(1)).getParent();
    verify(absoluteLayout, atLeast(1)).setParent(Mockito.<HasComponents>any());
    verify(absoluteLayout).setHeight(100.0f, Unit.PERCENTAGE);
  }
}
