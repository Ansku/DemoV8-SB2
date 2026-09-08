package com.demo.application.logging;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import java.util.Collection;
import java.util.Set;
import org.junit.Test;
import org.junit.experimental.categories.Category;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;

public class LoggingFilterConfigDiffblueTest {
  /**
   * Test {@link LoggingFilterConfig#userIdMdcFilter()}.
   *
   * <ul>
   *   <li>Given {@link LoggingFilterConfig} (default constructor).
   * </ul>
   *
   * <p>Method under test: {@link LoggingFilterConfig#userIdMdcFilter()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"FilterRegistrationBean LoggingFilterConfig.userIdMdcFilter()"})
  public void testUserIdMdcFilter_givenLoggingFilterConfig() {
    // Arrange and Act
    FilterRegistrationBean<UserIdMdcFilter> actualUserIdMdcFilterResult =
        new LoggingFilterConfig().userIdMdcFilter();

    // Assert
    Collection<String> servletNames = actualUserIdMdcFilterResult.getServletNames();
    assertTrue(servletNames instanceof Set);
    Collection<ServletRegistrationBean<?>> servletRegistrationBeans =
        actualUserIdMdcFilterResult.getServletRegistrationBeans();
    assertTrue(servletRegistrationBeans instanceof Set);
    Collection<String> urlPatterns = actualUserIdMdcFilterResult.getUrlPatterns();
    assertEquals(1, urlPatterns.size());
    assertTrue(urlPatterns instanceof Set);
    assertFalse(actualUserIdMdcFilterResult.isMatchAfter());
    assertTrue(urlPatterns.contains("/*"));
    assertTrue(servletNames.isEmpty());
    assertTrue(servletRegistrationBeans.isEmpty());
    assertTrue(actualUserIdMdcFilterResult.getInitParameters().isEmpty());
    assertTrue(actualUserIdMdcFilterResult.isAsyncSupported());
    assertTrue(actualUserIdMdcFilterResult.isEnabled());
    assertEquals(Integer.MIN_VALUE, actualUserIdMdcFilterResult.getOrder());
  }
}
