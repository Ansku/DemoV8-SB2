package com.demo.application.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import com.demo.application.data.Availability;
import com.demo.application.data.Category;
import com.demo.application.data.Product;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import com.vaadin.server.Sizeable;
import com.vaadin.server.Sizeable.Unit;
import com.vaadin.shared.ui.window.WindowMode;
import com.vaadin.shared.ui.window.WindowRole;
import com.vaadin.shared.ui.window.WindowState;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.Component;
import com.vaadin.ui.FormLayout;
import com.vaadin.ui.TextField;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.function.Consumer;
import org.junit.Test;
import org.mockito.Mockito;

public class AddProductDialogDiffblueTest {
  /**
   * Test {@link AddProductDialog#AddProductDialog(Collection, Consumer)}.
   *
   * <ul>
   *   <li>Given {@link Category#Category()} Id is one.
   *   <li>When {@link ArrayList#ArrayList()} add {@link Category#Category()}.
   * </ul>
   *
   * <p>Method under test: {@link AddProductDialog#AddProductDialog(Collection, Consumer)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AddProductDialog.<init>(Collection, Consumer)"})
  public void testNewAddProductDialog_givenCategoryIdIsOne_whenArrayListAddCategory() {
    // Arrange
    Category category = new Category();
    category.setId(1L);
    category.setName("99.999%");
    category.setVersion(1L);

    ArrayList<Category> availableCategories = new ArrayList<>();
    availableCategories.add(category);

    // Act
    AddProductDialog actualAddProductDialog =
        new AddProductDialog(availableCategories, mock(Consumer.class));

    // Assert
    assertTrue(actualAddProductDialog.getContent() instanceof FormLayout);
    assertEquals("", actualAddProductDialog.getDescription());
    assertEquals("", actualAddProductDialog.getStyleName());
    assertEquals("", actualAddProductDialog.getAssistivePostfix());
    assertEquals("", actualAddProductDialog.getAssistivePrefix());
    assertEquals("Add Product", actualAddProductDialog.getCaption());
    assertEquals("Bottom of Dialog", actualAddProductDialog.getTabStopBottomAssistiveText());
    assertEquals("Top of dialog", actualAddProductDialog.getTabStopTopAssistiveText());
    assertEquals("v-window", actualAddProductDialog.getPrimaryStyleName());
    assertNull(actualAddProductDialog.getErrorHandler());
    assertNull(actualAddProductDialog.getComponentError());
    assertNull(actualAddProductDialog.getErrorMessage());
    assertNull(actualAddProductDialog.getIcon());
    assertNull(actualAddProductDialog.getParent());
    assertNull(actualAddProductDialog.getUI());
    assertNull(actualAddProductDialog.getData());
    assertNull(actualAddProductDialog.getDebugId());
    assertNull(actualAddProductDialog.getId());
    assertNull(actualAddProductDialog.getLocale());
    assertEquals(-1, actualAddProductDialog.getTabIndex());
    assertEquals(-1, actualAddProductDialog.getOrderPosition());
    assertEquals(-1, actualAddProductDialog.getPositionX());
    assertEquals(-1, actualAddProductDialog.getPositionY());
    assertEquals(-1.0f, actualAddProductDialog.getHeight(), 0.0f);
    assertEquals(0, actualAddProductDialog.getScrollLeft());
    assertEquals(0, actualAddProductDialog.getScrollTop());
    assertEquals(0, actualAddProductDialog.getAssistiveDescription().length);
    assertEquals(1, actualAddProductDialog.getComponentCount());
    assertEquals(1, actualAddProductDialog.getCloseShortcuts().size());
    assertEquals(500.0f, actualAddProductDialog.getWidth(), 0.0f);
    assertEquals(Unit.PIXELS, actualAddProductDialog.getHeightUnits());
    assertEquals(Unit.PIXELS, actualAddProductDialog.getWidthUnits());
    assertEquals(WindowMode.NORMAL, actualAddProductDialog.getWindowMode());
    assertEquals(WindowRole.DIALOG, actualAddProductDialog.getAssistiveRole());
    assertFalse(actualAddProductDialog.isAttached());
    assertFalse(actualAddProductDialog.isCaptionAsHtml());
    assertFalse(actualAddProductDialog.isConnectorEnabled());
    assertFalse(actualAddProductDialog.isResponsive());
    assertFalse(actualAddProductDialog.isResizable());
    assertFalse(actualAddProductDialog.isResizeLazy());
    assertFalse(actualAddProductDialog.isTabStopEnabled());
    assertTrue(actualAddProductDialog.isEnabled());
    assertTrue(actualAddProductDialog.isVisible());
    assertTrue(actualAddProductDialog.isClosable());
    assertTrue(actualAddProductDialog.isDraggable());
    assertTrue(actualAddProductDialog.isModal());
    assertTrue(actualAddProductDialog.getExtensions().isEmpty());
    Class<WindowState> expectedStateType = WindowState.class;
    assertEquals(expectedStateType, actualAddProductDialog.getStateType());
  }

  /**
   * Test {@link AddProductDialog#AddProductDialog(Collection, Consumer, Product)}.
   *
   * <ul>
   *   <li>Given {@link Category#Category()} Id is one.
   *   <li>When {@link ArrayList#ArrayList()} add {@link Category#Category()}.
   * </ul>
   *
   * <p>Method under test: {@link AddProductDialog#AddProductDialog(Collection, Consumer, Product)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AddProductDialog.<init>(Collection, Consumer, Product)"})
  public void testNewAddProductDialog_givenCategoryIdIsOne_whenArrayListAddCategory2() {
    // Arrange
    Category category = new Category();
    category.setId(1L);
    category.setName("99.999%");
    category.setVersion(1L);

    ArrayList<Category> availableCategories = new ArrayList<>();
    availableCategories.add(category);
    Consumer<Product> onSave = mock(Consumer.class);

    Product existingProduct = new Product();
    existingProduct.setAvailability(Availability.COMING);
    existingProduct.setCategories(new HashSet<>());
    existingProduct.setId(1L);
    existingProduct.setPrice(new BigDecimal("2.3"));
    existingProduct.setProductName("Product Name");
    existingProduct.setStockCount(3);
    existingProduct.setVersion(1L);

    // Act
    AddProductDialog actualAddProductDialog =
        new AddProductDialog(availableCategories, onSave, existingProduct);

    // Assert
    assertEquals("Edit Product", actualAddProductDialog.getCaption());
    Component content = actualAddProductDialog.getContent();
    assertTrue(content instanceof FormLayout);
    Iterator<Component> componentIterator = ((FormLayout) content).getComponentIterator();
    assertTrue(componentIterator.hasNext());
    Component nextResult = componentIterator.next();
    assertTrue(nextResult instanceof TextField);
    assertSame(content, nextResult.getParent());
    assertEquals("Product Name", ((TextField) nextResult).getValue());
    assertFalse(((TextField) nextResult).isEmpty());
    Component nextResult2 = componentIterator.next();
    assertTrue(nextResult2 instanceof TextField);
    assertSame(content, nextResult2.getParent());
    assertEquals("2.3", ((TextField) nextResult2).getValue());
    assertFalse(((TextField) nextResult2).isEmpty());
    Component nextResult3 = componentIterator.next();
    assertTrue(nextResult3 instanceof ComboBox);
    assertSame(content, nextResult3.getParent());
    Object value = ((ComboBox<Object>) nextResult3).getValue();
    assertTrue(value instanceof Availability);
    assertEquals(Availability.COMING, value);
    assertSame(actualAddProductDialog, content.getParent());
  }

  /**
   * Test {@link AddProductDialog#AddProductDialog(Collection, Consumer, Product)}.
   *
   * <ul>
   *   <li>Given {@link Category#Category()} Id is two.
   * </ul>
   *
   * <p>Method under test: {@link AddProductDialog#AddProductDialog(Collection, Consumer, Product)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AddProductDialog.<init>(Collection, Consumer, Product)"})
  public void testNewAddProductDialog_givenCategoryIdIsTwo() {
    // Arrange
    ArrayList<Category> availableCategories = new ArrayList<>();
    Consumer<Product> onSave = mock(Consumer.class);

    Category category = new Category();
    category.setId(1L);
    category.setName("99.999%");
    category.setVersion(1L);

    Category category2 = new Category();
    category2.setId(2L);
    category2.setName("Edit Product");
    category2.setVersion(200L);

    HashSet<Category> categories = new HashSet<>();
    categories.add(category2);
    categories.add(category);

    Product existingProduct = new Product();
    existingProduct.setAvailability(Availability.COMING);
    existingProduct.setCategories(categories);
    existingProduct.setId(1L);
    existingProduct.setPrice(new BigDecimal("2.3"));
    existingProduct.setProductName("Product Name");
    existingProduct.setStockCount(3);
    existingProduct.setVersion(1L);

    // Act
    AddProductDialog actualAddProductDialog =
        new AddProductDialog(availableCategories, onSave, existingProduct);

    // Assert
    assertEquals("Edit Product", actualAddProductDialog.getCaption());
    Component content = actualAddProductDialog.getContent();
    assertTrue(content instanceof FormLayout);
    Iterator<Component> componentIterator = ((FormLayout) content).getComponentIterator();
    assertTrue(componentIterator.hasNext());
    Component nextResult = componentIterator.next();
    assertTrue(nextResult instanceof TextField);
    assertSame(content, nextResult.getParent());
    assertEquals("Product Name", ((TextField) nextResult).getValue());
    assertFalse(((TextField) nextResult).isEmpty());
    Component nextResult2 = componentIterator.next();
    assertTrue(nextResult2 instanceof TextField);
    assertSame(content, nextResult2.getParent());
    assertEquals("2.3", ((TextField) nextResult2).getValue());
    assertFalse(((TextField) nextResult2).isEmpty());
    Component nextResult3 = componentIterator.next();
    assertTrue(nextResult3 instanceof ComboBox);
    assertSame(content, nextResult3.getParent());
    Object value = ((ComboBox<Object>) nextResult3).getValue();
    assertTrue(value instanceof Availability);
    assertEquals(Availability.COMING, value);
    assertSame(actualAddProductDialog, content.getParent());
  }

  /**
   * Test {@link AddProductDialog#AddProductDialog(Collection, Consumer)}.
   *
   * <ul>
   *   <li>Given {@link Category#Category()} Id is two.
   *   <li>When {@link ArrayList#ArrayList()} add {@link Category#Category()}.
   * </ul>
   *
   * <p>Method under test: {@link AddProductDialog#AddProductDialog(Collection, Consumer)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AddProductDialog.<init>(Collection, Consumer)"})
  public void testNewAddProductDialog_givenCategoryIdIsTwo_whenArrayListAddCategory() {
    // Arrange
    Category category = new Category();
    category.setId(1L);
    category.setName("99.999%");
    category.setVersion(1L);

    Category category2 = new Category();
    category2.setId(2L);
    category2.setName("Add Product");
    category2.setVersion(200L);

    ArrayList<Category> availableCategories = new ArrayList<>();
    availableCategories.add(category2);
    availableCategories.add(category);

    // Act
    AddProductDialog actualAddProductDialog =
        new AddProductDialog(availableCategories, mock(Consumer.class));

    // Assert
    assertTrue(actualAddProductDialog.getContent() instanceof FormLayout);
    assertEquals("", actualAddProductDialog.getDescription());
    assertEquals("", actualAddProductDialog.getStyleName());
    assertEquals("", actualAddProductDialog.getAssistivePostfix());
    assertEquals("", actualAddProductDialog.getAssistivePrefix());
    assertEquals("Add Product", actualAddProductDialog.getCaption());
    assertEquals("Bottom of Dialog", actualAddProductDialog.getTabStopBottomAssistiveText());
    assertEquals("Top of dialog", actualAddProductDialog.getTabStopTopAssistiveText());
    assertEquals("v-window", actualAddProductDialog.getPrimaryStyleName());
    assertNull(actualAddProductDialog.getErrorHandler());
    assertNull(actualAddProductDialog.getComponentError());
    assertNull(actualAddProductDialog.getErrorMessage());
    assertNull(actualAddProductDialog.getIcon());
    assertNull(actualAddProductDialog.getParent());
    assertNull(actualAddProductDialog.getUI());
    assertNull(actualAddProductDialog.getData());
    assertNull(actualAddProductDialog.getDebugId());
    assertNull(actualAddProductDialog.getId());
    assertNull(actualAddProductDialog.getLocale());
    assertEquals(-1, actualAddProductDialog.getTabIndex());
    assertEquals(-1, actualAddProductDialog.getOrderPosition());
    assertEquals(-1, actualAddProductDialog.getPositionX());
    assertEquals(-1, actualAddProductDialog.getPositionY());
    assertEquals(-1.0f, actualAddProductDialog.getHeight(), 0.0f);
    assertEquals(0, actualAddProductDialog.getScrollLeft());
    assertEquals(0, actualAddProductDialog.getScrollTop());
    assertEquals(0, actualAddProductDialog.getAssistiveDescription().length);
    assertEquals(1, actualAddProductDialog.getComponentCount());
    assertEquals(1, actualAddProductDialog.getCloseShortcuts().size());
    assertEquals(500.0f, actualAddProductDialog.getWidth(), 0.0f);
    assertEquals(Unit.PIXELS, actualAddProductDialog.getHeightUnits());
    assertEquals(Unit.PIXELS, actualAddProductDialog.getWidthUnits());
    assertEquals(WindowMode.NORMAL, actualAddProductDialog.getWindowMode());
    assertEquals(WindowRole.DIALOG, actualAddProductDialog.getAssistiveRole());
    assertFalse(actualAddProductDialog.isAttached());
    assertFalse(actualAddProductDialog.isCaptionAsHtml());
    assertFalse(actualAddProductDialog.isConnectorEnabled());
    assertFalse(actualAddProductDialog.isResponsive());
    assertFalse(actualAddProductDialog.isResizable());
    assertFalse(actualAddProductDialog.isResizeLazy());
    assertFalse(actualAddProductDialog.isTabStopEnabled());
    assertTrue(actualAddProductDialog.isEnabled());
    assertTrue(actualAddProductDialog.isVisible());
    assertTrue(actualAddProductDialog.isClosable());
    assertTrue(actualAddProductDialog.isDraggable());
    assertTrue(actualAddProductDialog.isModal());
    assertTrue(actualAddProductDialog.getExtensions().isEmpty());
    Class<WindowState> expectedStateType = WindowState.class;
    assertEquals(expectedStateType, actualAddProductDialog.getStateType());
  }

  /**
   * Test {@link AddProductDialog#AddProductDialog(Collection, Consumer, Product)}.
   *
   * <ul>
   *   <li>Given {@link Category#Category()} Id is two.
   *   <li>When {@link ArrayList#ArrayList()} add {@link Category#Category()}.
   * </ul>
   *
   * <p>Method under test: {@link AddProductDialog#AddProductDialog(Collection, Consumer, Product)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AddProductDialog.<init>(Collection, Consumer, Product)"})
  public void testNewAddProductDialog_givenCategoryIdIsTwo_whenArrayListAddCategory2() {
    // Arrange
    Category category = new Category();
    category.setId(1L);
    category.setName("99.999%");
    category.setVersion(1L);

    Category category2 = new Category();
    category2.setId(2L);
    category2.setName("Edit Product");
    category2.setVersion(200L);

    ArrayList<Category> availableCategories = new ArrayList<>();
    availableCategories.add(category2);
    availableCategories.add(category);
    Consumer<Product> onSave = mock(Consumer.class);

    Product existingProduct = new Product();
    existingProduct.setAvailability(Availability.COMING);
    existingProduct.setCategories(new HashSet<>());
    existingProduct.setId(1L);
    existingProduct.setPrice(new BigDecimal("2.3"));
    existingProduct.setProductName("Product Name");
    existingProduct.setStockCount(3);
    existingProduct.setVersion(1L);

    // Act
    AddProductDialog actualAddProductDialog =
        new AddProductDialog(availableCategories, onSave, existingProduct);

    // Assert
    assertEquals("Edit Product", actualAddProductDialog.getCaption());
    Component content = actualAddProductDialog.getContent();
    assertTrue(content instanceof FormLayout);
    Iterator<Component> componentIterator = ((FormLayout) content).getComponentIterator();
    assertTrue(componentIterator.hasNext());
    Component nextResult = componentIterator.next();
    assertTrue(nextResult instanceof TextField);
    assertSame(content, nextResult.getParent());
    assertEquals("Product Name", ((TextField) nextResult).getValue());
    assertFalse(((TextField) nextResult).isEmpty());
    Component nextResult2 = componentIterator.next();
    assertTrue(nextResult2 instanceof TextField);
    assertSame(content, nextResult2.getParent());
    assertEquals("2.3", ((TextField) nextResult2).getValue());
    assertFalse(((TextField) nextResult2).isEmpty());
    Component nextResult3 = componentIterator.next();
    assertTrue(nextResult3 instanceof ComboBox);
    assertSame(content, nextResult3.getParent());
    Object value = ((ComboBox<Object>) nextResult3).getValue();
    assertTrue(value instanceof Availability);
    assertEquals(Availability.COMING, value);
    assertSame(actualAddProductDialog, content.getParent());
  }

  /**
   * Test {@link AddProductDialog#AddProductDialog(Collection, Consumer, Product)}.
   *
   * <ul>
   *   <li>Given {@link HashSet#HashSet()} add {@link Category#Category()}.
   * </ul>
   *
   * <p>Method under test: {@link AddProductDialog#AddProductDialog(Collection, Consumer, Product)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AddProductDialog.<init>(Collection, Consumer, Product)"})
  public void testNewAddProductDialog_givenHashSetAddCategory() {
    // Arrange
    ArrayList<Category> availableCategories = new ArrayList<>();
    Consumer<Product> onSave = mock(Consumer.class);

    Category category = new Category();
    category.setId(1L);
    category.setName("99.999%");
    category.setVersion(1L);

    HashSet<Category> categories = new HashSet<>();
    categories.add(category);

    Product existingProduct = new Product();
    existingProduct.setAvailability(Availability.COMING);
    existingProduct.setCategories(categories);
    existingProduct.setId(1L);
    existingProduct.setPrice(new BigDecimal("2.3"));
    existingProduct.setProductName("Product Name");
    existingProduct.setStockCount(3);
    existingProduct.setVersion(1L);

    // Act
    AddProductDialog actualAddProductDialog =
        new AddProductDialog(availableCategories, onSave, existingProduct);

    // Assert
    assertEquals("Edit Product", actualAddProductDialog.getCaption());
    Component content = actualAddProductDialog.getContent();
    assertTrue(content instanceof FormLayout);
    Iterator<Component> componentIterator = ((FormLayout) content).getComponentIterator();
    assertTrue(componentIterator.hasNext());
    Component nextResult = componentIterator.next();
    assertTrue(nextResult instanceof TextField);
    assertSame(content, nextResult.getParent());
    assertEquals("Product Name", ((TextField) nextResult).getValue());
    assertFalse(((TextField) nextResult).isEmpty());
    Component nextResult2 = componentIterator.next();
    assertTrue(nextResult2 instanceof TextField);
    assertSame(content, nextResult2.getParent());
    assertEquals("2.3", ((TextField) nextResult2).getValue());
    assertFalse(((TextField) nextResult2).isEmpty());
    Component nextResult3 = componentIterator.next();
    assertTrue(nextResult3 instanceof ComboBox);
    assertSame(content, nextResult3.getParent());
    Object value = ((ComboBox<Object>) nextResult3).getValue();
    assertTrue(value instanceof Availability);
    assertEquals(Availability.COMING, value);
    assertSame(actualAddProductDialog, content.getParent());
  }

  /**
   * Test {@link AddProductDialog#AddProductDialog(Collection, Consumer, Product)}.
   *
   * <ul>
   *   <li>Given {@code null}.
   *   <li>When {@link Product#Product()} Availability is {@code null}.
   * </ul>
   *
   * <p>Method under test: {@link AddProductDialog#AddProductDialog(Collection, Consumer, Product)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AddProductDialog.<init>(Collection, Consumer, Product)"})
  public void testNewAddProductDialog_givenNull_whenProductAvailabilityIsNull() {
    // Arrange
    ArrayList<Category> availableCategories = new ArrayList<>();
    Consumer<Product> onSave = mock(Consumer.class);

    Product existingProduct = new Product();
    existingProduct.setAvailability(null);
    existingProduct.setCategories(new HashSet<>());
    existingProduct.setId(1L);
    existingProduct.setPrice(new BigDecimal("2.3"));
    existingProduct.setProductName("Product Name");
    existingProduct.setStockCount(3);
    existingProduct.setVersion(1L);

    // Act
    AddProductDialog actualAddProductDialog =
        new AddProductDialog(availableCategories, onSave, existingProduct);

    // Assert
    assertEquals("Edit Product", actualAddProductDialog.getCaption());
    Component content = actualAddProductDialog.getContent();
    assertTrue(content instanceof FormLayout);
    Iterator<Component> componentIterator = ((FormLayout) content).getComponentIterator();
    assertTrue(componentIterator.hasNext());
    Component nextResult = componentIterator.next();
    assertTrue(nextResult instanceof TextField);
    assertSame(content, nextResult.getParent());
    assertEquals("Product Name", ((TextField) nextResult).getValue());
    assertFalse(((TextField) nextResult).isEmpty());
    Component nextResult2 = componentIterator.next();
    assertTrue(nextResult2 instanceof TextField);
    assertSame(content, nextResult2.getParent());
    assertEquals("2.3", ((TextField) nextResult2).getValue());
    assertFalse(((TextField) nextResult2).isEmpty());
    Component nextResult3 = componentIterator.next();
    assertTrue(nextResult3 instanceof ComboBox);
    assertSame(content, nextResult3.getParent());
    Object value = ((ComboBox<Object>) nextResult3).getValue();
    assertTrue(value instanceof Availability);
    assertEquals(Availability.COMING, value);
    assertSame(actualAddProductDialog, content.getParent());
  }

  /**
   * Test {@link AddProductDialog#AddProductDialog(Collection, Consumer, Product)}.
   *
   * <ul>
   *   <li>Given {@code null}.
   *   <li>When {@link Product#Product()} StockCount is {@code null}.
   * </ul>
   *
   * <p>Method under test: {@link AddProductDialog#AddProductDialog(Collection, Consumer, Product)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AddProductDialog.<init>(Collection, Consumer, Product)"})
  public void testNewAddProductDialog_givenNull_whenProductStockCountIsNull() {
    // Arrange
    ArrayList<Category> availableCategories = new ArrayList<>();
    Consumer<Product> onSave = mock(Consumer.class);

    Product existingProduct = new Product();
    existingProduct.setAvailability(Availability.COMING);
    existingProduct.setCategories(new HashSet<>());
    existingProduct.setId(1L);
    existingProduct.setPrice(new BigDecimal("2.3"));
    existingProduct.setProductName("Product Name");
    existingProduct.setStockCount(null);
    existingProduct.setVersion(1L);

    // Act
    AddProductDialog actualAddProductDialog =
        new AddProductDialog(availableCategories, onSave, existingProduct);

    // Assert
    assertEquals("Edit Product", actualAddProductDialog.getCaption());
    Component content = actualAddProductDialog.getContent();
    assertTrue(content instanceof FormLayout);
    Iterator<Component> componentIterator = ((FormLayout) content).getComponentIterator();
    assertTrue(componentIterator.hasNext());
    Component nextResult = componentIterator.next();
    assertTrue(nextResult instanceof TextField);
    assertSame(content, nextResult.getParent());
    assertEquals("Product Name", ((TextField) nextResult).getValue());
    assertFalse(((TextField) nextResult).isEmpty());
    Component nextResult2 = componentIterator.next();
    assertTrue(nextResult2 instanceof TextField);
    assertSame(content, nextResult2.getParent());
    assertEquals("2.3", ((TextField) nextResult2).getValue());
    assertFalse(((TextField) nextResult2).isEmpty());
    Component nextResult3 = componentIterator.next();
    assertTrue(nextResult3 instanceof ComboBox);
    assertSame(content, nextResult3.getParent());
    Object value = ((ComboBox<Object>) nextResult3).getValue();
    assertTrue(value instanceof Availability);
    assertEquals(Availability.COMING, value);
    assertSame(actualAddProductDialog, content.getParent());
  }

  /**
   * Test {@link AddProductDialog#AddProductDialog(Collection, Consumer, Product)}.
   *
   * <ul>
   *   <li>Then return Content ComponentIterator next Value is {@code 0}.
   * </ul>
   *
   * <p>Method under test: {@link AddProductDialog#AddProductDialog(Collection, Consumer, Product)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AddProductDialog.<init>(Collection, Consumer, Product)"})
  public void testNewAddProductDialog_thenReturnContentComponentIteratorNextValueIs0() {
    // Arrange
    ArrayList<Category> availableCategories = new ArrayList<>();
    Consumer<Product> onSave = mock(Consumer.class);

    Product existingProduct = new Product();
    existingProduct.setAvailability(Availability.COMING);
    existingProduct.setCategories(new HashSet<>());
    existingProduct.setId(1L);
    existingProduct.setPrice(null);
    existingProduct.setProductName("Product Name");
    existingProduct.setStockCount(3);
    existingProduct.setVersion(1L);

    // Act
    AddProductDialog actualAddProductDialog =
        new AddProductDialog(availableCategories, onSave, existingProduct);

    // Assert
    assertEquals("Edit Product", actualAddProductDialog.getCaption());
    Component content = actualAddProductDialog.getContent();
    assertTrue(content instanceof FormLayout);
    Iterator<Component> componentIterator = ((FormLayout) content).getComponentIterator();
    assertTrue(componentIterator.hasNext());
    Component nextResult = componentIterator.next();
    assertTrue(nextResult instanceof TextField);
    assertSame(content, nextResult.getParent());
    assertEquals("Product Name", ((TextField) nextResult).getValue());
    assertFalse(((TextField) nextResult).isEmpty());
    Component nextResult2 = componentIterator.next();
    assertTrue(nextResult2 instanceof TextField);
    assertSame(content, nextResult2.getParent());
    assertEquals("0", ((TextField) nextResult2).getValue());
    assertFalse(((TextField) nextResult2).isEmpty());
    Component nextResult3 = componentIterator.next();
    assertTrue(nextResult3 instanceof ComboBox);
    assertSame(content, nextResult3.getParent());
    Object value = ((ComboBox<Object>) nextResult3).getValue();
    assertTrue(value instanceof Availability);
    assertEquals(Availability.COMING, value);
    assertSame(actualAddProductDialog, content.getParent());
  }

  /**
   * Test {@link AddProductDialog#AddProductDialog(Collection, Consumer, Product)}.
   *
   * <ul>
   *   <li>Then return Content ComponentIterator next Value is {@code 2.3}.
   * </ul>
   *
   * <p>Method under test: {@link AddProductDialog#AddProductDialog(Collection, Consumer, Product)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AddProductDialog.<init>(Collection, Consumer, Product)"})
  public void testNewAddProductDialog_thenReturnContentComponentIteratorNextValueIs23() {
    // Arrange
    ArrayList<Category> availableCategories = new ArrayList<>();
    Consumer<Product> onSave = mock(Consumer.class);

    Product existingProduct = new Product();
    existingProduct.setAvailability(Availability.COMING);
    existingProduct.setCategories(new HashSet<>());
    existingProduct.setId(1L);
    existingProduct.setPrice(new BigDecimal("2.3"));
    existingProduct.setProductName("Product Name");
    existingProduct.setStockCount(3);
    existingProduct.setVersion(1L);

    // Act
    AddProductDialog actualAddProductDialog =
        new AddProductDialog(availableCategories, onSave, existingProduct);

    // Assert
    assertEquals("Edit Product", actualAddProductDialog.getCaption());
    Component content = actualAddProductDialog.getContent();
    assertTrue(content instanceof FormLayout);
    Iterator<Component> componentIterator = ((FormLayout) content).getComponentIterator();
    assertTrue(componentIterator.hasNext());
    Component nextResult = componentIterator.next();
    assertTrue(nextResult instanceof TextField);
    assertSame(content, nextResult.getParent());
    assertEquals("Product Name", ((TextField) nextResult).getValue());
    assertFalse(((TextField) nextResult).isEmpty());
    Component nextResult2 = componentIterator.next();
    assertTrue(nextResult2 instanceof TextField);
    assertSame(content, nextResult2.getParent());
    assertEquals("2.3", ((TextField) nextResult2).getValue());
    assertFalse(((TextField) nextResult2).isEmpty());
    Component nextResult3 = componentIterator.next();
    assertTrue(nextResult3 instanceof ComboBox);
    assertSame(content, nextResult3.getParent());
    Object value = ((ComboBox<Object>) nextResult3).getValue();
    assertTrue(value instanceof Availability);
    assertEquals(Availability.COMING, value);
    assertSame(actualAddProductDialog, content.getParent());
  }

  /**
   * Test {@link AddProductDialog#AddProductDialog(Collection, Consumer)}.
   *
   * <ul>
   *   <li>When {@link ArrayList#ArrayList()}.
   * </ul>
   *
   * <p>Method under test: {@link AddProductDialog#AddProductDialog(Collection, Consumer)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AddProductDialog.<init>(Collection, Consumer)"})
  public void testNewAddProductDialog_whenArrayList() {
    // Arrange and Act
    AddProductDialog actualAddProductDialog =
        new AddProductDialog(new ArrayList<>(), mock(Consumer.class));

    // Assert
    assertTrue(actualAddProductDialog.getContent() instanceof FormLayout);
    assertEquals("", actualAddProductDialog.getDescription());
    assertEquals("", actualAddProductDialog.getStyleName());
    assertEquals("", actualAddProductDialog.getAssistivePostfix());
    assertEquals("", actualAddProductDialog.getAssistivePrefix());
    assertEquals("Add Product", actualAddProductDialog.getCaption());
    assertEquals("Bottom of Dialog", actualAddProductDialog.getTabStopBottomAssistiveText());
    assertEquals("Top of dialog", actualAddProductDialog.getTabStopTopAssistiveText());
    assertEquals("v-window", actualAddProductDialog.getPrimaryStyleName());
    assertNull(actualAddProductDialog.getErrorHandler());
    assertNull(actualAddProductDialog.getComponentError());
    assertNull(actualAddProductDialog.getErrorMessage());
    assertNull(actualAddProductDialog.getIcon());
    assertNull(actualAddProductDialog.getParent());
    assertNull(actualAddProductDialog.getUI());
    assertNull(actualAddProductDialog.getData());
    assertNull(actualAddProductDialog.getDebugId());
    assertNull(actualAddProductDialog.getId());
    assertNull(actualAddProductDialog.getLocale());
    assertEquals(-1, actualAddProductDialog.getTabIndex());
    assertEquals(-1, actualAddProductDialog.getOrderPosition());
    assertEquals(-1, actualAddProductDialog.getPositionX());
    assertEquals(-1, actualAddProductDialog.getPositionY());
    assertEquals(-1.0f, actualAddProductDialog.getHeight(), 0.0f);
    assertEquals(0, actualAddProductDialog.getScrollLeft());
    assertEquals(0, actualAddProductDialog.getScrollTop());
    assertEquals(0, actualAddProductDialog.getAssistiveDescription().length);
    assertEquals(1, actualAddProductDialog.getComponentCount());
    assertEquals(1, actualAddProductDialog.getCloseShortcuts().size());
    assertEquals(500.0f, actualAddProductDialog.getWidth(), 0.0f);
    assertEquals(Unit.PIXELS, actualAddProductDialog.getHeightUnits());
    assertEquals(Unit.PIXELS, actualAddProductDialog.getWidthUnits());
    assertEquals(WindowMode.NORMAL, actualAddProductDialog.getWindowMode());
    assertEquals(WindowRole.DIALOG, actualAddProductDialog.getAssistiveRole());
    assertFalse(actualAddProductDialog.isAttached());
    assertFalse(actualAddProductDialog.isCaptionAsHtml());
    assertFalse(actualAddProductDialog.isConnectorEnabled());
    assertFalse(actualAddProductDialog.isResponsive());
    assertFalse(actualAddProductDialog.isResizable());
    assertFalse(actualAddProductDialog.isResizeLazy());
    assertFalse(actualAddProductDialog.isTabStopEnabled());
    assertTrue(actualAddProductDialog.isEnabled());
    assertTrue(actualAddProductDialog.isVisible());
    assertTrue(actualAddProductDialog.isClosable());
    assertTrue(actualAddProductDialog.isDraggable());
    assertTrue(actualAddProductDialog.isModal());
    assertTrue(actualAddProductDialog.getExtensions().isEmpty());
    Class<WindowState> expectedStateType = WindowState.class;
    assertEquals(expectedStateType, actualAddProductDialog.getStateType());
  }

  /**
   * Test {@link AddProductDialog#AddProductDialog(Collection, Consumer, Product)}.
   *
   * <ul>
   *   <li>When {@code null}.
   *   <li>Then return Caption is {@code Add Product}.
   * </ul>
   *
   * <p>Method under test: {@link AddProductDialog#AddProductDialog(Collection, Consumer, Product)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AddProductDialog.<init>(Collection, Consumer, Product)"})
  public void testNewAddProductDialog_whenNull_thenReturnCaptionIsAddProduct() {
    // Arrange and Act
    AddProductDialog actualAddProductDialog =
        new AddProductDialog(new ArrayList<>(), mock(Consumer.class), null);

    // Assert
    assertEquals("Add Product", actualAddProductDialog.getCaption());
    Component content = actualAddProductDialog.getContent();
    assertTrue(content instanceof FormLayout);
    Iterator<Component> componentIterator = ((FormLayout) content).getComponentIterator();
    assertTrue(componentIterator.hasNext());
    assertTrue(componentIterator.next() instanceof TextField);
    assertTrue(componentIterator.next() instanceof TextField);
    assertTrue(componentIterator.next() instanceof ComboBox);
    assertSame(actualAddProductDialog, content.getParent());
  }

  /**
   * Test {@link AddProductDialog#detach()}.
   *
   * <ul>
   *   <li>Then throw {@link NumberFormatException}.
   * </ul>
   *
   * <p>Method under test: {@link AddProductDialog#detach()}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AddProductDialog.detach()"})
  public void testDetach_thenThrowNumberFormatException() {
    // Arrange
    Consumer<Product> draftSaveCallback = mock(Consumer.class);
    doThrow(new NumberFormatException()).when(draftSaveCallback).accept(Mockito.<Product>any());

    Product existingProduct = new Product();
    existingProduct.setAvailability(Availability.COMING);
    existingProduct.setCategories(new HashSet<>());
    existingProduct.setId(1L);
    existingProduct.setPrice(new BigDecimal("2.3"));
    existingProduct.setProductName("Product Name");
    existingProduct.setStockCount(3);
    existingProduct.setVersion(1L);

    AddProductDialog addProductDialog =
        new AddProductDialog(new ArrayList<>(), mock(Consumer.class), existingProduct);
    addProductDialog.setDraftSaveCallback(draftSaveCallback);

    // Act and Assert
    assertThrows(NumberFormatException.class, () -> addProductDialog.detach());
    verify(draftSaveCallback).accept(isA(Product.class));
  }
}
