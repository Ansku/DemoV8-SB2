package com.demo.application.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.demo.application.repository.CategoryRepository;
import com.demo.application.repository.DraftRepository;
import com.demo.application.repository.ProductRepository;
import com.demo.application.repository.UserRepository;
import com.demo.application.service.AppDataCache;
import com.demo.application.service.MessageService;
import com.demo.application.service.ProductDataService;
import com.demo.application.service.UserService;
import com.demo.application.service.impl.ProductDataServiceImpl;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import com.vaadin.server.Sizeable;
import com.vaadin.server.Sizeable.Unit;
import com.vaadin.shared.ui.orderedlayout.VerticalLayoutState;
import com.vaadin.ui.AbstractOrderedLayout;
import org.junit.Test;
import org.junit.experimental.categories.Category;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@ContextConfiguration(classes = {CategoryView.class, AppDataCache.class})
@RunWith(SpringJUnit4ClassRunner.class)
public class CategoryViewDiffblueTest {
  @Autowired private AppDataCache appDataCache;

  @Autowired private CategoryView categoryView;

  @MockBean private MessageService messageService;

  @MockBean private ProductDataService productDataService;

  @MockBean private UserService userService;

  /**
   * Test {@link CategoryView#CategoryView(AppDataCache)}.
   *
   * <ul>
   *   <li>Then calls {@link AppDataCache#getProductDataService()}.
   * </ul>
   *
   * <p>Method under test: {@link CategoryView#CategoryView(AppDataCache)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void CategoryView.<init>(AppDataCache)"})
  public void testNewCategoryView_thenCallsGetProductDataService() {
    // Arrange
    AppDataCache appDataCache = mock(AppDataCache.class);
    ProductDataServiceImpl productDataServiceImpl =
        new ProductDataServiceImpl(
            mock(ProductRepository.class),
            mock(CategoryRepository.class),
            mock(DraftRepository.class),
            mock(UserRepository.class));
    when(appDataCache.getProductDataService()).thenReturn(productDataServiceImpl);

    // Act
    CategoryView actualCategoryView = new CategoryView(appDataCache);

    // Assert
    verify(appDataCache).getProductDataService();
    assertEquals("", actualCategoryView.getDescription());
    assertEquals("", actualCategoryView.getStyleName());
    assertEquals("v-verticallayout", actualCategoryView.getPrimaryStyleName());
    assertNull(actualCategoryView.getErrorHandler());
    assertNull(actualCategoryView.getComponentError());
    assertNull(actualCategoryView.getErrorMessage());
    assertNull(actualCategoryView.getIcon());
    assertNull(actualCategoryView.getParent());
    assertNull(actualCategoryView.getUI());
    assertNull(actualCategoryView.getData());
    assertNull(actualCategoryView.getCaption());
    assertNull(actualCategoryView.getDebugId());
    assertNull(actualCategoryView.getId());
    assertNull(actualCategoryView.getLocale());
    assertEquals(-1.0f, actualCategoryView.getHeight(), 0.0f);
    assertEquals(0, actualCategoryView.getComponentCount());
    assertEquals(100.0f, actualCategoryView.getWidth(), 0.0f);
    assertEquals(Unit.PERCENTAGE, actualCategoryView.getWidthUnits());
    assertEquals(Unit.PIXELS, actualCategoryView.getHeightUnits());
    assertFalse(actualCategoryView.isAttached());
    assertFalse(actualCategoryView.isCaptionAsHtml());
    assertFalse(actualCategoryView.isConnectorEnabled());
    assertFalse(actualCategoryView.isResponsive());
    assertFalse(actualCategoryView.getComponentIterator().hasNext());
    assertTrue(actualCategoryView.isEnabled());
    assertTrue(actualCategoryView.isVisible());
    assertTrue(actualCategoryView.isSpacing());
    assertTrue(actualCategoryView.getExtensions().isEmpty());
    Class<VerticalLayoutState> expectedStateType = VerticalLayoutState.class;
    assertEquals(expectedStateType, actualCategoryView.getStateType());
    assertSame(
        AbstractOrderedLayout.ALIGNMENT_DEFAULT, actualCategoryView.getDefaultComponentAlignment());
  }

  /**
   * Test {@link CategoryView#CategoryView(AppDataCache)}.
   *
   * <ul>
   *   <li>When {@link AppDataCache}.
   * </ul>
   *
   * <p>Method under test: {@link CategoryView#CategoryView(AppDataCache)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void CategoryView.<init>(AppDataCache)"})
  public void testNewCategoryView_whenAppDataCache() {
    // Arrange and Act
    CategoryView actualCategoryView = new CategoryView(appDataCache);

    // Assert
    assertEquals("", actualCategoryView.getDescription());
    assertEquals("", actualCategoryView.getStyleName());
    assertEquals("v-verticallayout", actualCategoryView.getPrimaryStyleName());
    assertNull(actualCategoryView.getErrorHandler());
    assertNull(actualCategoryView.getComponentError());
    assertNull(actualCategoryView.getErrorMessage());
    assertNull(actualCategoryView.getIcon());
    assertNull(actualCategoryView.getParent());
    assertNull(actualCategoryView.getUI());
    assertNull(actualCategoryView.getData());
    assertNull(actualCategoryView.getCaption());
    assertNull(actualCategoryView.getDebugId());
    assertNull(actualCategoryView.getId());
    assertNull(actualCategoryView.getLocale());
    assertEquals(-1.0f, actualCategoryView.getHeight(), 0.0f);
    assertEquals(0, actualCategoryView.getComponentCount());
    assertEquals(100.0f, actualCategoryView.getWidth(), 0.0f);
    assertEquals(Unit.PERCENTAGE, actualCategoryView.getWidthUnits());
    assertEquals(Unit.PIXELS, actualCategoryView.getHeightUnits());
    assertFalse(actualCategoryView.isAttached());
    assertFalse(actualCategoryView.isCaptionAsHtml());
    assertFalse(actualCategoryView.isConnectorEnabled());
    assertFalse(actualCategoryView.isResponsive());
    assertFalse(actualCategoryView.getComponentIterator().hasNext());
    assertTrue(actualCategoryView.isEnabled());
    assertTrue(actualCategoryView.isVisible());
    assertTrue(actualCategoryView.isSpacing());
    assertTrue(actualCategoryView.getExtensions().isEmpty());
    Class<VerticalLayoutState> expectedStateType = VerticalLayoutState.class;
    assertEquals(expectedStateType, actualCategoryView.getStateType());
    assertSame(
        AbstractOrderedLayout.ALIGNMENT_DEFAULT, actualCategoryView.getDefaultComponentAlignment());
  }
}
