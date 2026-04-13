package com.demo.application.repository;

import org.junit.runner.RunWith;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;

import com.demo.application.MockApplication;

/**
 * Base class for tests that require repository access. Sets up the Spring
 * context and configures the test environment for JPA testing.
 */
@RunWith(SpringRunner.class)
@DataJpaTest
@ContextConfiguration(classes = MockApplication.class)
public abstract class AbstractJpaTest {

}
