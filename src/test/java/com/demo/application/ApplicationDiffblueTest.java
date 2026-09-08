package com.demo.application;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.mock;
import com.demo.application.data.DemoDataInitializer;
import com.demo.application.repository.CategoryRepository;
import com.demo.application.repository.MessageRepository;
import com.demo.application.repository.ProductRepository;
import com.demo.application.repository.UserRepository;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import org.junit.Test;
import org.junit.experimental.categories.Category;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;

public class ApplicationDiffblueTest {
  /**
   * Test {@link Application#configure(SpringApplicationBuilder)}.
   *
   * <ul>
   *   <li>Then return {@link SpringApplicationBuilder#SpringApplicationBuilder(Class[])} with
   *       sources is {@link Object}.
   * </ul>
   *
   * <p>Method under test: {@link Application#configure(SpringApplicationBuilder)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"SpringApplicationBuilder Application.configure(SpringApplicationBuilder)"})
  public void testConfigure_thenReturnSpringApplicationBuilderWithSourcesIsObject() {
    // Arrange
    ProductRepository productRepository = mock(ProductRepository.class);
    CategoryRepository categoryRepository = mock(CategoryRepository.class);
    UserRepository userRepository = mock(UserRepository.class);
    MessageRepository messageRepository = mock(MessageRepository.class);

    DemoDataInitializer dataInitializer =
        new DemoDataInitializer(
            productRepository,
            categoryRepository,
            userRepository,
            messageRepository,
            Argon2PasswordEncoder.defaultsForSpringSecurity_v5_2());
    Application application = new Application(dataInitializer);
    Class<Object> forNameResult = Object.class;
    SpringApplicationBuilder application2 = new SpringApplicationBuilder(forNameResult);

    // Act
    SpringApplicationBuilder actualConfigureResult = application.configure(application2);

    // Assert
    assertSame(application2, actualConfigureResult);
  }
}
