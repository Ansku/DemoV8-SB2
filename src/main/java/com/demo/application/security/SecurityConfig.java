package com.demo.application.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.vaadin.flow.spring.security.VaadinSecurityConfigurer;

/**
 * Minimal Spring Security configuration.
 * <p>
 * This project keeps user handling intentionally lightweight: there is no real
 * login page or access control rules for the Vaadin UI. By default, browsing
 * the application is allowed and an anonymous user is treated as a "Guest".
 * <p>
 * Spring Security is enabled and is used as a consistent source of identity
 * (principal) and for structured event logging.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final Logger LOGGER = LoggerFactory
            .getLogger(SecurityConfig.class);

    public SecurityConfig() {
        LOGGER.info("security_config_loaded");
    }

    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        // Allow Vaadin static resources without passing through Spring
        // Security.
        return (web) -> web.ignoring().requestMatchers("/VAADIN/**",
                "/favicon.ico", "/robots.txt", "/manifest.webmanifest",
                "/sw.js", "/offline-page.html");
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // All of these aren't actually used in this demo, they are just
        // commonly used in real applications and are included here for
        // demonstration
        http.authorizeHttpRequests(
                auth -> auth.requestMatchers("/", "/login", "/error",
                        "/UIDL/**", "/HEARTBEAT/**", "/images/**").permitAll());
        // Default security for Vaadin.
        http.with(VaadinSecurityConfigurer.vaadin(), vaadin -> {
            // NO-OP;
        });

        LOGGER.info("spring_security_configured");
        return http.build();
    }

    /**
     * Provides a {@link BCryptPasswordEncoder} for hashing user passwords.
     *
     * @return the password encoder bean
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
