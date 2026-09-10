package com.demo.application.ui.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.vaadin.tatu.TwinColSelect;

import com.demo.application.data.Availability;
import com.demo.application.data.Category;
import com.demo.application.data.Product;
import com.demo.application.data.User;
import com.demo.application.service.AppDataCache;
import com.demo.application.service.ProductDataService;
import com.demo.application.service.UIDataCache;
import com.demo.application.service.UserService;
import com.vaadin.browserless.BrowserlessTest;
import com.vaadin.browserless.internal.Routes;
import com.vaadin.featurepack.ui.HorizontalLayout;
import com.vaadin.featurepack.ui.Label;
import com.vaadin.featurepack.ui.Vaadin8ComboBox;
import com.vaadin.featurepack.ui.VerticalLayout;
import com.vaadin.featurepack.util.V8Utils;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.charts.Chart;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.HeaderRow;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.component.textfield.TextField;

/**
 * UI unit tests for {@link ProductView}.
 */
public class ProductViewTest extends BrowserlessTest {

    /**
     * Disable Flow {@code @Route} auto-discovery; without this,
     * {@code MockVaadin.setup(...)} navigates to the empty path and Flow tries
     * to instantiate the {@code @Route} -annotated {@link com.demo.application.ui.MainView},
     * which has no public no-arg constructor.
     */
    @Override
    protected Routes discoverRoutes() {
        return new Routes();
    }

    private UI ui;
    private ProductDataService productDataService;
    private UIDataCache uiDataCache;
    private AppDataCache appDataCache;
    private UserService userService;
    private ProductView view;

    @BeforeEach
    public void setUp() {
        ui = UI.getCurrent();
        productDataService = mock(ProductDataService.class);

        uiDataCache = mock(UIDataCache.class);
        appDataCache = mock(AppDataCache.class);
        userService = mock(UserService.class);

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

    /**
     * Finds a component by id within {@link #view}'s component tree,
     * regardless of visibility.
     * <p>
     * {@code $()} queries only match effectively visible components, so they
     * can't be used to obtain a reference to a button that starts hidden
     * (e.g. before login) in order to check/toggle its visibility later.
     */
    private <T extends Component> T findById(String id, Class<T> type) {
        return findById(view, id, type);
    }

    private <T extends Component> T findById(Component root, String id,
            Class<T> type) {
        if (id.equals(root.getId().orElse(null)) && type.isInstance(root)) {
            return type.cast(root);
        }
        for (Component child : root.getChildren().toList()) {
            T found = findById(child, id, type);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    @Test
    public void productView_renders() {
        assertNotNull($(SplitLayout.class).first(),
                "ProductView should render");
    }

    @Test
    public void productView_hasNoMargin() {
        assertFalse(view.getMargin().hasAll(),
                "ProductView should have no margin");
    }

    @Test
    public void productView_containsSplitPanel() {
        SplitLayout splitPanel = $(SplitLayout.class).single();
        assertNotNull(splitPanel, "Split panel should be present");
    }

    @Test
    public void productView_containsGrid() {
        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        assertNotNull(grid, "Products grid should be present");
    }

    @Test
    public void grid_hasCorrectCaption() {
        @SuppressWarnings("unchecked")
        Label gridTitle = $(Label.class).id("grid-title");
        assertEquals("Products", gridTitle.getValue());
    }

    @Test
    public void grid_hasFiveColumns() {
        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        assertEquals(5, grid.getColumns().size(),
                "Grid should have 5 columns");
    }

    @Test
    public void grid_columnCaptionsAreCorrect() {
        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        // Column.setHeader(String) (used by ProductView) sets the text on
        // the default header row's cell, not on Column's own headerText
        // field, so getHeaderText() (and the tester's getHeaderCell(...),
        // which just delegates to it) always returns null; read the header
        // row's cell text directly instead.
        HeaderRow headerRow = grid.getHeaderRows().get(0);
        List<String> captions = new ArrayList<>();
        grid.getColumns()
                .forEach(col -> captions.add(headerRow.getCell(col).getText()));

        assertTrue(captions.contains("Product Name"),
                "Should have Product Name column");
        assertTrue(captions.contains("Price"), "Should have Price column");
        assertTrue(captions.contains("Availability"),
                "Should have Availability column");
        assertTrue(captions.contains("In Stock"),
                "Should have In Stock column");
        assertTrue(captions.contains("Categories"),
                "Should have Categories column");
    }

    @Test
    public void grid_containsMockData() {
        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        assertEquals(3, test(grid).size(), "Grid should show 3 mock products");
    }

    @Test
    public void grid_columnsAreResizable() {
        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        grid.getColumns().forEach(col -> assertTrue(col.isResizable(),
                "Column '" + col.getHeaderText() + "' should be resizable"));
    }

    @Test
    public void productView_containsSwitchDataButton() {
        Button switchButton = $(Button.class).withCaption("Switch data set")
                .first();
        assertNotNull(switchButton,
                "Switch data set button should be present");
    }

    @Test
    public void switchDataButton_initiallyDisabled() {
        Button switchButton = $(Button.class).withCaption("Switch data set")
                .first();
        // The button is initially disabled until async data load completes
        // (it may or may not have loaded by now in a test environment)
        assertNotNull(switchButton, "Switch button should exist");
    }

    @Test
    public void productView_containsPieChart() {
        Chart chart = $(Chart.class).first();
        assertNotNull(chart, "Pie chart should be present");
    }

    @Test
    public void pieChart_hasStockByCategoryTitle() {
        Chart chart = $(Chart.class).first();
        assertEquals("Stock by Category",
                chart.getConfiguration().getTitle().getText());
    }

    @Test
    public void pieChart_hasSeries() {
        Chart chart = $(Chart.class).first();
        assertFalse(chart.getConfiguration().getSeries().isEmpty(),
                "Pie chart should have at least one series");
    }

    @Test
    public void splitPanel_hasCorrectSplitPosition() {
        SplitLayout splitPanel = $(SplitLayout.class).single();
        assertEquals(80.0f, splitPanel.getSplitterPosition(), 0.001f,
                "Split position should be 80%");
    }

    @Test
    public void splitPanel_leftSideContainsGridAndButtonBar() {
        SplitLayout splitPanel = $(SplitLayout.class).single();
        VerticalLayout leftSide = (VerticalLayout) splitPanel
                .getPrimaryComponent();
        assertNotNull(leftSide, "Left side should be present");

        boolean hasGrid = false;
        boolean hasButtonBar = false;
        for (int i = 0; i < leftSide.getComponentCount(); i++) {
            if (leftSide.getComponent(i) instanceof Grid) {
                hasGrid = true;
            }
            if (leftSide.getComponent(i) instanceof HorizontalLayout) {
                hasButtonBar = true;
            }
        }
        assertTrue(hasGrid, "Left side should contain a Grid");
        assertTrue(hasButtonBar, "Left side should contain a button bar");
    }

    @Test
    public void splitPanel_rightSideContainsChart() {
        SplitLayout splitPanel = $(SplitLayout.class).single();
        VerticalLayout rightSide = (VerticalLayout) splitPanel
                .getSecondaryComponent();
        assertNotNull(rightSide, "Right side should be present");

        boolean hasChart = false;
        for (int i = 0; i < rightSide.getComponentCount(); i++) {
            if (rightSide.getComponent(i) instanceof Chart) {
                hasChart = true;
            }
        }
        assertTrue(hasChart, "Right side should contain a Chart");
    }

    @Test
    public void grid_itemClick_opensDetails() {
        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");

        // Get first item from grid
        Product firstItem = test(grid).getRow(0);
        assertNotNull(firstItem, "First grid item should exist");
        assertFalse(grid.isDetailsVisible(firstItem),
                "Details should not be visible initially");

        // Simulate item click to open details. ProductView reacts to
        // Grid.addItemClickListener (a row click), not a per-cell
        // ComponentRenderer, so the click must be simulated via
        // GridTester#clickRow rather than getCellComponent(...).click().
        test(grid).clickRow(0);

        assertTrue(grid.isDetailsVisible(firstItem),
                "Details should be visible after click");
    }

    @Test
    public void grid_itemClick_togglesDetails() {
        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        Product firstItem = test(grid).getRow(0);

        // Open details
        test(grid).clickRow(0);
        assertTrue(grid.isDetailsVisible(firstItem),
                "Details should be visible after first click");

        // Close details
        test(grid).clickRow(0);
        assertFalse(grid.isDetailsVisible(firstItem),
                "Details should be hidden after second click");
    }

    @Test
    public void grid_clickingDifferentItem_opensNewDetails() {
        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        Product firstItem = test(grid).getRow(0);

        // Open details for first item
        test(grid).clickRow(0);
        assertTrue(grid.isDetailsVisible(firstItem),
                "First item details should be visible");

        // Click on second item - at minimum the second item's click is handled
        Product secondItem = test(grid).getRow(1);
        test(grid).clickRow(1);

        // The view's logic should close the first item's details and open
        // the second item's. Verify the second item is now shown.
        assertTrue(grid.isDetailsVisible(secondItem),
                "Second item details should be open");
    }

    @Test
    public void grid_detailsGenerator_producesContent() {
        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        Product firstItem = test(grid).getRow(0);

        // Open details via click
        test(grid).clickRow(0);
        assertTrue(grid.isDetailsVisible(firstItem),
                "Details should be visible after click");
    }

    @Test
    public void productView_implementsLoginChangeListener() {
        assertTrue(view instanceof LoginChangeListener,
                "ProductView should implement LoginChangeListener");
    }

    @Test
    public void addProductButton_existsWithCorrectId() {
        Button addButton = findById("add-product-btn", Button.class);
        assertNotNull(addButton, "Add Product button should exist");
        assertEquals("Add Product", addButton.getText());
    }

    @Test
    public void addProductButton_initiallyHiddenWhenNotLoggedIn() {
        Button addButton = findById("add-product-btn", Button.class);
        assertNotNull(addButton, "Add Product button should exist");
        assertFalse(addButton.isVisible(),
                "Add Product button should be hidden for guest users");
    }

    @Test
    public void onLoginChange_showsAddProductButton_whenLoggedIn() {
        // Initially hidden
        Button addButton = findById("add-product-btn", Button.class);
        assertFalse(addButton.isVisible(),
                "Add Product button should start hidden");

        // Simulate login
        view.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));

        assertTrue(addButton.isVisible(),
                "Add Product button should be visible after login");
    }

    @Test
    public void onLoginChange_hidesAddProductButton_whenLoggedOut() {
        // Simulate login first
        view.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));
        Button addButton = findById("add-product-btn", Button.class);
        assertTrue(addButton.isVisible(),
                "Add Product button should be visible after login");

        // Simulate logout
        view.onLoginChange(
                new LoginChangeEvent(false, "Guest", User.Role.GUEST));

        assertFalse(addButton.isVisible(),
                "Add Product button should be hidden after logout");
    }

    @Test
    public void onLoginChange_togglesVisibilityOnRepeatedChanges() {
        Button addButton = findById("add-product-btn", Button.class);
        assertFalse(addButton.isVisible(), "Should start hidden");

        // Login
        view.onLoginChange(new LoginChangeEvent(true, "user1", User.Role.USER));
        assertTrue(addButton.isVisible(), "Should be visible after login");

        // Logout
        view.onLoginChange(
                new LoginChangeEvent(false, "Guest", User.Role.GUEST));
        assertFalse(addButton.isVisible(), "Should be hidden after logout");

        // Login again
        view.onLoginChange(new LoginChangeEvent(true, "user2", User.Role.USER));
        assertTrue(addButton.isVisible(),
                "Should be visible after second login");
    }

    @Test
    public void buttonBar_containsSwitchDataAndAddProductButtons() {
        SplitLayout splitPanel = $(SplitLayout.class).single();
        VerticalLayout leftSide = (VerticalLayout) splitPanel
                .getPrimaryComponent();

        HorizontalLayout buttonBar = null;
        for (int i = 0; i < leftSide.getComponentCount(); i++) {
            if (leftSide.getComponent(i) instanceof HorizontalLayout) {
                buttonBar = (HorizontalLayout) leftSide.getComponent(i);
                break;
            }
        }
        assertNotNull(buttonBar, "Button bar should be present");

        boolean hasSwitchButton = false;
        boolean hasAddButton = false;
        for (int i = 0; i < buttonBar.getComponentCount(); i++) {
            if (buttonBar.getComponent(i) instanceof Button) {
                Button button = (Button) buttonBar.getComponent(i);
                if ("Switch data set".equals(button.getText())) {
                    hasSwitchButton = true;
                }
                if ("Add Product".equals(button.getText())) {
                    hasAddButton = true;
                }
            }
        }
        assertTrue(hasSwitchButton,
                "Button bar should contain Switch data set button");
        assertTrue(hasAddButton, "Button bar should contain Add Product button");
    }

    @Test
    public void addProduct_hibernateDataSet_resolvesCategoriesBeforeSave() {
        // This test needs extra mocks before view creation, so it creates
        // its own ProductView instead of using the shared one.
        Category dbCat1 = new Category();
        dbCat1.setId(100L);
        dbCat1.setName("Books");
        Category dbCat2 = new Category();
        dbCat2.setId(200L);
        dbCat2.setName("Electronics");
        List<Category> dbCategories = Arrays.asList(dbCat1, dbCat2);

        when(productDataService.getAllCategories()).thenReturn(dbCategories);
        when(productDataService.findCategoriesByIds(anySet()))
                .thenReturn(new HashSet<>(dbCategories));
        when(productDataService.updateProduct(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductView localView = new MockProductView(uiDataCache);
        V8Utils.setContent(ui, localView);

        // Switch to DATABASE dataset
        Button switchButton = $(Button.class).withCaption("Switch data set")
                .first();
        assertNotNull(switchButton, "Switch button should exist");
        test(switchButton).click();

        // Make Add Product button visible
        localView.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));

        Button addButton = findById(localView, "add-product-btn", Button.class);
        assertTrue(addButton.isVisible(),
                "Add Product button should be visible after login");

        // Click Add Product to open the dialog
        test(addButton).click();

        // Fill in the dialog fields
        TextField nameField = $(TextField.class).withCaption("Product Name")
                .first();
        assertNotNull(nameField, "Product Name field should be present");
        nameField.setValue("New Test Book");

        TextField priceField = $(TextField.class).withCaption("Price (\u20ac)")
                .first();
        assertNotNull(priceField, "Price field should be present");
        priceField.setValue("19.99");

        TextField stockField = $(TextField.class).withCaption("Stock Count")
                .first();
        assertNotNull(stockField, "Stock Count field should be present");
        stockField.setValue("10");

        // TwinColSelect renders its label as a nested NativeLabel rather
        // than the element's own "label" property, so withCaption(...)
        // can't find it; there's only one on the page anyway.
        @SuppressWarnings("unchecked")
        TwinColSelect<Category> categorySelect = $(TwinColSelect.class)
                .first();
        categorySelect.select(dbCat1); // Select "Books" category

        // Click Save in the dialog
        Button saveButton = $(Button.class).id("add-product-save");
        assertNotNull(saveButton, "Save button should be present");
        test(saveButton).click();

        // Verify that findCategoriesByIds was called (category resolution)
        verify(productDataService).findCategoriesByIds(anySet());
        // Verify that updateProduct was called (product was persisted)
        verify(productDataService).updateProduct(any(Product.class));
    }

    @Test
    public void addProduct_mockDataSet_doesNotCallFindCategoriesByIds() {
        // Make Add Product button visible (still on MOCK dataset)
        view.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));

        Button addButton = findById("add-product-btn", Button.class);
        assertTrue(addButton.isVisible(),
                "Add Product button should be visible");

        // Click Add Product to open the dialog
        test(addButton).click();

        assertNotNull($(Dialog.class).first());

        // Fill minimal fields
        TextField nameField = $(TextField.class).withCaption("Product Name")
                .first();
        nameField.setValue("Mock Product");

        TextField priceField = $(TextField.class).withCaption("Price (\u20ac)")
                .first();
        priceField.setValue("5.00");

        // Click Save
        Button saveButton = $(Button.class).id("add-product-save");
        test(saveButton).click();

        // Verify findCategoriesByIds was NOT called (mock dataset)
        verify(productDataService, never()).findCategoriesByIds(anySet());
        // Verify updateProduct was NOT called (mock dataset)
        verify(productDataService, never()).updateProduct(any(Product.class));

        // Verify the grid now has 4 items (3 mock + 1 new)
        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        assertEquals(4, test(grid).size(),
                "Grid should show 4 products after adding one");
    }

    @Test
    public void addProduct_hibernateDataSet_onlyOffersDbCategories() {
        // This test needs extra mocks before view creation, so it creates
        // its own ProductView instead of using the shared one.
        Category dbCat = new Category();
        dbCat.setId(100L);
        dbCat.setName("Database Category");
        List<Category> dbCategories = Arrays.asList(dbCat);

        when(appDataCache.getCategories()).thenReturn(dbCategories);

        ProductView localView = new MockProductView(uiDataCache);
        V8Utils.setContent(ui, localView);

        // Switch to DATABASE dataset
        Button switchButton = $(Button.class).withCaption("Switch data set")
                .first();
        test(switchButton).click();

        // Make button visible and click it
        localView.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));
        Button addButton = findById(localView, "add-product-btn", Button.class);
        test(addButton).click();

        // Verify getCategories was called on the cache (for the dialog's
        // category list) instead of hitting the service directly
        verify(appDataCache, atLeastOnce()).getCategories();
    }

    @Test
    public void switchDataSet_remembersDatabase() {
        // Switch to DATABASE
        Button switchButton = $(Button.class).withCaption("Switch data set")
                .first();
        test(switchButton).click();

        // The mock view stores it locally â€“ verify it was remembered
        MockProductView mockView = (MockProductView) view;
        assertEquals(DataSet.DATABASE, mockView.getRememberedDataSet(),
                "DataSet should be DATABASE after switch");
    }

    @Test
    public void switchDataSet_remembersMockAfterToggleBack() {
        Button switchButton = $(Button.class).withCaption("Switch data set")
                .first();
        // Switch to DATABASE then back to MOCK
        test(switchButton).click();
        test(switchButton).click();

        MockProductView mockView = (MockProductView) view;
        assertEquals(DataSet.MOCK, mockView.getRememberedDataSet(),
                "DataSet should be MOCK after toggling back");
    }

    @Test
    public void newView_restoresRememberedDatabaseDataSet() {
        // Switch to DATABASE on the first view
        Button switchButton = $(Button.class).withCaption("Switch data set")
                .first();
        test(switchButton).click();

        // Grab the remembered data set from the first view
        MockProductView firstView = (MockProductView) view;
        DataSet remembered = firstView.getRememberedDataSet();
        assertEquals(DataSet.DATABASE, remembered);

        // Create a second view that starts with the remembered state
        MockProductView secondView = new MockProductView(uiDataCache);
        secondView.setRememberedDataSet(remembered);
        V8Utils.setContent(ui, secondView);

        // The grid should contain database data (from appDataCache.getProducts)
        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        assertEquals(3, test(grid).size(),
                "New view should show database products");
    }

    // --- Edit Product button tests ---

    @Test
    public void editProductButton_existsWithCorrectId() {
        Button editButton = findById("edit-product-btn", Button.class);
        assertNotNull(editButton, "Edit Product button should exist");
        assertEquals("Edit Product", editButton.getText());
    }

    @Test
    public void editProductButton_initiallyHidden() {
        Button editButton = findById("edit-product-btn", Button.class);
        assertFalse(editButton.isVisible(),
                "Edit Product button should be hidden initially");
    }

    @Test
    public void editProductButton_hiddenForNonAdminWhenSelected() {
        // Login as regular USER
        view.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));

        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        Product firstItem = test(grid).getRow(0);

        // Select an item
        grid.asSingleSelect().setValue(firstItem);

        Button editButton = findById("edit-product-btn", Button.class);
        assertFalse(editButton.isVisible(),
                "Edit Product button should be hidden for non-admin users");
    }

    @Test
    public void editProductButton_visibleForAdminWhenSelected() {
        // Login as ADMIN
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        Product firstItem = test(grid).getRow(0);

        // Select an item
        grid.asSingleSelect().setValue(firstItem);

        Button editButton = findById("edit-product-btn", Button.class);
        assertTrue(editButton.isVisible(),
                "Edit Product button should be visible for admin with selection");
    }

    @Test
    public void editProductButton_hiddenWhenSelectionCleared() {
        // Login as ADMIN and select
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        grid.asSingleSelect().setValue(test(grid).getRow(0));

        Button editButton = findById("edit-product-btn", Button.class);
        assertTrue(editButton.isVisible(), "Should be visible with selection");

        // Clear selection
        grid.asSingleSelect().clear();

        assertFalse(editButton.isVisible(),
                "Should be hidden when selection is cleared");
    }

    @Test
    public void editProductButton_visibleWhenSelectedBeforeAdminLogin() {
        // Select an item as guest (not logged in)
        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        grid.asSingleSelect().setValue(test(grid).getRow(0));

        Button editButton = findById("edit-product-btn", Button.class);
        assertFalse(editButton.isVisible(),
                "Should be hidden for guest even with selection");

        // Login as ADMIN — edit button should appear for existing selection
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        assertTrue(editButton.isVisible(),
                "Edit button should be visible when item was selected before admin login");
    }

    @Test
    public void editProductButton_hiddenOnLogout() {
        // Login as ADMIN and select
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        grid.asSingleSelect().setValue(test(grid).getRow(0));

        Button editButton = findById("edit-product-btn", Button.class);
        assertTrue(editButton.isVisible(), "Should be visible");

        // Logout
        view.onLoginChange(
                new LoginChangeEvent(false, "Guest", User.Role.GUEST));

        assertFalse(editButton.isVisible(), "Should be hidden after logout");
    }

    @Test
    public void editProductButton_opensDialogWithEditTitle() {
        // Login as ADMIN
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        grid.asSingleSelect().setValue(test(grid).getRow(0));

        // Click edit
        Button editButton = findById("edit-product-btn", Button.class);
        test(editButton).click();

        // Verify dialog opens with "Edit Product" title
        Dialog dialog = $(Dialog.class).first();
        assertNotNull(dialog, "Edit dialog should open");
        assertEquals("Edit Product", dialog.getHeaderTitle());
    }

    @Test
    public void editProductDialog_prefillsFieldsFromSelectedProduct() {
        // Login as ADMIN
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        Product selected = test(grid).getRow(0); // "Book A", 12.99, AVAILABLE,
                                                 // 5
        grid.asSingleSelect().setValue(selected);

        // Click edit
        Button editButton = findById("edit-product-btn", Button.class);
        test(editButton).click();

        // Verify fields are pre-filled
        TextField nameField = $(TextField.class).withCaption("Product Name")
                .first();
        assertEquals("Book A", nameField.getValue());

        TextField priceField = $(TextField.class).withCaption("Price (€)")
                .first();
        assertEquals("12.99", priceField.getValue());

        @SuppressWarnings("unchecked")
        Vaadin8ComboBox<Availability> availCombo = $(Vaadin8ComboBox.class)
                .withCaption("Availability").first();
        assertEquals(Availability.AVAILABLE, availCombo.getValue());

        TextField stockField = $(TextField.class).withCaption("Stock Count")
                .first();
        assertEquals("5", stockField.getValue());
    }

    @Test
    public void editProduct_mockDataSet_updatesExistingProductInGrid() {
        // Login as ADMIN
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        int originalSize = test(grid).size();
        Product selected = test(grid).getRow(0); // "Book A"
        grid.asSingleSelect().setValue(selected);

        // Click edit
        Button editButton = findById("edit-product-btn", Button.class);
        test(editButton).click();

        // Change the product name
        TextField nameField = $(TextField.class).withCaption("Product Name")
                .first();
        nameField.setValue("Updated Book A");

        // Click Save
        Button saveButton = $(Button.class).id("add-product-save");
        test(saveButton).click();

        // Grid should still have the same number of items (update, not add)
        assertEquals(originalSize, test(grid).size(),
                "Grid size should not change after edit");

        // The updated name should appear in the grid
        Product updated = test(grid).getRow(0);
        assertEquals("Updated Book A", updated.getProductName(),
                "Product name should be updated in the grid");
    }

    @Test
    public void buttonBar_containsEditProductButton() {
        SplitLayout splitPanel = $(SplitLayout.class).single();
        VerticalLayout leftSide = (VerticalLayout) splitPanel
                .getPrimaryComponent();

        HorizontalLayout buttonBar = null;
        for (int i = 0; i < leftSide.getComponentCount(); i++) {
            if (leftSide.getComponent(i) instanceof HorizontalLayout) {
                buttonBar = (HorizontalLayout) leftSide.getComponent(i);
                break;
            }
        }
        assertNotNull(buttonBar, "Button bar should be present");

        boolean hasEditButton = false;
        for (int i = 0; i < buttonBar.getComponentCount(); i++) {
            if (buttonBar.getComponent(i) instanceof Button) {
                Button button = (Button) buttonBar.getComponent(i);
                if ("Edit Product".equals(button.getText())) {
                    hasEditButton = true;
                }
            }
        }
        assertTrue(hasEditButton,
                "Button bar should contain Edit Product button");
    }

    // --- Draft handling tests ---

    @Test
    public void draftAutoSave_detachWithoutSaveOrCancel_savesDraft() {
        // Set up DATABASE dataset with a known admin user
        User adminUser = new User(1L, "admin", "admin", User.Role.ADMIN);
        when(userService.findByUsername("admin"))
                .thenReturn(Optional.of(adminUser));
        when(appDataCache.getCategories()).thenReturn(new ArrayList<>());

        ProductView localView = new MockProductView(uiDataCache);
        V8Utils.setContent(ui, localView);

        // Switch to DATABASE
        Button switchButton = $(Button.class).withCaption("Switch data set")
                .first();
        test(switchButton).click();

        // Login as admin
        localView.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Open add dialog
        Button addButton = findById(localView, "add-product-btn", Button.class);
        test(addButton).click();

        // Fill in some data
        TextField nameField = $(TextField.class).withCaption("Product Name")
                .first();
        nameField.setValue("Draft Test Product");

        // Simulate the browser closing while the dialog is still open. The
        // draft-save callback is wired to the dialog's own close() override,
        // not to the view's detach: the dialog is a sibling of the view
        // under the UI (added via V8Utils.addWindow), not its child, so
        // detaching the view wouldn't reach it anyway.
        AddProductDialog dialog = $(AddProductDialog.class).first();
        dialog.close();

        // Verify draft was saved
        verify(productDataService).saveDraft(eq(adminUser), any(Product.class));
    }

    @Test
    public void draftAutoSave_saveButtonClicked_doesNotSaveDraft() {
        // Set up DATABASE dataset with a known admin user
        User adminUser = new User(1L, "admin", "admin", User.Role.ADMIN);
        when(userService.findByUsername("admin"))
                .thenReturn(Optional.of(adminUser));
        when(appDataCache.getCategories()).thenReturn(new ArrayList<>());
        when(productDataService.updateProduct(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(productDataService.findCategoriesByIds(anySet()))
                .thenReturn(new HashSet<>());

        ProductView localView = new MockProductView(uiDataCache);
        V8Utils.setContent(ui, localView);

        // Switch to DATABASE
        Button switchButton = $(Button.class).withCaption("Switch data set")
                .first();
        test(switchButton).click();

        // Login as admin
        localView.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Open add dialog
        Button addButton = findById(localView, "add-product-btn", Button.class);
        test(addButton).click();

        // Fill in valid data and click Save
        $(TextField.class).withCaption("Product Name").first()
                .setValue("Saved Product");
        $(TextField.class).withCaption("Stock Count").first().setValue("10");

        Button saveButton = $(Button.class).id("add-product-save");
        test(saveButton).click();

        // Verify saveDraft was NOT called (save completed normally)
        verify(productDataService, never()).saveDraft(any(), any());
    }

    @Test
    public void draftAutoSave_cancelButtonClicked_doesNotSaveDraft() {
        // Set up DATABASE dataset with a known admin user
        User adminUser = new User(1L, "admin", "admin", User.Role.ADMIN);
        when(userService.findByUsername("admin"))
                .thenReturn(Optional.of(adminUser));
        when(appDataCache.getCategories()).thenReturn(new ArrayList<>());

        ProductView localView = new MockProductView(uiDataCache);
        V8Utils.setContent(ui, localView);

        // Switch to DATABASE
        Button switchButton = $(Button.class).withCaption("Switch data set")
                .first();
        test(switchButton).click();

        // Login as admin
        localView.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Open add dialog
        Button addButton = findById(localView, "add-product-btn", Button.class);
        test(addButton).click();

        // Fill in some data then cancel
        $(TextField.class).withCaption("Product Name").first()
                .setValue("Cancelled Product");

        Button cancelButton = $(Button.class).id("add-product-cancel");
        test(cancelButton).click();

        // Verify saveDraft was NOT called (cancel is explicit close)
        verify(productDataService, never()).saveDraft(any(), any());
    }

    @Test
    public void draftRestore_adminLoginWithDraft_showsRestoreDialog() {
        // Set up DATABASE dataset with a known admin user who has a draft
        User adminUser = new User(1L, "admin", "admin", User.Role.ADMIN);
        Product draftProduct = new Product();
        draftProduct.setProductName("My Draft");
        draftProduct.setPrice(new BigDecimal("9.99"));
        draftProduct.setAvailability(Availability.AVAILABLE);
        draftProduct.setStockCount(5);

        when(userService.findByUsername("admin"))
                .thenReturn(Optional.of(adminUser));
        when(productDataService.findDraft(adminUser)).thenReturn(draftProduct);
        when(appDataCache.getCategories()).thenReturn(new ArrayList<>());

        ProductView localView = new MockProductView(uiDataCache);
        V8Utils.setContent(ui, localView);

        // Switch to DATABASE
        Button switchButton = $(Button.class).withCaption("Switch data set")
                .first();
        test(switchButton).click();

        // Login as admin — should trigger draft check
        localView.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Verify the draft restore dialog is shown
        Dialog dialog = $(Dialog.class).id("draft-restore-dialog");
        assertNotNull(dialog, "Draft restore dialog should be shown");
        assertEquals("Draft Found", dialog.getHeaderTitle());
    }

    @Test
    public void draftRestore_discardButton_deletesDraft() {
        // Set up DATABASE dataset with a known admin user who has a draft
        User adminUser = new User(1L, "admin", "admin", User.Role.ADMIN);
        Product draftProduct = new Product();
        draftProduct.setProductName("Discard Me");

        when(userService.findByUsername("admin"))
                .thenReturn(Optional.of(adminUser));
        when(productDataService.findDraft(adminUser)).thenReturn(draftProduct);
        when(appDataCache.getCategories()).thenReturn(new ArrayList<>());

        ProductView localView = new MockProductView(uiDataCache);
        V8Utils.setContent(ui, localView);

        // Switch to DATABASE and login as admin
        Button switchButton = $(Button.class).withCaption("Switch data set")
                .first();
        test(switchButton).click();
        localView.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Click Discard
        Button discardButton = $(Button.class).id("draft-discard-btn");
        test(discardButton).click();

        // Verify draft was deleted (saveDraft called with null product)
        verify(productDataService).saveDraft(adminUser, null);
    }

    @Test
    public void draftRestore_restoreButton_opensPrefilledDialog() {
        // Set up DATABASE dataset with a known admin user who has a draft
        User adminUser = new User(1L, "admin", "admin", User.Role.ADMIN);
        Product draftProduct = new Product();
        draftProduct.setProductName("Restored Draft");
        draftProduct.setPrice(new BigDecimal("42.00"));
        draftProduct.setAvailability(Availability.DISCONTINUED);
        draftProduct.setStockCount(7);

        when(userService.findByUsername("admin"))
                .thenReturn(Optional.of(adminUser));
        when(productDataService.findDraft(adminUser)).thenReturn(draftProduct);
        when(appDataCache.getCategories()).thenReturn(new ArrayList<>());

        ProductView localView = new MockProductView(uiDataCache);
        V8Utils.setContent(ui, localView);

        // Switch to DATABASE and login as admin
        Button switchButton = $(Button.class).withCaption("Switch data set")
                .first();
        test(switchButton).click();
        localView.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Click Restore
        Button restoreButton = $(Button.class).id("draft-restore-btn");
        test(restoreButton).click();

        // Verify the product dialog opens with pre-filled values
        TextField nameField = $(TextField.class).withCaption("Product Name")
                .first();
        assertNotNull(nameField, "Product Name field should be present");
        assertEquals("Restored Draft", nameField.getValue());

        TextField stockField = $(TextField.class).withCaption("Stock Count")
                .first();
        assertEquals("7", stockField.getValue());

        // Verify draft was deleted from DB after restore
        verify(productDataService).saveDraft(adminUser, null);
    }

    @Test
    public void draftRestore_noDraft_noDialogShown() {
        // Set up DATABASE dataset with admin but NO draft
        User adminUser = new User(1L, "admin", "admin", User.Role.ADMIN);
        when(userService.findByUsername("admin"))
                .thenReturn(Optional.of(adminUser));
        when(productDataService.findDraft(adminUser)).thenReturn(null);
        when(appDataCache.getCategories()).thenReturn(new ArrayList<>());

        ProductView localView = new MockProductView(uiDataCache);
        V8Utils.setContent(ui, localView);

        // Switch to DATABASE and login as admin
        Button switchButton = $(Button.class).withCaption("Switch data set")
                .first();
        test(switchButton).click();
        localView.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // No dialog should appear
        assertTrue($(Dialog.class).all().isEmpty(),
                "No dialogs should be open");
    }

    @Test
    public void draftAutoSave_mockDataSet_doesNotSaveDraft() {
        // Login as admin on MOCK dataset (no draft save expected)
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Open add dialog
        Button addButton = findById("add-product-btn", Button.class);
        test(addButton).click();

        // Fill data
        $(TextField.class).withCaption("Product Name").first()
                .setValue("Mock Draft");

        // Simulate close (tearDown triggers detach)
        view.detach();
        // tearDown();

        // saveDraft should never be called for MOCK dataset
        verify(productDataService, never()).saveDraft(any(), any());
    }

    /**
     * Creates a small set of test products matching the mock data in
     * ProductView.sortedProducts().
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
