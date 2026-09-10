package com.demo.application.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import jakarta.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.demo.application.data.AbstractEntity;
import com.demo.application.data.Category;
import com.demo.application.data.Product;
import com.demo.application.data.User;
import com.demo.application.ui.AppDataBroadcaster;
import com.demo.application.ui.AppDataBroadcaster.EntityType;

/**
 * Application-scoped singleton that eagerly loads products and categories from
 * the database at startup and keeps read-only snapshots in memory.
 * <p>
 * Both snapshots are swapped together in {@link #refreshAll()} so that
 * consumers always see a consistent pair — no stale categories while products
 * already reference updated ones.
 * <p>
 * Thread-safety is achieved via {@link AtomicReference} — readers always see a
 * consistent, immutable snapshot even while a refresh is in progress.
 */
@Service
public class AppDataCache {

    private static final Logger LOGGER = LoggerFactory
            .getLogger(AppDataCache.class);

    private final ProductDataService productDataService;
    private final UserService userService;
    private final MessageService messageService;

    /**
     * Immutable snapshot of categories; swapped atomically on refresh.
     */
    private final AtomicReference<List<Category>> cachedCategories = new AtomicReference<>(
            Collections.emptyList());

    /**
     * Immutable snapshot of products; swapped atomically on refresh.
     */
    private final AtomicReference<List<Product>> cachedProducts = new AtomicReference<>(
            Collections.emptyList());

    /**
     * Immutable snapshot of users; swapped atomically on refresh.
     */
    private final AtomicReference<List<User>> cachedUsers = new AtomicReference<>(
            Collections.emptyList());

    /**
     * Creates a new AppDataCache.
     *
     * @param productDataService
     *            the service used to load products and categories from the
     *            database
     * @param userService
     *            the service used to load users from the database
     * @param messageService
     *            the service used to manage messages
     */
    public AppDataCache(ProductDataService productDataService,
            UserService userService, MessageService messageService) {
        this.productDataService = productDataService;
        this.userService = userService;
        this.messageService = messageService;
    }

    /**
     * Returns the underlying {@link ProductDataService} used by this cache.
     * Allows consumers that need both cached reads and direct service calls
     * (e.g. updates, category resolution) to depend on the cache alone.
     *
     * @return the product data service (never {@code null})
     */
    public ProductDataService getProductDataService() {
        return productDataService;
    }

    /**
     * Returns the underlying {@link UserService} used by this cache. Allows
     * consumers that need both cached reads and direct service calls (e.g.
     * updates) to depend on the cache alone.
     *
     * @return the user service (never {@code null})
     */
    public UserService getUserService() {
        return userService;
    }

    /**
     * Returns the underlying {@link MessageService} used by this cache. Allows
     * consumers that need message operations to depend on the cache alone.
     *
     * @return the message service (never {@code null})
     */
    public MessageService getMessageService() {
        return messageService;
    }

    /**
     * Eagerly loads all products and categories from the database at
     * application startup.
     */
    @PostConstruct
    public void init() {
        refreshAll();
    }

    /**
     * Reloads all cached data collections from the database and replaces the
     * cached snapshots atomically. Safe to call from any thread.
     *
     * Only call this to initialize the cache, then use refreshProducts() etc.
     * for subsequent updates to avoid loading all data when only one collection
     * has changed.
     */
    @SuppressWarnings("unchecked")
    public void refreshAll() {
        try {
            Map<Class<? extends AbstractEntity>, List<? extends AbstractEntity>> snapshot = productDataService
                    .getAllDataForCache();
            List<Product> productSnapshot = (List<Product>) snapshot
                    .get(Product.class);
            List<Category> categorySnapshot = (List<Category>) snapshot
                    .get(Category.class);
            List<User> userSnapshot = (List<User>) snapshot.get(User.class);

            cachedProducts.set(productSnapshot);
            cachedCategories.set(categorySnapshot);
            cachedUsers.set(userSnapshot);

            LOGGER.info(
                    "app_data_cache_refreshed: productCount={}, categoryCount={}, userCount={}",
                    productSnapshot.size(), categorySnapshot.size(),
                    userSnapshot.size());

            // Broadcast the change
            AppDataBroadcaster.broadcast(EntityType.PRODUCT,
                    EntityType.CATEGORY, EntityType.USER);
        } catch (Exception exception) {
            LOGGER.error("app_data_cache_refresh_failed", exception);
        }
    }

    /**
     * Reloads the product list from the database and replaces the cached
     * snapshot atomically. Safe to call from any thread.
     */
    public void refreshProducts() {
        try {
            Collection<Product> loadedProducts = productDataService
                    .getAllProducts();

            List<Product> productSnapshot = Collections
                    .unmodifiableList(new ArrayList<>(loadedProducts));

            cachedProducts.set(productSnapshot);

            LOGGER.info("app_data_product_cache_refreshed: productCount={}",
                    productSnapshot.size());

            // Broadcast the change
            AppDataBroadcaster.broadcast(EntityType.PRODUCT);
        } catch (Exception exception) {
            LOGGER.error("app_data_product_cache_refresh_failed", exception);
        }
    }

    /**
     * Reloads the category list from the database and replaces the cached
     * snapshot atomically. Safe to call from any thread.
     */
    public void refreshCategories() {
        try {
            Collection<Category> loadedCategories = productDataService
                    .getAllCategories();

            List<Category> categorySnapshot = Collections
                    .unmodifiableList(new ArrayList<>(loadedCategories));

            cachedCategories.set(categorySnapshot);

            LOGGER.info("app_data_category_cache_refreshed: categoryCount={}",
                    categorySnapshot.size());

            // Broadcast the change
            AppDataBroadcaster.broadcast(EntityType.CATEGORY);
        } catch (Exception exception) {
            LOGGER.error("app_data_category_cache_refresh_failed", exception);
        }
    }

    /**
     * Reloads both products and categories from the database and replaces the
     * cached snapshots atomically. Safe to call from any thread.
     */
    @SuppressWarnings("unchecked")
    public void refreshCategoriesAndProducts() {
        try {
            Map<Class<? extends AbstractEntity>, List<? extends AbstractEntity>> snapshot = productDataService
                    .getAllCategoriesAndProducts();
            List<Product> productSnapshot = (List<Product>) snapshot
                    .get(Product.class);
            List<Category> categorySnapshot = (List<Category>) snapshot
                    .get(Category.class);

            cachedProducts.set(productSnapshot);
            cachedCategories.set(categorySnapshot);

            LOGGER.info(
                    "app_data_category_and_product_cache_refreshed: productCount={}, categoryCount={}",
                    productSnapshot.size(), categorySnapshot.size());

            // Broadcast the change
            AppDataBroadcaster.broadcast(EntityType.PRODUCT,
                    EntityType.CATEGORY, EntityType.USER);
        } catch (Exception exception) {
            LOGGER.error("app_data_category_and_product_cache_refresh_failed",
                    exception);
        }
    }

    public void refreshUsers() {
        try {
            Collection<User> loadedUsers = userService.getAllUsers();

            List<User> userSnapshot = Collections
                    .unmodifiableList(new ArrayList<>(loadedUsers));

            cachedUsers.set(userSnapshot);

            LOGGER.info("app_data_user_cache_refreshed: userCount={}",
                    userSnapshot.size());

            // Broadcast the change
            AppDataBroadcaster.broadcast(EntityType.USER);
        } catch (Exception exception) {
            LOGGER.error("app_data_user_cache_refresh_failed", exception);
        }
    }

    /**
     * Returns the most recent cached snapshot of all products. The returned
     * list is unmodifiable.
     *
     * @return immutable list of products (never {@code null})
     */
    public List<Product> getProducts() {
        return cachedProducts.get();
    }

    /**
     * Returns the most recent cached snapshot of all categories. The returned
     * list is unmodifiable.
     *
     * @return immutable list of categories (never {@code null})
     */
    public List<Category> getCategories() {
        return cachedCategories.get();
    }

    public List<User> getUsers() {
        return cachedUsers.get();
    }

    /**
     * Returns {@code true} if at least one entity is cached from all
     * collections.
     *
     * @return whether all the caches contain data
     */
    public boolean isLoaded() {
        return !cachedProducts.get().isEmpty()
                && !cachedCategories.get().isEmpty()
                && !cachedUsers.get().isEmpty();
    }
}
