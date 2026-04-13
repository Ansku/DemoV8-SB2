package com.demo.application.service.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.demo.application.data.AbstractEntity;
import com.demo.application.data.Category;
import com.demo.application.data.Draft;
import com.demo.application.data.Product;
import com.demo.application.data.User;
import com.demo.application.repository.CategoryRepository;
import com.demo.application.repository.DraftRepository;
import com.demo.application.repository.ProductRepository;
import com.demo.application.repository.UserRepository;
import com.demo.application.service.ProductDataService;

@Service
public class ProductDataServiceImpl implements ProductDataService {
    private static final Logger LOGGER = LoggerFactory
            .getLogger(ProductDataServiceImpl.class);

    private final CategoryRepository categoryRepository;
    private final DraftRepository draftRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public ProductDataServiceImpl(ProductRepository productRepository,
            CategoryRepository categoryRepository,
            DraftRepository draftRepository, UserRepository userRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.draftRepository = draftRepository;
        this.userRepository = userRepository;
        LOGGER.info("bean_created: ProductDataServiceImpl");
    }

    @Override
    @Transactional(readOnly = true)
    public Collection<Product> getAllProducts() {
        LOGGER.info("products_fetch_all");
        return productRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Collection<Category> getAllCategories() {
        LOGGER.info("categories_fetch_all");
        return categoryRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Map<Class<? extends AbstractEntity>, List<? extends AbstractEntity>> getAllCategoriesAndProducts() {
        LOGGER.info("products_and_categories_fetch_all");
        List<Product> productSnapshot = Collections
                .unmodifiableList(new ArrayList<>(productRepository.findAll()));
        List<Category> categorySnapshot = Collections.unmodifiableList(
                new ArrayList<>(categoryRepository.findAll()));
        Map<Class<? extends AbstractEntity>, List<? extends AbstractEntity>> snapshotLists = new HashMap<>();

        snapshotLists.put(Product.class, productSnapshot);
        snapshotLists.put(Category.class, categorySnapshot);
        return snapshotLists;
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Map<Class<? extends AbstractEntity>, List<? extends AbstractEntity>> getAllDataForCache() {
        LOGGER.info("cached_data_fetch_all");
        List<Product> productSnapshot = Collections
                .unmodifiableList(new ArrayList<>(productRepository.findAll()));
        List<Category> categorySnapshot = Collections.unmodifiableList(
                new ArrayList<>(categoryRepository.findAll()));
        List<User> userSnapshot = Collections
                .unmodifiableList(new ArrayList<>(userRepository.findAll()));
        Map<Class<? extends AbstractEntity>, List<? extends AbstractEntity>> snapshotLists = new HashMap<>();

        snapshotLists.put(Product.class, productSnapshot);
        snapshotLists.put(Category.class, categorySnapshot);
        snapshotLists.put(User.class, userSnapshot);
        return snapshotLists;
    }

    @Override
    @Transactional
    public Product updateProduct(Product product) {
        Objects.requireNonNull(product, "product can't be null");
        Objects.requireNonNull(product.getProductName(),
                "product name can't be null");
        LOGGER.info("product_persisting: productId={}", product.getId());
        if (product.getId() == null) {
            return productRepository.save(product);
        } else {
            Product existing = productRepository.findById(product.getId())
                    .orElseThrow(() -> {
                        LOGGER.warn(
                                "category_not_found_for_update: categoryId={}",
                                product.getId());
                        return new IllegalArgumentException("Category with ID "
                                + product.getId() + " not found");
                    });
            existing.updateFrom(product);
            return productRepository.save(existing);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Product getProductById(Long id) {
        Objects.requireNonNull(id, "id can't be null");
        LOGGER.info("product_fetch_by_id: productId={}", id);
        return productRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Objects.requireNonNull(id, "id can't be null");
        Product product = productRepository.findById(id).orElse(null);
        if (product == null) {
            LOGGER.warn("product_not_found: productId={}", id);
            throw new IllegalArgumentException(
                    "Product with ID " + id + " not found");
        }
        LOGGER.info("product_delete: productId={}", id);
        productRepository.delete(product);
    }

    @Override
    @Transactional
    public Category updateCategory(Category category) {
        Objects.requireNonNull(category, "category can't be null");
        Objects.requireNonNull(category.getName(),
                "category name can't be null");
        LOGGER.info("category_persisting: categoryId={}", category.getId());
        if (categoryRepository.findAll().stream()
                .anyMatch(c -> c.getName().equals(category.getName())
                        && !c.equals(category))) {
            LOGGER.warn("category_duplicate_name_detected: categoryName={}",
                    category.getName());
            throw new IllegalArgumentException(
                    "A different category with the same name already exists");
        }
        if (category.getId() == null) {
            return categoryRepository.save(category);
        } else {
            Category persistedCategory = categoryRepository
                    .findById(category.getId()).orElseThrow(() -> {
                        LOGGER.warn(
                                "category_not_found_for_update: categoryId={}",
                                category.getId());
                        return new IllegalArgumentException("Category with ID "
                                + category.getId() + " not found");
                    });
            persistedCategory.setName(category.getName());
            // redundant, but easier to test than the implicit save
            return categoryRepository.save(persistedCategory);
        }
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        Objects.requireNonNull(id, "id can't be null");
        LOGGER.info("category_delete: categoryId={}", id);
        Category category = categoryRepository.findById(id).orElse(null);
        if (category == null) {
            LOGGER.warn("category_not_found: categoryId={}", id);
            return;
        }
        // Remove category from all products
        List<Product> products = productRepository.findAll().stream()
                .filter(p -> p.getCategories().stream().anyMatch(
                        c -> c.getId() != null && c.getId().equals(id)))
                .collect(Collectors.toList());
        int updatedProducts = 0;
        for (Product product : products) {
            boolean removed = product.getCategories()
                    .removeIf(c -> c.getId() != null && c.getId().equals(id));
            if (removed) {
                productRepository.save(product);
                updatedProducts++;
            }
        }
        // Remove category from all drafts
        List<Draft> drafts = draftRepository.findAll().stream()
                .filter(d -> d.getCategories().stream().anyMatch(
                        c -> c.getId() != null && c.getId().equals(id)))
                .collect(Collectors.toList());
        int updatedDrafts = 0;
        for (Draft draft : drafts) {
            boolean removed = draft.getCategories()
                    .removeIf(c -> c.getId() != null && c.getId().equals(id));
            if (removed) {
                draftRepository.save(draft);
                updatedDrafts++;
            }
        }
        // Now safe to delete the category itself
        categoryRepository.delete(category);
        LOGGER.info(
                "category_deleted: categoryId={}, "
                        + "updatedProducts={}, updatedDrafts={}",
                id, updatedProducts, updatedDrafts);
    }

    @Override
    @Transactional(readOnly = true)
    public Set<Category> findCategoriesByIds(Set<Long> ids) {
        Objects.requireNonNull(ids, "ids can't be null");
        LOGGER.info("categories_fetch_by_ids: count={}", ids.size());
        return ids.stream()
                .map(id -> categoryRepository.findById(id).orElse(null))
                .filter(Objects::nonNull).collect(Collectors.toSet());
    }

    // Add getCategoryByName to match V8 DAO
    @Transactional(readOnly = true)
    public Category getCategoryByName(String name) {
        Objects.requireNonNull(name, "category name can't be null");
        LOGGER.info("category_fetch_by_name");
        return categoryRepository.findAll().stream()
                .filter(c -> name.equals(c.getName())).findFirst().orElse(null);
    }

    @Override
    @Transactional
    public Draft saveDraft(User user, Product draftProduct) {
        Objects.requireNonNull(user, "user can't be null");
        LOGGER.info("draft_save_for_user: userId={}", user.getId());
        if (draftProduct == null) {
            draftRepository.deleteAll(draftRepository.findByUser(user));
            return null;
        } else {
            // Ensure productName is valid for Draft (min 2, max 200 chars)
            String validName = draftProduct.getProductName();
            if (validName == null || validName.length() < 2) {
                validName = "Draft product";
            } else if (validName.length() > 200) {
                validName = validName.substring(0, 200);
            }
            draftProduct.setProductName(validName);
            Draft draft = new Draft(draftProduct, user);
            return draftRepository.save(draft);
        }
    }

    @Override
    @Transactional
    public Product findDraft(User user) {
        Objects.requireNonNull(user, "user can't be null");
        LOGGER.info("draft_find_for_user: userId={}", user.getId());
        List<Draft> drafts = draftRepository.findByUser(user);
        if (drafts.isEmpty()) {
            return null;
        }
        if (drafts.size() > 1) {
            LOGGER.warn(
                    "multiple_drafts_found_for_user: userId={} action=delete_duplicates",
                    user.getId());
            // Keep only the first draft, delete the rest // TODO: why?
            for (int i = 1; i < drafts.size(); i++) {
                draftRepository.delete(drafts.get(i));
            }
        }
        return drafts.get(0).toProduct();
    }
}
