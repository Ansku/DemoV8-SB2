package com.demo.application.security;

import static org.junit.jupiter.api.Assertions.assertTrue;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class SecurityConfigDiffblueTest {
  /**
   * Test {@link PasswordEncoderConfig#passwordEncoder()}.
   *
   * <ul>
   *   <li>Given {@link PasswordEncoderConfig} (default constructor).
   * </ul>
   *
   * <p>Method under test: {@link PasswordEncoderConfig#passwordEncoder()}
   */
  @Test
  @ManagedByDiffblue
  @MethodsUnderTest({
    "org.springframework.security.crypto.password.PasswordEncoder PasswordEncoderConfig.passwordEncoder()"
  })
  public void testPasswordEncoder_givenSecurityConfig() {
    // Arrange, Act and Assert
    assertTrue(new PasswordEncoderConfig().passwordEncoder() instanceof BCryptPasswordEncoder);
  }
}
