package com.demo.application.ui.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.demo.application.data.Availability;
import com.demo.application.data.Category;
import com.demo.application.data.Product;
import com.demo.application.service.AppDataCache;
import com.demo.application.service.ProductDataService;
import com.demo.application.service.UIDataCache;
import com.demo.application.service.UserService;
import com.vaadin.browserless.BrowserlessTest;
import com.vaadin.browserless.internal.Routes;
import com.vaadin.featurepack.ui.Vaadin8ComboBox;
import com.vaadin.featurepack.util.V8Utils;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.charts.Chart;
import com.vaadin.flow.component.charts.model.DataSeries;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.ListDataProvider;

/**
 * UI unit tests for the filtering logic added to {@link ProductView}.
 * <p>
 * The view starts on the MOCK data set which contains three products:
 * <ul>
 * <li>Book A — 12.99 €, AVAILABLE, stock 5, category {Books}</li>
 * <li>Gadget B — 99.00 €, COMING, stock 0, category {Electronics}</li>
 * <li>Book C — 7.50 €, DISCONTINUED, stock 2, category {Books,
 * Electronics}</li>
 * </ul>
 */
public class ProductViewFilterTest extends BrowserlessTest {

    /**
     * Disable Flow {@code @Route} auto-discovery; without this,
     * {@code MockVaadin.setup(...)} navigates to the empty path and Flow tries
     * to instantiate the {@code @Route}-annotated
     * {@link com.demo.application.ui.MainView}, which has no public no-arg
     * constructor.
     */
    @Override
    protected Routes discoverRoutes() {
        return new Routes();
    }

    private UI ui;
    private ProductDataService productDataService;
    private UserService userService;
    private UIDataCache uiDataCache;
    private AppDataCache appDataCache;
    private ProductView view;

    @BeforeEach
    public void setUp() {
        ui = UI.getCurrent();
        productDataService = mock(ProductDataService.class);
        userService = mock(UserService.class);
        uiDataCache = mock(UIDataCache.class);
        appDataCache = mock(AppDataCache.class);

        when(uiDataCache.getAppDataCache()).thenReturn(appDataCache);
        when(appDataCache.getProductDataService())
                .thenReturn(productDataService);
        when(appDataCache.getUserService()).thenReturn(userService);

        when(productDataService.getAllProducts())
                .thenReturn(createTestProducts());
        when(appDataCache.getProducts()).thenReturn(createTestProducts());

        view = new MockProductView(uiDataCache);
        V8Utils.setContent(ui, view);
    }

    // ── Helper accessors ───────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private Grid<Product> grid() {
        return $(Grid.class).id("products-grid");
    }

    /**
     * Finds a filter widget by id inside the grid's header rows.
     * <p>
     * Filter widgets live in {@link com.vaadin.flow.component.grid.HeaderRow}
     * cells, which are not part of the normal component child tree that
     * {@code $()} queries walk, so they must be located via the grid's own
     * header row/column API instead. Some cells (e.g. the price filter) hold a
     * layout with the actual field(s) nested inside, so the cell's component
     * subtree is searched recursively.
     */
    private <T extends com.vaadin.flow.component.Component> T filterComponent(
            String id, Class<T> type) {
        for (com.vaadin.flow.component.grid.HeaderRow row : grid()
                .getHeaderRows()) {
            for (Grid.Column<Product> column : grid().getColumns()) {
                com.vaadin.flow.component.Component cellComponent = row
                        .getCell(column).getComponent();
                if (cellComponent != null) {
                    com.vaadin.flow.component.Component found = findById(
                            cellComponent, id);
                    if (type.isInstance(found)) {
                        return type.cast(found);
                    }
                }
            }
        }
        return null;
    }

    private com.vaadin.flow.component.Component findById(
            com.vaadin.flow.component.Component root, String id) {
        if (id.equals(root.getId().orElse(null))) {
            return root;
        }
        for (com.vaadin.flow.component.Component child : root.getChildren()
                .toList()) {
            com.vaadin.flow.component.Component found = findById(child, id);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    private TextField nameFilter() {
        return filterComponent("filter-name", TextField.class);
    }

    private TextField priceMinFilter() {
        return filterComponent("filter-price-min", TextField.class);
    }

    private TextField priceMaxFilter() {
        return filterComponent("filter-price-max", TextField.class);
    }

    @SuppressWarnings("unchecked")
    private Vaadin8ComboBox<Availability> availabilityFilter() {
        return filterComponent("filter-availability", Vaadin8ComboBox.class);
    }

    private TextField stockMinFilter() {
        return filterComponent("filter-stock-min", TextField.class);
    }

    @SuppressWarnings("unchecked")
    private Vaadin8ComboBox<Category> categoryFilter() {
        return filterComponent("filter-category", Vaadin8ComboBox.class);
    }

    private Button clearFiltersButton() {
        return $(Button.class).id("clear-filters-btn");
    }

    // ── Filter widget existence ────────────────────────────────────────

    @Test
    public void filterRow_nameFieldExists() {
        assertNotNull(nameFilter(), "Name filter field should exist");
    }

    @Test
    public void filterRow_priceMinFieldExists() {
        assertNotNull(priceMinFilter(), "Price min filter field should exist");
    }

    @Test
    public void filterRow_priceMaxFieldExists() {
        assertNotNull(priceMaxFilter(), "Price max filter field should exist");
    }

    @Test
    public void filterRow_availabilityComboBoxExists() {
        assertNotNull(availabilityFilter(), "Availability filter should exist");
    }

    @Test
    public void filterRow_stockMinFieldExists() {
        assertNotNull(stockMinFilter(), "Stock min filter field should exist");
    }

    @Test
    public void filterRow_categoryComboBoxExists() {
        assertNotNull(categoryFilter(), "Category filter should exist");
    }

    @Test
    public void clearFiltersButton_exists() {
        assertNotNull(clearFiltersButton(),
                "Clear Filters button should exist");
    }

    // ── Name filter ────────────────────────────────────────────────────

    @Test
    public void nameFilter_matchesSubstring() {
        nameFilter().setValue("Book");
        // "Book A" and "Book C" match
        assertEquals(2, test(grid()).size(),
                "Two products should match 'Book'");
    }

    @Test
    public void nameFilter_isCaseInsensitive() {
        nameFilter().setValue("gadget");
        assertEquals(1, test(grid()).size(),
                "One product should match 'gadget'");
    }

    @Test
    public void nameFilter_noMatch_showsEmpty() {
        nameFilter().setValue("Nonexistent");
        assertEquals(0, test(grid()).size(),
                "No products should match 'Nonexistent'");
    }

    @Test
    public void nameFilter_empty_showsAll() {
        nameFilter().setValue("Book");
        assertEquals(2, test(grid()).size());
        nameFilter().setValue("");
        assertEquals(3, test(grid()).size(),
                "All products should show when filter is cleared");
    }

    @Test
    public void nameFilter_whitespaceOnly_showsAll() {
        nameFilter().setValue("   ");
        assertEquals(3, test(grid()).size(),
                "Whitespace-only filter should show all products");
    }

    // ── Price min filter ───────────────────────────────────────────────

    @Test
    public void priceMinFilter_filtersProductsBelowThreshold() {
        priceMinFilter().setValue("10");
        // Book A (12.99) and Gadget B (99.00) pass; Book C (7.50) does not
        assertEquals(2, test(grid()).size(),
                "Two products should have price >= 10");
    }

    @Test
    public void priceMinFilter_exactMatch_isInclusive() {
        priceMinFilter().setValue("12.99");
        // Book A (12.99) and Gadget B (99.00) pass
        assertEquals(2, test(grid()).size(),
                "Products with price exactly equal to min should pass");
    }

    @Test
    public void priceMinFilter_invalidInput_showsAll() {
        priceMinFilter().setValue("abc");
        assertEquals(3, test(grid()).size(),
                "Invalid price input should show all products");
    }

    @Test
    public void priceMinFilter_negativeInput_showsAll() {
        priceMinFilter().setValue("-5");
        assertEquals(3, test(grid()).size(),
                "Negative price input should be ignored and show all");
    }

    // ── Price max filter ───────────────────────────────────────────────

    @Test
    public void priceMaxFilter_filtersProductsAboveThreshold() {
        priceMaxFilter().setValue("50");
        // Book A (12.99) and Book C (7.50) pass; Gadget B (99.00) does not
        assertEquals(2, test(grid()).size(),
                "Two products should have price <= 50");
    }

    @Test
    public void priceMaxFilter_exactMatch_isInclusive() {
        priceMaxFilter().setValue("99.00");
        // All three pass
        assertEquals(3, test(grid()).size(),
                "Products with price exactly equal to max should pass");
    }

    // ── Price range filter ─────────────────────────────────────────────

    @Test
    public void priceRange_combinedMinAndMax() {
        priceMinFilter().setValue("10");
        priceMaxFilter().setValue("50");
        // Only Book A (12.99) passes
        assertEquals(1, test(grid()).size(),
                "Only Book A should be in the 10–50 range");
    }

    // ── Availability filter ────────────────────────────────────────────

    @Test
    public void availabilityFilter_available_showsOnlyAvailable() {
        availabilityFilter().setValue(Availability.AVAILABLE);
        assertEquals(1, test(grid()).size(), "One product should be AVAILABLE");
    }

    @Test
    public void availabilityFilter_coming_showsOnlyComing() {
        availabilityFilter().setValue(Availability.COMING);
        assertEquals(1, test(grid()).size(), "One product should be COMING");
    }

    @Test
    public void availabilityFilter_discontinued_showsOnlyDiscontinued() {
        availabilityFilter().setValue(Availability.DISCONTINUED);
        assertEquals(1, test(grid()).size(),
                "One product should be DISCONTINUED");
    }

    @Test
    public void availabilityFilter_null_showsAll() {
        availabilityFilter().setValue(Availability.AVAILABLE);
        assertEquals(1, test(grid()).size());
        availabilityFilter().setValue(null);
        assertEquals(3, test(grid()).size(),
                "Clearing availability filter should show all products");
    }

    // ── Stock min filter ───────────────────────────────────────────────

    @Test
    public void stockMinFilter_filtersProductsBelowThreshold() {
        stockMinFilter().setValue("3");
        // Only Book A (5) passes; Gadget B (0) and Book C (2) do not
        assertEquals(1, test(grid()).size(),
                "One product should have stock >= 3");
    }

    @Test
    public void stockMinFilter_zero_showsAll() {
        stockMinFilter().setValue("0");
        assertEquals(3, test(grid()).size(),
                "Min stock of 0 should show all products");
    }

    @Test
    public void stockMinFilter_exactMatch_isInclusive() {
        stockMinFilter().setValue("2");
        // Book A (5) and Book C (2) pass
        assertEquals(2, test(grid()).size(),
                "Products with stock exactly equal to min should pass");
    }

    @Test
    public void stockMinFilter_invalidInput_showsAll() {
        stockMinFilter().setValue("xyz");
        assertEquals(3, test(grid()).size(),
                "Invalid stock input should show all products");
    }

    @Test
    public void stockMinFilter_negativeInput_showsAll() {
        stockMinFilter().setValue("-1");
        assertEquals(3, test(grid()).size(),
                "Negative stock input should be ignored and show all");
    }

    // ── Category filter ────────────────────────────────────────────────

    @Test
    public void categoryFilter_booksCategory_showsMatchingProducts() {
        Category books = findCategoryByName("Books");
        assertNotNull(books, "Books category should be available");
        categoryFilter().setValue(books);
        // Book A {Books} and Book C {Books, Electronics}
        assertEquals(2, test(grid()).size(),
                "Two products should have the 'Books' category");
    }

    @Test
    public void categoryFilter_electronicsCategory_showsMatchingProducts() {
        Category electronics = findCategoryByName("Electronics");
        assertNotNull(electronics, "Electronics category should be available");
        categoryFilter().setValue(electronics);
        // Gadget B {Electronics} and Book C {Books, Electronics}
        assertEquals(2, test(grid()).size(),
                "Two products should have the 'Electronics' category");
    }

    @Test
    public void categoryFilter_null_showsAll() {
        Category books = findCategoryByName("Books");
        categoryFilter().setValue(books);
        assertEquals(2, test(grid()).size());
        categoryFilter().setValue(null);
        assertEquals(3, test(grid()).size(),
                "Clearing category filter should show all products");
    }

    // ── Combined filters ───────────────────────────────────────────────

    @Test
    public void combinedFilters_nameAndAvailability() {
        nameFilter().setValue("Book");
        availabilityFilter().setValue(Availability.AVAILABLE);
        // Only "Book A" matches both
        assertEquals(1, test(grid()).size(),
                "Only Book A should match name 'Book' + AVAILABLE");
    }

    @Test
    public void combinedFilters_nameAndPriceRange() {
        nameFilter().setValue("Book");
        priceMinFilter().setValue("10");
        // Book A (12.99) matches name and price; Book C (7.50) fails price
        assertEquals(1, test(grid()).size(),
                "Only Book A should match name 'Book' + price >= 10");
    }

    @Test
    public void combinedFilters_categoryAndStock() {
        Category electronics = findCategoryByName("Electronics");
        categoryFilter().setValue(electronics);
        stockMinFilter().setValue("1");
        // Book C has Electronics and stock 2; Gadget B has Electronics but
        // stock 0
        assertEquals(1, test(grid()).size(),
                "Only Book C should match 'Electronics' + stock >= 1");
    }

    @Test
    public void combinedFilters_allFiltersActive_narrowsToSingleProduct() {
        Category books = findCategoryByName("Books");
        nameFilter().setValue("Book A");
        priceMinFilter().setValue("10");
        priceMaxFilter().setValue("20");
        availabilityFilter().setValue(Availability.AVAILABLE);
        stockMinFilter().setValue("3");
        categoryFilter().setValue(books);
        assertEquals(1, test(grid()).size(),
                "Only Book A should pass all filters");
    }

    @Test
    public void combinedFilters_allFiltersActive_noMatch() {
        nameFilter().setValue("Gadget");
        availabilityFilter().setValue(Availability.AVAILABLE);
        // Gadget B is COMING, not AVAILABLE
        assertEquals(0, test(grid()).size(),
                "No products should match conflicting filters");
    }

    // ── Clear filters ──────────────────────────────────────────────────

    @Test
    public void clearFilters_resetsAllFiltersAndShowsAllProducts() {
        // Apply several filters
        nameFilter().setValue("Book");
        availabilityFilter().setValue(Availability.AVAILABLE);
        assertEquals(1, test(grid()).size());

        // Clear all
        test(clearFiltersButton()).click();

        assertEquals(3, test(grid()).size(),
                "All products should show after clearing filters");
    }

    @Test
    public void clearFilters_resetsFilterFieldValues() {
        nameFilter().setValue("test");
        priceMinFilter().setValue("10");
        priceMaxFilter().setValue("50");
        stockMinFilter().setValue("3");

        test(clearFiltersButton()).click();

        assertEquals("", nameFilter().getValue(),
                "Name filter should be empty");
        assertEquals("", priceMinFilter().getValue(),
                "Price min filter should be empty");
        assertEquals("", priceMaxFilter().getValue(),
                "Price max filter should be empty");
        assertEquals("", stockMinFilter().getValue(),
                "Stock min filter should be empty");
    }

    // ── Data set switching with filters ────────────────────────────────

    @Test
    public void switchDataSet_reappliesActiveFilters() {
        // Apply a name filter on MOCK data
        nameFilter().setValue("Book");
        assertEquals(2, test(grid()).size(), "Should show 2 on MOCK");

        // Switch to DATABASE
        Button switchButton = $(Button.class).withCaption("Switch data set")
                .first();
        test(switchButton).click();

        // Same filter should still be active on DATABASE data
        // (database test data also has "Book A" and "Book C")
        assertEquals(2, test(grid()).size(),
                "Name filter should be re-applied after switch");
    }

    @Test
    public void switchDataSet_andBack_filtersStillActive() {
        nameFilter().setValue("Gadget");
        assertEquals(1, test(grid()).size());

        // Switch to DATABASE, then back to MOCK
        Button switchButton = $(Button.class).withCaption("Switch data set")
                .first();
        test(switchButton).click();
        test(switchButton).click();

        assertEquals(1, test(grid()).size(),
                "Filter should still be active after toggling back");
    }

    // ── Pie chart synchronisation ──────────────────────────────────────

    @Test
    public void filter_updatesPieChart() {
        Chart chart = $(Chart.class).first();
        assertNotNull(chart, "Pie chart should exist");

        // Apply filter that shows only 1 product
        availabilityFilter().setValue(Availability.AVAILABLE);

        // Pie chart series should be updated (not empty)
        DataSeries series = (DataSeries) chart.getConfiguration().getSeries()
                .get(0);
        assertNotNull(series,
                "Pie chart should have a data series after filtering");
        // The single matching product (Book A, stock 5, category Books) should
        // produce exactly one data point.
        assertEquals(1, series.getData().size(),
                "Pie chart should show one category for filtered data");
    }

    @Test
    public void clearFilters_updatesPieChart() {
        Chart chart = $(Chart.class).first();
        availabilityFilter().setValue(Availability.AVAILABLE);

        DataSeries seriesFiltered = (DataSeries) chart.getConfiguration()
                .getSeries().get(0);
        int filteredSize = seriesFiltered.getData().size();

        test(clearFiltersButton()).click();

        DataSeries seriesAll = (DataSeries) chart.getConfiguration().getSeries()
                .get(0);
        // With all products showing, there are 2 categories (Books and
        // Electronics)
        assertEquals(2, seriesAll.getData().size(),
                "Pie chart should reflect all categories after clearing");
    }

    // ── Edge cases ─────────────────────────────────────────────────────

    @Test
    public void priceMinFilter_blank_afterPreviousValue_showsAll() {
        priceMinFilter().setValue("50");
        assertEquals(1, test(grid()).size()); // only Gadget B
        priceMinFilter().setValue("");
        assertEquals(3, test(grid()).size(),
                "Clearing price min should show all products");
    }

    @Test
    public void stockMinFilter_blank_afterPreviousValue_showsAll() {
        stockMinFilter().setValue("5");
        assertEquals(1, test(grid()).size()); // only Book A
        stockMinFilter().setValue("");
        assertEquals(3, test(grid()).size(),
                "Clearing stock min should show all products");
    }

    // ── Test data ──────────────────────────────────────────────────────

    /**
     * Finds a category by name from the category filter's combo box items.
     *
     * @param name
     *            the category name to search for
     * @return the matching Category, or {@code null}
     */
    @SuppressWarnings("unchecked")
    private Category findCategoryByName(String name) {
        Vaadin8ComboBox<Category> combo = categoryFilter();
        // The ComboBox uses a ListDataProvider; fetch its items
        return ((ListDataProvider<Category>) combo.getDataProvider()).getItems()
                .stream().filter(cat -> name.equals(cat.getName())).findFirst()
                .orElse(null);
    }

    /**
     * Creates a small set of test products matching the mock data in
     * {@code ProductView.sortedProducts()}.
     *
     * @return list of test products
     */
    private List<Product> createTestProducts() {
        List<Product> products = new ArrayList<>();
        Category cat1 = new Category();
        cat1.setName("Books");
        Category cat2 = new Category();
        cat2.setName("Electronics");

        Product p1 = new Product();
        p1.setProductName("Book A");
        p1.setPrice(new BigDecimal("12.99"));
        p1.setAvailability(Availability.AVAILABLE);
        p1.setStockCount(5);
        p1.setCategories(new HashSet<>(Arrays.asList(cat1)));

        Product p2 = new Product();
        p2.setProductName("Gadget B");
        p2.setPrice(new BigDecimal("99.00"));
        p2.setAvailability(Availability.COMING);
        p2.setStockCount(0);
        p2.setCategories(new HashSet<>(Arrays.asList(cat2)));

        Product p3 = new Product();
        p3.setProductName("Book C");
        p3.setPrice(new BigDecimal("7.50"));
        p3.setAvailability(Availability.DISCONTINUED);
        p3.setStockCount(2);
        p3.setCategories(new HashSet<>(Arrays.asList(cat1, cat2)));

        products.add(p1);
        products.add(p2);
        products.add(p3);
        return products;
    }
}
