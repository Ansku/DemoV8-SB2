package com.demo.application.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.demo.application.data.Availability;
import com.demo.application.data.Category;
import com.demo.application.data.Draft;
import com.demo.application.data.Product;
import com.demo.application.data.User;
import com.demo.application.data.User.Role;
import com.demo.application.repository.CategoryRepository;
import com.demo.application.repository.DraftRepository;
import com.demo.application.repository.ProductRepository;
import com.demo.application.repository.UserRepository;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@ContextConfiguration(classes = {ProductDataServiceImpl.class})
@RunWith(SpringJUnit4ClassRunner.class)
public class ProductDataServiceImplDiffblueTest {
  @MockBean private CategoryRepository categoryRepository;

  @MockBean private DraftRepository draftRepository;

  @Autowired private ProductDataServiceImpl productDataServiceImpl;

  @MockBean private ProductRepository productRepository;

  @MockBean private UserRepository userRepository;

  /**
   * Test {@link ProductDataServiceImpl#getAllProducts()}.
   *
   * <ul>
   *   <li>Given {@link ProductRepository} {@link ProductRepository#findAll()} return {@link
   *       ArrayList#ArrayList()}.
   *   <li>Then return {@link List}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#getAllProducts()}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Collection ProductDataServiceImpl.getAllProducts()"})
  public void testGetAllProducts_givenProductRepositoryFindAllReturnArrayList_thenReturnList() {
    // Arrange
    ArrayList<Product> productList = new ArrayList<>();
    when(productRepository.findAll()).thenReturn(productList);

    // Act
    Collection<Product> actualAllProducts = productDataServiceImpl.getAllProducts();

    // Assert
    verify(productRepository).findAll();
    assertTrue(actualAllProducts instanceof List);
    assertTrue(actualAllProducts.isEmpty());
    assertSame(productList, actualAllProducts);
  }

  /**
   * Test {@link ProductDataServiceImpl#getAllProducts()}.
   *
   * <ul>
   *   <li>Then throw {@link IllegalArgumentException}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#getAllProducts()}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Collection ProductDataServiceImpl.getAllProducts()"})
  public void testGetAllProducts_thenThrowIllegalArgumentException() {
    // Arrange
    when(productRepository.findAll()).thenThrow(new IllegalArgumentException());

    // Act and Assert
    assertThrows(IllegalArgumentException.class, () -> productDataServiceImpl.getAllProducts());
    verify(productRepository).findAll();
  }

  /**
   * Test {@link ProductDataServiceImpl#getAllCategories()}.
   *
   * <ul>
   *   <li>Then return {@link List}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#getAllCategories()}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Collection ProductDataServiceImpl.getAllCategories()"})
  public void testGetAllCategories_thenReturnList() {
    // Arrange
    ArrayList<Category> categoryList = new ArrayList<>();
    when(categoryRepository.findAll()).thenReturn(categoryList);

    // Act
    Collection<Category> actualAllCategories = productDataServiceImpl.getAllCategories();

    // Assert
    verify(categoryRepository).findAll();
    assertTrue(actualAllCategories instanceof List);
    assertTrue(actualAllCategories.isEmpty());
    assertSame(categoryList, actualAllCategories);
  }

  /**
   * Test {@link ProductDataServiceImpl#getAllCategories()}.
   *
   * <ul>
   *   <li>Then throw {@link IllegalArgumentException}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#getAllCategories()}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Collection ProductDataServiceImpl.getAllCategories()"})
  public void testGetAllCategories_thenThrowIllegalArgumentException() {
    // Arrange
    when(categoryRepository.findAll()).thenThrow(new IllegalArgumentException());

    // Act and Assert
    assertThrows(IllegalArgumentException.class, () -> productDataServiceImpl.getAllCategories());
    verify(categoryRepository).findAll();
  }

  /**
   * Test {@link ProductDataServiceImpl#updateProduct(Product)}.
   *
   * <ul>
   *   <li>Given {@code null}.
   *   <li>When {@link Product#Product()} Id is {@code null}.
   *   <li>Then return {@link Product#Product()}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#updateProduct(Product)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Product ProductDataServiceImpl.updateProduct(Product)"})
  public void testUpdateProduct_givenNull_whenProductIdIsNull_thenReturnProduct() {
    // Arrange
    Product product = new Product();
    product.setAvailability(Availability.COMING);
    product.setCategories(new HashSet<>());
    product.setId(1L);
    product.setPrice(new BigDecimal("2.3"));
    product.setProductName("Product Name");
    product.setStockCount(3);
    product.setVersion(1L);
    when(productRepository.save(Mockito.<Product>any())).thenReturn(product);

    Product product2 = new Product();
    product2.setAvailability(Availability.COMING);
    product2.setCategories(new HashSet<>());
    product2.setId(null);
    product2.setPrice(new BigDecimal("2.3"));
    product2.setProductName("Product Name");
    product2.setStockCount(3);
    product2.setVersion(1L);

    // Act
    Product actualUpdateProductResult = productDataServiceImpl.updateProduct(product2);

    // Assert
    verify(productRepository).save(isA(Product.class));
    assertSame(product, actualUpdateProductResult);
  }

  /**
   * Test {@link ProductDataServiceImpl#updateProduct(Product)}.
   *
   * <ul>
   *   <li>Given {@link ProductRepository} {@link ProductRepository#findById(Object)} return empty.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#updateProduct(Product)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Product ProductDataServiceImpl.updateProduct(Product)"})
  public void testUpdateProduct_givenProductRepositoryFindByIdReturnEmpty() {
    // Arrange
    Optional<Product> emptyResult = Optional.empty();
    when(productRepository.findById(Mockito.<Long>any())).thenReturn(emptyResult);

    Product product = new Product();
    product.setAvailability(Availability.COMING);
    product.setCategories(new HashSet<>());
    product.setId(1L);
    product.setPrice(new BigDecimal("2.3"));
    product.setProductName("Product Name");
    product.setStockCount(3);
    product.setVersion(1L);

    // Act and Assert
    assertThrows(
        IllegalArgumentException.class, () -> productDataServiceImpl.updateProduct(product));
    verify(productRepository).findById(1L);
  }

  /**
   * Test {@link ProductDataServiceImpl#updateProduct(Product)}.
   *
   * <ul>
   *   <li>Given {@link ProductRepository} {@link ProductRepository#findById(Object)} throw {@link
   *       IllegalArgumentException#IllegalArgumentException()}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#updateProduct(Product)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Product ProductDataServiceImpl.updateProduct(Product)"})
  public void testUpdateProduct_givenProductRepositoryFindByIdThrowIllegalArgumentException() {
    // Arrange
    when(productRepository.findById(Mockito.<Long>any())).thenThrow(new IllegalArgumentException());

    Product product = new Product();
    product.setAvailability(Availability.COMING);
    product.setCategories(new HashSet<>());
    product.setId(1L);
    product.setPrice(new BigDecimal("2.3"));
    product.setProductName("Product Name");
    product.setStockCount(3);
    product.setVersion(1L);

    // Act and Assert
    assertThrows(
        IllegalArgumentException.class, () -> productDataServiceImpl.updateProduct(product));
    verify(productRepository).findById(1L);
  }

  /**
   * Test {@link ProductDataServiceImpl#updateProduct(Product)}.
   *
   * <ul>
   *   <li>Given {@link ProductRepository} {@link ProductRepository#save(Object)} throw {@link
   *       IllegalArgumentException#IllegalArgumentException()}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#updateProduct(Product)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Product ProductDataServiceImpl.updateProduct(Product)"})
  public void testUpdateProduct_givenProductRepositorySaveThrowIllegalArgumentException() {
    // Arrange
    Product product = new Product();
    product.setAvailability(Availability.COMING);
    product.setCategories(new HashSet<>());
    product.setId(1L);
    product.setPrice(new BigDecimal("2.3"));
    product.setProductName("Product Name");
    product.setStockCount(3);
    product.setVersion(1L);
    Optional<Product> ofResult = Optional.of(product);
    when(productRepository.save(Mockito.<Product>any())).thenThrow(new IllegalArgumentException());
    when(productRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

    Product product2 = new Product();
    product2.setAvailability(Availability.COMING);
    product2.setCategories(new HashSet<>());
    product2.setId(1L);
    product2.setPrice(new BigDecimal("2.3"));
    product2.setProductName("Product Name");
    product2.setStockCount(3);
    product2.setVersion(1L);

    // Act and Assert
    assertThrows(
        IllegalArgumentException.class, () -> productDataServiceImpl.updateProduct(product2));
    verify(productRepository).findById(1L);
    verify(productRepository).save(isA(Product.class));
  }

  /**
   * Test {@link ProductDataServiceImpl#updateProduct(Product)}.
   *
   * <ul>
   *   <li>Given {@link ProductRepository} {@link ProductRepository#save(Object)} throw {@link
   *       IllegalArgumentException#IllegalArgumentException()}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#updateProduct(Product)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Product ProductDataServiceImpl.updateProduct(Product)"})
  public void testUpdateProduct_givenProductRepositorySaveThrowIllegalArgumentException2() {
    // Arrange
    when(productRepository.save(Mockito.<Product>any())).thenThrow(new IllegalArgumentException());

    Product product = new Product();
    product.setAvailability(Availability.COMING);
    product.setCategories(new HashSet<>());
    product.setId(null);
    product.setPrice(new BigDecimal("2.3"));
    product.setProductName("Product Name");
    product.setStockCount(3);
    product.setVersion(1L);

    // Act and Assert
    assertThrows(
        IllegalArgumentException.class, () -> productDataServiceImpl.updateProduct(product));
    verify(productRepository).save(isA(Product.class));
  }

  /**
   * Test {@link ProductDataServiceImpl#updateProduct(Product)}.
   *
   * <ul>
   *   <li>Then return {@link Product#Product()}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#updateProduct(Product)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Product ProductDataServiceImpl.updateProduct(Product)"})
  public void testUpdateProduct_thenReturnProduct() {
    // Arrange
    Product product = new Product();
    product.setAvailability(Availability.COMING);
    product.setCategories(new HashSet<>());
    product.setId(1L);
    product.setPrice(new BigDecimal("2.3"));
    product.setProductName("Product Name");
    product.setStockCount(3);
    product.setVersion(1L);
    Optional<Product> ofResult = Optional.of(product);

    Product product2 = new Product();
    product2.setAvailability(Availability.COMING);
    product2.setCategories(new HashSet<>());
    product2.setId(1L);
    product2.setPrice(new BigDecimal("2.3"));
    product2.setProductName("Product Name");
    product2.setStockCount(3);
    product2.setVersion(1L);
    when(productRepository.save(Mockito.<Product>any())).thenReturn(product2);
    when(productRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

    Product product3 = new Product();
    product3.setAvailability(Availability.COMING);
    product3.setCategories(new HashSet<>());
    product3.setId(1L);
    product3.setPrice(new BigDecimal("2.3"));
    product3.setProductName("Product Name");
    product3.setStockCount(3);
    product3.setVersion(1L);

    // Act
    Product actualUpdateProductResult = productDataServiceImpl.updateProduct(product3);

    // Assert
    verify(productRepository).findById(1L);
    verify(productRepository).save(isA(Product.class));
    assertSame(product2, actualUpdateProductResult);
  }

  /**
   * Test {@link ProductDataServiceImpl#getProductById(Long)}.
   *
   * <ul>
   *   <li>Given {@link Product#Product()} Availability is {@code COMING}.
   *   <li>Then return {@link Product#Product()}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#getProductById(Long)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Product ProductDataServiceImpl.getProductById(Long)"})
  public void testGetProductById_givenProductAvailabilityIsComing_thenReturnProduct() {
    // Arrange
    Product product = new Product();
    product.setAvailability(Availability.COMING);
    product.setCategories(new HashSet<>());
    product.setId(1L);
    product.setPrice(new BigDecimal("2.3"));
    product.setProductName("Product Name");
    product.setStockCount(3);
    product.setVersion(1L);
    Optional<Product> ofResult = Optional.of(product);
    when(productRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

    // Act
    Product actualProductById = productDataServiceImpl.getProductById(1L);

    // Assert
    verify(productRepository).findById(1L);
    assertSame(product, actualProductById);
  }

  /**
   * Test {@link ProductDataServiceImpl#getProductById(Long)}.
   *
   * <ul>
   *   <li>Then throw {@link IllegalArgumentException}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#getProductById(Long)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Product ProductDataServiceImpl.getProductById(Long)"})
  public void testGetProductById_thenThrowIllegalArgumentException() {
    // Arrange
    when(productRepository.findById(Mockito.<Long>any())).thenThrow(new IllegalArgumentException());

    // Act and Assert
    assertThrows(IllegalArgumentException.class, () -> productDataServiceImpl.getProductById(1L));
    verify(productRepository).findById(1L);
  }

  /**
   * Test {@link ProductDataServiceImpl#deleteProduct(Long)}.
   *
   * <ul>
   *   <li>Given {@link Product#Product()} Availability is {@code COMING}.
   *   <li>When one.
   *   <li>Then calls {@link ProductRepository#delete(Object)}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#deleteProduct(Long)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void ProductDataServiceImpl.deleteProduct(Long)"})
  public void testDeleteProduct_givenProductAvailabilityIsComing_whenOne_thenCallsDelete() {
    // Arrange
    Product product = new Product();
    product.setAvailability(Availability.COMING);
    product.setCategories(new HashSet<>());
    product.setId(1L);
    product.setPrice(new BigDecimal("2.3"));
    product.setProductName("Product Name");
    product.setStockCount(3);
    product.setVersion(1L);
    Optional<Product> ofResult = Optional.of(product);
    doNothing().when(productRepository).delete(Mockito.<Product>any());
    when(productRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

    // Act
    productDataServiceImpl.deleteProduct(1L);

    // Assert
    verify(productRepository).delete(isA(Product.class));
    verify(productRepository).findById(1L);
  }

  /**
   * Test {@link ProductDataServiceImpl#deleteProduct(Long)}.
   *
   * <ul>
   *   <li>Given {@link ProductRepository} {@link ProductRepository#delete(Object)} throw {@link
   *       IllegalArgumentException#IllegalArgumentException()}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#deleteProduct(Long)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void ProductDataServiceImpl.deleteProduct(Long)"})
  public void testDeleteProduct_givenProductRepositoryDeleteThrowIllegalArgumentException() {
    // Arrange
    Product product = new Product();
    product.setAvailability(Availability.COMING);
    product.setCategories(new HashSet<>());
    product.setId(1L);
    product.setPrice(new BigDecimal("2.3"));
    product.setProductName("Product Name");
    product.setStockCount(3);
    product.setVersion(1L);
    Optional<Product> ofResult = Optional.of(product);
    doThrow(new IllegalArgumentException()).when(productRepository).delete(Mockito.<Product>any());
    when(productRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

    // Act and Assert
    assertThrows(IllegalArgumentException.class, () -> productDataServiceImpl.deleteProduct(1L));
    verify(productRepository).delete(isA(Product.class));
    verify(productRepository).findById(1L);
  }

  /**
   * Test {@link ProductDataServiceImpl#deleteProduct(Long)}.
   *
   * <ul>
   *   <li>Given {@link ProductRepository} {@link ProductRepository#findById(Object)} return empty.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#deleteProduct(Long)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void ProductDataServiceImpl.deleteProduct(Long)"})
  public void testDeleteProduct_givenProductRepositoryFindByIdReturnEmpty() {
    // Arrange
    Optional<Product> emptyResult = Optional.empty();
    when(productRepository.findById(Mockito.<Long>any())).thenReturn(emptyResult);

    // Act and Assert
    assertThrows(IllegalArgumentException.class, () -> productDataServiceImpl.deleteProduct(1L));
    verify(productRepository).findById(1L);
  }

  /**
   * Test {@link ProductDataServiceImpl#deleteProduct(Long)}.
   *
   * <ul>
   *   <li>Given {@link ProductRepository} {@link ProductRepository#findById(Object)} throw {@link
   *       IllegalArgumentException#IllegalArgumentException()}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#deleteProduct(Long)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void ProductDataServiceImpl.deleteProduct(Long)"})
  public void testDeleteProduct_givenProductRepositoryFindByIdThrowIllegalArgumentException() {
    // Arrange
    when(productRepository.findById(Mockito.<Long>any())).thenThrow(new IllegalArgumentException());

    // Act and Assert
    assertThrows(IllegalArgumentException.class, () -> productDataServiceImpl.deleteProduct(1L));
    verify(productRepository).findById(1L);
  }

  /**
   * Test {@link ProductDataServiceImpl#updateCategory(Category)}.
   *
   * <ul>
   *   <li>Given {@code category can't be null}.
   *   <li>When {@link Category#Category()} Name is {@code category can't be null}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#updateCategory(Category)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Category ProductDataServiceImpl.updateCategory(Category)"})
  public void testUpdateCategory_givenCategoryCanTBeNull_whenCategoryNameIsCategoryCanTBeNull() {
    // Arrange
    Category category = new Category();
    category.setId(1L);
    category.setName("category can't be null");
    category.setVersion(1L);

    ArrayList<Category> categoryList = new ArrayList<>();
    categoryList.add(category);

    Category category2 = new Category();
    category2.setId(1L);
    category2.setName("xxxxxxx");
    category2.setVersion(1L);
    Optional<Category> ofResult = Optional.of(category2);

    Category category3 = new Category();
    category3.setId(1L);
    category3.setName("xxxxxxx");
    category3.setVersion(1L);
    when(categoryRepository.save(Mockito.<Category>any())).thenReturn(category3);
    when(categoryRepository.findAll()).thenReturn(categoryList);
    when(categoryRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

    Category category4 = new Category();
    category4.setId(1L);
    category4.setName("category can't be null");
    category4.setVersion(1L);

    // Act
    Category actualUpdateCategoryResult = productDataServiceImpl.updateCategory(category4);

    // Assert
    verify(categoryRepository).findAll();
    verify(categoryRepository).findById(1L);
    verify(categoryRepository).save(isA(Category.class));
    assertSame(category3, actualUpdateCategoryResult);
  }

  /**
   * Test {@link ProductDataServiceImpl#updateCategory(Category)}.
   *
   * <ul>
   *   <li>Given {@link Category#Category()} Id is two.
   *   <li>When {@link Category#Category()} Id is one.
   *   <li>Then return {@link Category#Category()}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#updateCategory(Category)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Category ProductDataServiceImpl.updateCategory(Category)"})
  public void testUpdateCategory_givenCategoryIdIsTwo_whenCategoryIdIsOne_thenReturnCategory() {
    // Arrange
    Category category = new Category();
    category.setId(1L);
    category.setName("category can't be null");
    category.setVersion(1L);

    Category category2 = new Category();
    category2.setId(2L);
    category2.setName("category name can't be null");
    category2.setVersion(1L);

    ArrayList<Category> categoryList = new ArrayList<>();
    categoryList.add(category2);
    categoryList.add(category);

    Category category3 = new Category();
    category3.setId(1L);
    category3.setName("xxxxxxx");
    category3.setVersion(1L);
    Optional<Category> ofResult = Optional.of(category3);

    Category category4 = new Category();
    category4.setId(1L);
    category4.setName("xxxxxxx");
    category4.setVersion(1L);
    when(categoryRepository.save(Mockito.<Category>any())).thenReturn(category4);
    when(categoryRepository.findAll()).thenReturn(categoryList);
    when(categoryRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

    Category category5 = new Category();
    category5.setId(1L);
    category5.setName("xxxxxxx");
    category5.setVersion(1L);

    // Act
    Category actualUpdateCategoryResult = productDataServiceImpl.updateCategory(category5);

    // Assert
    verify(categoryRepository).findAll();
    verify(categoryRepository).findById(1L);
    verify(categoryRepository).save(isA(Category.class));
    assertSame(category4, actualUpdateCategoryResult);
  }

  /**
   * Test {@link ProductDataServiceImpl#updateCategory(Category)}.
   *
   * <ul>
   *   <li>Given {@code category name can't be null}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#updateCategory(Category)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Category ProductDataServiceImpl.updateCategory(Category)"})
  public void testUpdateCategory_givenCategoryNameCanTBeNull() {
    // Arrange
    Category category = new Category();
    category.setId(1L);
    category.setName("category can't be null");
    category.setVersion(1L);

    Category category2 = new Category();
    category2.setId(2L);
    category2.setName("category name can't be null");
    category2.setVersion(1L);

    ArrayList<Category> categoryList = new ArrayList<>();
    categoryList.add(category2);
    categoryList.add(category);
    when(categoryRepository.findAll()).thenReturn(categoryList);

    Category category3 = new Category();
    category3.setId(1L);
    category3.setName("category name can't be null");
    category3.setVersion(1L);

    // Act and Assert
    assertThrows(
        IllegalArgumentException.class, () -> productDataServiceImpl.updateCategory(category3));
    verify(categoryRepository).findAll();
  }

  /**
   * Test {@link ProductDataServiceImpl#updateCategory(Category)}.
   *
   * <ul>
   *   <li>Given {@link Category#Category()} Name is {@code category can't be null}.
   *   <li>Then return {@link Category#Category()}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#updateCategory(Category)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Category ProductDataServiceImpl.updateCategory(Category)"})
  public void testUpdateCategory_givenCategoryNameIsCategoryCanTBeNull_thenReturnCategory() {
    // Arrange
    Category category = new Category();
    category.setId(1L);
    category.setName("category can't be null");
    category.setVersion(1L);

    ArrayList<Category> categoryList = new ArrayList<>();
    categoryList.add(category);

    Category category2 = new Category();
    category2.setId(1L);
    category2.setName("xxxxxxx");
    category2.setVersion(1L);
    Optional<Category> ofResult = Optional.of(category2);

    Category category3 = new Category();
    category3.setId(1L);
    category3.setName("xxxxxxx");
    category3.setVersion(1L);
    when(categoryRepository.save(Mockito.<Category>any())).thenReturn(category3);
    when(categoryRepository.findAll()).thenReturn(categoryList);
    when(categoryRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

    Category category4 = new Category();
    category4.setId(1L);
    category4.setName("xxxxxxx");
    category4.setVersion(1L);

    // Act
    Category actualUpdateCategoryResult = productDataServiceImpl.updateCategory(category4);

    // Assert
    verify(categoryRepository).findAll();
    verify(categoryRepository).findById(1L);
    verify(categoryRepository).save(isA(Category.class));
    assertSame(category3, actualUpdateCategoryResult);
  }

  /**
   * Test {@link ProductDataServiceImpl#updateCategory(Category)}.
   *
   * <ul>
   *   <li>Given {@link CategoryRepository} {@link CategoryRepository#findAll()} throw {@link
   *       IllegalArgumentException#IllegalArgumentException()}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#updateCategory(Category)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Category ProductDataServiceImpl.updateCategory(Category)"})
  public void testUpdateCategory_givenCategoryRepositoryFindAllThrowIllegalArgumentException() {
    // Arrange
    when(categoryRepository.findAll()).thenThrow(new IllegalArgumentException());

    Category category = new Category();
    category.setId(1L);
    category.setName("xxxxxxx");
    category.setVersion(1L);

    // Act and Assert
    assertThrows(
        IllegalArgumentException.class, () -> productDataServiceImpl.updateCategory(category));
    verify(categoryRepository).findAll();
  }

  /**
   * Test {@link ProductDataServiceImpl#updateCategory(Category)}.
   *
   * <ul>
   *   <li>Given {@link CategoryRepository} {@link CategoryRepository#findById(Object)} return
   *       empty.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#updateCategory(Category)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Category ProductDataServiceImpl.updateCategory(Category)"})
  public void testUpdateCategory_givenCategoryRepositoryFindByIdReturnEmpty() {
    // Arrange
    when(categoryRepository.findAll()).thenReturn(new ArrayList<>());
    Optional<Category> emptyResult = Optional.empty();
    when(categoryRepository.findById(Mockito.<Long>any())).thenReturn(emptyResult);

    Category category = new Category();
    category.setId(1L);
    category.setName("xxxxxxx");
    category.setVersion(1L);

    // Act and Assert
    assertThrows(
        IllegalArgumentException.class, () -> productDataServiceImpl.updateCategory(category));
    verify(categoryRepository).findAll();
    verify(categoryRepository).findById(1L);
  }

  /**
   * Test {@link ProductDataServiceImpl#updateCategory(Category)}.
   *
   * <ul>
   *   <li>Given {@link CategoryRepository} {@link CategoryRepository#save(Object)} throw {@link
   *       IllegalArgumentException#IllegalArgumentException()}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#updateCategory(Category)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Category ProductDataServiceImpl.updateCategory(Category)"})
  public void testUpdateCategory_givenCategoryRepositorySaveThrowIllegalArgumentException() {
    // Arrange
    Category category = new Category();
    category.setId(1L);
    category.setName("xxxxxxx");
    category.setVersion(1L);
    Optional<Category> ofResult = Optional.of(category);
    when(categoryRepository.save(Mockito.<Category>any()))
        .thenThrow(new IllegalArgumentException());
    when(categoryRepository.findAll()).thenReturn(new ArrayList<>());
    when(categoryRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

    Category category2 = new Category();
    category2.setId(1L);
    category2.setName("xxxxxxx");
    category2.setVersion(1L);

    // Act and Assert
    assertThrows(
        IllegalArgumentException.class, () -> productDataServiceImpl.updateCategory(category2));
    verify(categoryRepository).findAll();
    verify(categoryRepository).findById(1L);
    verify(categoryRepository).save(isA(Category.class));
  }

  /**
   * Test {@link ProductDataServiceImpl#updateCategory(Category)}.
   *
   * <ul>
   *   <li>Given {@link CategoryRepository} {@link CategoryRepository#save(Object)} throw {@link
   *       IllegalArgumentException#IllegalArgumentException()}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#updateCategory(Category)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Category ProductDataServiceImpl.updateCategory(Category)"})
  public void testUpdateCategory_givenCategoryRepositorySaveThrowIllegalArgumentException2() {
    // Arrange
    when(categoryRepository.save(Mockito.<Category>any()))
        .thenThrow(new IllegalArgumentException());
    when(categoryRepository.findAll()).thenReturn(new ArrayList<>());

    Category category = new Category();
    category.setId(null);
    category.setName("xxxxxxx");
    category.setVersion(1L);

    // Act and Assert
    assertThrows(
        IllegalArgumentException.class, () -> productDataServiceImpl.updateCategory(category));
    verify(categoryRepository).findAll();
    verify(categoryRepository).save(isA(Category.class));
  }

  /**
   * Test {@link ProductDataServiceImpl#updateCategory(Category)}.
   *
   * <ul>
   *   <li>Given {@code null}.
   *   <li>When {@link Category#Category()} Id is {@code null}.
   *   <li>Then return {@link Category#Category()}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#updateCategory(Category)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Category ProductDataServiceImpl.updateCategory(Category)"})
  public void testUpdateCategory_givenNull_whenCategoryIdIsNull_thenReturnCategory() {
    // Arrange
    Category category = new Category();
    category.setId(1L);
    category.setName("xxxxxxx");
    category.setVersion(1L);
    when(categoryRepository.save(Mockito.<Category>any())).thenReturn(category);
    when(categoryRepository.findAll()).thenReturn(new ArrayList<>());

    Category category2 = new Category();
    category2.setId(null);
    category2.setName("xxxxxxx");
    category2.setVersion(1L);

    // Act
    Category actualUpdateCategoryResult = productDataServiceImpl.updateCategory(category2);

    // Assert
    verify(categoryRepository).findAll();
    verify(categoryRepository).save(isA(Category.class));
    assertSame(category, actualUpdateCategoryResult);
  }

  /**
   * Test {@link ProductDataServiceImpl#updateCategory(Category)}.
   *
   * <ul>
   *   <li>Then return {@link Category#Category()}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#updateCategory(Category)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Category ProductDataServiceImpl.updateCategory(Category)"})
  public void testUpdateCategory_thenReturnCategory() {
    // Arrange
    Category category = new Category();
    category.setId(1L);
    category.setName("xxxxxxx");
    category.setVersion(1L);
    Optional<Category> ofResult = Optional.of(category);

    Category category2 = new Category();
    category2.setId(1L);
    category2.setName("xxxxxxx");
    category2.setVersion(1L);
    when(categoryRepository.save(Mockito.<Category>any())).thenReturn(category2);
    when(categoryRepository.findAll()).thenReturn(new ArrayList<>());
    when(categoryRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

    Category category3 = new Category();
    category3.setId(1L);
    category3.setName("xxxxxxx");
    category3.setVersion(1L);

    // Act
    Category actualUpdateCategoryResult = productDataServiceImpl.updateCategory(category3);

    // Assert
    verify(categoryRepository).findAll();
    verify(categoryRepository).findById(1L);
    verify(categoryRepository).save(isA(Category.class));
    assertSame(category2, actualUpdateCategoryResult);
  }

  /**
   * Test {@link ProductDataServiceImpl#deleteCategory(Long)}.
   *
   * <p>Method under test: {@link ProductDataServiceImpl#deleteCategory(Long)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void ProductDataServiceImpl.deleteCategory(Long)"})
  public void testDeleteCategory() {
    // Arrange
    Category category = new Category();
    category.setId(1L);
    category.setName("id can't be null");
    category.setVersion(1L);

    Category category2 = new Category();
    category2.setId(null);
    category2.setName("category_delete: categoryId={}");
    category2.setVersion(6L);

    HashSet<Category> categories = new HashSet<>();
    categories.add(category2);
    categories.add(category);

    Product product = new Product();
    product.setAvailability(Availability.COMING);
    product.setCategories(categories);
    product.setId(1L);
    product.setPrice(new BigDecimal("2.3"));
    product.setProductName("id can't be null");
    product.setStockCount(3);
    product.setVersion(1L);

    ArrayList<Product> productList = new ArrayList<>();
    productList.add(product);

    Product product2 = new Product();
    product2.setAvailability(Availability.COMING);
    product2.setCategories(new HashSet<>());
    product2.setId(1L);
    product2.setPrice(new BigDecimal("2.3"));
    product2.setProductName("Product Name");
    product2.setStockCount(3);
    product2.setVersion(1L);

    ProductRepository productRepository = mock(ProductRepository.class);
    when(productRepository.save(Mockito.<Product>any())).thenReturn(product2);
    when(productRepository.findAll()).thenReturn(productList);

    Category category3 = new Category();
    category3.setId(1L);
    category3.setName("xxxxxxx");
    category3.setVersion(1L);
    Optional<Category> ofResult = Optional.of(category3);

    CategoryRepository categoryRepository = mock(CategoryRepository.class);
    doNothing().when(categoryRepository).delete(Mockito.<Category>any());
    when(categoryRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

    DraftRepository draftRepository = mock(DraftRepository.class);
    when(draftRepository.findAll()).thenReturn(new ArrayList<>());

    ProductDataServiceImpl productDataServiceImpl =
        new ProductDataServiceImpl(
            productRepository, categoryRepository, draftRepository, mock(UserRepository.class));

    // Act
    productDataServiceImpl.deleteCategory(1L);

    // Assert
    verify(draftRepository).findAll();
    verify(productRepository).findAll();
    verify(categoryRepository).delete(isA(Category.class));
    verify(categoryRepository).findById(1L);
    verify(productRepository).save(isA(Product.class));
    Collection<Product> allProducts = productDataServiceImpl.getAllProducts();
    assertEquals(1, allProducts.size());
    assertTrue(allProducts instanceof List);
    Set<Category> categories2 = ((List<Product>) allProducts).get(0).getCategories();
    assertEquals(1, categories2.size());
    assertSame(categories, categories2);
  }

  /**
   * Test {@link ProductDataServiceImpl#deleteCategory(Long)}.
   *
   * <ul>
   *   <li>Given {@link Category#Category()} Id is {@code null}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#deleteCategory(Long)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void ProductDataServiceImpl.deleteCategory(Long)"})
  public void testDeleteCategory_givenCategoryIdIsNull() {
    // Arrange
    Category category = new Category();
    category.setId(null);
    category.setName("id can't be null");
    category.setVersion(1L);

    HashSet<Category> categories = new HashSet<>();
    categories.add(category);

    Product product = new Product();
    product.setAvailability(Availability.COMING);
    product.setCategories(categories);
    product.setId(1L);
    product.setPrice(new BigDecimal("2.3"));
    product.setProductName("id can't be null");
    product.setStockCount(3);
    product.setVersion(1L);

    ArrayList<Product> productList = new ArrayList<>();
    productList.add(product);
    when(productRepository.findAll()).thenReturn(productList);

    Category category2 = new Category();
    category2.setId(1L);
    category2.setName("xxxxxxx");
    category2.setVersion(1L);
    Optional<Category> ofResult = Optional.of(category2);
    doNothing().when(categoryRepository).delete(Mockito.<Category>any());
    when(categoryRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);
    when(draftRepository.findAll()).thenReturn(new ArrayList<>());

    // Act
    productDataServiceImpl.deleteCategory(1L);

    // Assert that nothing has changed
    verify(draftRepository).findAll();
    verify(productRepository).findAll();
    verify(categoryRepository).delete(isA(Category.class));
    verify(categoryRepository).findById(1L);
    Collection<Product> allProducts = productDataServiceImpl.getAllProducts();
    assertEquals(1, allProducts.size());
    assertTrue(allProducts instanceof List);
    Set<Category> categories2 = ((List<Product>) allProducts).get(0).getCategories();
    assertEquals(1, categories2.size());
    assertSame(categories, categories2);
  }

  /**
   * Test {@link ProductDataServiceImpl#deleteCategory(Long)}.
   *
   * <ul>
   *   <li>Given {@link Category#Category()} Id is three.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#deleteCategory(Long)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void ProductDataServiceImpl.deleteCategory(Long)"})
  public void testDeleteCategory_givenCategoryIdIsThree() {
    // Arrange
    Category category = new Category();
    category.setId(3L);
    category.setName("id can't be null");
    category.setVersion(1L);

    Category category2 = new Category();
    category2.setId(2L);
    category2.setName("category_delete: categoryId={}");
    category2.setVersion(6L);

    HashSet<Category> categories = new HashSet<>();
    categories.add(category2);
    categories.add(category);

    Product product = new Product();
    product.setAvailability(Availability.COMING);
    product.setCategories(categories);
    product.setId(1L);
    product.setPrice(new BigDecimal("2.3"));
    product.setProductName("id can't be null");
    product.setStockCount(3);
    product.setVersion(1L);

    ArrayList<Product> productList = new ArrayList<>();
    productList.add(product);

    ProductRepository productRepository = mock(ProductRepository.class);
    when(productRepository.findAll()).thenReturn(productList);

    Category category3 = new Category();
    category3.setId(1L);
    category3.setName("xxxxxxx");
    category3.setVersion(1L);
    Optional<Category> ofResult = Optional.of(category3);

    CategoryRepository categoryRepository = mock(CategoryRepository.class);
    doNothing().when(categoryRepository).delete(Mockito.<Category>any());
    when(categoryRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

    DraftRepository draftRepository = mock(DraftRepository.class);
    when(draftRepository.findAll()).thenReturn(new ArrayList<>());

    ProductDataServiceImpl productDataServiceImpl =
        new ProductDataServiceImpl(
            productRepository, categoryRepository, draftRepository, mock(UserRepository.class));

    // Act
    productDataServiceImpl.deleteCategory(1L);

    // Assert that nothing has changed
    verify(draftRepository).findAll();
    verify(productRepository).findAll();
    verify(categoryRepository).delete(isA(Category.class));
    verify(categoryRepository).findById(1L);
    Collection<Product> allProducts = productDataServiceImpl.getAllProducts();
    assertEquals(1, allProducts.size());
    assertTrue(allProducts instanceof List);
    assertSame(categories, ((List<Product>) allProducts).get(0).getCategories());
  }

  /**
   * Test {@link ProductDataServiceImpl#deleteCategory(Long)}.
   *
   * <ul>
   *   <li>Given {@link CategoryRepository} {@link CategoryRepository#delete(Object)} does nothing.
   *   <li>Then calls {@link CategoryRepository#delete(Object)}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#deleteCategory(Long)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void ProductDataServiceImpl.deleteCategory(Long)"})
  public void testDeleteCategory_givenCategoryRepositoryDeleteDoesNothing_thenCallsDelete() {
    // Arrange
    when(productRepository.findAll()).thenReturn(new ArrayList<>());

    Category category = new Category();
    category.setId(1L);
    category.setName("xxxxxxx");
    category.setVersion(1L);
    Optional<Category> ofResult = Optional.of(category);
    doNothing().when(categoryRepository).delete(Mockito.<Category>any());
    when(categoryRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);
    when(draftRepository.findAll()).thenReturn(new ArrayList<>());

    // Act
    productDataServiceImpl.deleteCategory(1L);

    // Assert
    verify(draftRepository).findAll();
    verify(productRepository).findAll();
    verify(categoryRepository).delete(isA(Category.class));
    verify(categoryRepository).findById(1L);
  }

  /**
   * Test {@link ProductDataServiceImpl#deleteCategory(Long)}.
   *
   * <ul>
   *   <li>Given {@link CategoryRepository} {@link CategoryRepository#delete(Object)} throw {@link
   *       IllegalArgumentException#IllegalArgumentException()}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#deleteCategory(Long)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void ProductDataServiceImpl.deleteCategory(Long)"})
  public void testDeleteCategory_givenCategoryRepositoryDeleteThrowIllegalArgumentException() {
    // Arrange
    when(productRepository.findAll()).thenReturn(new ArrayList<>());

    Category category = new Category();
    category.setId(1L);
    category.setName("xxxxxxx");
    category.setVersion(1L);
    Optional<Category> ofResult = Optional.of(category);
    doThrow(new IllegalArgumentException())
        .when(categoryRepository)
        .delete(Mockito.<Category>any());
    when(categoryRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);
    when(draftRepository.findAll()).thenReturn(new ArrayList<>());

    // Act and Assert
    assertThrows(IllegalArgumentException.class, () -> productDataServiceImpl.deleteCategory(1L));
    verify(draftRepository).findAll();
    verify(productRepository).findAll();
    verify(categoryRepository).delete(isA(Category.class));
    verify(categoryRepository).findById(1L);
  }

  /**
   * Test {@link ProductDataServiceImpl#deleteCategory(Long)}.
   *
   * <ul>
   *   <li>Given {@link CategoryRepository} {@link CategoryRepository#findById(Object)} return
   *       empty.
   *   <li>Then calls {@link CategoryRepository#findById(Object)}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#deleteCategory(Long)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void ProductDataServiceImpl.deleteCategory(Long)"})
  public void testDeleteCategory_givenCategoryRepositoryFindByIdReturnEmpty_thenCallsFindById() {
    // Arrange
    Optional<Category> emptyResult = Optional.empty();
    when(categoryRepository.findById(Mockito.<Long>any())).thenReturn(emptyResult);

    // Act
    productDataServiceImpl.deleteCategory(1L);

    // Assert
    verify(categoryRepository).findById(1L);
  }

  /**
   * Test {@link ProductDataServiceImpl#deleteCategory(Long)}.
   *
   * <ul>
   *   <li>Given {@link CategoryRepository} {@link CategoryRepository#findById(Object)} throw {@link
   *       IllegalArgumentException#IllegalArgumentException()}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#deleteCategory(Long)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void ProductDataServiceImpl.deleteCategory(Long)"})
  public void testDeleteCategory_givenCategoryRepositoryFindByIdThrowIllegalArgumentException() {
    // Arrange
    when(categoryRepository.findById(Mockito.<Long>any()))
        .thenThrow(new IllegalArgumentException());

    // Act and Assert
    assertThrows(IllegalArgumentException.class, () -> productDataServiceImpl.deleteCategory(1L));
    verify(categoryRepository).findById(1L);
  }

  /**
   * Test {@link ProductDataServiceImpl#deleteCategory(Long)}.
   *
   * <ul>
   *   <li>Given {@link DraftRepository} {@link DraftRepository#findAll()} throw {@link
   *       IllegalArgumentException#IllegalArgumentException()}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#deleteCategory(Long)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void ProductDataServiceImpl.deleteCategory(Long)"})
  public void testDeleteCategory_givenDraftRepositoryFindAllThrowIllegalArgumentException() {
    // Arrange
    when(productRepository.findAll()).thenReturn(new ArrayList<>());

    Category category = new Category();
    category.setId(1L);
    category.setName("xxxxxxx");
    category.setVersion(1L);
    Optional<Category> ofResult = Optional.of(category);
    when(categoryRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);
    when(draftRepository.findAll()).thenThrow(new IllegalArgumentException());

    // Act and Assert
    assertThrows(IllegalArgumentException.class, () -> productDataServiceImpl.deleteCategory(1L));
    verify(draftRepository).findAll();
    verify(productRepository).findAll();
    verify(categoryRepository).findById(1L);
  }

  /**
   * Test {@link ProductDataServiceImpl#deleteCategory(Long)}.
   *
   * <ul>
   *   <li>Given {@link ProductRepository} {@link ProductRepository#findAll()} throw {@link
   *       IllegalArgumentException#IllegalArgumentException()}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#deleteCategory(Long)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void ProductDataServiceImpl.deleteCategory(Long)"})
  public void testDeleteCategory_givenProductRepositoryFindAllThrowIllegalArgumentException() {
    // Arrange
    when(productRepository.findAll()).thenThrow(new IllegalArgumentException());

    Category category = new Category();
    category.setId(1L);
    category.setName("xxxxxxx");
    category.setVersion(1L);
    Optional<Category> ofResult = Optional.of(category);
    when(categoryRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

    // Act and Assert
    assertThrows(IllegalArgumentException.class, () -> productDataServiceImpl.deleteCategory(1L));
    verify(productRepository).findAll();
    verify(categoryRepository).findById(1L);
  }

  /**
   * Test {@link ProductDataServiceImpl#deleteCategory(Long)}.
   *
   * <ul>
   *   <li>Given {@link ProductRepository} {@link ProductRepository#save(Object)} throw {@link
   *       IllegalArgumentException#IllegalArgumentException()}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#deleteCategory(Long)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void ProductDataServiceImpl.deleteCategory(Long)"})
  public void testDeleteCategory_givenProductRepositorySaveThrowIllegalArgumentException() {
    // Arrange
    Category category = new Category();
    category.setId(1L);
    category.setName("id can't be null");
    category.setVersion(1L);

    HashSet<Category> categories = new HashSet<>();
    categories.add(category);

    Product product = new Product();
    product.setAvailability(Availability.COMING);
    product.setCategories(categories);
    product.setId(1L);
    product.setPrice(new BigDecimal("2.3"));
    product.setProductName("id can't be null");
    product.setStockCount(3);
    product.setVersion(1L);

    ArrayList<Product> productList = new ArrayList<>();
    productList.add(product);
    when(productRepository.save(Mockito.<Product>any())).thenThrow(new IllegalArgumentException());
    when(productRepository.findAll()).thenReturn(productList);

    Category category2 = new Category();
    category2.setId(1L);
    category2.setName("xxxxxxx");
    category2.setVersion(1L);
    Optional<Category> ofResult = Optional.of(category2);
    when(categoryRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

    // Act and Assert
    assertThrows(IllegalArgumentException.class, () -> productDataServiceImpl.deleteCategory(1L));
    verify(productRepository).findAll();
    verify(categoryRepository).findById(1L);
    verify(productRepository).save(isA(Product.class));
  }

  /**
   * Test {@link ProductDataServiceImpl#deleteCategory(Long)}.
   *
   * <ul>
   *   <li>Given {@link User#User()} Id is one.
   *   <li>When one.
   *   <li>Then calls {@link CategoryRepository#delete(Object)}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#deleteCategory(Long)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void ProductDataServiceImpl.deleteCategory(Long)"})
  public void testDeleteCategory_givenUserIdIsOne_whenOne_thenCallsDelete() {
    // Arrange
    when(productRepository.findAll()).thenReturn(new ArrayList<>());

    Category category = new Category();
    category.setId(1L);
    category.setName("xxxxxxx");
    category.setVersion(1L);
    Optional<Category> ofResult = Optional.of(category);
    doNothing().when(categoryRepository).delete(Mockito.<Category>any());
    when(categoryRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);

    Draft draft = new Draft();
    draft.setAvailability(Availability.COMING);
    draft.setCategories(new HashSet<>());
    draft.setId(1L);
    draft.setPrice(new BigDecimal("2.3"));
    draft.setProductName("id can't be null");
    draft.setStockCount(3);
    draft.setUser(user);
    draft.setVersion(1L);

    ArrayList<Draft> draftList = new ArrayList<>();
    draftList.add(draft);
    when(draftRepository.findAll()).thenReturn(draftList);

    // Act
    productDataServiceImpl.deleteCategory(1L);

    // Assert
    verify(draftRepository).findAll();
    verify(productRepository).findAll();
    verify(categoryRepository).delete(isA(Category.class));
    verify(categoryRepository).findById(1L);
  }

  /**
   * Test {@link ProductDataServiceImpl#deleteCategory(Long)}.
   *
   * <ul>
   *   <li>Given {@link User#User()} Id is two.
   *   <li>When one.
   *   <li>Then calls {@link CategoryRepository#delete(Object)}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#deleteCategory(Long)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void ProductDataServiceImpl.deleteCategory(Long)"})
  public void testDeleteCategory_givenUserIdIsTwo_whenOne_thenCallsDelete() {
    // Arrange
    when(productRepository.findAll()).thenReturn(new ArrayList<>());

    Category category = new Category();
    category.setId(1L);
    category.setName("xxxxxxx");
    category.setVersion(1L);
    Optional<Category> ofResult = Optional.of(category);
    doNothing().when(categoryRepository).delete(Mockito.<Category>any());
    when(categoryRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);

    Draft draft = new Draft();
    draft.setAvailability(Availability.COMING);
    draft.setCategories(new HashSet<>());
    draft.setId(1L);
    draft.setPrice(new BigDecimal("2.3"));
    draft.setProductName("id can't be null");
    draft.setStockCount(3);
    draft.setUser(user);
    draft.setVersion(1L);

    User user2 = new User();
    user2.setId(2L);
    user2.setPasswd("id can't be null");
    user2.setRole(Role.USER);
    user2.setUsername("id can't be null");
    user2.setVersion(7L);

    Draft draft2 = new Draft();
    draft2.setAvailability(Availability.AVAILABLE);
    draft2.setCategories(new HashSet<>());
    draft2.setId(2L);
    draft2.setPrice(new BigDecimal("2.3"));
    draft2.setProductName("category_delete: categoryId={}");
    draft2.setStockCount(1);
    draft2.setUser(user2);
    draft2.setVersion(7L);

    ArrayList<Draft> draftList = new ArrayList<>();
    draftList.add(draft2);
    draftList.add(draft);
    when(draftRepository.findAll()).thenReturn(draftList);

    // Act
    productDataServiceImpl.deleteCategory(1L);

    // Assert
    verify(draftRepository).findAll();
    verify(productRepository).findAll();
    verify(categoryRepository).delete(isA(Category.class));
    verify(categoryRepository).findById(1L);
  }

  /**
   * Test {@link ProductDataServiceImpl#deleteCategory(Long)}.
   *
   * <ul>
   *   <li>Then {@link ProductDataServiceImpl} AllProducts first Categories Empty.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#deleteCategory(Long)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void ProductDataServiceImpl.deleteCategory(Long)"})
  public void testDeleteCategory_thenProductDataServiceImplAllProductsFirstCategoriesEmpty() {
    // Arrange
    Product product = new Product();
    product.setAvailability(Availability.COMING);
    product.setCategories(new HashSet<>());
    product.setId(1L);
    product.setPrice(new BigDecimal("2.3"));
    product.setProductName("id can't be null");
    product.setStockCount(3);
    product.setVersion(1L);

    ArrayList<Product> productList = new ArrayList<>();
    productList.add(product);
    when(productRepository.findAll()).thenReturn(productList);

    Category category = new Category();
    category.setId(1L);
    category.setName("xxxxxxx");
    category.setVersion(1L);
    Optional<Category> ofResult = Optional.of(category);
    doNothing().when(categoryRepository).delete(Mockito.<Category>any());
    when(categoryRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);
    when(draftRepository.findAll()).thenReturn(new ArrayList<>());

    // Act
    productDataServiceImpl.deleteCategory(1L);

    // Assert that nothing has changed
    verify(draftRepository).findAll();
    verify(productRepository).findAll();
    verify(categoryRepository).delete(isA(Category.class));
    verify(categoryRepository).findById(1L);
    Collection<Product> allProducts = productDataServiceImpl.getAllProducts();
    assertEquals(1, allProducts.size());
    assertTrue(allProducts instanceof List);
    assertTrue(((List<Product>) allProducts).get(0).getCategories().isEmpty());
  }

  /**
   * Test {@link ProductDataServiceImpl#deleteCategory(Long)}.
   *
   * <ul>
   *   <li>Then {@link ProductDataServiceImpl} AllProducts first Categories Empty.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#deleteCategory(Long)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void ProductDataServiceImpl.deleteCategory(Long)"})
  public void testDeleteCategory_thenProductDataServiceImplAllProductsFirstCategoriesEmpty2() {
    // Arrange
    Category category = new Category();
    category.setId(1L);
    category.setName("id can't be null");
    category.setVersion(1L);

    HashSet<Category> categories = new HashSet<>();
    categories.add(category);

    Product product = new Product();
    product.setAvailability(Availability.COMING);
    product.setCategories(categories);
    product.setId(1L);
    product.setPrice(new BigDecimal("2.3"));
    product.setProductName("id can't be null");
    product.setStockCount(3);
    product.setVersion(1L);

    ArrayList<Product> productList = new ArrayList<>();
    productList.add(product);

    Product product2 = new Product();
    product2.setAvailability(Availability.COMING);
    product2.setCategories(new HashSet<>());
    product2.setId(1L);
    product2.setPrice(new BigDecimal("2.3"));
    product2.setProductName("Product Name");
    product2.setStockCount(3);
    product2.setVersion(1L);
    when(productRepository.save(Mockito.<Product>any())).thenReturn(product2);
    when(productRepository.findAll()).thenReturn(productList);

    Category category2 = new Category();
    category2.setId(1L);
    category2.setName("xxxxxxx");
    category2.setVersion(1L);
    Optional<Category> ofResult = Optional.of(category2);
    doNothing().when(categoryRepository).delete(Mockito.<Category>any());
    when(categoryRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);
    when(draftRepository.findAll()).thenReturn(new ArrayList<>());

    // Act
    productDataServiceImpl.deleteCategory(1L);

    // Assert
    verify(draftRepository).findAll();
    verify(productRepository).findAll();
    verify(categoryRepository).delete(isA(Category.class));
    verify(categoryRepository).findById(1L);
    verify(productRepository).save(isA(Product.class));
    Collection<Product> allProducts = productDataServiceImpl.getAllProducts();
    assertEquals(1, allProducts.size());
    assertTrue(allProducts instanceof List);
    assertTrue(((List<Product>) allProducts).get(0).getCategories().isEmpty());
  }

  /**
   * Test {@link ProductDataServiceImpl#deleteCategory(Long)}.
   *
   * <ul>
   *   <li>Then {@link ProductDataServiceImpl} AllProducts first Categories size is one.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#deleteCategory(Long)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void ProductDataServiceImpl.deleteCategory(Long)"})
  public void testDeleteCategory_thenProductDataServiceImplAllProductsFirstCategoriesSizeIsOne() {
    // Arrange
    Category category = new Category();
    category.setId(1L);
    category.setName("id can't be null");
    category.setVersion(1L);

    Category category2 = new Category();
    category2.setId(2L);
    category2.setName("category_delete: categoryId={}");
    category2.setVersion(6L);

    HashSet<Category> categories = new HashSet<>();
    categories.add(category2);
    categories.add(category);

    Product product = new Product();
    product.setAvailability(Availability.COMING);
    product.setCategories(categories);
    product.setId(1L);
    product.setPrice(new BigDecimal("2.3"));
    product.setProductName("id can't be null");
    product.setStockCount(3);
    product.setVersion(1L);

    ArrayList<Product> productList = new ArrayList<>();
    productList.add(product);

    Product product2 = new Product();
    product2.setAvailability(Availability.COMING);
    product2.setCategories(new HashSet<>());
    product2.setId(1L);
    product2.setPrice(new BigDecimal("2.3"));
    product2.setProductName("Product Name");
    product2.setStockCount(3);
    product2.setVersion(1L);
    when(productRepository.save(Mockito.<Product>any())).thenReturn(product2);
    when(productRepository.findAll()).thenReturn(productList);

    Category category3 = new Category();
    category3.setId(1L);
    category3.setName("xxxxxxx");
    category3.setVersion(1L);
    Optional<Category> ofResult = Optional.of(category3);
    doNothing().when(categoryRepository).delete(Mockito.<Category>any());
    when(categoryRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);
    when(draftRepository.findAll()).thenReturn(new ArrayList<>());

    // Act
    productDataServiceImpl.deleteCategory(1L);

    // Assert
    verify(draftRepository).findAll();
    verify(productRepository).findAll();
    verify(categoryRepository).delete(isA(Category.class));
    verify(categoryRepository).findById(1L);
    verify(productRepository).save(isA(Product.class));
    Collection<Product> allProducts = productDataServiceImpl.getAllProducts();
    assertEquals(1, allProducts.size());
    assertTrue(allProducts instanceof List);
    Set<Category> categories2 = ((List<Product>) allProducts).get(0).getCategories();
    assertEquals(1, categories2.size());
    assertSame(categories, categories2);
  }

  /**
   * Test {@link ProductDataServiceImpl#deleteCategory(Long)}.
   *
   * <ul>
   *   <li>Then {@link ProductDataServiceImpl} AllProducts first Categories size is one.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#deleteCategory(Long)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void ProductDataServiceImpl.deleteCategory(Long)"})
  public void testDeleteCategory_thenProductDataServiceImplAllProductsFirstCategoriesSizeIsOne2() {
    // Arrange
    Category category = new Category();
    category.setId(2L);
    category.setName("id can't be null");
    category.setVersion(1L);

    HashSet<Category> categories = new HashSet<>();
    categories.add(category);

    Product product = new Product();
    product.setAvailability(Availability.COMING);
    product.setCategories(categories);
    product.setId(1L);
    product.setPrice(new BigDecimal("2.3"));
    product.setProductName("id can't be null");
    product.setStockCount(3);
    product.setVersion(1L);

    ArrayList<Product> productList = new ArrayList<>();
    productList.add(product);
    when(productRepository.findAll()).thenReturn(productList);

    Category category2 = new Category();
    category2.setId(1L);
    category2.setName("xxxxxxx");
    category2.setVersion(1L);
    Optional<Category> ofResult = Optional.of(category2);
    doNothing().when(categoryRepository).delete(Mockito.<Category>any());
    when(categoryRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);
    when(draftRepository.findAll()).thenReturn(new ArrayList<>());

    // Act
    productDataServiceImpl.deleteCategory(1L);

    // Assert that nothing has changed
    verify(draftRepository).findAll();
    verify(productRepository).findAll();
    verify(categoryRepository).delete(isA(Category.class));
    verify(categoryRepository).findById(1L);
    Collection<Product> allProducts = productDataServiceImpl.getAllProducts();
    assertEquals(1, allProducts.size());
    assertTrue(allProducts instanceof List);
    Set<Category> categories2 = ((List<Product>) allProducts).get(0).getCategories();
    assertEquals(1, categories2.size());
    assertSame(categories, categories2);
  }

  /**
   * Test {@link ProductDataServiceImpl#deleteCategory(Long)}.
   *
   * <ul>
   *   <li>Then {@link ProductDataServiceImpl} AllProducts size is two.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#deleteCategory(Long)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void ProductDataServiceImpl.deleteCategory(Long)"})
  public void testDeleteCategory_thenProductDataServiceImplAllProductsSizeIsTwo() {
    // Arrange
    Product product = new Product();
    product.setAvailability(Availability.COMING);
    product.setCategories(new HashSet<>());
    product.setId(1L);
    product.setPrice(new BigDecimal("2.3"));
    product.setProductName("id can't be null");
    product.setStockCount(3);
    product.setVersion(1L);

    Product product2 = new Product();
    product2.setAvailability(Availability.AVAILABLE);
    product2.setCategories(new HashSet<>());
    product2.setId(2L);
    product2.setPrice(new BigDecimal("2.3"));
    product2.setProductName("category_delete: categoryId={}");
    product2.setStockCount(1);
    product2.setVersion(7L);

    ArrayList<Product> productList = new ArrayList<>();
    productList.add(product2);
    productList.add(product);
    when(productRepository.findAll()).thenReturn(productList);

    Category category = new Category();
    category.setId(1L);
    category.setName("xxxxxxx");
    category.setVersion(1L);
    Optional<Category> ofResult = Optional.of(category);
    doNothing().when(categoryRepository).delete(Mockito.<Category>any());
    when(categoryRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);
    when(draftRepository.findAll()).thenReturn(new ArrayList<>());

    // Act
    productDataServiceImpl.deleteCategory(1L);

    // Assert that nothing has changed
    verify(draftRepository).findAll();
    verify(productRepository).findAll();
    verify(categoryRepository).delete(isA(Category.class));
    verify(categoryRepository).findById(1L);
    Collection<Product> allProducts = productDataServiceImpl.getAllProducts();
    assertEquals(2, allProducts.size());
    assertTrue(allProducts instanceof List);
    assertTrue(((List<Product>) allProducts).get(0).getCategories().isEmpty());
  }

  /**
   * Test {@link ProductDataServiceImpl#findCategoriesByIds(Set)}.
   *
   * <ul>
   *   <li>Given {@link Category#Category()} Id is one.
   *   <li>Then return size is one.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#findCategoriesByIds(Set)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Set ProductDataServiceImpl.findCategoriesByIds(Set)"})
  public void testFindCategoriesByIds_givenCategoryIdIsOne_thenReturnSizeIsOne() {
    // Arrange
    Category category = new Category();
    category.setId(1L);
    category.setName("xxxxxxx");
    category.setVersion(1L);
    Optional<Category> ofResult = Optional.of(category);
    when(categoryRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

    HashSet<Long> ids = new HashSet<>();
    ids.add(1L);

    // Act
    Set<Category> actualFindCategoriesByIdsResult = productDataServiceImpl.findCategoriesByIds(ids);

    // Assert
    verify(categoryRepository).findById(1L);
    assertEquals(1, actualFindCategoriesByIdsResult.size());
  }

  /**
   * Test {@link ProductDataServiceImpl#findCategoriesByIds(Set)}.
   *
   * <ul>
   *   <li>Given {@link CategoryRepository}.
   *   <li>When {@link HashSet#HashSet()}.
   *   <li>Then return Empty.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#findCategoriesByIds(Set)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Set ProductDataServiceImpl.findCategoriesByIds(Set)"})
  public void testFindCategoriesByIds_givenCategoryRepository_whenHashSet_thenReturnEmpty() {
    // Arrange, Act and Assert
    assertTrue(productDataServiceImpl.findCategoriesByIds(new HashSet<>()).isEmpty());
  }

  /**
   * Test {@link ProductDataServiceImpl#findCategoriesByIds(Set)}.
   *
   * <ul>
   *   <li>Given four.
   *   <li>When {@link HashSet#HashSet()} add four.
   *   <li>Then return size is one.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#findCategoriesByIds(Set)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Set ProductDataServiceImpl.findCategoriesByIds(Set)"})
  public void testFindCategoriesByIds_givenFour_whenHashSetAddFour_thenReturnSizeIsOne() {
    // Arrange
    Category category = new Category();
    category.setId(1L);
    category.setName("xxxxxxx");
    category.setVersion(1L);
    Optional<Category> ofResult = Optional.of(category);
    when(categoryRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

    HashSet<Long> ids = new HashSet<>();
    ids.add(4L);
    ids.add(1L);

    // Act
    Set<Category> actualFindCategoriesByIdsResult = productDataServiceImpl.findCategoriesByIds(ids);

    // Assert
    verify(categoryRepository, atLeast(1)).findById(Mockito.<Long>any());
    assertEquals(1, actualFindCategoriesByIdsResult.size());
  }

  /**
   * Test {@link ProductDataServiceImpl#findCategoriesByIds(Set)}.
   *
   * <ul>
   *   <li>Then throw {@link IllegalArgumentException}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#findCategoriesByIds(Set)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Set ProductDataServiceImpl.findCategoriesByIds(Set)"})
  public void testFindCategoriesByIds_thenThrowIllegalArgumentException() {
    // Arrange
    when(categoryRepository.findById(Mockito.<Long>any()))
        .thenThrow(new IllegalArgumentException());

    HashSet<Long> ids = new HashSet<>();
    ids.add(1L);

    // Act and Assert
    assertThrows(
        IllegalArgumentException.class, () -> productDataServiceImpl.findCategoriesByIds(ids));
    verify(categoryRepository).findById(1L);
  }

  /**
   * Test {@link ProductDataServiceImpl#getCategoryByName(String)}.
   *
   * <ul>
   *   <li>Given {@link Category#Category()} Id is one.
   *   <li>When {@code Name}.
   *   <li>Then return {@code null}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#getCategoryByName(String)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Category ProductDataServiceImpl.getCategoryByName(String)"})
  public void testGetCategoryByName_givenCategoryIdIsOne_whenName_thenReturnNull() {
    // Arrange
    Category category = new Category();
    category.setId(1L);
    category.setName("category name can't be null");
    category.setVersion(1L);

    ArrayList<Category> categoryList = new ArrayList<>();
    categoryList.add(category);
    when(categoryRepository.findAll()).thenReturn(categoryList);

    // Act
    Category actualCategoryByName = productDataServiceImpl.getCategoryByName("Name");

    // Assert
    verify(categoryRepository).findAll();
    assertNull(actualCategoryByName);
  }

  /**
   * Test {@link ProductDataServiceImpl#getCategoryByName(String)}.
   *
   * <ul>
   *   <li>Given {@link Category#Category()} Id is two.
   *   <li>When {@code Name}.
   *   <li>Then return {@code null}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#getCategoryByName(String)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Category ProductDataServiceImpl.getCategoryByName(String)"})
  public void testGetCategoryByName_givenCategoryIdIsTwo_whenName_thenReturnNull() {
    // Arrange
    Category category = new Category();
    category.setId(1L);
    category.setName("category name can't be null");
    category.setVersion(1L);

    Category category2 = new Category();
    category2.setId(2L);
    category2.setName("category_fetch_by_name");
    category2.setVersion(6L);

    ArrayList<Category> categoryList = new ArrayList<>();
    categoryList.add(category2);
    categoryList.add(category);
    when(categoryRepository.findAll()).thenReturn(categoryList);

    // Act
    Category actualCategoryByName = productDataServiceImpl.getCategoryByName("Name");

    // Assert
    verify(categoryRepository).findAll();
    assertNull(actualCategoryByName);
  }

  /**
   * Test {@link ProductDataServiceImpl#getCategoryByName(String)}.
   *
   * <ul>
   *   <li>Then return {@code null}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#getCategoryByName(String)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Category ProductDataServiceImpl.getCategoryByName(String)"})
  public void testGetCategoryByName_thenReturnNull() {
    // Arrange
    when(categoryRepository.findAll()).thenReturn(new ArrayList<>());

    // Act
    Category actualCategoryByName = productDataServiceImpl.getCategoryByName("Name");

    // Assert
    verify(categoryRepository).findAll();
    assertNull(actualCategoryByName);
  }

  /**
   * Test {@link ProductDataServiceImpl#getCategoryByName(String)}.
   *
   * <ul>
   *   <li>Then throw {@link IllegalArgumentException}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#getCategoryByName(String)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Category ProductDataServiceImpl.getCategoryByName(String)"})
  public void testGetCategoryByName_thenThrowIllegalArgumentException() {
    // Arrange
    when(categoryRepository.findAll()).thenThrow(new IllegalArgumentException());

    // Act and Assert
    assertThrows(
        IllegalArgumentException.class, () -> productDataServiceImpl.getCategoryByName("Name"));
    verify(categoryRepository).findAll();
  }

  /**
   * Test {@link ProductDataServiceImpl#getCategoryByName(String)}.
   *
   * <ul>
   *   <li>When {@code category name can't be null}.
   *   <li>Then return {@link Category#Category()}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#getCategoryByName(String)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Category ProductDataServiceImpl.getCategoryByName(String)"})
  public void testGetCategoryByName_whenCategoryNameCanTBeNull_thenReturnCategory() {
    // Arrange
    Category category = new Category();
    category.setId(1L);
    category.setName("category name can't be null");
    category.setVersion(1L);

    ArrayList<Category> categoryList = new ArrayList<>();
    categoryList.add(category);
    when(categoryRepository.findAll()).thenReturn(categoryList);

    // Act
    Category actualCategoryByName =
        productDataServiceImpl.getCategoryByName("category name can't be null");

    // Assert
    verify(categoryRepository).findAll();
    assertSame(category, actualCategoryByName);
  }

  /**
   * Test {@link ProductDataServiceImpl#saveDraft(User, Product)}.
   *
   * <ul>
   *   <li>Given {@link DraftRepository} {@link DraftRepository#findByUser(User)} return {@link
   *       ArrayList#ArrayList()}.
   *   <li>Then return {@code null}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#saveDraft(User, Product)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Draft ProductDataServiceImpl.saveDraft(User, Product)"})
  public void testSaveDraft_givenDraftRepositoryFindByUserReturnArrayList_thenReturnNull() {
    // Arrange
    DraftRepository draftRepository = mock(DraftRepository.class);
    when(draftRepository.findByUser(Mockito.<User>any())).thenReturn(new ArrayList<>());
    doNothing().when(draftRepository).deleteAll(Mockito.<Iterable<Draft>>any());
    ProductDataServiceImpl productDataServiceImpl =
        new ProductDataServiceImpl(
            mock(ProductRepository.class),
            mock(CategoryRepository.class),
            draftRepository,
            mock(UserRepository.class));

    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);

    // Act
    Draft actualSaveDraftResult = productDataServiceImpl.saveDraft(user, null);

    // Assert
    verify(draftRepository).findByUser(isA(User.class));
    verify(draftRepository).deleteAll(isA(Iterable.class));
    assertNull(actualSaveDraftResult);
  }

  /**
   * Test {@link ProductDataServiceImpl#saveDraft(User, Product)}.
   *
   * <ul>
   *   <li>Given {@link DraftRepository} {@link DraftRepository#findByUser(User)} throw {@link
   *       IllegalArgumentException#IllegalArgumentException()}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#saveDraft(User, Product)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Draft ProductDataServiceImpl.saveDraft(User, Product)"})
  public void testSaveDraft_givenDraftRepositoryFindByUserThrowIllegalArgumentException() {
    // Arrange
    DraftRepository draftRepository = mock(DraftRepository.class);
    when(draftRepository.findByUser(Mockito.<User>any())).thenThrow(new IllegalArgumentException());
    ProductDataServiceImpl productDataServiceImpl =
        new ProductDataServiceImpl(
            mock(ProductRepository.class),
            mock(CategoryRepository.class),
            draftRepository,
            mock(UserRepository.class));

    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);

    // Act and Assert
    assertThrows(
        IllegalArgumentException.class, () -> productDataServiceImpl.saveDraft(user, null));
    verify(draftRepository).findByUser(isA(User.class));
  }

  /**
   * Test {@link ProductDataServiceImpl#saveDraft(User, Product)}.
   *
   * <ul>
   *   <li>Given {@link DraftRepository} {@link DraftRepository#save(Object)} throw {@link
   *       IllegalArgumentException#IllegalArgumentException()}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#saveDraft(User, Product)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Draft ProductDataServiceImpl.saveDraft(User, Product)"})
  public void testSaveDraft_givenDraftRepositorySaveThrowIllegalArgumentException() {
    // Arrange
    when(draftRepository.save(Mockito.<Draft>any())).thenThrow(new IllegalArgumentException());

    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);

    Product draftProduct = new Product();
    draftProduct.setAvailability(Availability.COMING);
    draftProduct.setCategories(new HashSet<>());
    draftProduct.setId(1L);
    draftProduct.setPrice(new BigDecimal("2.3"));
    draftProduct.setProductName("Product Name");
    draftProduct.setStockCount(3);
    draftProduct.setVersion(1L);

    // Act and Assert
    assertThrows(
        IllegalArgumentException.class, () -> productDataServiceImpl.saveDraft(user, draftProduct));
    verify(draftRepository).save(isA(Draft.class));
  }

  /**
   * Test {@link ProductDataServiceImpl#saveDraft(User, Product)}.
   *
   * <ul>
   *   <li>Given {@code null}.
   *   <li>When {@link Product#Product()} ProductName is {@code null}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#saveDraft(User, Product)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Draft ProductDataServiceImpl.saveDraft(User, Product)"})
  public void testSaveDraft_givenNull_whenProductProductNameIsNull() {
    // Arrange
    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);

    Draft draft = new Draft();
    draft.setAvailability(Availability.COMING);
    draft.setCategories(new HashSet<>());
    draft.setId(1L);
    draft.setPrice(new BigDecimal("2.3"));
    draft.setProductName("Product Name");
    draft.setStockCount(3);
    draft.setUser(user);
    draft.setVersion(1L);
    when(draftRepository.save(Mockito.<Draft>any())).thenReturn(draft);

    User user2 = new User();
    user2.setId(1L);
    user2.setPasswd("iloveyou");
    user2.setRole(Role.GUEST);
    user2.setUsername("janedoe");
    user2.setVersion(1L);

    Product draftProduct = new Product();
    draftProduct.setAvailability(Availability.COMING);
    draftProduct.setCategories(new HashSet<>());
    draftProduct.setId(1L);
    draftProduct.setPrice(new BigDecimal("2.3"));
    draftProduct.setStockCount(3);
    draftProduct.setVersion(1L);
    draftProduct.setProductName(null);

    // Act
    Draft actualSaveDraftResult = productDataServiceImpl.saveDraft(user2, draftProduct);

    // Assert
    verify(draftRepository).save(isA(Draft.class));
    assertEquals("Draft product", draftProduct.getProductName());
    assertSame(draft, actualSaveDraftResult);
  }

  /**
   * Test {@link ProductDataServiceImpl#saveDraft(User, Product)}.
   *
   * <ul>
   *   <li>Given {@code Product Name}.
   *   <li>Then {@link Product#Product()} ProductName is {@code Product Name}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#saveDraft(User, Product)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Draft ProductDataServiceImpl.saveDraft(User, Product)"})
  public void testSaveDraft_givenProductName_thenProductProductNameIsProductName() {
    // Arrange
    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);

    Draft draft = new Draft();
    draft.setAvailability(Availability.COMING);
    draft.setCategories(new HashSet<>());
    draft.setId(1L);
    draft.setPrice(new BigDecimal("2.3"));
    draft.setProductName("Product Name");
    draft.setStockCount(3);
    draft.setUser(user);
    draft.setVersion(1L);
    when(draftRepository.save(Mockito.<Draft>any())).thenReturn(draft);

    User user2 = new User();
    user2.setId(1L);
    user2.setPasswd("iloveyou");
    user2.setRole(Role.GUEST);
    user2.setUsername("janedoe");
    user2.setVersion(1L);

    Product draftProduct = new Product();
    draftProduct.setAvailability(Availability.COMING);
    draftProduct.setCategories(new HashSet<>());
    draftProduct.setId(1L);
    draftProduct.setPrice(new BigDecimal("2.3"));
    draftProduct.setProductName("Product Name");
    draftProduct.setStockCount(3);
    draftProduct.setVersion(1L);

    // Act
    Draft actualSaveDraftResult = productDataServiceImpl.saveDraft(user2, draftProduct);

    // Assert
    verify(draftRepository).save(isA(Draft.class));
    assertEquals("Product Name", draftProduct.getProductName());
    assertSame(draft, actualSaveDraftResult);
  }

  /**
   * Test {@link ProductDataServiceImpl#saveDraft(User, Product)}.
   *
   * <ul>
   *   <li>Given {@link User#User()} Id is one.
   *   <li>When {@link Product#Product()}.
   *   <li>Then {@link Product#Product()} ProductName is {@code Draft product}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#saveDraft(User, Product)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Draft ProductDataServiceImpl.saveDraft(User, Product)"})
  public void testSaveDraft_givenUserIdIsOne_whenProduct_thenProductProductNameIsDraftProduct() {
    // Arrange
    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);

    Draft draft = new Draft();
    draft.setAvailability(Availability.COMING);
    draft.setCategories(new HashSet<>());
    draft.setId(1L);
    draft.setPrice(new BigDecimal("2.3"));
    draft.setProductName("Product Name");
    draft.setStockCount(3);
    draft.setUser(user);
    draft.setVersion(1L);

    DraftRepository draftRepository = mock(DraftRepository.class);
    when(draftRepository.save(Mockito.<Draft>any())).thenReturn(draft);
    ProductDataServiceImpl productDataServiceImpl =
        new ProductDataServiceImpl(
            mock(ProductRepository.class),
            mock(CategoryRepository.class),
            draftRepository,
            mock(UserRepository.class));

    User user2 = new User();
    user2.setId(1L);
    user2.setPasswd("iloveyou");
    user2.setRole(Role.GUEST);
    user2.setUsername("janedoe");
    user2.setVersion(1L);
    Product draftProduct = new Product();

    // Act
    Draft actualSaveDraftResult = productDataServiceImpl.saveDraft(user2, draftProduct);

    // Assert
    verify(draftRepository).save(isA(Draft.class));
    assertEquals("Draft product", draftProduct.getProductName());
    assertSame(draft, actualSaveDraftResult);
  }

  /**
   * Test {@link ProductDataServiceImpl#findDraft(User)}.
   *
   * <ul>
   *   <li>Given {@link DraftRepository} {@link DraftRepository#delete(Object)} throw {@link
   *       IllegalArgumentException#IllegalArgumentException()}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#findDraft(User)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Product ProductDataServiceImpl.findDraft(User)"})
  public void testFindDraft_givenDraftRepositoryDeleteThrowIllegalArgumentException() {
    // Arrange
    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);

    Draft draft = new Draft();
    draft.setAvailability(Availability.COMING);
    draft.setCategories(new HashSet<>());
    draft.setId(1L);
    draft.setPrice(new BigDecimal("2.3"));
    draft.setProductName("user can't be null");
    draft.setStockCount(3);
    draft.setUser(user);
    draft.setVersion(1L);

    User user2 = new User();
    user2.setId(2L);
    user2.setPasswd("user can't be null");
    user2.setRole(Role.USER);
    user2.setUsername("user can't be null");
    user2.setVersion(0L);

    Draft draft2 = new Draft();
    draft2.setAvailability(Availability.AVAILABLE);
    draft2.setCategories(new HashSet<>());
    draft2.setId(2L);
    draft2.setPrice(new BigDecimal("2.3"));
    draft2.setProductName("draft_find_for_user: userId={}");
    draft2.setStockCount(1);
    draft2.setUser(user2);
    draft2.setVersion(0L);

    ArrayList<Draft> draftList = new ArrayList<>();
    draftList.add(draft2);
    draftList.add(draft);
    doThrow(new IllegalArgumentException()).when(draftRepository).delete(Mockito.<Draft>any());
    when(draftRepository.findByUser(Mockito.<User>any())).thenReturn(draftList);

    User user3 = new User();
    user3.setId(1L);
    user3.setPasswd("iloveyou");
    user3.setRole(Role.GUEST);
    user3.setUsername("janedoe");
    user3.setVersion(1L);

    // Act and Assert
    assertThrows(IllegalArgumentException.class, () -> productDataServiceImpl.findDraft(user3));
    verify(draftRepository).findByUser(isA(User.class));
    verify(draftRepository).delete(isA(Draft.class));
  }

  /**
   * Test {@link ProductDataServiceImpl#findDraft(User)}.
   *
   * <ul>
   *   <li>Given {@link DraftRepository} {@link DraftRepository#findByUser(User)} return {@link
   *       ArrayList#ArrayList()}.
   *   <li>Then return {@code null}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#findDraft(User)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Product ProductDataServiceImpl.findDraft(User)"})
  public void testFindDraft_givenDraftRepositoryFindByUserReturnArrayList_thenReturnNull() {
    // Arrange
    when(draftRepository.findByUser(Mockito.<User>any())).thenReturn(new ArrayList<>());

    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);

    // Act
    Product actualFindDraftResult = productDataServiceImpl.findDraft(user);

    // Assert
    verify(draftRepository).findByUser(isA(User.class));
    assertNull(actualFindDraftResult);
  }

  /**
   * Test {@link ProductDataServiceImpl#findDraft(User)}.
   *
   * <ul>
   *   <li>Given {@link DraftRepository} {@link DraftRepository#findByUser(User)} throw {@link
   *       IllegalArgumentException#IllegalArgumentException()}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#findDraft(User)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Product ProductDataServiceImpl.findDraft(User)"})
  public void testFindDraft_givenDraftRepositoryFindByUserThrowIllegalArgumentException() {
    // Arrange
    when(draftRepository.findByUser(Mockito.<User>any())).thenThrow(new IllegalArgumentException());

    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);

    // Act and Assert
    assertThrows(IllegalArgumentException.class, () -> productDataServiceImpl.findDraft(user));
    verify(draftRepository).findByUser(isA(User.class));
  }

  /**
   * Test {@link ProductDataServiceImpl#findDraft(User)}.
   *
   * <ul>
   *   <li>Given {@link User#User()} Id is one.
   *   <li>Then return ProductName is {@code user can't be null}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#findDraft(User)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Product ProductDataServiceImpl.findDraft(User)"})
  public void testFindDraft_givenUserIdIsOne_thenReturnProductNameIsUserCanTBeNull() {
    // Arrange
    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);

    Draft draft = new Draft();
    draft.setAvailability(Availability.COMING);
    draft.setCategories(new HashSet<>());
    draft.setId(1L);
    draft.setPrice(new BigDecimal("2.3"));
    draft.setProductName("user can't be null");
    draft.setStockCount(3);
    draft.setUser(user);
    draft.setVersion(1L);

    ArrayList<Draft> draftList = new ArrayList<>();
    draftList.add(draft);
    when(draftRepository.findByUser(Mockito.<User>any())).thenReturn(draftList);

    User user2 = new User();
    user2.setId(1L);
    user2.setPasswd("iloveyou");
    user2.setRole(Role.GUEST);
    user2.setUsername("janedoe");
    user2.setVersion(1L);

    // Act
    Product actualFindDraftResult = productDataServiceImpl.findDraft(user2);

    // Assert
    verify(draftRepository).findByUser(isA(User.class));
    assertEquals("user can't be null", actualFindDraftResult.getProductName());
    assertNull(actualFindDraftResult.getId());
    assertNull(actualFindDraftResult.getVersion());
    assertEquals(3, actualFindDraftResult.getStockCount().intValue());
    assertEquals(Availability.COMING, actualFindDraftResult.getAvailability());
    assertTrue(actualFindDraftResult.getCategories().isEmpty());
    assertEquals(new BigDecimal("2.3"), actualFindDraftResult.getPrice());
  }

  /**
   * Test {@link ProductDataServiceImpl#findDraft(User)}.
   *
   * <ul>
   *   <li>Then return ProductName is {@code draft_find_for_user: userId={}}.
   * </ul>
   *
   * <p>Method under test: {@link ProductDataServiceImpl#findDraft(User)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Product ProductDataServiceImpl.findDraft(User)"})
  public void testFindDraft_thenReturnProductNameIsDraftFindForUserUserId() {
    // Arrange
    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);

    Draft draft = new Draft();
    draft.setAvailability(Availability.COMING);
    draft.setCategories(new HashSet<>());
    draft.setId(1L);
    draft.setPrice(new BigDecimal("2.3"));
    draft.setProductName("user can't be null");
    draft.setStockCount(3);
    draft.setUser(user);
    draft.setVersion(1L);

    User user2 = new User();
    user2.setId(2L);
    user2.setPasswd("user can't be null");
    user2.setRole(Role.USER);
    user2.setUsername("user can't be null");
    user2.setVersion(0L);

    Draft draft2 = new Draft();
    draft2.setAvailability(Availability.AVAILABLE);
    draft2.setCategories(new HashSet<>());
    draft2.setId(2L);
    draft2.setPrice(new BigDecimal("2.3"));
    draft2.setProductName("draft_find_for_user: userId={}");
    draft2.setStockCount(1);
    draft2.setUser(user2);
    draft2.setVersion(0L);

    ArrayList<Draft> draftList = new ArrayList<>();
    draftList.add(draft2);
    draftList.add(draft);
    doNothing().when(draftRepository).delete(Mockito.<Draft>any());
    when(draftRepository.findByUser(Mockito.<User>any())).thenReturn(draftList);

    User user3 = new User();
    user3.setId(1L);
    user3.setPasswd("iloveyou");
    user3.setRole(Role.GUEST);
    user3.setUsername("janedoe");
    user3.setVersion(1L);

    // Act
    Product actualFindDraftResult = productDataServiceImpl.findDraft(user3);

    // Assert
    verify(draftRepository).findByUser(isA(User.class));
    verify(draftRepository).delete(isA(Draft.class));
    assertEquals("draft_find_for_user: userId={}", actualFindDraftResult.getProductName());
    assertNull(actualFindDraftResult.getId());
    assertNull(actualFindDraftResult.getVersion());
    assertEquals(1, actualFindDraftResult.getStockCount().intValue());
    assertEquals(Availability.AVAILABLE, actualFindDraftResult.getAvailability());
    assertTrue(actualFindDraftResult.getCategories().isEmpty());
    assertEquals(new BigDecimal("2.3"), actualFindDraftResult.getPrice());
  }
}
