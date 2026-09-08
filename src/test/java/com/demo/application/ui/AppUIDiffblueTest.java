package com.demo.application.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.mock;
import com.demo.application.repository.CategoryRepository;
import com.demo.application.repository.DraftRepository;
import com.demo.application.repository.MessageRepository;
import com.demo.application.repository.ProductRepository;
import com.demo.application.repository.UserRepository;
import com.demo.application.service.AppDataCache;
import com.demo.application.service.impl.MessageServiceImpl;
import com.demo.application.service.impl.ProductDataServiceImpl;
import com.demo.application.service.impl.UserServiceImpl;
import com.demo.application.ui.view.DataSet;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import org.junit.Test;
import org.junit.experimental.categories.Category;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;

public class AppUIDiffblueTest {
  /**
   * Test getters and setters.
   *
   * <p>Methods under test:
   *
   * <ul>
   *   <li>{@link AppUI#setActiveDataSet(DataSet)}
   *   <li>{@link AppUI#getActiveDataSet()}
   * </ul>
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"DataSet AppUI.getActiveDataSet()", "void AppUI.setActiveDataSet(DataSet)"})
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
    AppUI appUI = new AppUI(new MainView(appDataCache));

    // Act
    appUI.setActiveDataSet(DataSet.MOCK);

    // Assert
    assertEquals(DataSet.MOCK, appUI.getActiveDataSet());
  }

  /**
   * Test {@link AppUI#isLoggedIn()}.
   *
   * <p>Method under test: {@link AppUI#isLoggedIn()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"boolean AppUI.isLoggedIn()"})
  public void testIsLoggedIn() {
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
    assertFalse(new AppUI(new MainView(appDataCache)).isLoggedIn());
  }

  /**
   * Test {@link AppUI#isAdmin()}.
   *
   * <p>Method under test: {@link AppUI#isAdmin()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"boolean AppUI.isAdmin()"})
  public void testIsAdmin() {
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
    assertFalse(new AppUI(new MainView(appDataCache)).isAdmin());
  }

  /**
   * Test {@link AppUI#getCurrentUsername()}.
   *
   * <p>Method under test: {@link AppUI#getCurrentUsername()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"java.lang.String AppUI.getCurrentUsername()"})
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
    assertNull(new AppUI(new MainView(appDataCache)).getCurrentUsername());
  }
}
