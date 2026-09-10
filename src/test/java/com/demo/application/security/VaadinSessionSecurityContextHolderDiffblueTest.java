package com.demo.application.security;

import static org.junit.jupiter.api.Assertions.assertNull;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import org.junit.jupiter.api.Test;

public class VaadinSessionSecurityContextHolderDiffblueTest {
  /**
   * Test {@link VaadinSessionSecurityContextHolder#getAuthentication()}.
   *
   * <p>Method under test: {@link VaadinSessionSecurityContextHolder#getAuthentication()}
   */
  @Test
  @ManagedByDiffblue
  @MethodsUnderTest({
    "org.springframework.security.core.Authentication VaadinSessionSecurityContextHolder.getAuthentication()"
  })
  public void testGetAuthentication() {
    // Arrange, Act and Assert
    assertNull(VaadinSessionSecurityContextHolder.getAuthentication());
  }
}
