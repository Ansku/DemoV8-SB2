package com.demo.application.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import org.junit.Test;

public class AbstractEntityDiffblueTest {
  /**
   * Test {@link AbstractEntity#getId()}.
   *
   * <p>Method under test: {@link AbstractEntity#getId()}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Long AbstractEntity.getId()"})
  public void testGetId() {
    // Arrange, Act and Assert
    assertNull(new Category().getId());
  }

  /**
   * Test {@link AbstractEntity#setId(Long)}.
   *
   * <p>Method under test: {@link AbstractEntity#setId(Long)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AbstractEntity.setId(Long)"})
  public void testSetId() {
    // Arrange
    Category category = new Category();

    // Act
    category.setId(1L);

    // Assert
    assertEquals(1L, category.getId().longValue());
  }

  /**
   * Test {@link AbstractEntity#getVersion()}.
   *
   * <p>Method under test: {@link AbstractEntity#getVersion()}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Long AbstractEntity.getVersion()"})
  public void testGetVersion() {
    // Arrange, Act and Assert
    assertNull(new Category().getVersion());
  }

  /**
   * Test {@link AbstractEntity#setVersion(Long)}.
   *
   * <p>Method under test: {@link AbstractEntity#setVersion(Long)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AbstractEntity.setVersion(Long)"})
  public void testSetVersion() {
    // Arrange
    Category category = new Category();

    // Act
    category.setVersion(1L);

    // Assert
    assertEquals(1L, category.getVersion().longValue());
  }

  /**
   * Test {@link AbstractEntity#equals(Object)}, and {@link AbstractEntity#hashCode()}.
   *
   * <ul>
   *   <li>When other is equal.
   *   <li>Then return equal.
   * </ul>
   *
   * <p>Methods under test:
   *
   * <ul>
   *   <li>{@link AbstractEntity#equals(Object)}
   *   <li>{@link AbstractEntity#hashCode()}
   * </ul>
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"boolean AbstractEntity.equals(Object)", "int AbstractEntity.hashCode()"})
  public void testEqualsAndHashCode_whenOtherIsEqual_thenReturnEqual() {
    // Arrange
    Category category = new Category();
    category.setId(1L);
    category.setName("xxxxxxx");
    category.setVersion(1L);
    Category category2 = new Category(category);

    Category category3 = new Category();
    category3.setId(1L);
    category3.setName("xxxxxxx");
    category3.setVersion(1L);
    Category category4 = new Category(category3);

    // Act and Assert
    assertEquals(category2, category4);
    assertEquals(category2.hashCode(), category4.hashCode());
  }

  /**
   * Test {@link AbstractEntity#equals(Object)}, and {@link AbstractEntity#hashCode()}.
   *
   * <ul>
   *   <li>When other is same.
   *   <li>Then return equal.
   * </ul>
   *
   * <p>Methods under test:
   *
   * <ul>
   *   <li>{@link AbstractEntity#equals(Object)}
   *   <li>{@link AbstractEntity#hashCode()}
   * </ul>
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"boolean AbstractEntity.equals(Object)", "int AbstractEntity.hashCode()"})
  public void testEqualsAndHashCode_whenOtherIsSame_thenReturnEqual() {
    // Arrange
    Category category = new Category();

    // Act and Assert
    assertEquals(category, category);
    int expectedHashCodeResult = category.hashCode();
    assertEquals(expectedHashCodeResult, category.hashCode());
  }

  /**
   * Test {@link AbstractEntity#equals(Object)}.
   *
   * <ul>
   *   <li>When other is different.
   *   <li>Then return not equal.
   * </ul>
   *
   * <p>Method under test: {@link AbstractEntity#equals(Object)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"boolean AbstractEntity.equals(Object)", "int AbstractEntity.hashCode()"})
  public void testEquals_whenOtherIsDifferent_thenReturnNotEqual() {
    // Arrange
    Category category = new Category();

    // Act and Assert
    assertNotEquals(category, new Category());
  }

  /**
   * Test {@link AbstractEntity#equals(Object)}.
   *
   * <ul>
   *   <li>When other is different.
   *   <li>Then return not equal.
   * </ul>
   *
   * <p>Method under test: {@link AbstractEntity#equals(Object)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"boolean AbstractEntity.equals(Object)", "int AbstractEntity.hashCode()"})
  public void testEquals_whenOtherIsDifferent_thenReturnNotEqual2() {
    // Arrange
    Category category = new Category();
    category.setId(1L);
    category.setName("xxxxxxx");
    category.setVersion(1L);
    Category category2 = new Category(category);

    // Act and Assert
    assertNotEquals(category2, new Category());
  }

  /**
   * Test {@link AbstractEntity#equals(Object)}.
   *
   * <ul>
   *   <li>When other is {@code null}.
   *   <li>Then return not equal.
   * </ul>
   *
   * <p>Method under test: {@link AbstractEntity#equals(Object)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"boolean AbstractEntity.equals(Object)", "int AbstractEntity.hashCode()"})
  public void testEquals_whenOtherIsNull_thenReturnNotEqual() {
    // Arrange, Act and Assert
    assertNotEquals(new Category(), null);
  }

  /**
   * Test {@link AbstractEntity#equals(Object)}.
   *
   * <ul>
   *   <li>When other is wrong type.
   *   <li>Then return not equal.
   * </ul>
   *
   * <p>Method under test: {@link AbstractEntity#equals(Object)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"boolean AbstractEntity.equals(Object)", "int AbstractEntity.hashCode()"})
  public void testEquals_whenOtherIsWrongType_thenReturnNotEqual() {
    // Arrange, Act and Assert
    assertNotEquals(new Category(), "Different type to AbstractEntity");
  }
}
