package com.demo.application.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import com.demo.application.data.User.Role;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import org.junit.Test;

public class DraftDiffblueTest {
  /**
   * Test {@link Draft#Draft()}.
   *
   * <p>Method under test: {@link Draft#Draft()}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void Draft.<init>()"})
  public void testNewDraft() {
    // Arrange and Act
    Draft actualDraft = new Draft();

    // Assert
    assertEquals("", actualDraft.getProductName());
    Product product = actualDraft.getProduct();
    assertEquals("", product.getProductName());
    assertNull(actualDraft.getUser());
    assertNull(actualDraft.getId());
    assertNull(product.getId());
    assertNull(actualDraft.getVersion());
    assertNull(product.getVersion());
    assertEquals(0, actualDraft.getStockCount().intValue());
    assertEquals(0, product.getStockCount().intValue());
    assertEquals(Availability.COMING, actualDraft.getAvailability());
    assertEquals(Availability.COMING, product.getAvailability());
    Set<Category> categories = actualDraft.getCategories();
    assertTrue(categories.isEmpty());
    BigDecimal price = actualDraft.getPrice();
    assertEquals(new BigDecimal("0"), price);
    assertSame(categories, product.getCategories());
    assertSame(price, product.getPrice());
  }

  /**
   * Test {@link Draft#Draft(Product, User)}.
   *
   * <p>Method under test: {@link Draft#Draft(Product, User)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void Draft.<init>(Product, User)"})
  public void testNewDraft2() {
    // Arrange
    Product product = new Product();
    product.setAvailability(Availability.COMING);
    product.setCategories(new HashSet<>());
    product.setId(1L);
    product.setPrice(new BigDecimal("2.3"));
    product.setProductName("Product Name");
    product.setStockCount(3);
    product.setVersion(1L);

    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);

    // Act
    Draft actualDraft = new Draft(product, user);

    // Assert
    assertEquals("Product Name", actualDraft.getProductName());
    assertNull(actualDraft.getId());
    assertNull(actualDraft.getVersion());
    assertEquals(3, actualDraft.getStockCount().intValue());
    assertEquals(Availability.COMING, actualDraft.getAvailability());
    assertTrue(actualDraft.getCategories().isEmpty());
    assertEquals(product, actualDraft.getProduct());
    assertEquals(new BigDecimal("2.3"), actualDraft.getPrice());
    assertSame(user, actualDraft.getUser());
  }

  /**
   * Test {@link Draft#toProduct()}.
   *
   * <p>Method under test: {@link Draft#toProduct()}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Product Draft.toProduct()"})
  public void testToProduct() {
    // Arrange and Act
    Product actualToProductResult = new Draft().toProduct();

    // Assert
    assertEquals("", actualToProductResult.getProductName());
    assertNull(actualToProductResult.getId());
    assertNull(actualToProductResult.getVersion());
    assertEquals(0, actualToProductResult.getStockCount().intValue());
    assertEquals(Availability.COMING, actualToProductResult.getAvailability());
    assertTrue(actualToProductResult.getCategories().isEmpty());
    assertEquals(new BigDecimal("0"), actualToProductResult.getPrice());
  }

  /**
   * Test getters and setters.
   *
   * <p>Methods under test:
   *
   * <ul>
   *   <li>{@link Draft#setAvailability(Availability)}
   *   <li>{@link Draft#setCategories(Set)}
   *   <li>{@link Draft#setPrice(BigDecimal)}
   *   <li>{@link Draft#setProductName(String)}
   *   <li>{@link Draft#setStockCount(Integer)}
   *   <li>{@link Draft#setUser(User)}
   *   <li>{@link Draft#getAvailability()}
   *   <li>{@link Draft#getCategories()}
   *   <li>{@link Draft#getPrice()}
   *   <li>{@link Draft#getProductName()}
   *   <li>{@link Draft#getStockCount()}
   *   <li>{@link Draft#getUser()}
   * </ul>
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({
    "Availability Draft.getAvailability()",
    "Set Draft.getCategories()",
    "BigDecimal Draft.getPrice()",
    "String Draft.getProductName()",
    "Integer Draft.getStockCount()",
    "User Draft.getUser()",
    "void Draft.setAvailability(Availability)",
    "void Draft.setCategories(Set)",
    "void Draft.setPrice(BigDecimal)",
    "void Draft.setProductName(String)",
    "void Draft.setStockCount(Integer)",
    "void Draft.setUser(User)"
  })
  public void testGettersAndSetters() {
    // Arrange
    Draft draft = new Draft();

    // Act
    draft.setAvailability(Availability.COMING);
    HashSet<Category> categories = new HashSet<>();
    draft.setCategories(categories);
    BigDecimal price = new BigDecimal("2.3");
    draft.setPrice(price);
    draft.setProductName("Product Name");
    draft.setStockCount(3);
    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);
    draft.setUser(user);
    Availability actualAvailability = draft.getAvailability();
    Set<Category> actualCategories = draft.getCategories();
    BigDecimal actualPrice = draft.getPrice();
    String actualProductName = draft.getProductName();
    Integer actualStockCount = draft.getStockCount();
    User actualUser = draft.getUser();

    // Assert
    assertEquals("Product Name", actualProductName);
    assertEquals(3, actualStockCount.intValue());
    assertEquals(Availability.COMING, actualAvailability);
    assertTrue(actualCategories.isEmpty());
    assertEquals(new BigDecimal("2.3"), actualPrice);
    assertSame(user, actualUser);
    assertSame(price, actualPrice);
    assertSame(categories, actualCategories);
  }

  /**
   * Test {@link Draft#getProduct()}.
   *
   * <p>Method under test: {@link Draft#getProduct()}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Product Draft.getProduct()"})
  public void testGetProduct() {
    // Arrange and Act
    Product actualProduct = new Draft().getProduct();

    // Assert
    assertEquals("", actualProduct.getProductName());
    assertNull(actualProduct.getId());
    assertNull(actualProduct.getVersion());
    assertEquals(0, actualProduct.getStockCount().intValue());
    assertEquals(Availability.COMING, actualProduct.getAvailability());
    assertTrue(actualProduct.getCategories().isEmpty());
    assertEquals(new BigDecimal("0"), actualProduct.getPrice());
  }
}
