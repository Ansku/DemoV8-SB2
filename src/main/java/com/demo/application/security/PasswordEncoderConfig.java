package com.demo.application.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Provides the {@link PasswordEncoder} bean.
 * <p>
 * Kept separate from {@link SecurityConfig} so that consumers needing only
 * password hashing (e.g. {@code DemoDataInitializer}) don't have to pull in
 * {@code SecurityConfig}'s {@code @EnableWebSecurity} filter chain, which
 * configures Vaadin's CSRF handling and requires a real Vaadin servlet
 * environment.
 */
@Configuration
public class PasswordEncoderConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
