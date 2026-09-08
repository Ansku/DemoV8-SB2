package com.demo.application.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import org.junit.Test;

public class CategoryDiffblueTest {
  /**
   * Test getters and setters.
   *
   * <p>Methods under test:
   *
   * <ul>
   *   <li>{@link Category#Category()}
   *   <li>{@link Category#setName(String)}
   *   <li>{@link Category#getName()}
   * </ul>
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({
    "void Category.<init>()",
    "String Category.getName()",
    "void Category.setName(String)"
  })
  public void testGettersAndSetters() {
    // Arrange and Act
    Category actualCategory = new Category();
    actualCategory.setName("xxxxxxx");

    // Assert
    assertEquals("xxxxxxx", actualCategory.getName());
    assertNull(actualCategory.getId());
    assertNull(actualCategory.getVersion());
  }

  /**
   * Test {@link Category#Category(Category)}.
   *
   * <p>Method under test: {@link Category#Category(Category)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void Category.<init>(Category)"})
  public void testNewCategory() {
    // Arrange
    Category category = new Category();
    category.setId(1L);
    category.setName("xxxxxxx");
    category.setVersion(1L);

    // Act
    Category actualCategory = new Category(category);

    // Assert
    assertEquals(category, actualCategory);
  }

  /**
   * Test {@link Category#toString()}.
   *
   * <ul>
   *   <li>Given {@link Category#Category()} Id is one.
   *   <li>Then return {@code foo}.
   * </ul>
   *
   * <p>Method under test: {@link Category#toString()}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"String Category.toString()"})
  public void testToString_givenCategoryIdIsOne_thenReturnFoo() {
    // Arrange
    Category category = new Category();
    category.setId(1L);
    category.setVersion(1L);
    category.setName("foo");

    // Act and Assert
    assertEquals("foo", category.toString());
  }

  /**
   * Test {@link Category#toString()}.
   *
   * <ul>
   *   <li>Given {@link Category#Category()}.
   *   <li>Then return empty string.
   * </ul>
   *
   * <p>Method under test: {@link Category#toString()}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"String Category.toString()"})
  public void testToString_givenCategory_thenReturnEmptyString() {
    // Arrange, Act and Assert
    assertEquals("", new Category().toString());
  }
}
