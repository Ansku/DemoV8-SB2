package com.demo.application.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import org.jsoup.safety.Safelist;
import org.junit.Test;
import org.junit.experimental.categories.Category;

public class SanitizationUtilDiffblueTest {
  /**
   * Test {@link SanitizationUtil#sanitizeHtml(String, Safelist)} with {@code input}, {@code
   * safelist}.
   *
   * <ul>
   *   <li>When {@code Input}.
   *   <li>Then return {@code Input}.
   * </ul>
   *
   * <p>Method under test: {@link SanitizationUtil#sanitizeHtml(String, Safelist)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"String SanitizationUtil.sanitizeHtml(String, Safelist)"})
  public void testSanitizeHtmlWithInputSafelist_whenInput_thenReturnInput() {
    // Arrange, Act and Assert
    assertEquals("Input", SanitizationUtil.sanitizeHtml("Input", Safelist.none()));
  }

  /**
   * Test {@link SanitizationUtil#sanitizeHtml(String, Safelist)} with {@code input}, {@code
   * safelist}.
   *
   * <ul>
   *   <li>When {@code null}.
   *   <li>Then return {@code null}.
   * </ul>
   *
   * <p>Method under test: {@link SanitizationUtil#sanitizeHtml(String, Safelist)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"String SanitizationUtil.sanitizeHtml(String, Safelist)"})
  public void testSanitizeHtmlWithInputSafelist_whenNull_thenReturnNull() {
    // Arrange, Act and Assert
    assertNull(SanitizationUtil.sanitizeHtml(null, Safelist.none()));
  }

  /**
   * Test {@link SanitizationUtil#sanitizeHtml(String)} with {@code input}.
   *
   * <ul>
   *   <li>When {@code Input}.
   *   <li>Then return {@code Input}.
   * </ul>
   *
   * <p>Method under test: {@link SanitizationUtil#sanitizeHtml(String)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"String SanitizationUtil.sanitizeHtml(String)"})
  public void testSanitizeHtmlWithInput_whenInput_thenReturnInput() {
    // Arrange, Act and Assert
    assertEquals("Input", SanitizationUtil.sanitizeHtml("Input"));
  }

  /**
   * Test {@link SanitizationUtil#sanitizeHtml(String)} with {@code input}.
   *
   * <ul>
   *   <li>When {@code null}.
   *   <li>Then return {@code null}.
   * </ul>
   *
   * <p>Method under test: {@link SanitizationUtil#sanitizeHtml(String)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"String SanitizationUtil.sanitizeHtml(String)"})
  public void testSanitizeHtmlWithInput_whenNull_thenReturnNull() {
    // Arrange, Act and Assert
    assertNull(SanitizationUtil.sanitizeHtml(null));
  }
}
