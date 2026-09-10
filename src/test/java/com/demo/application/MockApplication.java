package com.demo.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ComponentScan.Filter;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.demo.application.data.DemoDataInitializer;
import com.demo.application.security.SecurityConfig;

import jakarta.annotation.PostConstruct;

/**
 * Minimal Spring Boot configuration for JPA slice tests and the initialization
 * of the demo data.
 * <p>
 * This is used by {@code @DataJpaTest} tests to avoid bootstrapping the
 * production {@link com.demo.application.Application} class, which pulls in
 * beans that are intentionally excluded by the JPA test slice.
 * <p>
 * {@link SecurityConfig} is excluded from the component scan: its
 * {@code @EnableWebSecurity} filter chain configures Vaadin's CSRF handling,
 * which requires a real Vaadin servlet environment that a JPA slice test
 * doesn't provide. The {@link PasswordEncoder} bean it would otherwise pull in
 * transitively (needed by {@link DemoDataInitializer}) still comes from
 * {@code com.demo.application.security.PasswordEncoderConfig}, which the scan
 * below picks up on its own since it isn't excluded.
 */
@SpringBootConfiguration
@EnableAutoConfiguration
@EnableJpaRepositories(basePackages = "com.demo.application.repository")
@EntityScan(basePackages = "com.demo.application.data")
@ComponentScan(basePackages = { "com.demo.application.repository",
        "com.demo.application.data", "com.demo.application.security" },
        excludeFilters = @Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = SecurityConfig.class))
public class MockApplication {

    private static final Logger LOGGER = LoggerFactory
            .getLogger(MockApplication.class);

    @Autowired
    private DemoDataInitializer dataInitializer;

    @PostConstruct
    public void initDemoData() {
        try {
            dataInitializer.initProductsAndCategoriesTransactional();
            // Users are initialized independently so the user table is always
            // populated even if products/categories already exist.
            dataInitializer.initUsersTransactional();
        } catch (Exception e) {
            LOGGER.error("demo_data_init_failed: {}", e.getMessage(), e);
            throw e;
        }
    }

}
