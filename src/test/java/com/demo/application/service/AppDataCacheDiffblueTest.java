package com.demo.application.service;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.demo.application.data.AbstractEntity;
import com.demo.application.data.Message;
import com.demo.application.repository.CategoryRepository;
import com.demo.application.repository.DraftRepository;
import com.demo.application.repository.MessageRepository;
import com.demo.application.repository.ProductRepository;
import com.demo.application.repository.UserRepository;
import com.demo.application.service.impl.MessageServiceImpl;
import com.demo.application.service.impl.ProductDataServiceImpl;
import com.demo.application.service.impl.UserServiceImpl;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Test;
import org.junit.experimental.categories.Category;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.annotation.DirtiesContext.ClassMode;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@ContextConfiguration(classes = {AppDataCache.class})
@DirtiesContext(classMode = ClassMode.AFTER_EACH_TEST_METHOD)
@RunWith(SpringJUnit4ClassRunner.class)
public class AppDataCacheDiffblueTest {
  @Autowired private AppDataCache appDataCache;

  @MockBean private MessageService messageService;

  @MockBean private ProductDataService productDataService;

  @MockBean private UserService userService;

  /**
   * Test getters and setters.
   *
   * <p>Methods under test:
   *
   * <ul>
   *   <li>{@link AppDataCache#getMessageService()}
   *   <li>{@link AppDataCache#getProductDataService()}
   *   <li>{@link AppDataCache#getUserService()}
   * </ul>
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({
    "MessageService AppDataCache.getMessageService()",
    "ProductDataService AppDataCache.getProductDataService()",
    "UserService AppDataCache.getUserService()"
  })
  public void testGettersAndSetters() {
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
    MessageService actualMessageService = appDataCache.getMessageService();
    ProductDataService actualProductDataService = appDataCache.getProductDataService();
    UserService actualUserService = appDataCache.getUserService();

    // Assert
    assertTrue(actualUserService instanceof UserServiceImpl);
    assertSame(messageService, actualMessageService);
    assertSame(productDataService, actualProductDataService);
    assertSame(userService, actualUserService);
  }

  /**
   * Test {@link AppDataCache#refreshAll()}.
   *
   * <p>Method under test: {@link AppDataCache#refreshAll()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AppDataCache.refreshAll()"})
  public void testRefreshAll() {
    //   Diffblue Cover was unable to create a Spring-specific test for this Spring method.
    //   Run dcover create --keep-partial-tests to gain insights into why
    //   a non-Spring test was created.

    // Arrange
    ProductRepository productRepository = mock(ProductRepository.class);
    when(productRepository.findAll()).thenThrow(new RuntimeException());
    ProductDataServiceImpl productDataService =
        new ProductDataServiceImpl(
            productRepository,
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
    appDataCache.refreshAll();

    // Assert that nothing has changed
    verify(productRepository).findAll();
    List<com.demo.application.data.Category> categories = appDataCache.getCategories();
    assertTrue(categories.isEmpty());
    assertSame(categories, appDataCache.getProducts());
    assertSame(categories, appDataCache.getUsers());
  }

  /**
   * Test {@link AppDataCache#refreshAll()}.
   *
   * <p>Method under test: {@link AppDataCache#refreshAll()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AppDataCache.refreshAll()"})
  public void testRefreshAll2() {
    //   Diffblue Cover was unable to create a Spring-specific test for this Spring method.
    //   Run dcover create --keep-partial-tests to gain insights into why
    //   a non-Spring test was created.

    // Arrange
    ProductRepository productRepository = mock(ProductRepository.class);
    when(productRepository.findAll()).thenReturn(new ArrayList<>());

    CategoryRepository categoryRepository = mock(CategoryRepository.class);
    when(categoryRepository.findAll()).thenReturn(new ArrayList<>());

    UserRepository userRepository = mock(UserRepository.class);
    when(userRepository.findAll()).thenReturn(new ArrayList<>());

    ProductDataServiceImpl productDataService =
        new ProductDataServiceImpl(
            productRepository, categoryRepository, mock(DraftRepository.class), userRepository);
    UserRepository userRepository2 = mock(UserRepository.class);
    UserServiceImpl userService =
        new UserServiceImpl(
            userRepository2,
            Argon2PasswordEncoder.defaultsForSpringSecurity_v5_2(),
            "Backend Mode");
    MessageServiceImpl messageService = new MessageServiceImpl(mock(MessageRepository.class));

    AppDataCache appDataCache = new AppDataCache(productDataService, userService, messageService);

    // Act
    appDataCache.refreshAll();

    // Assert
    verify(categoryRepository).findAll();
    verify(productRepository).findAll();
    verify(userRepository).findAll();
    assertTrue(appDataCache.getCategories().isEmpty());
    assertTrue(appDataCache.getProducts().isEmpty());
    assertTrue(appDataCache.getUsers().isEmpty());
  }

  /**
   * Test {@link AppDataCache#refreshAll()}.
   *
   * <p>Method under test: {@link AppDataCache#refreshAll()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AppDataCache.refreshAll()"})
  public void testRefreshAll3() {
    //   Diffblue Cover was unable to create a Spring-specific test for this Spring method.
    //   Run dcover create --keep-partial-tests to gain insights into why
    //   a non-Spring test was created.

    // Arrange
    ProductDataServiceImpl productDataService = mock(ProductDataServiceImpl.class);
    org.mockito.Mockito.<Map<Class<? extends AbstractEntity>, List<? extends AbstractEntity>>>when(
            productDataService.getAllDataForCache())
        .thenReturn(new HashMap<>());
    UserRepository userRepository = mock(UserRepository.class);
    UserServiceImpl userService =
        new UserServiceImpl(
            userRepository, Argon2PasswordEncoder.defaultsForSpringSecurity_v5_2(), "Backend Mode");
    MessageServiceImpl messageService = new MessageServiceImpl(mock(MessageRepository.class));

    AppDataCache appDataCache = new AppDataCache(productDataService, userService, messageService);

    // Act
    appDataCache.refreshAll();

    // Assert
    verify(productDataService).getAllDataForCache();
    assertNull(appDataCache.getCategories());
    assertNull(appDataCache.getProducts());
    assertNull(appDataCache.getUsers());
  }

  /**
   * Test {@link AppDataCache#refreshProducts()}.
   *
   * <ul>
   *   <li>Given {@link ProductDataService} {@link ProductDataService#getAllProducts()} return
   *       {@link ArrayList#ArrayList()}.
   * </ul>
   *
   * <p>Method under test: {@link AppDataCache#refreshProducts()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AppDataCache.refreshProducts()"})
  public void testRefreshProducts_givenProductDataServiceGetAllProductsReturnArrayList() {
    // Arrange
    when(productDataService.getAllProducts()).thenReturn(new ArrayList<>());

    // Act
    appDataCache.refreshProducts();

    // Assert
    verify(productDataService).getAllProducts();
    assertFalse(appDataCache.isLoaded());
    assertTrue(appDataCache.getProducts().isEmpty());
  }

  /**
   * Test {@link AppDataCache#refreshCategories()}.
   *
   * <ul>
   *   <li>Given {@link ProductDataService} {@link ProductDataService#getAllCategories()} return
   *       {@link ArrayList#ArrayList()}.
   * </ul>
   *
   * <p>Method under test: {@link AppDataCache#refreshCategories()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AppDataCache.refreshCategories()"})
  public void testRefreshCategories_givenProductDataServiceGetAllCategoriesReturnArrayList() {
    // Arrange
    when(productDataService.getAllCategories()).thenReturn(new ArrayList<>());

    // Act
    appDataCache.refreshCategories();

    // Assert
    verify(productDataService).getAllCategories();
    assertTrue(appDataCache.getCategories().isEmpty());
  }

  /**
   * Test {@link AppDataCache#refreshCategoriesAndProducts()}.
   *
   * <p>Method under test: {@link AppDataCache#refreshCategoriesAndProducts()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AppDataCache.refreshCategoriesAndProducts()"})
  public void testRefreshCategoriesAndProducts() {
    //   Diffblue Cover was unable to create a Spring-specific test for this Spring method.
    //   Run dcover create --keep-partial-tests to gain insights into why
    //   a non-Spring test was created.

    // Arrange
    ProductRepository productRepository = mock(ProductRepository.class);
    when(productRepository.findAll()).thenThrow(new RuntimeException());
    ProductDataServiceImpl productDataService =
        new ProductDataServiceImpl(
            productRepository,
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
    appDataCache.refreshCategoriesAndProducts();

    // Assert that nothing has changed
    verify(productRepository).findAll();
    MessageService messageService2 = appDataCache.getMessageService();
    assertTrue(messageService2 instanceof MessageServiceImpl);
    Collection<Message> messages = messageService2.getMessages();
    assertTrue(messages instanceof List);
    assertTrue(messages.isEmpty());
    List<com.demo.application.data.Category> categories = appDataCache.getCategories();
    assertTrue(categories.isEmpty());
    assertSame(categories, appDataCache.getProducts());
    assertSame(categories, appDataCache.getUsers());
  }

  /**
   * Test {@link AppDataCache#refreshCategoriesAndProducts()}.
   *
   * <p>Method under test: {@link AppDataCache#refreshCategoriesAndProducts()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AppDataCache.refreshCategoriesAndProducts()"})
  public void testRefreshCategoriesAndProducts2() {
    //   Diffblue Cover was unable to create a Spring-specific test for this Spring method.
    //   Run dcover create --keep-partial-tests to gain insights into why
    //   a non-Spring test was created.

    // Arrange
    ProductRepository productRepository = mock(ProductRepository.class);
    when(productRepository.findAll()).thenReturn(new ArrayList<>());

    CategoryRepository categoryRepository = mock(CategoryRepository.class);
    when(categoryRepository.findAll()).thenReturn(new ArrayList<>());

    ProductDataServiceImpl productDataService =
        new ProductDataServiceImpl(
            productRepository,
            categoryRepository,
            mock(DraftRepository.class),
            mock(UserRepository.class));
    UserRepository userRepository = mock(UserRepository.class);
    UserServiceImpl userService =
        new UserServiceImpl(
            userRepository, Argon2PasswordEncoder.defaultsForSpringSecurity_v5_2(), "Backend Mode");
    MessageServiceImpl messageService = new MessageServiceImpl(mock(MessageRepository.class));

    AppDataCache appDataCache = new AppDataCache(productDataService, userService, messageService);

    // Act
    appDataCache.refreshCategoriesAndProducts();

    // Assert
    verify(categoryRepository).findAll();
    verify(productRepository).findAll();
    MessageService messageService2 = appDataCache.getMessageService();
    assertTrue(messageService2 instanceof MessageServiceImpl);
    Collection<Message> messages = messageService2.getMessages();
    assertTrue(messages instanceof List);
    assertTrue(messages.isEmpty());
    assertTrue(appDataCache.getCategories().isEmpty());
    assertTrue(appDataCache.getProducts().isEmpty());
    assertTrue(appDataCache.getUsers().isEmpty());
  }

  /**
   * Test {@link AppDataCache#refreshCategoriesAndProducts()}.
   *
   * <p>Method under test: {@link AppDataCache#refreshCategoriesAndProducts()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AppDataCache.refreshCategoriesAndProducts()"})
  public void testRefreshCategoriesAndProducts3() {
    //   Diffblue Cover was unable to create a Spring-specific test for this Spring method.
    //   Run dcover create --keep-partial-tests to gain insights into why
    //   a non-Spring test was created.

    // Arrange
    ProductDataServiceImpl productDataService = mock(ProductDataServiceImpl.class);
    org.mockito.Mockito.<Map<Class<? extends AbstractEntity>, List<? extends AbstractEntity>>>when(
            productDataService.getAllCategoriesAndProducts())
        .thenReturn(new HashMap<>());
    UserRepository userRepository = mock(UserRepository.class);
    UserServiceImpl userService =
        new UserServiceImpl(
            userRepository, Argon2PasswordEncoder.defaultsForSpringSecurity_v5_2(), "Backend Mode");
    MessageServiceImpl messageService = new MessageServiceImpl(mock(MessageRepository.class));

    AppDataCache appDataCache = new AppDataCache(productDataService, userService, messageService);

    // Act
    appDataCache.refreshCategoriesAndProducts();

    // Assert
    verify(productDataService).getAllCategoriesAndProducts();
    MessageService messageService2 = appDataCache.getMessageService();
    assertTrue(messageService2 instanceof MessageServiceImpl);
    Collection<Message> messages = messageService2.getMessages();
    assertTrue(messages instanceof List);
    assertNull(appDataCache.getCategories());
    assertNull(appDataCache.getProducts());
    assertTrue(messages.isEmpty());
  }

  /**
   * Test {@link AppDataCache#refreshUsers()}.
   *
   * <ul>
   *   <li>Given {@link UserService} {@link UserService#getAllUsers()} return {@link
   *       ArrayList#ArrayList()}.
   * </ul>
   *
   * <p>Method under test: {@link AppDataCache#refreshUsers()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AppDataCache.refreshUsers()"})
  public void testRefreshUsers_givenUserServiceGetAllUsersReturnArrayList() {
    // Arrange
    when(userService.getAllUsers()).thenReturn(new ArrayList<>());

    // Act
    appDataCache.refreshUsers();

    // Assert
    verify(userService).getAllUsers();
    assertTrue(appDataCache.getUsers().isEmpty());
  }

  /**
   * Test {@link AppDataCache#getProducts()}.
   *
   * <p>Method under test: {@link AppDataCache#getProducts()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"List AppDataCache.getProducts()"})
  public void testGetProducts() {
    // Arrange, Act and Assert
    assertNull(appDataCache.getProducts());
  }

  /**
   * Test {@link AppDataCache#getCategories()}.
   *
   * <p>Method under test: {@link AppDataCache#getCategories()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"List AppDataCache.getCategories()"})
  public void testGetCategories() {
    // Arrange, Act and Assert
    assertNull(appDataCache.getCategories());
  }

  /**
   * Test {@link AppDataCache#getUsers()}.
   *
   * <p>Method under test: {@link AppDataCache#getUsers()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"List AppDataCache.getUsers()"})
  public void testGetUsers() {
    // Arrange, Act and Assert
    assertNull(appDataCache.getUsers());
  }

  /**
   * Test {@link AppDataCache#isLoaded()}.
   *
   * <p>Method under test: {@link AppDataCache#isLoaded()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"boolean AppDataCache.isLoaded()"})
  public void testIsLoaded() {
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
    assertFalse(appDataCache.isLoaded());
  }
}
