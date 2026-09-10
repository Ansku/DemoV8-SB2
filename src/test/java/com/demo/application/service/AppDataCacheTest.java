package com.demo.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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

    @BeforeEach
    public void setUp() {
        productDataService = mock(ProductDataService.class);
        userService = mock(UserService.class);
        messageService = mock(MessageService.class);
        appDataCache = new AppDataCache(productDataService, userService,
                messageService);
    }

    @Test
    public void getProductDataService_returnsInjectedService() {
        assertSame(productDataService, appDataCache.getProductDataService(), "Should return the ProductDataService passed to the constructor");
    }

    @Test
    public void getUserService_returnsInjectedService() {
        assertSame(userService, appDataCache.getUserService(), "Should return the UserService passed to the constructor");
    }

    @Test
    public void getMessageService_returnsInjectedService() {
        assertSame(messageService, appDataCache.getMessageService(), "Should return the MessageService passed to the constructor");
    }

    @Test
    public void refreshAll_swallowsExceptionAndLogsError() {
        when(productDataService.getAllDataForCache())
                .thenThrow(new RuntimeException("boom"));

        appDataCache.refreshAll();

        assertTrue(appDataCache.getProducts().isEmpty(), "Products cache should remain empty after a failed refresh");
        assertTrue(appDataCache.getCategories().isEmpty(), "Categories cache should remain empty after a failed refresh");
        assertTrue(appDataCache.getUsers().isEmpty(), "Users cache should remain empty after a failed refresh");
    }

    @Test
    public void refreshProducts_populatesCacheFromService() {
        Product product = new Product();
        product.setId(1L);
        when(productDataService.getAllProducts())
                .thenReturn(Arrays.asList(product));

        appDataCache.refreshProducts();

        List<Product> products = appDataCache.getProducts();
        assertEquals(1, products.size(), "Cached product list should contain the loaded product");
        assertSame(product, products.get(0), "Cached product should be the one returned by the service");
    }

    @Test
    public void refreshProducts_swallowsExceptionAndLeavesCacheUnchanged() {
        when(productDataService.getAllProducts())
                .thenThrow(new RuntimeException("boom"));

        appDataCache.refreshProducts();

        assertTrue(appDataCache.getProducts().isEmpty(), "Products cache should remain empty after a failed refresh");
    }

    @Test
    public void refreshCategories_populatesCacheFromService() {
        Category category = new Category();
        category.setId(1L);
        when(productDataService.getAllCategories())
                .thenReturn(Arrays.asList(category));

        appDataCache.refreshCategories();

        List<Category> categories = appDataCache.getCategories();
        assertEquals(1, categories.size(), "Cached category list should contain the loaded category");
        assertSame(category, categories.get(0), "Cached category should be the one returned by the service");
    }

    @Test
    public void refreshCategories_swallowsExceptionAndLeavesCacheUnchanged() {
        when(productDataService.getAllCategories())
                .thenThrow(new RuntimeException("boom"));

        appDataCache.refreshCategories();

        assertTrue(appDataCache.getCategories().isEmpty(), "Categories cache should remain empty after a failed refresh");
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

        assertEquals(1, appDataCache.getProducts().size(), "Cached product list should contain the loaded product");
        assertEquals(1, appDataCache.getCategories().size(), "Cached category list should contain the loaded category");
    }

    @Test
    public void refreshCategoriesAndProducts_swallowsExceptionAndLeavesCacheUnchanged() {
        when(productDataService.getAllCategoriesAndProducts())
                .thenThrow(new RuntimeException("boom"));

        appDataCache.refreshCategoriesAndProducts();

        assertTrue(appDataCache.getProducts().isEmpty(), "Products cache should remain empty after a failed refresh");
        assertTrue(appDataCache.getCategories().isEmpty(), "Categories cache should remain empty after a failed refresh");
    }

    @Test
    public void refreshUsers_populatesCacheFromService() {
        User user = new User();
        user.setId(1L);
        when(userService.getAllUsers()).thenReturn(Arrays.asList(user));

        appDataCache.refreshUsers();

        List<User> users = appDataCache.getUsers();
        assertEquals(1, users.size(), "Cached user list should contain the loaded user");
        assertSame(user, users.get(0), "Cached user should be the one returned by the service");
    }

    @Test
    public void refreshUsers_swallowsExceptionAndLeavesCacheUnchanged() {
        when(userService.getAllUsers())
                .thenThrow(new RuntimeException("boom"));

        appDataCache.refreshUsers();

        assertTrue(appDataCache.getUsers().isEmpty(), "Users cache should remain empty after a failed refresh");
    }

    @Test
    public void getProducts_returnsEmptyListByDefault() {
        assertNotNull(appDataCache.getProducts(), "Products list should never be null");
        assertTrue(appDataCache.getProducts().isEmpty(), "Products list should be empty before any refresh");
    }

    @Test
    public void getCategories_returnsEmptyListByDefault() {
        assertNotNull(appDataCache.getCategories(), "Categories list should never be null");
        assertTrue(appDataCache.getCategories().isEmpty(), "Categories list should be empty before any refresh");
    }

    @Test
    public void getUsers_returnsEmptyListByDefault() {
        assertNotNull(appDataCache.getUsers(), "Users list should never be null");
        assertTrue(appDataCache.getUsers().isEmpty(), "Users list should be empty before any refresh");
    }

    @Test
    public void isLoaded_returnsFalseWhenCachesAreEmpty() {
        assertFalse(appDataCache.isLoaded(), "isLoaded should be false before any refresh");
    }

    @Test
    public void isLoaded_returnsFalseWhenOnlySomeCachesArePopulated() {
        Product product = new Product();
        product.setId(1L);
        when(productDataService.getAllProducts())
                .thenReturn(Arrays.asList(product));

        appDataCache.refreshProducts();

        assertFalse(appDataCache.isLoaded(), "isLoaded should be false when categories and users are still empty");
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

        assertTrue(appDataCache.isLoaded(), "isLoaded should be true once all caches are populated");
    }
}
