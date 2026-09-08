package com.demo.application.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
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
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import com.vaadin.server.Sizeable;
import com.vaadin.server.Sizeable.Unit;
import com.vaadin.shared.ui.orderedlayout.VerticalLayoutState;
import com.vaadin.ui.AbstractOrderedLayout;
import org.junit.Test;
import org.junit.experimental.categories.Category;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@ContextConfiguration(classes = {AboutView.class, AppDataCache.class})
@RunWith(SpringJUnit4ClassRunner.class)
public class AboutViewDiffblueTest {
  @Autowired private AboutView aboutView;

  @Autowired private AppDataCache appDataCache;

  @MockBean private MessageService messageService;

  @MockBean private ProductDataService productDataService;

  @MockBean private UserService userService;

  /**
   * Test {@link AboutView#AboutView(AppDataCache)}.
   *
   * <p>Method under test: {@link AboutView#AboutView(AppDataCache)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AboutView.<init>(AppDataCache)"})
  public void testNewAboutView() {
    // Arrange and Act
    AboutView actualAboutView = new AboutView(appDataCache);

    // Assert
    assertEquals("", actualAboutView.getDescription());
    assertEquals("", actualAboutView.getStyleName());
    assertEquals("v-verticallayout", actualAboutView.getPrimaryStyleName());
    assertNull(actualAboutView.getErrorHandler());
    assertNull(actualAboutView.getComponentError());
    assertNull(actualAboutView.getErrorMessage());
    assertNull(actualAboutView.getIcon());
    assertNull(actualAboutView.getParent());
    assertNull(actualAboutView.getUI());
    assertNull(actualAboutView.getData());
    assertNull(actualAboutView.getCaption());
    assertNull(actualAboutView.getDebugId());
    assertNull(actualAboutView.getId());
    assertNull(actualAboutView.getLocale());
    assertEquals(-1.0f, actualAboutView.getHeight(), 0.0f);
    assertEquals(0, actualAboutView.getComponentCount());
    assertEquals(100.0f, actualAboutView.getWidth(), 0.0f);
    assertEquals(Unit.PERCENTAGE, actualAboutView.getWidthUnits());
    assertEquals(Unit.PIXELS, actualAboutView.getHeightUnits());
    assertFalse(actualAboutView.isAdmin());
    assertFalse(actualAboutView.isLoggedIn());
    assertFalse(actualAboutView.isAttached());
    assertFalse(actualAboutView.isCaptionAsHtml());
    assertFalse(actualAboutView.isConnectorEnabled());
    assertFalse(actualAboutView.isResponsive());
    assertFalse(actualAboutView.getComponentIterator().hasNext());
    assertTrue(actualAboutView.isEnabled());
    assertTrue(actualAboutView.isVisible());
    assertTrue(actualAboutView.isSpacing());
    assertTrue(actualAboutView.getExtensions().isEmpty());
    Class<VerticalLayoutState> expectedStateType = VerticalLayoutState.class;
    assertEquals(expectedStateType, actualAboutView.getStateType());
    assertSame(
        AbstractOrderedLayout.ALIGNMENT_DEFAULT, actualAboutView.getDefaultComponentAlignment());
  }

  /**
   * Test {@link AboutView#isLoggedIn()}.
   *
   * <ul>
   *   <li>Given {@link AboutView#AboutView(AppDataCache)} with appDataCache is {@link
   *       AppDataCache#AppDataCache(ProductDataService, UserService, MessageService)}.
   * </ul>
   *
   * <p>Method under test: {@link AboutView#isLoggedIn()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"boolean AboutView.isLoggedIn()"})
  public void testIsLoggedIn_givenAboutViewWithAppDataCacheIsAppDataCache() {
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
    assertFalse(new AboutView(appDataCache).isLoggedIn());
  }

  /**
   * Test {@link AboutView#isLoggedIn()}.
   *
   * <ul>
   *   <li>Given {@link AboutView#AboutView(AppDataCache)} with appDataCache is {@link
   *       AppDataCache#AppDataCache(ProductDataService, UserService, MessageService)} Parent is
   *       {@link HelloView} (default constructor).
   * </ul>
   *
   * <p>Method under test: {@link AboutView#isLoggedIn()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"boolean AboutView.isLoggedIn()"})
  public void testIsLoggedIn_givenAboutViewWithAppDataCacheIsAppDataCacheParentIsHelloView() {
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

    AboutView aboutView = new AboutView(appDataCache);
    aboutView.setParent(new HelloView());

    // Act and Assert
    assertFalse(aboutView.isLoggedIn());
  }

  /**
   * Test {@link AboutView#isAdmin()}.
   *
   * <ul>
   *   <li>Given {@link AboutView#AboutView(AppDataCache)} with appDataCache is {@link
   *       AppDataCache#AppDataCache(ProductDataService, UserService, MessageService)}.
   * </ul>
   *
   * <p>Method under test: {@link AboutView#isAdmin()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"boolean AboutView.isAdmin()"})
  public void testIsAdmin_givenAboutViewWithAppDataCacheIsAppDataCache() {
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
    assertFalse(new AboutView(appDataCache).isAdmin());
  }

  /**
   * Test {@link AboutView#isAdmin()}.
   *
   * <ul>
   *   <li>Given {@link AboutView#AboutView(AppDataCache)} with appDataCache is {@link
   *       AppDataCache#AppDataCache(ProductDataService, UserService, MessageService)} Parent is
   *       {@link HelloView} (default constructor).
   * </ul>
   *
   * <p>Method under test: {@link AboutView#isAdmin()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"boolean AboutView.isAdmin()"})
  public void testIsAdmin_givenAboutViewWithAppDataCacheIsAppDataCacheParentIsHelloView() {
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

    AboutView aboutView = new AboutView(appDataCache);
    aboutView.setParent(new HelloView());

    // Act and Assert
    assertFalse(aboutView.isAdmin());
  }
}
