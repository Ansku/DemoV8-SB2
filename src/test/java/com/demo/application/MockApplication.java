package com.demo.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import com.demo.application.data.DemoDataInitializer;

import jakarta.annotation.PostConstruct;

/**
 * Minimal Spring Boot configuration for JPA slice tests and the initialization
 * of the demo data.
 * <p>
 * This is used by {@code @DataJpaTest} tests to avoid bootstrapping the
 * production {@link com.demo.application.Application} class, which pulls in
 * beans that are intentionally excluded by the JPA test slice.
 */
@SpringBootConfiguration
@EnableAutoConfiguration
@EnableJpaRepositories(basePackages = "com.demo.application.repository")
@EntityScan(basePackages = "com.demo.application.data")
@ComponentScan(basePackages = { "com.demo.application.repository",
        "com.demo.application.data", "com.demo.application.security" })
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
