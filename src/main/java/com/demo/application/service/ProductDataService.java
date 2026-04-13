package com.demo.application.service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.demo.application.data.AbstractEntity;
import com.demo.application.data.Category;
import com.demo.application.data.Draft;
import com.demo.application.data.Product;
import com.demo.application.data.User;

/**
 * Back-end service interface for retrieving and updating product and category
 * data, including product drafts.
 */
public interface ProductDataService {

    /**
     * Get all Products in the database.
     *
     * @return Collection of Product
     */
    public Collection<Product> getAllProducts();

    /**
     * Get all Categories in the database.
     *
     * @return Collection of Category
     */
    public Collection<Category> getAllCategories();

    /**
     * Get all Categories and Products in the database.
     *
     * @return Map that contains lists of entities with their class as a key
     */
    public Map<Class<? extends AbstractEntity>, List<? extends AbstractEntity>> getAllCategoriesAndProducts();

    /**
     * Get all entities in the database that should be cached.
     *
     * @return Map that contains lists of entities with their class as a key
     */
    public Map<Class<? extends AbstractEntity>, List<? extends AbstractEntity>> getAllDataForCache();

    /**
     * Updates or saves a new Product. If {@link Product#getId()} is -1 product
     * is being assigned actual id and saved as new.
     *
     * @param p
     *            Product to be updated/saved
     * @return Saved product instance
     * @throws IllegalArgumentException
     *             if product did not exists
     */
    public Product updateProduct(Product p);

    /**
     * Deelete the product by id
     *
     * @param productId
     *            id of the Product to be deleted
     * @throws IllegalArgumentException
     *             if product did not exists
     */
    public void deleteProduct(Long productId);

    /**
     * Find a Product from database using id
     *
     * @param productId
     *            id of the Product
     * @return Product if it was found, otherwise null
     */
    public Product getProductById(Long productId);

    /**
     * Saves a new category or updates an existing one.
     *
     * @param category
     *            the category to save
     * @return the saved category
     */
    public Category updateCategory(Category category);

    /**
     * Deletes a category with the specified category ID.
     *
     * @param categoryId
     *            the ID of the category to delete
     */
    public void deleteCategory(Long categoryId);

    /**
     * Find categories by their ids.
     *
     * @param categories
     *            the IDs of the categories to find
     * @return the categories with the given IDs
     */
    public Set<Category> findCategoriesByIds(Set<Long> categories);

    /**
     * Save draft Product for the user.
     *
     * @param user
     *            The user. If null, draft will be removed.
     * @param draft
     *            Product
     * @return {@link Draft} or {@code null} if draft was removed
     */
    public Draft saveDraft(User user, Product draft);

    /**
     * Find the latest product draft by the user.
     *
     * @param user
     *            The user
     * @return Product or null if user does not have any drafts
     */
    public Product findDraft(User user);
}
