package com.demo.application.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import com.demo.application.data.Category;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import com.vaadin.server.Sizeable;
import com.vaadin.server.Sizeable.Unit;
import com.vaadin.shared.ui.window.WindowMode;
import com.vaadin.shared.ui.window.WindowRole;
import com.vaadin.shared.ui.window.WindowState;
import com.vaadin.ui.Button;
import com.vaadin.ui.Component;
import com.vaadin.ui.FormLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.TextField;
import java.util.Iterator;
import java.util.function.Consumer;
import org.junit.Test;

public class AddCategoryDialogDiffblueTest {
  /**
   * Test {@link AddCategoryDialog#AddCategoryDialog(Consumer)}.
   *
   * <p>Method under test: {@link AddCategoryDialog#AddCategoryDialog(Consumer)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AddCategoryDialog.<init>(Consumer)"})
  public void testNewAddCategoryDialog() {
    // Arrange and Act
    AddCategoryDialog actualAddCategoryDialog = new AddCategoryDialog(mock(Consumer.class));

    // Assert
    assertTrue(actualAddCategoryDialog.getContent() instanceof FormLayout);
    assertEquals("", actualAddCategoryDialog.getDescription());
    assertEquals("", actualAddCategoryDialog.getStyleName());
    assertEquals("", actualAddCategoryDialog.getAssistivePostfix());
    assertEquals("", actualAddCategoryDialog.getAssistivePrefix());
    assertEquals("Add Category", actualAddCategoryDialog.getCaption());
    assertEquals("Bottom of Dialog", actualAddCategoryDialog.getTabStopBottomAssistiveText());
    assertEquals("Top of dialog", actualAddCategoryDialog.getTabStopTopAssistiveText());
    assertEquals("v-window", actualAddCategoryDialog.getPrimaryStyleName());
    assertNull(actualAddCategoryDialog.getErrorHandler());
    assertNull(actualAddCategoryDialog.getComponentError());
    assertNull(actualAddCategoryDialog.getErrorMessage());
    assertNull(actualAddCategoryDialog.getIcon());
    assertNull(actualAddCategoryDialog.getParent());
    assertNull(actualAddCategoryDialog.getUI());
    assertNull(actualAddCategoryDialog.getData());
    assertNull(actualAddCategoryDialog.getDebugId());
    assertNull(actualAddCategoryDialog.getId());
    assertNull(actualAddCategoryDialog.getLocale());
    assertEquals(-1, actualAddCategoryDialog.getTabIndex());
    assertEquals(-1, actualAddCategoryDialog.getOrderPosition());
    assertEquals(-1, actualAddCategoryDialog.getPositionX());
    assertEquals(-1, actualAddCategoryDialog.getPositionY());
    assertEquals(-1.0f, actualAddCategoryDialog.getHeight(), 0.0f);
    assertEquals(0, actualAddCategoryDialog.getScrollLeft());
    assertEquals(0, actualAddCategoryDialog.getScrollTop());
    assertEquals(0, actualAddCategoryDialog.getAssistiveDescription().length);
    assertEquals(1, actualAddCategoryDialog.getComponentCount());
    assertEquals(1, actualAddCategoryDialog.getCloseShortcuts().size());
    assertEquals(400.0f, actualAddCategoryDialog.getWidth(), 0.0f);
    assertEquals(Unit.PIXELS, actualAddCategoryDialog.getHeightUnits());
    assertEquals(Unit.PIXELS, actualAddCategoryDialog.getWidthUnits());
    assertEquals(WindowMode.NORMAL, actualAddCategoryDialog.getWindowMode());
    assertEquals(WindowRole.DIALOG, actualAddCategoryDialog.getAssistiveRole());
    assertFalse(actualAddCategoryDialog.isAttached());
    assertFalse(actualAddCategoryDialog.isCaptionAsHtml());
    assertFalse(actualAddCategoryDialog.isConnectorEnabled());
    assertFalse(actualAddCategoryDialog.isResponsive());
    assertFalse(actualAddCategoryDialog.isResizable());
    assertFalse(actualAddCategoryDialog.isResizeLazy());
    assertFalse(actualAddCategoryDialog.isTabStopEnabled());
    assertTrue(actualAddCategoryDialog.isEnabled());
    assertTrue(actualAddCategoryDialog.isVisible());
    assertTrue(actualAddCategoryDialog.isClosable());
    assertTrue(actualAddCategoryDialog.isDraggable());
    assertTrue(actualAddCategoryDialog.isModal());
    assertTrue(actualAddCategoryDialog.getExtensions().isEmpty());
    Class<WindowState> expectedStateType = WindowState.class;
    assertEquals(expectedStateType, actualAddCategoryDialog.getStateType());
  }

  /**
   * Test {@link AddCategoryDialog#AddCategoryDialog(Consumer, Category)}.
   *
   * <ul>
   *   <li>When {@link Category#Category()}.
   *   <li>Then return Caption is {@code Edit Category}.
   * </ul>
   *
   * <p>Method under test: {@link AddCategoryDialog#AddCategoryDialog(Consumer, Category)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AddCategoryDialog.<init>(Consumer, Category)"})
  public void testNewAddCategoryDialog_whenCategory_thenReturnCaptionIsEditCategory() {
    // Arrange
    Consumer<Category> onSave = mock(Consumer.class);

    // Act
    AddCategoryDialog actualAddCategoryDialog = new AddCategoryDialog(onSave, new Category());

    // Assert
    assertEquals("Edit Category", actualAddCategoryDialog.getCaption());
    Component content = actualAddCategoryDialog.getContent();
    assertTrue(content instanceof FormLayout);
    Iterator<Component> componentIterator = ((FormLayout) content).getComponentIterator();
    Component nextResult = componentIterator.next();
    Component nextResult2 = componentIterator.next();
    assertFalse(componentIterator.hasNext());
    assertTrue(nextResult instanceof TextField);
    assertFalse(((TextField) nextResult).getOptionalValue().isPresent());
    assertSame(content, nextResult.getParent());
    assertEquals("", ((TextField) nextResult).getValue());
    assertTrue(((TextField) nextResult).isEmpty());
    assertTrue(nextResult2 instanceof HorizontalLayout);
    assertSame(content, nextResult2.getParent());
    assertSame(actualAddCategoryDialog, content.getParent());
  }

  /**
   * Test {@link AddCategoryDialog#AddCategoryDialog(Consumer, Category)}.
   *
   * <ul>
   *   <li>When {@code null}.
   *   <li>Then return Caption is {@code Add Category}.
   * </ul>
   *
   * <p>Method under test: {@link AddCategoryDialog#AddCategoryDialog(Consumer, Category)}
   */
  @Test
  @org.junit.experimental.categories.Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void AddCategoryDialog.<init>(Consumer, Category)"})
  public void testNewAddCategoryDialog_whenNull_thenReturnCaptionIsAddCategory() {
    // Arrange and Act
    AddCategoryDialog actualAddCategoryDialog = new AddCategoryDialog(mock(Consumer.class), null);

    // Assert
    assertEquals("Add Category", actualAddCategoryDialog.getCaption());
    Component content = actualAddCategoryDialog.getContent();
    assertTrue(content instanceof FormLayout);
    Iterator<Component> componentIterator = ((FormLayout) content).getComponentIterator();
    Component nextResult = componentIterator.next();
    Component nextResult2 = componentIterator.next();
    assertFalse(componentIterator.hasNext());
    assertTrue(nextResult instanceof TextField);
    assertSame(content, nextResult.getParent());
    assertTrue(nextResult2 instanceof HorizontalLayout);
    Iterator<Component> componentIterator2 =
        ((HorizontalLayout) nextResult2).getComponentIterator();
    Component nextResult3 = componentIterator2.next();
    Component nextResult4 = componentIterator2.next();
    assertFalse(componentIterator2.hasNext());
    assertTrue(nextResult3 instanceof Button);
    assertTrue(nextResult4 instanceof Button);
    assertSame(content, nextResult2.getParent());
    assertSame(actualAddCategoryDialog, content.getParent());
  }
}
