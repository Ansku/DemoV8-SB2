package com.demo.application;

import static org.junit.Assert.assertNotNull;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import com.demo.application.service.AppDataCache;
import com.demo.application.service.ProductDataService;
import com.demo.application.service.UserService;

/**
 * Spring Boot context-load smoke test.
 * <p>
 * Verifies that the full application context starts up successfully — all
 * beans wire up, {@code @PostConstruct} demo data initialization completes,
 * and key services are available. This catches wiring and configuration
 * problems that JPA slice tests and browserless UI unit tests cannot detect.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = Application.class)
public class ApplicationTests {

    @Autowired
    private ProductDataService productDataService;

    @Autowired
    private UserService userService;

    @Autowired
    private AppDataCache appDataCache;

    @Test
    public void contextLoads() {
        // If we get here, the full Spring Boot context started successfully.
        assertNotNull("ProductDataService should be wired",
                productDataService);
        assertNotNull("UserService should be wired", userService);
        assertNotNull("AppDataCache should be wired", appDataCache);
    }
}