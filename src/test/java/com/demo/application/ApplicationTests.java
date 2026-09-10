package com.demo.application;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.demo.application.service.AppDataCache;
import com.demo.application.service.ProductDataService;
import com.demo.application.service.UserService;

/**
 * Spring Boot context-load smoke test.
 * <p>
 * Verifies that the full application context starts up successfully — all beans
 * wire up, {@code @PostConstruct} demo data initialization completes, and key
 * services are available. This catches wiring and configuration problems that
 * JPA slice tests and browserless UI unit tests cannot detect.
 */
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
        assertNotNull(productDataService, "ProductDataService should be wired");
        assertNotNull(userService, "UserService should be wired");
        assertNotNull(appDataCache, "AppDataCache should be wired");
    }
}