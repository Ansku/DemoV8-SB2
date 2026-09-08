package com.demo.application.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import com.demo.application.data.User.Role;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

public class MockDataGeneratorDiffblueTest {
  /**
   * Test {@link MockDataGenerator#createCategories()}.
   *
   * <p>Method under test: {@link MockDataGenerator#createCategories()}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"List MockDataGenerator.createCategories()"})
  public void testCreateCategories() {
    // Arrange and Act
    List<Category> actualCreateCategoriesResult = MockDataGenerator.createCategories();

    // Assert
    assertEquals(8, actualCreateCategoriesResult.size());
    Category getResult = actualCreateCategoriesResult.get(1);
    assertEquals("Best sellers", getResult.getName());
    Category getResult2 = actualCreateCategoriesResult.get(0);
    assertEquals("Children's books", getResult2.getName());
    Category getResult3 = actualCreateCategoriesResult.get(7);
    assertEquals("Cookbooks", getResult3.getName());
    Category getResult4 = actualCreateCategoriesResult.get(3);
    assertEquals("Mystery", getResult4.getName());
    Category getResult5 = actualCreateCategoriesResult.get(6);
    assertEquals("Non-fiction", getResult5.getName());
    Category getResult6 = actualCreateCategoriesResult.get(2);
    assertEquals("Romance", getResult6.getName());
    Category getResult7 = actualCreateCategoriesResult.get(5);
    assertEquals("Sci-fi", getResult7.getName());
    Category getResult8 = actualCreateCategoriesResult.get(4);
    assertEquals("Thriller", getResult8.getName());
    assertNull(getResult2.getId());
    assertNull(getResult.getId());
    assertNull(getResult6.getId());
    assertNull(getResult4.getId());
    assertNull(getResult8.getId());
    assertNull(getResult7.getId());
    assertNull(getResult5.getId());
    assertNull(getResult3.getId());
    assertNull(getResult2.getVersion());
    assertNull(getResult.getVersion());
    assertNull(getResult6.getVersion());
    assertNull(getResult4.getVersion());
    assertNull(getResult8.getVersion());
    assertNull(getResult7.getVersion());
    assertNull(getResult5.getVersion());
    assertNull(getResult3.getVersion());
  }

  /**
   * Test {@link MockDataGenerator#createProducts(List)}.
   *
   * <ul>
   *   <li>Given {@link Category#Category()} Id is one.
   *   <li>Then return size is one hundred.
   * </ul>
   *
   * <p>Method under test: {@link MockDataGenerator#createProducts(List)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"List MockDataGenerator.createProducts(List)"})
  public void testCreateProducts_givenCategoryIdIsOne_thenReturnSizeIsOneHundred() {
    // Arrange
    Category category = new Category();
    category.setId(1L);
    category.setName("xxxxxxx");
    category.setVersion(100L);

    ArrayList<Category> categories = new ArrayList<>();
    categories.add(category);

    // Act
    List<Product> actualCreateProductsResult = MockDataGenerator.createProducts(categories);

    // Assert
    assertEquals(100, actualCreateProductsResult.size());
  }

  /**
   * Test {@link MockDataGenerator#createProducts(List)}.
   *
   * <ul>
   *   <li>Given {@link Category#Category()} Id is two.
   *   <li>Then return size is one hundred.
   * </ul>
   *
   * <p>Method under test: {@link MockDataGenerator#createProducts(List)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"List MockDataGenerator.createProducts(List)"})
  public void testCreateProducts_givenCategoryIdIsTwo_thenReturnSizeIsOneHundred() {
    // Arrange
    Category category = new Category();
    category.setId(1L);
    category.setName("xxxxxxx");
    category.setVersion(100L);

    Category category2 = new Category();
    category2.setId(2L);
    category2.setName("xxxxxxx");
    category2.setVersion(250L);

    ArrayList<Category> categories = new ArrayList<>();
    categories.add(category2);
    categories.add(category);

    // Act
    List<Product> actualCreateProductsResult = MockDataGenerator.createProducts(categories);

    // Assert
    assertEquals(100, actualCreateProductsResult.size());
  }

  /**
   * Test {@link MockDataGenerator#createMessage()}.
   *
   * <p>Method under test: {@link MockDataGenerator#createMessage()}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"java.lang.String MockDataGenerator.createMessage()"})
  public void testCreateMessage() {
    // Arrange, Act and Assert
    assertEquals("System update complete", MockDataGenerator.createMessage());
  }

  /**
   * Test {@link MockDataGenerator#createUsers()}.
   *
   * <p>Method under test: {@link MockDataGenerator#createUsers()}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"List MockDataGenerator.createUsers()"})
  public void testCreateUsers() {
    // Arrange and Act
    List<User> actualCreateUsersResult = MockDataGenerator.createUsers();

    // Assert
    assertEquals(13, actualCreateUsersResult.size());
    User getResult = actualCreateUsersResult.get(11);
    assertEquals("Admin", getResult.getUsername());
    User getResult2 = actualCreateUsersResult.get(0);
    assertEquals("Guest", getResult2.getUsername());
    User getResult3 = actualCreateUsersResult.get(12);
    assertEquals("Super", getResult3.getUsername());
    User getResult4 = actualCreateUsersResult.get(1);
    assertEquals("User0", getResult4.getUsername());
    User getResult5 = actualCreateUsersResult.get(2);
    assertEquals("User1", getResult5.getUsername());
    User getResult6 = actualCreateUsersResult.get(3);
    assertEquals("User2", getResult6.getUsername());
    User getResult7 = actualCreateUsersResult.get(4);
    assertEquals("User3", getResult7.getUsername());
    User getResult8 = actualCreateUsersResult.get(5);
    assertEquals("User4", getResult8.getUsername());
    User getResult9 = actualCreateUsersResult.get(7);
    assertEquals("User6", getResult9.getUsername());
    User getResult10 = actualCreateUsersResult.get(8);
    assertEquals("User7", getResult10.getUsername());
    User getResult11 = actualCreateUsersResult.get(9);
    assertEquals("User8", getResult11.getUsername());
    User getResult12 = actualCreateUsersResult.get(10);
    assertEquals("User9", getResult12.getUsername());
    assertEquals("admin", getResult.getPasswd());
    assertEquals("guest", getResult2.getPasswd());
    assertEquals("super", getResult3.getPasswd());
    assertEquals("user0", getResult4.getPasswd());
    assertEquals("user1", getResult5.getPasswd());
    assertEquals("user2", getResult6.getPasswd());
    assertEquals("user3", getResult7.getPasswd());
    assertEquals("user4", getResult8.getPasswd());
    assertEquals("user6", getResult9.getPasswd());
    assertEquals("user7", getResult10.getPasswd());
    assertEquals("user8", getResult11.getPasswd());
    assertEquals("user9", getResult12.getPasswd());
    assertNull(getResult2.getId());
    assertNull(getResult4.getId());
    assertNull(getResult12.getId());
    assertNull(getResult.getId());
    assertNull(getResult3.getId());
    assertNull(getResult5.getId());
    assertNull(getResult6.getId());
    assertNull(getResult7.getId());
    assertNull(getResult8.getId());
    assertNull(getResult9.getId());
    assertNull(getResult10.getId());
    assertNull(getResult11.getId());
    assertNull(getResult2.getVersion());
    assertNull(getResult4.getVersion());
    assertNull(getResult12.getVersion());
    assertNull(getResult.getVersion());
    assertNull(getResult3.getVersion());
    assertNull(getResult5.getVersion());
    assertNull(getResult6.getVersion());
    assertNull(getResult7.getVersion());
    assertNull(getResult8.getVersion());
    assertNull(getResult9.getVersion());
    assertNull(getResult10.getVersion());
    assertNull(getResult11.getVersion());
    assertEquals(Role.ADMIN, getResult.getRole());
    assertEquals(Role.ADMIN, getResult3.getRole());
    assertEquals(Role.GUEST, getResult2.getRole());
    assertEquals(Role.USER, getResult4.getRole());
    assertEquals(Role.USER, getResult12.getRole());
    assertEquals(Role.USER, getResult5.getRole());
    assertEquals(Role.USER, getResult6.getRole());
    assertEquals(Role.USER, getResult7.getRole());
    assertEquals(Role.USER, getResult8.getRole());
    assertEquals(Role.USER, getResult9.getRole());
    assertEquals(Role.USER, getResult10.getRole());
    assertEquals(Role.USER, getResult11.getRole());
  }
}
