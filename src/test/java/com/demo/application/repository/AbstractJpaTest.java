package com.demo.application.repository;

import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ContextConfiguration;

import com.demo.application.JpaTestSecurityConfig;
import com.demo.application.MockApplication;

/**
 * Base class for tests that require repository access. Sets up the Spring
 * context and configures the test environment for JPA testing.
 *
 * <p>Spring Boot 4 uses JUnit Jupiter (JUnit 5) by default. The
 * {@code SpringExtension} is registered automatically through
 * {@link DataJpaTest}, so no explicit {@code @ExtendWith} or
 * {@code @RunWith} declaration is needed.
 */
@DataJpaTest
@ContextConfiguration(classes = { MockApplication.class,
        JpaTestSecurityConfig.class })
public abstract class AbstractJpaTest {

}