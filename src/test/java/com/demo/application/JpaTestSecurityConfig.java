package com.demo.application;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Provides the {@link PasswordEncoder} required by {@code DemoDataInitializer}
 * in the JPA test slice.
 * <p>
 * {@code SecurityConfig} (which normally supplies the encoder) is excluded from
 * {@link MockApplication}'s component scan because its {@code @EnableWebSecurity}
 * setup fails in a non-web context. This bean is supplied explicitly to JPA
 * tests via {@code @ContextConfiguration} instead.
 * <p>
 * It lives in the root {@code com.demo.application} test package — which
 * {@code MockApplication} does not component-scan — and is a
 * {@code @TestConfiguration} ({@code @TestComponent}), so the production
 * {@code Application} excludes it from its own scan. This keeps it from
 * clashing with the production {@code SecurityConfig.passwordEncoder} bean in
 * full-context tests.
 */
@TestConfiguration(proxyBeanMethods = false)
public class JpaTestSecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
