package com.demo.application.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import org.junit.Test;

public class ProductDiffblueTest {
  /**
   * Test {@link Product#Product()}.
   *
   * <p>Method under test: {@link Product#Product()}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void Product.<init>()"})
  public void testNewProduct() {
    // Arrange and Act
    Product actualProduct = new Product();

    // Assert
    assertEquals("", actualProduct.getProductName());
    assertNull(actualProduct.getId());
    assertNull(actualProduct.getVersion());
    assertEquals(0, actualProduct.getStockCount().intValue());
    assertEquals(Availability.COMING, actualProduct.getAvailability());
    assertTrue(actualProduct.getCategories().isEmpty());
    assertEquals(new BigDecimal("0"), actualProduct.getPrice());
  }

  /**
   * Test {@link Product#Product(Product)}.
   *
   * <p>Method under test: {@link Product#Product(Product)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void Product.<init>(Product)"})
  public void testNewProduct2() {
    // Arrange
    Product other = new Product();
    other.setAvailability(Availability.COMING);
    other.setCategories(new HashSet<>());
    other.setId(1L);
    other.setPrice(new BigDecimal("2.3"));
    other.setProductName("Product Name");
    other.setStockCount(3);
    other.setVersion(1L);

    // Act
    Product actualProduct = new Product(other);

    // Assert
    assertEquals(other, actualProduct);
  }

  /**
   * Test getters and setters.
   *
   * <p>Methods under test:
   *
   * <ul>
   *   <li>{@link Product#setAvailability(Availability)}
   *   <li>{@link Product#setCategories(Set)}
   *   <li>{@link Product#setPrice(BigDecimal)}
   *   <li>{@link Product#setProductName(String)}
   *   <li>{@link Product#setStockCount(Integer)}
   *   <li>{@link Product#getAvailability()}
   *   <li>{@link Product#getCategories()}
   *   <li>{@link Product#getPrice()}
   *   <li>{@link Product#getProductName()}
   *   <li>{@link Product#getStockCount()}
   * </ul>
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({
    "Availability Product.getAvailability()",
    "Set Product.getCategories()",
    "BigDecimal Product.getPrice()",
    "String Product.getProductName()",
    "Integer Product.getStockCount()",
    "void Product.setAvailability(Availability)",
    "void Product.setCategories(Set)",
    "void Product.setPrice(BigDecimal)",
    "void Product.setProductName(String)",
    "void Product.setStockCount(Integer)"
  })
  public void testGettersAndSetters() {
    // Arrange
    Product product = new Product();

    // Act
    product.setAvailability(Availability.COMING);
    HashSet<Category> categories = new HashSet<>();
    product.setCategories(categories);
    BigDecimal price = new BigDecimal("2.3");
    product.setPrice(price);
    product.setProductName("Product Name");
    product.setStockCount(3);
    Availability actualAvailability = product.getAvailability();
    Set<Category> actualCategories = product.getCategories();
    BigDecimal actualPrice = product.getPrice();
    String actualProductName = product.getProductName();

    // Assert
    assertEquals("Product Name", actualProductName);
    assertEquals(3, product.getStockCount().intValue());
    assertEquals(Availability.COMING, actualAvailability);
    assertTrue(actualCategories.isEmpty());
    assertEquals(new BigDecimal("2.3"), actualPrice);
    assertSame(price, actualPrice);
    assertSame(categories, actualCategories);
  }
}
