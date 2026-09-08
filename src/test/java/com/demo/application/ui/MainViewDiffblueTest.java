package com.demo.application.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.atLeast;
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
import com.demo.application.service.impl.MessageServiceImpl;
import com.demo.application.service.impl.ProductDataServiceImpl;
import com.demo.application.service.impl.UserServiceImpl;
import com.demo.application.ui.view.AboutView;
import com.demo.application.ui.view.CategoryView;
import com.demo.application.ui.view.HelloView;
import com.demo.application.ui.view.ProductView;
import com.demo.application.ui.view.UserManagementView;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import com.vaadin.server.Sizeable;
import com.vaadin.server.Sizeable.Unit;
import com.vaadin.shared.ui.orderedlayout.VerticalLayoutState;
import com.vaadin.ui.AbstractOrderedLayout;
import com.vaadin.ui.Button;
import com.vaadin.ui.Component;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import java.util.ArrayList;
import java.util.Iterator;
import org.junit.Test;
import org.junit.experimental.categories.Category;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;

public class MainViewDiffblueTest {
  /**
   * Test {@link MainView#init()}.
   *
   * <p>Method under test: {@link MainView#init()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void MainView.init()"})
  public void testInit() {
    // Arrange
    ProductDataServiceImpl productDataService =
        new ProductDataServiceImpl(
            mock(ProductRepository.class),
            mock(CategoryRepository.class),
            mock(DraftRepository.class),
            mock(UserRepository.class));
    MessageServiceImpl messageService = new MessageServiceImpl(mock(MessageRepository.class));

    AppDataCache appDataCache = new AppDataCache(productDataService, null, messageService);
    MainView mainView = new MainView(appDataCache);

    // Act
    mainView.init();

    // Assert
    Iterator<Component> componentIterator = mainView.getComponentIterator();
    Component nextResult = componentIterator.next();
    Component nextResult2 = componentIterator.next();
    assertFalse(componentIterator.hasNext());
    assertTrue(nextResult instanceof HorizontalLayout);
    Iterator<Component> componentIterator2 = ((HorizontalLayout) nextResult).getComponentIterator();
    Component nextResult3 = componentIterator2.next();
    Component nextResult4 = componentIterator2.next();
    Component nextResult5 = componentIterator2.next();
    assertTrue(componentIterator2.hasNext());
    assertTrue(nextResult3 instanceof Label);
    assertTrue(nextResult4 instanceof Button);
    assertTrue(nextResult5 instanceof Button);
    assertSame(mainView, nextResult.getParent());
    assertTrue(nextResult2 instanceof CssLayout);
    Iterator<Component> componentIterator3 = ((CssLayout) nextResult2).getComponentIterator();
    Component nextResult6 = componentIterator3.next();
    assertFalse(componentIterator3.hasNext());
    assertTrue(nextResult6 instanceof HelloView);
    assertSame(mainView, nextResult2.getParent());
  }

  /**
   * Test {@link MainView#init()}.
   *
   * <ul>
   *   <li>Given {@link User#User()} Id is one.
   *   <li>Then calls {@link UserRepository#findAll()}.
   * </ul>
   *
   * <p>Method under test: {@link MainView#init()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void MainView.init()"})
  public void testInit_givenUserIdIsOne_thenCallsFindAll() {
    // Arrange
    ProductDataServiceImpl productDataService =
        new ProductDataServiceImpl(
            mock(ProductRepository.class),
            mock(CategoryRepository.class),
            mock(DraftRepository.class),
            mock(UserRepository.class));

    UserRepository userRepository = mock(UserRepository.class);

    ArrayList<User> userList = new ArrayList<>();

    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);
    userList.add(user);
    when(userRepository.findAll()).thenReturn(userList);
    UserServiceImpl userService =
        new UserServiceImpl(
            userRepository, Argon2PasswordEncoder.defaultsForSpringSecurity_v5_2(), "Backend Mode");
    MessageServiceImpl messageService = new MessageServiceImpl(mock(MessageRepository.class));

    AppDataCache appDataCache = new AppDataCache(productDataService, userService, messageService);
    MainView mainView = new MainView(appDataCache);

    // Act
    mainView.init();

    // Assert
    verify(userRepository).findAll();
    Iterator<Component> componentIterator = mainView.getComponentIterator();
    Component nextResult = componentIterator.next();
    Component nextResult2 = componentIterator.next();
    assertFalse(componentIterator.hasNext());
    assertTrue(nextResult instanceof HorizontalLayout);
    Iterator<Component> componentIterator2 = ((HorizontalLayout) nextResult).getComponentIterator();
    Component nextResult3 = componentIterator2.next();
    Component nextResult4 = componentIterator2.next();
    Component nextResult5 = componentIterator2.next();
    assertTrue(componentIterator2.hasNext());
    assertTrue(nextResult3 instanceof Label);
    assertTrue(nextResult4 instanceof Button);
    assertTrue(nextResult5 instanceof Button);
    assertSame(mainView, nextResult.getParent());
    assertTrue(nextResult2 instanceof CssLayout);
    Iterator<Component> componentIterator3 = ((CssLayout) nextResult2).getComponentIterator();
    Component nextResult6 = componentIterator3.next();
    assertFalse(componentIterator3.hasNext());
    assertTrue(nextResult6 instanceof HelloView);
    assertSame(mainView, nextResult2.getParent());
  }

  /**
   * Test {@link MainView#init()}.
   *
   * <ul>
   *   <li>Given {@link UserRepository} {@link UserRepository#findAll()} return {@link
   *       ArrayList#ArrayList()}.
   *   <li>Then calls {@link UserRepository#findAll()}.
   * </ul>
   *
   * <p>Method under test: {@link MainView#init()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void MainView.init()"})
  public void testInit_givenUserRepositoryFindAllReturnArrayList_thenCallsFindAll() {
    // Arrange
    ProductDataServiceImpl productDataService =
        new ProductDataServiceImpl(
            mock(ProductRepository.class),
            mock(CategoryRepository.class),
            mock(DraftRepository.class),
            mock(UserRepository.class));

    UserRepository userRepository = mock(UserRepository.class);
    when(userRepository.findAll()).thenReturn(new ArrayList<>());
    UserServiceImpl userService =
        new UserServiceImpl(
            userRepository, Argon2PasswordEncoder.defaultsForSpringSecurity_v5_2(), "Backend Mode");
    MessageServiceImpl messageService = new MessageServiceImpl(mock(MessageRepository.class));

    AppDataCache appDataCache = new AppDataCache(productDataService, userService, messageService);
    MainView mainView = new MainView(appDataCache);

    // Act
    mainView.init();

    // Assert
    verify(userRepository).findAll();
    Iterator<Component> componentIterator = mainView.getComponentIterator();
    Component nextResult = componentIterator.next();
    Component nextResult2 = componentIterator.next();
    assertFalse(componentIterator.hasNext());
    assertTrue(nextResult instanceof HorizontalLayout);
    Iterator<Component> componentIterator2 = ((HorizontalLayout) nextResult).getComponentIterator();
    Component nextResult3 = componentIterator2.next();
    Component nextResult4 = componentIterator2.next();
    Component nextResult5 = componentIterator2.next();
    assertTrue(componentIterator2.hasNext());
    assertTrue(nextResult3 instanceof Label);
    assertTrue(nextResult4 instanceof Button);
    assertTrue(nextResult5 instanceof Button);
    assertSame(mainView, nextResult.getParent());
    assertTrue(nextResult2 instanceof CssLayout);
    Iterator<Component> componentIterator3 = ((CssLayout) nextResult2).getComponentIterator();
    Component nextResult6 = componentIterator3.next();
    assertFalse(componentIterator3.hasNext());
    assertTrue(nextResult6 instanceof HelloView);
    assertSame(mainView, nextResult2.getParent());
  }

  /**
   * Test {@link MainView#createProductView()}.
   *
   * <p>Method under test: {@link MainView#createProductView()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"ProductView MainView.createProductView()"})
  public void testCreateProductView() {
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

    // Act
    ProductView actualCreateProductViewResult = new MainView(appDataCache).createProductView();

    // Assert
    assertEquals("", actualCreateProductViewResult.getDescription());
    assertEquals("", actualCreateProductViewResult.getStyleName());
    assertEquals("v-verticallayout", actualCreateProductViewResult.getPrimaryStyleName());
    assertNull(actualCreateProductViewResult.getErrorHandler());
    assertNull(actualCreateProductViewResult.getComponentError());
    assertNull(actualCreateProductViewResult.getErrorMessage());
    assertNull(actualCreateProductViewResult.getIcon());
    assertNull(actualCreateProductViewResult.getParent());
    assertNull(actualCreateProductViewResult.getUI());
    assertNull(actualCreateProductViewResult.getData());
    assertNull(actualCreateProductViewResult.getCaption());
    assertNull(actualCreateProductViewResult.getDebugId());
    assertNull(actualCreateProductViewResult.getId());
    assertNull(actualCreateProductViewResult.getLocale());
    assertEquals(-1.0f, actualCreateProductViewResult.getHeight(), 0.0f);
    assertEquals(0, actualCreateProductViewResult.getComponentCount());
    assertEquals(100.0f, actualCreateProductViewResult.getWidth(), 0.0f);
    assertEquals(Unit.PERCENTAGE, actualCreateProductViewResult.getWidthUnits());
    assertEquals(Unit.PIXELS, actualCreateProductViewResult.getHeightUnits());
    assertFalse(actualCreateProductViewResult.isAttached());
    assertFalse(actualCreateProductViewResult.isCaptionAsHtml());
    assertFalse(actualCreateProductViewResult.isConnectorEnabled());
    assertFalse(actualCreateProductViewResult.isResponsive());
    assertFalse(actualCreateProductViewResult.getComponentIterator().hasNext());
    assertTrue(actualCreateProductViewResult.isEnabled());
    assertTrue(actualCreateProductViewResult.isVisible());
    assertTrue(actualCreateProductViewResult.isSpacing());
    assertTrue(actualCreateProductViewResult.getExtensions().isEmpty());
    Class<VerticalLayoutState> expectedStateType = VerticalLayoutState.class;
    assertEquals(expectedStateType, actualCreateProductViewResult.getStateType());
    assertSame(
        AbstractOrderedLayout.ALIGNMENT_DEFAULT,
        actualCreateProductViewResult.getDefaultComponentAlignment());
  }

  /**
   * Test {@link MainView#createProductView()}.
   *
   * <p>Method under test: {@link MainView#createProductView()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"ProductView MainView.createProductView()"})
  public void testCreateProductView2() {
    // Arrange
    UserRepository userRepository = mock(UserRepository.class);
    UserServiceImpl userService =
        new UserServiceImpl(
            userRepository, Argon2PasswordEncoder.defaultsForSpringSecurity_v5_2(), "Backend Mode");
    MessageServiceImpl messageService = new MessageServiceImpl(mock(MessageRepository.class));

    AppDataCache appDataCache = new AppDataCache(null, userService, messageService);

    // Act
    ProductView actualCreateProductViewResult = new MainView(appDataCache).createProductView();

    // Assert
    assertEquals("", actualCreateProductViewResult.getDescription());
    assertEquals("", actualCreateProductViewResult.getStyleName());
    assertEquals("v-verticallayout", actualCreateProductViewResult.getPrimaryStyleName());
    assertNull(actualCreateProductViewResult.getErrorHandler());
    assertNull(actualCreateProductViewResult.getComponentError());
    assertNull(actualCreateProductViewResult.getErrorMessage());
    assertNull(actualCreateProductViewResult.getIcon());
    assertNull(actualCreateProductViewResult.getParent());
    assertNull(actualCreateProductViewResult.getUI());
    assertNull(actualCreateProductViewResult.getData());
    assertNull(actualCreateProductViewResult.getCaption());
    assertNull(actualCreateProductViewResult.getDebugId());
    assertNull(actualCreateProductViewResult.getId());
    assertNull(actualCreateProductViewResult.getLocale());
    assertEquals(-1.0f, actualCreateProductViewResult.getHeight(), 0.0f);
    assertEquals(0, actualCreateProductViewResult.getComponentCount());
    assertEquals(100.0f, actualCreateProductViewResult.getWidth(), 0.0f);
    assertEquals(Unit.PERCENTAGE, actualCreateProductViewResult.getWidthUnits());
    assertEquals(Unit.PIXELS, actualCreateProductViewResult.getHeightUnits());
    assertFalse(actualCreateProductViewResult.isAttached());
    assertFalse(actualCreateProductViewResult.isCaptionAsHtml());
    assertFalse(actualCreateProductViewResult.isConnectorEnabled());
    assertFalse(actualCreateProductViewResult.isResponsive());
    assertFalse(actualCreateProductViewResult.getComponentIterator().hasNext());
    assertTrue(actualCreateProductViewResult.isEnabled());
    assertTrue(actualCreateProductViewResult.isVisible());
    assertTrue(actualCreateProductViewResult.isSpacing());
    assertTrue(actualCreateProductViewResult.getExtensions().isEmpty());
    Class<VerticalLayoutState> expectedStateType = VerticalLayoutState.class;
    assertEquals(expectedStateType, actualCreateProductViewResult.getStateType());
    assertSame(
        AbstractOrderedLayout.ALIGNMENT_DEFAULT,
        actualCreateProductViewResult.getDefaultComponentAlignment());
  }

  /**
   * Test {@link MainView#createProductView()}.
   *
   * <ul>
   *   <li>Then calls {@link AppDataCache#getProductDataService()}.
   * </ul>
   *
   * <p>Method under test: {@link MainView#createProductView()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"ProductView MainView.createProductView()"})
  public void testCreateProductView_thenCallsGetProductDataService() {
    // Arrange
    AppDataCache appDataCache = mock(AppDataCache.class);
    ProductDataServiceImpl productDataServiceImpl =
        new ProductDataServiceImpl(
            mock(ProductRepository.class),
            mock(CategoryRepository.class),
            mock(DraftRepository.class),
            mock(UserRepository.class));
    when(appDataCache.getProductDataService()).thenReturn(productDataServiceImpl);
    UserRepository userRepository = mock(UserRepository.class);
    UserServiceImpl userServiceImpl =
        new UserServiceImpl(
            userRepository, Argon2PasswordEncoder.defaultsForSpringSecurity_v5_2(), "Backend Mode");
    when(appDataCache.getUserService()).thenReturn(userServiceImpl);

    // Act
    ProductView actualCreateProductViewResult = new MainView(appDataCache).createProductView();

    // Assert
    verify(appDataCache).getProductDataService();
    verify(appDataCache, atLeast(1)).getUserService();
    assertEquals("", actualCreateProductViewResult.getDescription());
    assertEquals("", actualCreateProductViewResult.getStyleName());
    assertEquals("v-verticallayout", actualCreateProductViewResult.getPrimaryStyleName());
    assertNull(actualCreateProductViewResult.getErrorHandler());
    assertNull(actualCreateProductViewResult.getComponentError());
    assertNull(actualCreateProductViewResult.getErrorMessage());
    assertNull(actualCreateProductViewResult.getIcon());
    assertNull(actualCreateProductViewResult.getParent());
    assertNull(actualCreateProductViewResult.getUI());
    assertNull(actualCreateProductViewResult.getData());
    assertNull(actualCreateProductViewResult.getCaption());
    assertNull(actualCreateProductViewResult.getDebugId());
    assertNull(actualCreateProductViewResult.getId());
    assertNull(actualCreateProductViewResult.getLocale());
    assertEquals(-1.0f, actualCreateProductViewResult.getHeight(), 0.0f);
    assertEquals(0, actualCreateProductViewResult.getComponentCount());
    assertEquals(100.0f, actualCreateProductViewResult.getWidth(), 0.0f);
    assertEquals(Unit.PERCENTAGE, actualCreateProductViewResult.getWidthUnits());
    assertEquals(Unit.PIXELS, actualCreateProductViewResult.getHeightUnits());
    assertFalse(actualCreateProductViewResult.isAttached());
    assertFalse(actualCreateProductViewResult.isCaptionAsHtml());
    assertFalse(actualCreateProductViewResult.isConnectorEnabled());
    assertFalse(actualCreateProductViewResult.isResponsive());
    assertFalse(actualCreateProductViewResult.getComponentIterator().hasNext());
    assertTrue(actualCreateProductViewResult.isEnabled());
    assertTrue(actualCreateProductViewResult.isVisible());
    assertTrue(actualCreateProductViewResult.isSpacing());
    assertTrue(actualCreateProductViewResult.getExtensions().isEmpty());
    Class<VerticalLayoutState> expectedStateType = VerticalLayoutState.class;
    assertEquals(expectedStateType, actualCreateProductViewResult.getStateType());
    assertSame(
        AbstractOrderedLayout.ALIGNMENT_DEFAULT,
        actualCreateProductViewResult.getDefaultComponentAlignment());
  }

  /**
   * Test {@link MainView#createCategoryView()}.
   *
   * <p>Method under test: {@link MainView#createCategoryView()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"CategoryView MainView.createCategoryView()"})
  public void testCreateCategoryView() {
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

    // Act
    CategoryView actualCreateCategoryViewResult = new MainView(appDataCache).createCategoryView();

    // Assert
    assertEquals("", actualCreateCategoryViewResult.getDescription());
    assertEquals("", actualCreateCategoryViewResult.getStyleName());
    assertEquals("v-verticallayout", actualCreateCategoryViewResult.getPrimaryStyleName());
    assertNull(actualCreateCategoryViewResult.getErrorHandler());
    assertNull(actualCreateCategoryViewResult.getComponentError());
    assertNull(actualCreateCategoryViewResult.getErrorMessage());
    assertNull(actualCreateCategoryViewResult.getIcon());
    assertNull(actualCreateCategoryViewResult.getParent());
    assertNull(actualCreateCategoryViewResult.getUI());
    assertNull(actualCreateCategoryViewResult.getData());
    assertNull(actualCreateCategoryViewResult.getCaption());
    assertNull(actualCreateCategoryViewResult.getDebugId());
    assertNull(actualCreateCategoryViewResult.getId());
    assertNull(actualCreateCategoryViewResult.getLocale());
    assertEquals(-1.0f, actualCreateCategoryViewResult.getHeight(), 0.0f);
    assertEquals(0, actualCreateCategoryViewResult.getComponentCount());
    assertEquals(100.0f, actualCreateCategoryViewResult.getWidth(), 0.0f);
    assertEquals(Unit.PERCENTAGE, actualCreateCategoryViewResult.getWidthUnits());
    assertEquals(Unit.PIXELS, actualCreateCategoryViewResult.getHeightUnits());
    assertFalse(actualCreateCategoryViewResult.isAttached());
    assertFalse(actualCreateCategoryViewResult.isCaptionAsHtml());
    assertFalse(actualCreateCategoryViewResult.isConnectorEnabled());
    assertFalse(actualCreateCategoryViewResult.isResponsive());
    assertFalse(actualCreateCategoryViewResult.getComponentIterator().hasNext());
    assertTrue(actualCreateCategoryViewResult.isEnabled());
    assertTrue(actualCreateCategoryViewResult.isVisible());
    assertTrue(actualCreateCategoryViewResult.isSpacing());
    assertTrue(actualCreateCategoryViewResult.getExtensions().isEmpty());
    Class<VerticalLayoutState> expectedStateType = VerticalLayoutState.class;
    assertEquals(expectedStateType, actualCreateCategoryViewResult.getStateType());
    assertSame(
        AbstractOrderedLayout.ALIGNMENT_DEFAULT,
        actualCreateCategoryViewResult.getDefaultComponentAlignment());
  }

  /**
   * Test {@link MainView#createCategoryView()}.
   *
   * <p>Method under test: {@link MainView#createCategoryView()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"CategoryView MainView.createCategoryView()"})
  public void testCreateCategoryView2() {
    // Arrange
    UserRepository userRepository = mock(UserRepository.class);
    UserServiceImpl userService =
        new UserServiceImpl(
            userRepository, Argon2PasswordEncoder.defaultsForSpringSecurity_v5_2(), "Backend Mode");
    MessageServiceImpl messageService = new MessageServiceImpl(mock(MessageRepository.class));

    AppDataCache appDataCache = new AppDataCache(null, userService, messageService);

    // Act
    CategoryView actualCreateCategoryViewResult = new MainView(appDataCache).createCategoryView();

    // Assert
    assertEquals("", actualCreateCategoryViewResult.getDescription());
    assertEquals("", actualCreateCategoryViewResult.getStyleName());
    assertEquals("v-verticallayout", actualCreateCategoryViewResult.getPrimaryStyleName());
    assertNull(actualCreateCategoryViewResult.getErrorHandler());
    assertNull(actualCreateCategoryViewResult.getComponentError());
    assertNull(actualCreateCategoryViewResult.getErrorMessage());
    assertNull(actualCreateCategoryViewResult.getIcon());
    assertNull(actualCreateCategoryViewResult.getParent());
    assertNull(actualCreateCategoryViewResult.getUI());
    assertNull(actualCreateCategoryViewResult.getData());
    assertNull(actualCreateCategoryViewResult.getCaption());
    assertNull(actualCreateCategoryViewResult.getDebugId());
    assertNull(actualCreateCategoryViewResult.getId());
    assertNull(actualCreateCategoryViewResult.getLocale());
    assertEquals(-1.0f, actualCreateCategoryViewResult.getHeight(), 0.0f);
    assertEquals(0, actualCreateCategoryViewResult.getComponentCount());
    assertEquals(100.0f, actualCreateCategoryViewResult.getWidth(), 0.0f);
    assertEquals(Unit.PERCENTAGE, actualCreateCategoryViewResult.getWidthUnits());
    assertEquals(Unit.PIXELS, actualCreateCategoryViewResult.getHeightUnits());
    assertFalse(actualCreateCategoryViewResult.isAttached());
    assertFalse(actualCreateCategoryViewResult.isCaptionAsHtml());
    assertFalse(actualCreateCategoryViewResult.isConnectorEnabled());
    assertFalse(actualCreateCategoryViewResult.isResponsive());
    assertFalse(actualCreateCategoryViewResult.getComponentIterator().hasNext());
    assertTrue(actualCreateCategoryViewResult.isEnabled());
    assertTrue(actualCreateCategoryViewResult.isVisible());
    assertTrue(actualCreateCategoryViewResult.isSpacing());
    assertTrue(actualCreateCategoryViewResult.getExtensions().isEmpty());
    Class<VerticalLayoutState> expectedStateType = VerticalLayoutState.class;
    assertEquals(expectedStateType, actualCreateCategoryViewResult.getStateType());
    assertSame(
        AbstractOrderedLayout.ALIGNMENT_DEFAULT,
        actualCreateCategoryViewResult.getDefaultComponentAlignment());
  }

  /**
   * Test {@link MainView#createCategoryView()}.
   *
   * <ul>
   *   <li>Then calls {@link AppDataCache#getProductDataService()}.
   * </ul>
   *
   * <p>Method under test: {@link MainView#createCategoryView()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"CategoryView MainView.createCategoryView()"})
  public void testCreateCategoryView_thenCallsGetProductDataService() {
    // Arrange
    AppDataCache appDataCache = mock(AppDataCache.class);
    ProductDataServiceImpl productDataServiceImpl =
        new ProductDataServiceImpl(
            mock(ProductRepository.class),
            mock(CategoryRepository.class),
            mock(DraftRepository.class),
            mock(UserRepository.class));
    when(appDataCache.getProductDataService()).thenReturn(productDataServiceImpl);
    UserRepository userRepository = mock(UserRepository.class);
    UserServiceImpl userServiceImpl =
        new UserServiceImpl(
            userRepository, Argon2PasswordEncoder.defaultsForSpringSecurity_v5_2(), "Backend Mode");
    when(appDataCache.getUserService()).thenReturn(userServiceImpl);

    // Act
    CategoryView actualCreateCategoryViewResult = new MainView(appDataCache).createCategoryView();

    // Assert
    verify(appDataCache).getProductDataService();
    verify(appDataCache).getUserService();
    assertEquals("", actualCreateCategoryViewResult.getDescription());
    assertEquals("", actualCreateCategoryViewResult.getStyleName());
    assertEquals("v-verticallayout", actualCreateCategoryViewResult.getPrimaryStyleName());
    assertNull(actualCreateCategoryViewResult.getErrorHandler());
    assertNull(actualCreateCategoryViewResult.getComponentError());
    assertNull(actualCreateCategoryViewResult.getErrorMessage());
    assertNull(actualCreateCategoryViewResult.getIcon());
    assertNull(actualCreateCategoryViewResult.getParent());
    assertNull(actualCreateCategoryViewResult.getUI());
    assertNull(actualCreateCategoryViewResult.getData());
    assertNull(actualCreateCategoryViewResult.getCaption());
    assertNull(actualCreateCategoryViewResult.getDebugId());
    assertNull(actualCreateCategoryViewResult.getId());
    assertNull(actualCreateCategoryViewResult.getLocale());
    assertEquals(-1.0f, actualCreateCategoryViewResult.getHeight(), 0.0f);
    assertEquals(0, actualCreateCategoryViewResult.getComponentCount());
    assertEquals(100.0f, actualCreateCategoryViewResult.getWidth(), 0.0f);
    assertEquals(Unit.PERCENTAGE, actualCreateCategoryViewResult.getWidthUnits());
    assertEquals(Unit.PIXELS, actualCreateCategoryViewResult.getHeightUnits());
    assertFalse(actualCreateCategoryViewResult.isAttached());
    assertFalse(actualCreateCategoryViewResult.isCaptionAsHtml());
    assertFalse(actualCreateCategoryViewResult.isConnectorEnabled());
    assertFalse(actualCreateCategoryViewResult.isResponsive());
    assertFalse(actualCreateCategoryViewResult.getComponentIterator().hasNext());
    assertTrue(actualCreateCategoryViewResult.isEnabled());
    assertTrue(actualCreateCategoryViewResult.isVisible());
    assertTrue(actualCreateCategoryViewResult.isSpacing());
    assertTrue(actualCreateCategoryViewResult.getExtensions().isEmpty());
    Class<VerticalLayoutState> expectedStateType = VerticalLayoutState.class;
    assertEquals(expectedStateType, actualCreateCategoryViewResult.getStateType());
    assertSame(
        AbstractOrderedLayout.ALIGNMENT_DEFAULT,
        actualCreateCategoryViewResult.getDefaultComponentAlignment());
  }

  /**
   * Test {@link MainView#createUserManagementView()}.
   *
   * <p>Method under test: {@link MainView#createUserManagementView()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"UserManagementView MainView.createUserManagementView()"})
  public void testCreateUserManagementView() {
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

    // Act
    UserManagementView actualCreateUserManagementViewResult =
        new MainView(appDataCache).createUserManagementView();

    // Assert
    assertEquals("", actualCreateUserManagementViewResult.getDescription());
    assertEquals("", actualCreateUserManagementViewResult.getStyleName());
    assertEquals("v-verticallayout", actualCreateUserManagementViewResult.getPrimaryStyleName());
    assertNull(actualCreateUserManagementViewResult.getErrorHandler());
    assertNull(actualCreateUserManagementViewResult.getComponentError());
    assertNull(actualCreateUserManagementViewResult.getErrorMessage());
    assertNull(actualCreateUserManagementViewResult.getIcon());
    assertNull(actualCreateUserManagementViewResult.getParent());
    assertNull(actualCreateUserManagementViewResult.getUI());
    assertNull(actualCreateUserManagementViewResult.getData());
    assertNull(actualCreateUserManagementViewResult.getCaption());
    assertNull(actualCreateUserManagementViewResult.getDebugId());
    assertNull(actualCreateUserManagementViewResult.getId());
    assertNull(actualCreateUserManagementViewResult.getLocale());
    assertEquals(-1.0f, actualCreateUserManagementViewResult.getHeight(), 0.0f);
    assertEquals(0, actualCreateUserManagementViewResult.getComponentCount());
    assertEquals(100.0f, actualCreateUserManagementViewResult.getWidth(), 0.0f);
    assertEquals(Unit.PERCENTAGE, actualCreateUserManagementViewResult.getWidthUnits());
    assertEquals(Unit.PIXELS, actualCreateUserManagementViewResult.getHeightUnits());
    assertFalse(actualCreateUserManagementViewResult.isAttached());
    assertFalse(actualCreateUserManagementViewResult.isCaptionAsHtml());
    assertFalse(actualCreateUserManagementViewResult.isConnectorEnabled());
    assertFalse(actualCreateUserManagementViewResult.isResponsive());
    assertFalse(actualCreateUserManagementViewResult.getComponentIterator().hasNext());
    assertTrue(actualCreateUserManagementViewResult.isEnabled());
    assertTrue(actualCreateUserManagementViewResult.isVisible());
    assertTrue(actualCreateUserManagementViewResult.isSpacing());
    assertTrue(actualCreateUserManagementViewResult.getExtensions().isEmpty());
    Class<VerticalLayoutState> expectedStateType = VerticalLayoutState.class;
    assertEquals(expectedStateType, actualCreateUserManagementViewResult.getStateType());
    assertSame(
        AbstractOrderedLayout.ALIGNMENT_DEFAULT,
        actualCreateUserManagementViewResult.getDefaultComponentAlignment());
  }

  /**
   * Test {@link MainView#createUserManagementView()}.
   *
   * <p>Method under test: {@link MainView#createUserManagementView()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"UserManagementView MainView.createUserManagementView()"})
  public void testCreateUserManagementView2() {
    // Arrange
    ProductDataServiceImpl productDataService =
        new ProductDataServiceImpl(
            mock(ProductRepository.class),
            mock(CategoryRepository.class),
            mock(DraftRepository.class),
            mock(UserRepository.class));
    MessageServiceImpl messageService = new MessageServiceImpl(mock(MessageRepository.class));

    AppDataCache appDataCache = new AppDataCache(productDataService, null, messageService);

    // Act
    UserManagementView actualCreateUserManagementViewResult =
        new MainView(appDataCache).createUserManagementView();

    // Assert
    assertEquals("", actualCreateUserManagementViewResult.getDescription());
    assertEquals("", actualCreateUserManagementViewResult.getStyleName());
    assertEquals("v-verticallayout", actualCreateUserManagementViewResult.getPrimaryStyleName());
    assertNull(actualCreateUserManagementViewResult.getErrorHandler());
    assertNull(actualCreateUserManagementViewResult.getComponentError());
    assertNull(actualCreateUserManagementViewResult.getErrorMessage());
    assertNull(actualCreateUserManagementViewResult.getIcon());
    assertNull(actualCreateUserManagementViewResult.getParent());
    assertNull(actualCreateUserManagementViewResult.getUI());
    assertNull(actualCreateUserManagementViewResult.getData());
    assertNull(actualCreateUserManagementViewResult.getCaption());
    assertNull(actualCreateUserManagementViewResult.getDebugId());
    assertNull(actualCreateUserManagementViewResult.getId());
    assertNull(actualCreateUserManagementViewResult.getLocale());
    assertEquals(-1.0f, actualCreateUserManagementViewResult.getHeight(), 0.0f);
    assertEquals(0, actualCreateUserManagementViewResult.getComponentCount());
    assertEquals(100.0f, actualCreateUserManagementViewResult.getWidth(), 0.0f);
    assertEquals(Unit.PERCENTAGE, actualCreateUserManagementViewResult.getWidthUnits());
    assertEquals(Unit.PIXELS, actualCreateUserManagementViewResult.getHeightUnits());
    assertFalse(actualCreateUserManagementViewResult.isAttached());
    assertFalse(actualCreateUserManagementViewResult.isCaptionAsHtml());
    assertFalse(actualCreateUserManagementViewResult.isConnectorEnabled());
    assertFalse(actualCreateUserManagementViewResult.isResponsive());
    assertFalse(actualCreateUserManagementViewResult.getComponentIterator().hasNext());
    assertTrue(actualCreateUserManagementViewResult.isEnabled());
    assertTrue(actualCreateUserManagementViewResult.isVisible());
    assertTrue(actualCreateUserManagementViewResult.isSpacing());
    assertTrue(actualCreateUserManagementViewResult.getExtensions().isEmpty());
    Class<VerticalLayoutState> expectedStateType = VerticalLayoutState.class;
    assertEquals(expectedStateType, actualCreateUserManagementViewResult.getStateType());
    assertSame(
        AbstractOrderedLayout.ALIGNMENT_DEFAULT,
        actualCreateUserManagementViewResult.getDefaultComponentAlignment());
  }

  /**
   * Test {@link MainView#createUserManagementView()}.
   *
   * <ul>
   *   <li>Then calls {@link AppDataCache#getUserService()}.
   * </ul>
   *
   * <p>Method under test: {@link MainView#createUserManagementView()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"UserManagementView MainView.createUserManagementView()"})
  public void testCreateUserManagementView_thenCallsGetUserService() {
    // Arrange
    AppDataCache appDataCache = mock(AppDataCache.class);
    UserRepository userRepository = mock(UserRepository.class);
    UserServiceImpl userServiceImpl =
        new UserServiceImpl(
            userRepository, Argon2PasswordEncoder.defaultsForSpringSecurity_v5_2(), "Backend Mode");
    when(appDataCache.getUserService()).thenReturn(userServiceImpl);

    // Act
    UserManagementView actualCreateUserManagementViewResult =
        new MainView(appDataCache).createUserManagementView();

    // Assert
    verify(appDataCache, atLeast(1)).getUserService();
    assertEquals("", actualCreateUserManagementViewResult.getDescription());
    assertEquals("", actualCreateUserManagementViewResult.getStyleName());
    assertEquals("v-verticallayout", actualCreateUserManagementViewResult.getPrimaryStyleName());
    assertNull(actualCreateUserManagementViewResult.getErrorHandler());
    assertNull(actualCreateUserManagementViewResult.getComponentError());
    assertNull(actualCreateUserManagementViewResult.getErrorMessage());
    assertNull(actualCreateUserManagementViewResult.getIcon());
    assertNull(actualCreateUserManagementViewResult.getParent());
    assertNull(actualCreateUserManagementViewResult.getUI());
    assertNull(actualCreateUserManagementViewResult.getData());
    assertNull(actualCreateUserManagementViewResult.getCaption());
    assertNull(actualCreateUserManagementViewResult.getDebugId());
    assertNull(actualCreateUserManagementViewResult.getId());
    assertNull(actualCreateUserManagementViewResult.getLocale());
    assertEquals(-1.0f, actualCreateUserManagementViewResult.getHeight(), 0.0f);
    assertEquals(0, actualCreateUserManagementViewResult.getComponentCount());
    assertEquals(100.0f, actualCreateUserManagementViewResult.getWidth(), 0.0f);
    assertEquals(Unit.PERCENTAGE, actualCreateUserManagementViewResult.getWidthUnits());
    assertEquals(Unit.PIXELS, actualCreateUserManagementViewResult.getHeightUnits());
    assertFalse(actualCreateUserManagementViewResult.isAttached());
    assertFalse(actualCreateUserManagementViewResult.isCaptionAsHtml());
    assertFalse(actualCreateUserManagementViewResult.isConnectorEnabled());
    assertFalse(actualCreateUserManagementViewResult.isResponsive());
    assertFalse(actualCreateUserManagementViewResult.getComponentIterator().hasNext());
    assertTrue(actualCreateUserManagementViewResult.isEnabled());
    assertTrue(actualCreateUserManagementViewResult.isVisible());
    assertTrue(actualCreateUserManagementViewResult.isSpacing());
    assertTrue(actualCreateUserManagementViewResult.getExtensions().isEmpty());
    Class<VerticalLayoutState> expectedStateType = VerticalLayoutState.class;
    assertEquals(expectedStateType, actualCreateUserManagementViewResult.getStateType());
    assertSame(
        AbstractOrderedLayout.ALIGNMENT_DEFAULT,
        actualCreateUserManagementViewResult.getDefaultComponentAlignment());
  }

  /**
   * Test {@link MainView#createAboutView()}.
   *
   * <p>Method under test: {@link MainView#createAboutView()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"AboutView MainView.createAboutView()"})
  public void testCreateAboutView() {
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

    AppDataCache appDataCache = new AppDataCache(productDataService, userService, null);

    // Act
    AboutView actualCreateAboutViewResult = new MainView(appDataCache).createAboutView();

    // Assert
    assertEquals("", actualCreateAboutViewResult.getDescription());
    assertEquals("", actualCreateAboutViewResult.getStyleName());
    assertEquals("v-verticallayout", actualCreateAboutViewResult.getPrimaryStyleName());
    assertNull(actualCreateAboutViewResult.getErrorHandler());
    assertNull(actualCreateAboutViewResult.getComponentError());
    assertNull(actualCreateAboutViewResult.getErrorMessage());
    assertNull(actualCreateAboutViewResult.getIcon());
    assertNull(actualCreateAboutViewResult.getParent());
    assertNull(actualCreateAboutViewResult.getUI());
    assertNull(actualCreateAboutViewResult.getData());
    assertNull(actualCreateAboutViewResult.getCaption());
    assertNull(actualCreateAboutViewResult.getDebugId());
    assertNull(actualCreateAboutViewResult.getId());
    assertNull(actualCreateAboutViewResult.getLocale());
    assertEquals(-1.0f, actualCreateAboutViewResult.getHeight(), 0.0f);
    assertEquals(0, actualCreateAboutViewResult.getComponentCount());
    assertEquals(100.0f, actualCreateAboutViewResult.getWidth(), 0.0f);
    assertEquals(Unit.PERCENTAGE, actualCreateAboutViewResult.getWidthUnits());
    assertEquals(Unit.PIXELS, actualCreateAboutViewResult.getHeightUnits());
    assertFalse(actualCreateAboutViewResult.isAdmin());
    assertFalse(actualCreateAboutViewResult.isAttached());
    assertFalse(actualCreateAboutViewResult.isCaptionAsHtml());
    assertFalse(actualCreateAboutViewResult.isConnectorEnabled());
    assertFalse(actualCreateAboutViewResult.isResponsive());
    assertFalse(actualCreateAboutViewResult.getComponentIterator().hasNext());
    assertTrue(actualCreateAboutViewResult.isEnabled());
    assertTrue(actualCreateAboutViewResult.isVisible());
    assertTrue(actualCreateAboutViewResult.isSpacing());
    assertTrue(actualCreateAboutViewResult.getExtensions().isEmpty());
    Class<VerticalLayoutState> expectedStateType = VerticalLayoutState.class;
    assertEquals(expectedStateType, actualCreateAboutViewResult.getStateType());
    assertSame(
        AbstractOrderedLayout.ALIGNMENT_DEFAULT,
        actualCreateAboutViewResult.getDefaultComponentAlignment());
  }

  /**
   * Test {@link MainView#createAboutView()}.
   *
   * <ul>
   *   <li>Given {@link MessageServiceImpl#MessageServiceImpl(MessageRepository)} with {@link
   *       MessageRepository}.
   * </ul>
   *
   * <p>Method under test: {@link MainView#createAboutView()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"AboutView MainView.createAboutView()"})
  public void testCreateAboutView_givenMessageServiceImplWithMessageRepository() {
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

    // Act
    AboutView actualCreateAboutViewResult = new MainView(appDataCache).createAboutView();

    // Assert
    assertEquals("", actualCreateAboutViewResult.getDescription());
    assertEquals("", actualCreateAboutViewResult.getStyleName());
    assertEquals("v-verticallayout", actualCreateAboutViewResult.getPrimaryStyleName());
    assertNull(actualCreateAboutViewResult.getErrorHandler());
    assertNull(actualCreateAboutViewResult.getComponentError());
    assertNull(actualCreateAboutViewResult.getErrorMessage());
    assertNull(actualCreateAboutViewResult.getIcon());
    assertNull(actualCreateAboutViewResult.getParent());
    assertNull(actualCreateAboutViewResult.getUI());
    assertNull(actualCreateAboutViewResult.getData());
    assertNull(actualCreateAboutViewResult.getCaption());
    assertNull(actualCreateAboutViewResult.getDebugId());
    assertNull(actualCreateAboutViewResult.getId());
    assertNull(actualCreateAboutViewResult.getLocale());
    assertEquals(-1.0f, actualCreateAboutViewResult.getHeight(), 0.0f);
    assertEquals(0, actualCreateAboutViewResult.getComponentCount());
    assertEquals(100.0f, actualCreateAboutViewResult.getWidth(), 0.0f);
    assertEquals(Unit.PERCENTAGE, actualCreateAboutViewResult.getWidthUnits());
    assertEquals(Unit.PIXELS, actualCreateAboutViewResult.getHeightUnits());
    assertFalse(actualCreateAboutViewResult.isAdmin());
    assertFalse(actualCreateAboutViewResult.isAttached());
    assertFalse(actualCreateAboutViewResult.isCaptionAsHtml());
    assertFalse(actualCreateAboutViewResult.isConnectorEnabled());
    assertFalse(actualCreateAboutViewResult.isResponsive());
    assertFalse(actualCreateAboutViewResult.getComponentIterator().hasNext());
    assertTrue(actualCreateAboutViewResult.isEnabled());
    assertTrue(actualCreateAboutViewResult.isVisible());
    assertTrue(actualCreateAboutViewResult.isSpacing());
    assertTrue(actualCreateAboutViewResult.getExtensions().isEmpty());
    Class<VerticalLayoutState> expectedStateType = VerticalLayoutState.class;
    assertEquals(expectedStateType, actualCreateAboutViewResult.getStateType());
    assertSame(
        AbstractOrderedLayout.ALIGNMENT_DEFAULT,
        actualCreateAboutViewResult.getDefaultComponentAlignment());
  }

  /**
   * Test {@link MainView#createAboutView()}.
   *
   * <ul>
   *   <li>Then calls {@link AppDataCache#getMessageService()}.
   * </ul>
   *
   * <p>Method under test: {@link MainView#createAboutView()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"AboutView MainView.createAboutView()"})
  public void testCreateAboutView_thenCallsGetMessageService() {
    // Arrange
    AppDataCache appDataCache = mock(AppDataCache.class);
    when(appDataCache.getMessageService())
        .thenReturn(new MessageServiceImpl(mock(MessageRepository.class)));
    UserRepository userRepository = mock(UserRepository.class);
    UserServiceImpl userServiceImpl =
        new UserServiceImpl(
            userRepository, Argon2PasswordEncoder.defaultsForSpringSecurity_v5_2(), "Backend Mode");
    when(appDataCache.getUserService()).thenReturn(userServiceImpl);

    // Act
    AboutView actualCreateAboutViewResult = new MainView(appDataCache).createAboutView();

    // Assert
    verify(appDataCache).getMessageService();
    verify(appDataCache).getUserService();
    assertEquals("", actualCreateAboutViewResult.getDescription());
    assertEquals("", actualCreateAboutViewResult.getStyleName());
    assertEquals("v-verticallayout", actualCreateAboutViewResult.getPrimaryStyleName());
    assertNull(actualCreateAboutViewResult.getErrorHandler());
    assertNull(actualCreateAboutViewResult.getComponentError());
    assertNull(actualCreateAboutViewResult.getErrorMessage());
    assertNull(actualCreateAboutViewResult.getIcon());
    assertNull(actualCreateAboutViewResult.getParent());
    assertNull(actualCreateAboutViewResult.getUI());
    assertNull(actualCreateAboutViewResult.getData());
    assertNull(actualCreateAboutViewResult.getCaption());
    assertNull(actualCreateAboutViewResult.getDebugId());
    assertNull(actualCreateAboutViewResult.getId());
    assertNull(actualCreateAboutViewResult.getLocale());
    assertEquals(-1.0f, actualCreateAboutViewResult.getHeight(), 0.0f);
    assertEquals(0, actualCreateAboutViewResult.getComponentCount());
    assertEquals(100.0f, actualCreateAboutViewResult.getWidth(), 0.0f);
    assertEquals(Unit.PERCENTAGE, actualCreateAboutViewResult.getWidthUnits());
    assertEquals(Unit.PIXELS, actualCreateAboutViewResult.getHeightUnits());
    assertFalse(actualCreateAboutViewResult.isAdmin());
    assertFalse(actualCreateAboutViewResult.isAttached());
    assertFalse(actualCreateAboutViewResult.isCaptionAsHtml());
    assertFalse(actualCreateAboutViewResult.isConnectorEnabled());
    assertFalse(actualCreateAboutViewResult.isResponsive());
    assertFalse(actualCreateAboutViewResult.getComponentIterator().hasNext());
    assertTrue(actualCreateAboutViewResult.isEnabled());
    assertTrue(actualCreateAboutViewResult.isVisible());
    assertTrue(actualCreateAboutViewResult.isSpacing());
    assertTrue(actualCreateAboutViewResult.getExtensions().isEmpty());
    Class<VerticalLayoutState> expectedStateType = VerticalLayoutState.class;
    assertEquals(expectedStateType, actualCreateAboutViewResult.getStateType());
    assertSame(
        AbstractOrderedLayout.ALIGNMENT_DEFAULT,
        actualCreateAboutViewResult.getDefaultComponentAlignment());
  }
}
