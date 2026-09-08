package com.demo.application.security;

import static org.junit.Assert.assertTrue;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import org.junit.Test;
import org.junit.experimental.categories.Category;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class SecurityConfigDiffblueTest {
  /**
   * Test {@link SecurityConfig#passwordEncoder()}.
   *
   * <ul>
   *   <li>Given {@link SecurityConfig} (default constructor).
   * </ul>
   *
   * <p>Method under test: {@link SecurityConfig#passwordEncoder()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({
    "org.springframework.security.crypto.password.PasswordEncoder SecurityConfig.passwordEncoder()"
  })
  public void testPasswordEncoder_givenSecurityConfig() {
    // Arrange, Act and Assert
    assertTrue(new SecurityConfig().passwordEncoder() instanceof BCryptPasswordEncoder);
  }
}
