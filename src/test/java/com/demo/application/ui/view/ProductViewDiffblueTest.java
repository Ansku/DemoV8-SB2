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
import com.demo.application.repository.MessageRepository;
import com.demo.application.repository.ProductRepository;
import com.demo.application.repository.UserRepository;
import com.demo.application.service.AppDataCache;
import com.demo.application.service.MessageService;
import com.demo.application.service.ProductDataService;
import com.demo.application.service.UserService;
import com.demo.application.service.impl.MessageServiceImpl;
import com.demo.application.service.impl.ProductDataServiceImpl;
import com.demo.application.service.impl.UserServiceImpl;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import com.vaadin.server.Sizeable;
import com.vaadin.server.Sizeable.Unit;
import com.vaadin.shared.ui.orderedlayout.VerticalLayoutState;
import com.vaadin.ui.AbstractOrderedLayout;
import com.vaadin.ui.Component;
import org.junit.Test;
import org.junit.experimental.categories.Category;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@ContextConfiguration(classes = {ProductView.class, AppDataCache.class})
@RunWith(SpringJUnit4ClassRunner.class)
public class ProductViewDiffblueTest {
  @Autowired private AppDataCache appDataCache;

  @MockBean private MessageService messageService;

  @MockBean private ProductDataService productDataService;

  @Autowired private ProductView productView;

  @MockBean private UserService userService;

  /**
   * Test {@link ProductView#ProductView(AppDataCache)}.
   *
   * <ul>
   *   <li>Then calls {@link AppDataCache#getProductDataService()}.
   * </ul>
   *
   * <p>Method under test: {@link ProductView#ProductView(AppDataCache)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void ProductView.<init>(AppDataCache)"})
  public void testNewProductView_thenCallsGetProductDataService() {
    // Arrange
    AppDataCache appDataCache = mock(AppDataCache.class);
    ProductDataServiceImpl productDataServiceImpl =
        new ProductDataServiceImpl(
            mock(ProductRepository.class),
            mock(CategoryRepository.class),
            mock(DraftRepository.class),
            mock(UserRepository.class));
    when(appDataCache.getProductDataService()).thenReturn(productDataServiceImpl);
    UserRepository userRepository = mock(UserRepository.class);
    UserServiceImpl userServiceImpl =
        new UserServiceImpl(
            userRepository, Argon2PasswordEncoder.defaultsForSpringSecurity_v5_2(), "Backend Mode");
    when(appDataCache.getUserService()).thenReturn(userServiceImpl);

    // Act
    ProductView actualProductView = new ProductView(appDataCache);

    // Assert
    verify(appDataCache).getProductDataService();
    verify(appDataCache).getUserService();
    assertEquals("", actualProductView.getDescription());
    assertEquals("", actualProductView.getStyleName());
    assertEquals("v-verticallayout", actualProductView.getPrimaryStyleName());
    assertNull(actualProductView.getErrorHandler());
    assertNull(actualProductView.getComponentError());
    assertNull(actualProductView.getErrorMessage());
    assertNull(actualProductView.getIcon());
    assertNull(actualProductView.getParent());
    assertNull(actualProductView.getUI());
    assertNull(actualProductView.getData());
    assertNull(actualProductView.getCaption());
    assertNull(actualProductView.getDebugId());
    assertNull(actualProductView.getId());
    assertNull(actualProductView.getLocale());
    assertEquals(-1.0f, actualProductView.getHeight(), 0.0f);
    assertEquals(0, actualProductView.getComponentCount());
    assertEquals(100.0f, actualProductView.getWidth(), 0.0f);
    assertEquals(Unit.PERCENTAGE, actualProductView.getWidthUnits());
    assertEquals(Unit.PIXELS, actualProductView.getHeightUnits());
    assertFalse(actualProductView.isAttached());
    assertFalse(actualProductView.isCaptionAsHtml());
    assertFalse(actualProductView.isConnectorEnabled());
    assertFalse(actualProductView.isResponsive());
    assertFalse(actualProductView.getComponentIterator().hasNext());
    assertTrue(actualProductView.isEnabled());
    assertTrue(actualProductView.isVisible());
    assertTrue(actualProductView.isSpacing());
    assertTrue(actualProductView.getExtensions().isEmpty());
    Class<VerticalLayoutState> expectedStateType = VerticalLayoutState.class;
    assertEquals(expectedStateType, actualProductView.getStateType());
    assertSame(
        AbstractOrderedLayout.ALIGNMENT_DEFAULT, actualProductView.getDefaultComponentAlignment());
  }

  /**
   * Test {@link ProductView#ProductView(AppDataCache)}.
   *
   * <ul>
   *   <li>When {@link AppDataCache}.
   * </ul>
   *
   * <p>Method under test: {@link ProductView#ProductView(AppDataCache)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void ProductView.<init>(AppDataCache)"})
  public void testNewProductView_whenAppDataCache() {
    // Arrange and Act
    ProductView actualProductView = new ProductView(appDataCache);

    // Assert
    assertEquals("", actualProductView.getDescription());
    assertEquals("", actualProductView.getStyleName());
    assertEquals("v-verticallayout", actualProductView.getPrimaryStyleName());
    assertNull(actualProductView.getErrorHandler());
    assertNull(actualProductView.getComponentError());
    assertNull(actualProductView.getErrorMessage());
    assertNull(actualProductView.getIcon());
    assertNull(actualProductView.getParent());
    assertNull(actualProductView.getUI());
    assertNull(actualProductView.getData());
    assertNull(actualProductView.getCaption());
    assertNull(actualProductView.getDebugId());
    assertNull(actualProductView.getId());
    assertNull(actualProductView.getLocale());
    assertEquals(-1.0f, actualProductView.getHeight(), 0.0f);
    assertEquals(0, actualProductView.getComponentCount());
    assertEquals(100.0f, actualProductView.getWidth(), 0.0f);
    assertEquals(Unit.PERCENTAGE, actualProductView.getWidthUnits());
    assertEquals(Unit.PIXELS, actualProductView.getHeightUnits());
    assertFalse(actualProductView.isAttached());
    assertFalse(actualProductView.isCaptionAsHtml());
    assertFalse(actualProductView.isConnectorEnabled());
    assertFalse(actualProductView.isResponsive());
    assertFalse(actualProductView.getComponentIterator().hasNext());
    assertTrue(actualProductView.isEnabled());
    assertTrue(actualProductView.isVisible());
    assertTrue(actualProductView.isSpacing());
    assertTrue(actualProductView.getExtensions().isEmpty());
    Class<VerticalLayoutState> expectedStateType = VerticalLayoutState.class;
    assertEquals(expectedStateType, actualProductView.getStateType());
    assertSame(
        AbstractOrderedLayout.ALIGNMENT_DEFAULT, actualProductView.getDefaultComponentAlignment());
  }

  /**
   * Test {@link ProductView#resolveCurrentUser()}.
   *
   * <ul>
   *   <li>Given array of {@link Component} with {@link HelloView} (default constructor).
   *   <li>Then return {@code null}.
   * </ul>
   *
   * <p>Method under test: {@link ProductView#resolveCurrentUser()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"com.demo.application.data.User ProductView.resolveCurrentUser()"})
  public void testResolveCurrentUser_givenArrayOfComponentWithHelloView_thenReturnNull() {
    // Arrange
    ProductDataServiceImpl productDataService =
        new ProductDataServiceImpl(
            mock(ProductRepository.class),
            mock(CategoryRepository.class),
            mock(DraftRepository.class),
            mock(UserRepository.class));
    UserRepository userRepository = mock(UserRepository.class);
    UserServiceImpl userService =
        new UserServiceImpl(
            userRepository, Argon2PasswordEncoder.defaultsForSpringSecurity_v5_2(), "Backend Mode");
    MessageServiceImpl messageService = new MessageServiceImpl(mock(MessageRepository.class));

    AppDataCache appDataCache = new AppDataCache(productDataService, userService, messageService);

    MockProductView mockProductView = new MockProductView(appDataCache);
    mockProductView.addComponentsAndExpand(new HelloView());

    // Act and Assert
    assertNull(mockProductView.resolveCurrentUser());
  }
}
