package com.demo.application.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;

import com.demo.application.data.AbstractEntity;
import com.demo.application.data.Category;
import com.demo.application.data.Product;
import com.demo.application.data.User;

/**
 * Unit tests for {@link AppDataCache}, focusing on how it delegates to its
 * collaborators, refreshes its cached snapshots and exposes them to readers.
 */
public class AppDataCacheTest {

    private ProductDataService productDataService;
    private UserService userService;
    private MessageService messageService;
    private AppDataCache appDataCache;

    @Before
    public void setUp() {
        productDataService = mock(ProductDataService.class);
        userService = mock(UserService.class);
        messageService = mock(MessageService.class);
        appDataCache = new AppDataCache(productDataService, userService,
                messageService);
    }

    @Test
    public void getProductDataService_returnsInjectedService() {
        assertSame("Should return the ProductDataService passed to the constructor",
                productDataService, appDataCache.getProductDataService());
    }

    @Test
    public void getUserService_returnsInjectedService() {
        assertSame("Should return the UserService passed to the constructor",
                userService, appDataCache.getUserService());
    }

    @Test
    public void getMessageService_returnsInjectedService() {
        assertSame("Should return the MessageService passed to the constructor",
                messageService, appDataCache.getMessageService());
    }

    @Test
    public void refreshAll_swallowsExceptionAndLogsError() {
        when(productDataService.getAllDataForCache())
                .thenThrow(new RuntimeException("boom"));

        appDataCache.refreshAll();

        assertTrue("Products cache should remain empty after a failed refresh",
                appDataCache.getProducts().isEmpty());
        assertTrue("Categories cache should remain empty after a failed refresh",
                appDataCache.getCategories().isEmpty());
        assertTrue("Users cache should remain empty after a failed refresh",
                appDataCache.getUsers().isEmpty());
    }

    @Test
    public void refreshProducts_populatesCacheFromService() {
        Product product = new Product();
        product.setId(1L);
        when(productDataService.getAllProducts())
                .thenReturn(Arrays.asList(product));

        appDataCache.refreshProducts();

        List<Product> products = appDataCache.getProducts();
        assertEquals("Cached product list should contain the loaded product",
                1, products.size());
        assertSame("Cached product should be the one returned by the service",
                product, products.get(0));
    }

    @Test
    public void refreshProducts_swallowsExceptionAndLeavesCacheUnchanged() {
        when(productDataService.getAllProducts())
                .thenThrow(new RuntimeException("boom"));

        appDataCache.refreshProducts();

        assertTrue("Products cache should remain empty after a failed refresh",
                appDataCache.getProducts().isEmpty());
    }

    @Test
    public void refreshCategories_populatesCacheFromService() {
        Category category = new Category();
        category.setId(1L);
        when(productDataService.getAllCategories())
                .thenReturn(Arrays.asList(category));

        appDataCache.refreshCategories();

        List<Category> categories = appDataCache.getCategories();
        assertEquals("Cached category list should contain the loaded category",
                1, categories.size());
        assertSame("Cached category should be the one returned by the service",
                category, categories.get(0));
    }

    @Test
    public void refreshCategories_swallowsExceptionAndLeavesCacheUnchanged() {
        when(productDataService.getAllCategories())
                .thenThrow(new RuntimeException("boom"));

        appDataCache.refreshCategories();

        assertTrue("Categories cache should remain empty after a failed refresh",
                appDataCache.getCategories().isEmpty());
    }

    @Test
    public void refreshCategoriesAndProducts_populatesBothCachesFromService() {
        Product product = new Product();
        product.setId(1L);
        Category category = new Category();
        category.setId(1L);
        Map<Class<? extends AbstractEntity>, List<? extends AbstractEntity>> snapshot = new HashMap<>();
        snapshot.put(Product.class, Arrays.asList(product));
        snapshot.put(Category.class, Arrays.asList(category));
        when(productDataService.getAllCategoriesAndProducts())
                .thenReturn(snapshot);

        appDataCache.refreshCategoriesAndProducts();

        assertEquals("Cached product list should contain the loaded product",
                1, appDataCache.getProducts().size());
        assertEquals("Cached category list should contain the loaded category",
                1, appDataCache.getCategories().size());
    }

    @Test
    public void refreshCategoriesAndProducts_swallowsExceptionAndLeavesCacheUnchanged() {
        when(productDataService.getAllCategoriesAndProducts())
                .thenThrow(new RuntimeException("boom"));

        appDataCache.refreshCategoriesAndProducts();

        assertTrue("Products cache should remain empty after a failed refresh",
                appDataCache.getProducts().isEmpty());
        assertTrue("Categories cache should remain empty after a failed refresh",
                appDataCache.getCategories().isEmpty());
    }

    @Test
    public void refreshUsers_populatesCacheFromService() {
        User user = new User();
        user.setId(1L);
        when(userService.getAllUsers()).thenReturn(Arrays.asList(user));

        appDataCache.refreshUsers();

        List<User> users = appDataCache.getUsers();
        assertEquals("Cached user list should contain the loaded user", 1,
                users.size());
        assertSame("Cached user should be the one returned by the service",
                user, users.get(0));
    }

    @Test
    public void refreshUsers_swallowsExceptionAndLeavesCacheUnchanged() {
        when(userService.getAllUsers())
                .thenThrow(new RuntimeException("boom"));

        appDataCache.refreshUsers();

        assertTrue("Users cache should remain empty after a failed refresh",
                appDataCache.getUsers().isEmpty());
    }

    @Test
    public void getProducts_returnsEmptyListByDefault() {
        assertNotNull("Products list should never be null",
                appDataCache.getProducts());
        assertTrue("Products list should be empty before any refresh",
                appDataCache.getProducts().isEmpty());
    }

    @Test
    public void getCategories_returnsEmptyListByDefault() {
        assertNotNull("Categories list should never be null",
                appDataCache.getCategories());
        assertTrue("Categories list should be empty before any refresh",
                appDataCache.getCategories().isEmpty());
    }

    @Test
    public void getUsers_returnsEmptyListByDefault() {
        assertNotNull("Users list should never be null",
                appDataCache.getUsers());
        assertTrue("Users list should be empty before any refresh",
                appDataCache.getUsers().isEmpty());
    }

    @Test
    public void isLoaded_returnsFalseWhenCachesAreEmpty() {
        assertFalse("isLoaded should be false before any refresh",
                appDataCache.isLoaded());
    }

    @Test
    public void isLoaded_returnsFalseWhenOnlySomeCachesArePopulated() {
        Product product = new Product();
        product.setId(1L);
        when(productDataService.getAllProducts())
                .thenReturn(Arrays.asList(product));

        appDataCache.refreshProducts();

        assertFalse(
                "isLoaded should be false when categories and users are still empty",
                appDataCache.isLoaded());
    }

    @Test
    public void isLoaded_returnsTrueWhenAllCachesArePopulated() {
        Product product = new Product();
        product.setId(1L);
        Category category = new Category();
        category.setId(1L);
        User user = new User();
        user.setId(1L);
        Map<Class<? extends AbstractEntity>, List<? extends AbstractEntity>> snapshot = new HashMap<>();
        snapshot.put(Product.class, Arrays.asList(product));
        snapshot.put(Category.class, Arrays.asList(category));
        snapshot.put(User.class, Arrays.asList(user));
        when(productDataService.getAllDataForCache()).thenReturn(snapshot);

        appDataCache.refreshAll();

        assertTrue("isLoaded should be true once all caches are populated",
                appDataCache.isLoaded());
    }
}
