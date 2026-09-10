package com.demo.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.demo.application.data.AbstractEntity;
import com.demo.application.data.Availability;
import com.demo.application.data.Category;
import com.demo.application.data.Draft;
import com.demo.application.data.Product;
import com.demo.application.data.User;
import com.demo.application.data.User.Role;
import com.demo.application.repository.CategoryRepository;
import com.demo.application.repository.DraftRepository;
import com.demo.application.repository.ProductRepository;
import com.demo.application.repository.UserRepository;
import com.demo.application.service.impl.ProductDataServiceImpl;

/**
 * Unit tests for {@link ProductDataService}, covering product CRUD, category
 * CRUD (including duplicate-name detection and cascading delete), and draft
 * lifecycle (save, find, duplicate cleanup).
 */
public class ProductDataServiceTest {

    private ProductDataServiceImpl service;
    private ProductRepository productRepository;
    private CategoryRepository categoryRepository;
    private DraftRepository draftRepository;
    private UserRepository userRepository;

    @BeforeEach
    public void setUp() {
        productRepository = mock(ProductRepository.class);
        categoryRepository = mock(CategoryRepository.class);
        draftRepository = mock(DraftRepository.class);
        userRepository = mock(UserRepository.class);
        service = new ProductDataServiceImpl(productRepository,
                categoryRepository, draftRepository, userRepository);

        // return the same instance that was passed in
        when(productRepository.save(any(Product.class)))
                .thenAnswer(i -> i.getArguments()[0]);
        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(i -> i.getArguments()[0]);
        when(draftRepository.save(any(Draft.class)))
                .thenAnswer(i -> i.getArguments()[0]);
        when(userRepository.save(any(User.class)))
                .thenAnswer(i -> i.getArguments()[0]);
    }

    @AfterEach
    public void after() {
        // make sure that there were no unexpected repository interactions
        verifyNoMoreInteractions(productRepository);
        verifyNoMoreInteractions(categoryRepository);
        verifyNoMoreInteractions(draftRepository);
        verifyNoMoreInteractions(userRepository);

        // Note: if a test should verify that some action didn't happen, verify
        // that within the test method for the sake of clarity regardless. These
        // checks should only be a failsafe.
    }

    // ---------------------------------------------------------------
    // getAllProducts
    // ---------------------------------------------------------------

    @Test
    public void getAllProducts_delegatesToRepository() {
        Product product = createProduct(1L, "Book A");
        when(productRepository.findAll()).thenReturn(Arrays.asList(product));

        Collection<Product> result = service.getAllProducts();

        assertEquals(1, result.size());
        assertTrue(result.contains(product));

        verify(productRepository).findAll();
    }

    @Test
    public void getAllProducts_emptyList() {
        when(productRepository.findAll()).thenReturn(Collections.emptyList());

        Collection<Product> result = service.getAllProducts();

        assertTrue(result.isEmpty());

        verify(productRepository).findAll();
    }

    // ---------------------------------------------------------------
    // getAllCategories
    // ---------------------------------------------------------------

    @Test
    public void getAllCategories_delegatesToRepository() {
        Category category = createCategory(1L, "Fiction");
        when(categoryRepository.findAll()).thenReturn(Arrays.asList(category));

        Collection<Category> result = service.getAllCategories();

        assertEquals(1, result.size());
        assertTrue(result.contains(category));

        verify(categoryRepository).findAll();
    }

    // ---------------------------------------------------------------
    // getAllCategoriesAndProducts
    // ---------------------------------------------------------------

    @Test
    public void getAllCategoriesAndProducts_returnsSnapshotOfProductsAndCategories() {
        Product product = createProduct(1L, "Book A");
        Category category = createCategory(1L, "Fiction");
        when(productRepository.findAll()).thenReturn(Arrays.asList(product));
        when(categoryRepository.findAll())
                .thenReturn(Arrays.asList(category));

        Map<Class<? extends AbstractEntity>, List<? extends AbstractEntity>> result = service
                .getAllCategoriesAndProducts();

        assertEquals(2, result.size());
        assertTrue(result.get(Product.class).contains(product));
        assertTrue(result.get(Category.class).contains(category));

        verify(productRepository).findAll();
        verify(categoryRepository).findAll();
    }

    // ---------------------------------------------------------------
    // updateProduct
    // ---------------------------------------------------------------

    @Test
    public void updateProduct_rejectsNullProduct() {
        assertThrows(NullPointerException.class,
                () -> service.updateProduct(null));
    }

    @Test
    public void updateProduct_rejectsNullProductName() {
        Product product = new Product();
        product.setProductName(null);
        assertThrows(NullPointerException.class,
                () -> service.updateProduct(product));
    }

    @Test
    public void updateProduct_savesAndReturns() {
        Product product = createProduct(null, "New Book");

        Product result = service.updateProduct(product);

        assertEquals(product, result);
        verify(productRepository).save(product);
    }

    @Test
    public void updateProduct_updatesExistingProduct() {
        Product existing = createProduct(1L, "Old Name");
        Product update = createProduct(1L, "New Name");
        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));

        Product result = service.updateProduct(update);

        // confirm that the returned instance is the one that findById returned
        assertSame(existing, result);
        assertEquals("New Name", result.getProductName());
        verify(productRepository).findById(1L);
        verify(productRepository).save(existing);
    }

    @Test
    public void updateProduct_throwsWhenExistingNotFound() {
        Product update = createProduct(99L, "New Name");
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        try {
            assertThrows(IllegalArgumentException.class,
                    () -> service.updateProduct(update));
        } finally {
            verify(productRepository).findById(99L);
            // confirm that save was NOT called
            verify(productRepository, never()).save(any(Product.class));
        }
    }

    // ---------------------------------------------------------------
    // getProductById
    // ---------------------------------------------------------------

    @Test
    public void getProductById_rejectsNullId() {
        assertThrows(NullPointerException.class,
                () -> service.getProductById(null));
    }

    @Test
    public void getProductById_returnsProductWhenFound() {
        Product product = createProduct(1L, "Book A");
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        Product result = service.getProductById(1L);

        assertNotNull(result);
        assertEquals("Book A", result.getProductName());

        verify(productRepository).findById(1L);
    }

    @Test
    public void getProductById_returnsNullWhenNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        Product result = service.getProductById(99L);

        assertNull(result);

        verify(productRepository).findById(99L);
    }

    // ---------------------------------------------------------------
    // deleteProduct
    // ---------------------------------------------------------------

    @Test
    public void deleteProduct_rejectsNullId() {
        assertThrows(NullPointerException.class,
                () -> service.deleteProduct(null));
        verify(productRepository, never()).findById(any(Long.class));
        verify(productRepository, never()).delete(any(Product.class));
    }

    @Test
    public void deleteProduct_throwsWhenNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.deleteProduct(99L));
        verify(productRepository).findById(99L);
        verify(productRepository, never()).delete(any(Product.class));
    }

    @Test
    public void deleteProduct_deletesExistingProduct() {
        Product product = createProduct(1L, "Book A");
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        service.deleteProduct(1L);

        verify(productRepository).findById(1L);
        verify(productRepository).delete(product);
    }

    // ---------------------------------------------------------------
    // updateCategory
    // ---------------------------------------------------------------

    @Test
    public void updateCategory_rejectsNullCategory() {
        assertThrows(NullPointerException.class,
                () -> service.updateCategory(null));
        // confirm that save was NOT called
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    public void updateCategory_rejectsNullName() {
        Category category = new Category();
        category.setName(null);
        assertThrows(NullPointerException.class,
                () -> service.updateCategory(category));
        // confirm that save was NOT called
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    public void updateCategory_savesNewCategory() {
        Category category = createCategory(null, "Science");
        when(categoryRepository.findAll()).thenReturn(Collections.emptyList());
        // categoryRepository.save is already stubbed in setUp()

        Category result = service.updateCategory(category);

        assertEquals(category, result);
        verify(categoryRepository).save(category);

        verify(categoryRepository).findAll();
    }

    @Test
    public void updateCategory_rejectsDuplicateNameForNewCategory() {
        Category existing = createCategory(1L, "Science");
        Category duplicate = createCategory(null, "Science");
        when(categoryRepository.findAll()).thenReturn(Arrays.asList(existing));

        assertThrows(IllegalArgumentException.class,
                () -> service.updateCategory(duplicate));
        verify(categoryRepository).findAll();

        // confirm that save was NOT called
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    public void updateCategory_rejectsDuplicateNameForExistingCategory() {
        // different identity but same name
        Category existing = createCategory(1L, "Science");
        Category differentExisting = createCategory(2L, "Science");

        assertNotEquals(existing, differentExisting);

        when(categoryRepository.findAll()).thenReturn(Arrays.asList(existing));
        when(categoryRepository.findById(2L))
                .thenReturn(Optional.of(differentExisting));
        // categoryRepository.save is already stubbed in setUp()

        assertThrows(IllegalArgumentException.class,
                () -> service.updateCategory(differentExisting));
        verify(categoryRepository).findAll();
        verify(categoryRepository, never()).findById(2L);

        // confirm that save was NOT called
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    public void updateCategory_allowsSameNameForDifferentInstanceOfExistingCategory() {
        Category existing = createCategory(1L, "Science");
        Category differentInstance = createCategory(1L, "Science");

        assertEquals(existing, differentInstance);
        assertNotSame(existing, differentInstance);

        when(categoryRepository.findAll()).thenReturn(Arrays.asList(existing));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(existing));
        // categoryRepository.save is already stubbed in setUp()

        Category result = service.updateCategory(differentInstance);

        // confirm that the returned instance is the one that findById returned
        assertSame(existing, result);
        verify(categoryRepository).save(existing);

        verify(categoryRepository).findAll();
        verify(categoryRepository).findById(1L);
    }

    @Test
    public void updateCategory_allowsDifferentNameForDifferentInstanceOfExistingCategory() {
        Category existing = createCategory(1L, "Science");
        Category differentInstance = createCategory(1L, "Romance");

        assertEquals(existing, differentInstance);
        assertNotSame(existing, differentInstance);

        when(categoryRepository.findAll()).thenReturn(Arrays.asList(existing));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(existing));
        // categoryRepository.save is already stubbed in setUp()

        Category result = service.updateCategory(differentInstance);

        // confirm that the returned instance is the one that findById returned
        assertSame(existing, result);
        // confirm that the name was updated on the existing instance
        assertEquals("Romance", result.getName());
        verify(categoryRepository).save(existing);

        verify(categoryRepository).findAll();
        verify(categoryRepository).findById(1L);
    }

    @Test
    public void updateCategory_throwsWhenExistingNotFound() {
        Category update = createCategory(99L, "Science");
        when(categoryRepository.findAll()).thenReturn(Collections.emptyList());
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        try {
            assertThrows(IllegalArgumentException.class,
                    () -> service.updateCategory(update));
        } finally {
            verify(categoryRepository).findAll();
            verify(categoryRepository).findById(99L);
            // confirm that save was NOT called
            verify(categoryRepository, never()).save(any(Category.class));
        }
    }

    // ---------------------------------------------------------------
    // deleteCategory — cascading removal
    // ---------------------------------------------------------------

    @Test
    public void deleteCategory_rejectsNullId() {
        assertThrows(NullPointerException.class,
                () -> service.deleteCategory(null));
        // confirm that delete was NOT called
        verify(categoryRepository, never()).delete(any(Category.class));
    }

    @Test
    public void deleteCategory_silentWhenNotFound() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        // Should not throw
        service.deleteCategory(99L);

        verify(categoryRepository).findById(99L);
        verify(categoryRepository, never()).delete(any(Category.class));
    }

    @Test
    public void deleteCategory_removesFromProductsAndDrafts() {
        Category catToDelete = createCategory(10L, "Old Category");
        Category otherCat = createCategory(20L, "Other Category");

        // Product referencing the category to delete
        Product product = createProduct(1L, "Book A");
        Set<Category> productCats = new HashSet<>(
                Arrays.asList(catToDelete, otherCat));
        product.setCategories(productCats);

        // Draft referencing the category to delete
        User user = new User(1L, "Admin", "hash", Role.ADMIN);
        Draft draft = new Draft();
        draft.setId(100L);
        draft.setUser(user);
        draft.setProductName("Draft Book");
        Set<Category> draftCats = new HashSet<>(Arrays.asList(catToDelete));
        draft.setCategories(draftCats);

        when(categoryRepository.findById(10L))
                .thenReturn(Optional.of(catToDelete));
        when(productRepository.findAll()).thenReturn(Arrays.asList(product));
        when(draftRepository.findAll()).thenReturn(Arrays.asList(draft));

        service.deleteCategory(10L);

        verify(categoryRepository).findById(10L);
        verify(productRepository).findAll();
        verify(draftRepository).findAll();

        // Category should have been removed from the product
        assertEquals(1, product.getCategories().size(),
                "Product should only have the other category left");
        assertTrue(product.getCategories().contains(otherCat));
        verify(productRepository).save(product);

        // Category should have been removed from the draft
        assertTrue(draft.getCategories().isEmpty(),
                "Draft categories should be empty");
        verify(draftRepository).save(draft);

        // Finally, the category itself is deleted
        verify(categoryRepository).delete(catToDelete);
    }

    @Test
    public void deleteCategory_noProductsOrDraftsAffected() {
        Category catToDelete = createCategory(10L, "Lonely Category");

        // No products or drafts reference this category
        Product unrelated = createProduct(1L, "Book A");
        unrelated.setCategories(new HashSet<>());

        when(categoryRepository.findById(10L))
                .thenReturn(Optional.of(catToDelete));
        when(productRepository.findAll()).thenReturn(Arrays.asList(unrelated));
        when(draftRepository.findAll()).thenReturn(Collections.emptyList());

        service.deleteCategory(10L);

        verify(categoryRepository).findById(10L);
        verify(productRepository).findAll();
        verify(draftRepository).findAll();

        // Product was not modified, so it should not be saved
        verify(productRepository, never()).save(any(Product.class));
        verify(categoryRepository).delete(catToDelete);
    }

    // ---------------------------------------------------------------
    // findCategoriesByIds
    // ---------------------------------------------------------------

    @Test
    public void findCategoriesByIds_rejectsNullSet() {
        assertThrows(NullPointerException.class,
                () -> service.findCategoriesByIds(null));
        // confirm that findById was NOT called
        verify(categoryRepository, never()).findById(any(Long.class));
    }

    @Test
    public void findCategoriesByIds_emptySet() {
        Set<Category> result = service
                .findCategoriesByIds(Collections.emptySet());

        assertTrue(result.isEmpty());
        verify(categoryRepository, never()).findById(any(Long.class));
    }

    @Test
    public void findCategoriesByIds_filtersOutMissing() {
        Category found = createCategory(1L, "Fiction");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(found));
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        Set<Long> ids = new HashSet<>(Arrays.asList(1L, 99L));
        Set<Category> result = service.findCategoriesByIds(ids);

        assertEquals(1, result.size());
        assertTrue(result.contains(found));
        verify(categoryRepository, times(2)).findById(any(Long.class));
    }

    // ---------------------------------------------------------------
    // getCategoryByName
    // ---------------------------------------------------------------

    @Test
    public void getCategoryByName_rejectsNullName() {
        try {
            assertThrows(NullPointerException.class,
                    () -> service.getCategoryByName(null));
        } finally {
            verify(categoryRepository, never()).findAll();
        }
    }

    @Test
    public void getCategoryByName_returnsMatchingCategory() {
        Category fiction = createCategory(1L, "Fiction");
        Category romance = createCategory(2L, "Romance");
        when(categoryRepository.findAll())
                .thenReturn(Arrays.asList(fiction, romance));

        Category result = service.getCategoryByName("Romance");

        assertSame(romance, result);
        verify(categoryRepository).findAll();
    }

    @Test
    public void getCategoryByName_returnsNullWhenNotFound() {
        Category fiction = createCategory(1L, "Fiction");
        when(categoryRepository.findAll()).thenReturn(Arrays.asList(fiction));

        Category result = service.getCategoryByName("Missing");

        assertNull(result);
        verify(categoryRepository).findAll();
    }

    // ---------------------------------------------------------------
    // saveDraft
    // ---------------------------------------------------------------

    @Test
    public void saveDraft_rejectsNullUser() {
        Product product = createProduct(1L, "Book A");
        assertThrows(NullPointerException.class,
                () -> service.saveDraft(null, product));
        // confirm that save was NOT called
        verify(draftRepository, never()).save(any(Draft.class));
    }

    @Test
    public void saveDraft_nullProductDeletesExistingDrafts() {
        User user = new User(1L, "Admin", "hash", Role.ADMIN);
        Draft existingDraft = new Draft();
        existingDraft.setId(100L);
        when(draftRepository.findByUser(user))
                .thenReturn(Arrays.asList(existingDraft));

        service.saveDraft(user, null);

        verify(draftRepository).findByUser(user);
        verify(draftRepository).deleteAll(Arrays.asList(existingDraft));
        verify(draftRepository, never()).save(any(Draft.class));
    }

    @Test
    public void saveDraft_savesValidProductAsDraft() {
        User user = new User(1L, "Admin", "hash", Role.ADMIN);
        Product product = createProduct(5L, "Actual Product");

        Draft draft = service.saveDraft(user, product);

        verify(draftRepository).save(draft);
        verify(productRepository, never()).save(any(Product.class));
        assertEquals("Actual Product", draft.getProductName());
        assertEquals(user, draft.getUser());
    }

    @Test
    public void saveDraft_nullProductNameIsReplacedWithDefault() {
        User user = new User(1L, "Admin", "hash", Role.ADMIN);
        Product product = createProduct(null, null);

        Draft draft = service.saveDraft(user, product);

        verify(draftRepository).save(draft);
        assertEquals("Draft product", draft.getProductName());
    }

    @Test
    public void saveDraft_shortProductNameIsReplacedWithDefault() {
        User user = new User(1L, "Admin", "hash", Role.ADMIN);
        Product product = createProduct(null, "X");

        Draft draft = service.saveDraft(user, product);

        verify(draftRepository).save(draft);
        assertEquals("Draft product", draft.getProductName());
    }

    @Test
    public void saveDraft_longProductNameIsTruncated() {
        User user = new User(1L, "Admin", "hash", Role.ADMIN);
        // Build a name that is 210 characters long
        StringBuilder longName = new StringBuilder();
        for (int i = 0; i < 210; i++) {
            longName.append('A');
        }
        Product product = createProduct(null, longName.toString());

        Draft draft = service.saveDraft(user, product);

        verify(draftRepository).save(draft);
        assertEquals(longName.substring(0, 200), draft.getProductName(),
                "Product name should be truncated to 200 chars");
    }

    // ---------------------------------------------------------------
    // findDraft
    // ---------------------------------------------------------------

    @Test
    public void findDraft_rejectsNullUser() {
        assertThrows(NullPointerException.class,
                () -> service.findDraft(null));
        // confirm that findByUser was NOT called
        verify(draftRepository, never()).findByUser(any(User.class));
    }

    @Test
    public void findDraft_returnsNullWhenNoDrafts() {
        User user = new User(1L, "Admin", "hash", Role.ADMIN);
        when(draftRepository.findByUser(user))
                .thenReturn(Collections.emptyList());

        Product result = service.findDraft(user);

        assertNull(result);
        verify(draftRepository).findByUser(user);
    }

    @Test
    public void findDraft_returnsSingleDraft() {
        User user = new User(1L, "Admin", "hash", Role.ADMIN);
        Product original = createProduct(5L, "Draft Book");
        Draft draft = new Draft(original, user);
        when(draftRepository.findByUser(user)).thenReturn(Arrays.asList(draft));

        Product result = service.findDraft(user);

        assertNotNull(result);
        assertEquals("Draft Book", result.getProductName());
        verify(draftRepository).findByUser(user);
    }

    @Test
    public void findDraft_deletesExtraDraftsAndReturnsFirst() {
        User user = new User(1L, "Admin", "hash", Role.ADMIN);
        Product product1 = createProduct(5L, "Draft 1");
        Product product2 = createProduct(6L, "Draft 2");
        Draft draft1 = new Draft(product1, user);
        Draft draft2 = new Draft(product2, user);
        draft2.setId(200L);
        when(draftRepository.findByUser(user))
                .thenReturn(Arrays.asList(draft1, draft2));

        Product result = service.findDraft(user);

        assertNotNull(result);
        assertEquals("Draft 1", result.getProductName());
        verify(draftRepository).findByUser(user);
        // The second draft should be deleted
        verify(draftRepository).delete(draft2);
        // The first draft should NOT be deleted
        verify(draftRepository, never()).delete(draft1);
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------

    private static Product createProduct(Long id, String name) {
        Product product = new Product();
        product.setId(id);
        product.setProductName(name);
        product.setPrice(BigDecimal.valueOf(9.99));
        product.setAvailability(Availability.AVAILABLE);
        product.setStockCount(10);
        return product;
    }

    private static Category createCategory(Long id, String name) {
        Category category = new Category();
        category.setId(id);
        category.setName(name);
        return category;
    }
}
