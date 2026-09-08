package com.demo.application.data;

import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.demo.application.repository.CategoryRepository;
import com.demo.application.repository.MessageRepository;
import com.demo.application.repository.ProductRepository;
import com.demo.application.repository.UserRepository;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import java.time.LocalDate;
import java.util.ArrayList;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@ContextConfiguration(classes = {DemoDataInitializer.class})
@RunWith(SpringJUnit4ClassRunner.class)
public class DemoDataInitializerDiffblueTest {
  @MockBean private CategoryRepository categoryRepository;

  @Autowired private DemoDataInitializer demoDataInitializer;

  @MockBean private MessageRepository messageRepository;

  @MockBean private PasswordEncoder passwordEncoder;

  @MockBean private ProductRepository productRepository;

  @MockBean private UserRepository userRepository;

  /**
   * Test {@link DemoDataInitializer#initProductsAndCategoriesTransactional()}.
   *
   * <p>Method under test: {@link DemoDataInitializer#initProductsAndCategoriesTransactional()}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void DemoDataInitializer.initProductsAndCategoriesTransactional()"})
  public void testInitProductsAndCategoriesTransactional() {
    // Arrange
    when(productRepository.count()).thenReturn(3L);

    // Act
    demoDataInitializer.initProductsAndCategoriesTransactional();

    // Assert
    verify(productRepository).count();
  }

  /**
   * Test {@link DemoDataInitializer#initProductsAndCategoriesTransactional()}.
   *
   * <p>Method under test: {@link DemoDataInitializer#initProductsAndCategoriesTransactional()}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void DemoDataInitializer.initProductsAndCategoriesTransactional()"})
  public void testInitProductsAndCategoriesTransactional2() {
    // Arrange
    when(productRepository.count()).thenReturn(0L);
    when(categoryRepository.count()).thenReturn(3L);

    // Act
    demoDataInitializer.initProductsAndCategoriesTransactional();

    // Assert
    verify(categoryRepository).count();
    verify(productRepository).count();
  }

  /**
   * Test {@link DemoDataInitializer#initProductsAndCategoriesTransactional()}.
   *
   * <ul>
   *   <li>Given {@link Message#Message()} Id is one.
   *   <li>Then calls {@link CategoryRepository#saveAll(Iterable)}.
   * </ul>
   *
   * <p>Method under test: {@link DemoDataInitializer#initProductsAndCategoriesTransactional()}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void DemoDataInitializer.initProductsAndCategoriesTransactional()"})
  public void testInitProductsAndCategoriesTransactional_givenMessageIdIsOne_thenCallsSaveAll() {
    // Arrange
    when(productRepository.saveAll(Mockito.<Iterable<Product>>any())).thenReturn(new ArrayList<>());
    when(productRepository.count()).thenReturn(0L);
    when(categoryRepository.saveAll(Mockito.<Iterable<Category>>any()))
        .thenReturn(new ArrayList<>());
    when(categoryRepository.count()).thenReturn(0L);

    Message message = new Message();
    message.setDateStamp(LocalDate.of(1970, 1, 1).atStartOfDay());
    message.setId(1L);
    message.setMessage("Not all who wander are lost");
    message.setVersion(1L);
    when(messageRepository.save(Mockito.<Message>any())).thenReturn(message);

    // Act
    demoDataInitializer.initProductsAndCategoriesTransactional();

    // Assert
    verify(categoryRepository).saveAll(isA(Iterable.class));
    verify(productRepository).saveAll(isA(Iterable.class));
    verify(categoryRepository).count();
    verify(productRepository).count();
    verify(messageRepository).save(isA(Message.class));
  }

  /**
   * Test {@link DemoDataInitializer#initUsersTransactional()}.
   *
   * <ul>
   *   <li>Given {@link UserRepository} {@link UserRepository#count()} return three.
   * </ul>
   *
   * <p>Method under test: {@link DemoDataInitializer#initUsersTransactional()}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void DemoDataInitializer.initUsersTransactional()"})
  public void testInitUsersTransactional_givenUserRepositoryCountReturnThree() {
    // Arrange
    when(userRepository.count()).thenReturn(3L);

    // Act
    demoDataInitializer.initUsersTransactional();

    // Assert
    verify(userRepository).count();
  }

  /**
   * Test {@link DemoDataInitializer#initUsersTransactional()}.
   *
   * <ul>
   *   <li>Then calls {@link UserRepository#saveAll(Iterable)}.
   * </ul>
   *
   * <p>Method under test: {@link DemoDataInitializer#initUsersTransactional()}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void DemoDataInitializer.initUsersTransactional()"})
  public void testInitUsersTransactional_thenCallsSaveAll() {
    // Arrange
    when(userRepository.saveAll(Mockito.<Iterable<User>>any())).thenReturn(new ArrayList<>());
    when(userRepository.count()).thenReturn(0L);

    // Act
    demoDataInitializer.initUsersTransactional();

    // Assert
    verify(userRepository).saveAll(isA(Iterable.class));
    verify(userRepository).count();
  }
}
