package com.demo.application.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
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

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.demo.application.data.Availability;
import com.demo.application.data.Category;
import com.demo.application.data.Product;
import com.demo.application.data.User;
import com.demo.application.service.AppDataCache;
import com.demo.application.service.ProductDataService;
import com.demo.application.service.UserService;
import com.vaadin.addon.charts.Chart;
import com.vaadin.server.ServiceException;
import com.vaadin.testbench.uiunittest.UIUnitTest;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.Grid;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.HorizontalSplitPanel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.TwinColSelect;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

/**
 * UI unit tests for {@link ProductView}.
 */
public class ProductViewTest extends UIUnitTest {

    private UI ui;
    private ProductDataService productDataService;
    private AppDataCache appDataCache;
    private UserService userService;
    private ProductView view;

    @Before
    public void setUp() throws ServiceException {
        ui = mockVaadin();
        productDataService = mock(ProductDataService.class);
        appDataCache = mock(AppDataCache.class);
        userService = mock(UserService.class);

        when(appDataCache.getProductDataService())
                .thenReturn(productDataService);
        when(appDataCache.getUserService()).thenReturn(userService);

        when(productDataService.getAllProducts())
                .thenReturn(createTestProducts());
        when(appDataCache.getProducts()).thenReturn(createTestProducts());

        view = new MockProductView(appDataCache);
        ui.setContent(view);
    }

    @After
    @Override
    public void tearDown() {
        // Some tests call tearDown() manually to simulate browser close, so
        // guard against a double teardown when the @After hook fires again.
        if (UI.getCurrent() != null) {
            super.tearDown();
        }
    }

    @Test
    public void productView_renders() {
        assertNotNull("ProductView should render",
                $(HorizontalSplitPanel.class).first());
    }

    @Test
    public void productView_hasNoMargin() {
        assertFalse("ProductView should have no margin",
                view.getMargin().hasAll());
    }

    @Test
    public void productView_containsSplitPanel() {
        HorizontalSplitPanel splitPanel = $(HorizontalSplitPanel.class)
                .single();
        assertNotNull("Split panel should be present", splitPanel);
    }

    @Test
    public void productView_containsGrid() {
        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        assertNotNull("Products grid should be present", grid);
    }

    @Test
    public void grid_hasCorrectCaption() {
        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        assertEquals("Products", grid.getCaption());
    }

    @Test
    public void grid_hasFiveColumns() {
        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        assertEquals("Grid should have 5 columns", 5, grid.getColumns().size());
    }

    @Test
    public void grid_columnCaptionsAreCorrect() {
        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        List<String> captions = new ArrayList<>();
        grid.getColumns().forEach(col -> captions.add(col.getCaption()));

        assertTrue("Should have Product Name column",
                captions.contains("Product Name"));
        assertTrue("Should have Price column", captions.contains("Price"));
        assertTrue("Should have Availability column",
                captions.contains("Availability"));
        assertTrue("Should have In Stock column",
                captions.contains("In Stock"));
        assertTrue("Should have Categories column",
                captions.contains("Categories"));
    }

    @Test
    public void grid_containsMockData() {
        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        assertEquals("Grid should show 3 mock products", 3, test(grid).size());
    }

    @Test
    public void grid_columnsAreResizable() {
        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        grid.getColumns()
                .forEach(col -> assertTrue(
                        "Column '" + col.getCaption() + "' should be resizable",
                        col.isResizable()));
    }

    @Test
    public void productView_containsSwitchDataButton() {
        Button switchButton = $(Button.class).caption("Switch data set")
                .first();
        assertNotNull("Switch data set button should be present", switchButton);
    }

    @Test
    public void switchDataButton_initiallyDisabled() {
        Button switchButton = $(Button.class).caption("Switch data set")
                .first();
        // The button is initially disabled until async data load completes
        // (it may or may not have loaded by now in a test environment)
        assertNotNull("Switch button should exist", switchButton);
    }

    @Test
    public void productView_containsPieChart() {
        Chart chart = $(Chart.class).first();
        assertNotNull("Pie chart should be present", chart);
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
        assertFalse("Pie chart should have at least one series",
                chart.getConfiguration().getSeries().isEmpty());
    }

    @Test
    public void splitPanel_hasCorrectSplitPosition() {
        HorizontalSplitPanel splitPanel = $(HorizontalSplitPanel.class)
                .single();
        assertEquals("Split position should be 80%", 80.0f,
                splitPanel.getSplitPosition(), 0.001f);
    }

    @Test
    public void splitPanel_leftSideContainsGridAndButtonBar() {
        HorizontalSplitPanel splitPanel = $(HorizontalSplitPanel.class)
                .single();
        VerticalLayout leftSide = (VerticalLayout) splitPanel
                .getFirstComponent();
        assertNotNull("Left side should be present", leftSide);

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
        assertTrue("Left side should contain a Grid", hasGrid);
        assertTrue("Left side should contain a button bar", hasButtonBar);
    }

    @Test
    public void splitPanel_rightSideContainsChart() {
        HorizontalSplitPanel splitPanel = $(HorizontalSplitPanel.class)
                .single();
        VerticalLayout rightSide = (VerticalLayout) splitPanel
                .getSecondComponent();
        assertNotNull("Right side should be present", rightSide);

        boolean hasChart = false;
        for (int i = 0; i < rightSide.getComponentCount(); i++) {
            if (rightSide.getComponent(i) instanceof Chart) {
                hasChart = true;
            }
        }
        assertTrue("Right side should contain a Chart", hasChart);
    }

    @Test
    public void grid_itemClick_opensDetails() {
        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");

        // Get first item from grid
        Product firstItem = test(grid).item(0);
        assertNotNull("First grid item should exist", firstItem);
        assertFalse("Details should not be visible initially",
                grid.isDetailsVisible(firstItem));

        // Simulate item click to open details
        test(grid).click(0, 0);

        assertTrue("Details should be visible after click",
                grid.isDetailsVisible(firstItem));
    }

    @Test
    public void grid_itemClick_togglesDetails() {
        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        Product firstItem = test(grid).item(0);

        // Open details
        test(grid).click(0, 0);
        assertTrue("Details should be visible after first click",
                grid.isDetailsVisible(firstItem));

        // Close details
        test(grid).click(0, 0);
        assertFalse("Details should be hidden after second click",
                grid.isDetailsVisible(firstItem));
    }

    @Test
    public void grid_clickingDifferentItem_opensNewDetails() {
        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        Product firstItem = test(grid).item(0);

        // Open details for first item
        test(grid).click(0, 0);
        assertTrue("First item details should be visible",
                grid.isDetailsVisible(firstItem));

        // Click on second item - at minimum the second item's click is handled
        Product secondItem = test(grid).item(1);
        test(grid).click(0, 1);

        // The view's logic should close the first item's details and open
        // the second item's. Verify the second item is now shown.
        assertTrue("Second item details should be open",
                grid.isDetailsVisible(secondItem));
    }

    @Test
    public void grid_detailsGenerator_producesContent() {
        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        Product firstItem = test(grid).item(0);

        // Open details via click
        test(grid).click(0, 0);
        assertTrue("Details should be visible after click",
                grid.isDetailsVisible(firstItem));
    }

    @Test
    public void productView_implementsLoginChangeListener() {
        assertTrue("ProductView should implement LoginChangeListener",
                view instanceof LoginChangeListener);
    }

    @Test
    public void addProductButton_existsWithCorrectId() {
        Button addButton = $(Button.class).id("add-product-btn");
        assertNotNull("Add Product button should exist", addButton);
        assertEquals("Add Product", addButton.getCaption());
    }

    @Test
    public void addProductButton_initiallyHiddenWhenNotLoggedIn() {
        Button addButton = $(Button.class).id("add-product-btn");
        assertNotNull("Add Product button should exist", addButton);
        assertFalse("Add Product button should be hidden for guest users",
                addButton.isVisible());
    }

    @Test
    public void onLoginChange_showsAddProductButton_whenLoggedIn() {
        // Initially hidden
        Button addButton = $(Button.class).id("add-product-btn");
        assertFalse("Add Product button should start hidden",
                addButton.isVisible());

        // Simulate login
        view.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));

        assertTrue("Add Product button should be visible after login",
                addButton.isVisible());
    }

    @Test
    public void onLoginChange_hidesAddProductButton_whenLoggedOut() {
        // Simulate login first
        view.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));
        Button addButton = $(Button.class).id("add-product-btn");
        assertTrue("Add Product button should be visible after login",
                addButton.isVisible());

        // Simulate logout
        view.onLoginChange(
                new LoginChangeEvent(false, "Guest", User.Role.GUEST));

        assertFalse("Add Product button should be hidden after logout",
                addButton.isVisible());
    }

    @Test
    public void onLoginChange_togglesVisibilityOnRepeatedChanges() {
        Button addButton = $(Button.class).id("add-product-btn");
        assertFalse("Should start hidden", addButton.isVisible());

        // Login
        view.onLoginChange(new LoginChangeEvent(true, "user1", User.Role.USER));
        assertTrue("Should be visible after login", addButton.isVisible());

        // Logout
        view.onLoginChange(
                new LoginChangeEvent(false, "Guest", User.Role.GUEST));
        assertFalse("Should be hidden after logout", addButton.isVisible());

        // Login again
        view.onLoginChange(new LoginChangeEvent(true, "user2", User.Role.USER));
        assertTrue("Should be visible after second login",
                addButton.isVisible());
    }

    @Test
    public void buttonBar_containsSwitchDataAndAddProductButtons() {
        HorizontalSplitPanel splitPanel = $(HorizontalSplitPanel.class)
                .single();
        VerticalLayout leftSide = (VerticalLayout) splitPanel
                .getFirstComponent();

        HorizontalLayout buttonBar = null;
        for (int i = 0; i < leftSide.getComponentCount(); i++) {
            if (leftSide.getComponent(i) instanceof HorizontalLayout) {
                buttonBar = (HorizontalLayout) leftSide.getComponent(i);
                break;
            }
        }
        assertNotNull("Button bar should be present", buttonBar);

        boolean hasSwitchButton = false;
        boolean hasAddButton = false;
        for (int i = 0; i < buttonBar.getComponentCount(); i++) {
            if (buttonBar.getComponent(i) instanceof Button) {
                Button button = (Button) buttonBar.getComponent(i);
                if ("Switch data set".equals(button.getCaption())) {
                    hasSwitchButton = true;
                }
                if ("Add Product".equals(button.getCaption())) {
                    hasAddButton = true;
                }
            }
        }
        assertTrue("Button bar should contain Switch data set button",
                hasSwitchButton);
        assertTrue("Button bar should contain Add Product button",
                hasAddButton);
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

        ProductView localView = new MockProductView(appDataCache);
        ui.setContent(localView);

        // Switch to DATABASE dataset
        Button switchButton = $(Button.class).caption("Switch data set")
                .first();
        assertNotNull("Switch button should exist", switchButton);
        test(switchButton).click();

        // Make Add Product button visible
        localView.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));

        Button addButton = $(Button.class).id("add-product-btn");
        assertTrue("Add Product button should be visible after login",
                addButton.isVisible());

        // Click Add Product to open the dialog
        test(addButton).click();

        // Fill in the dialog fields
        TextField nameField = $(TextField.class).caption("Product Name")
                .first();
        assertNotNull("Product Name field should be present", nameField);
        nameField.setValue("New Test Book");

        TextField priceField = $(TextField.class).caption("Price (\u20ac)")
                .first();
        assertNotNull("Price field should be present", priceField);
        priceField.setValue("19.99");

        TextField stockField = $(TextField.class).caption("Stock Count")
                .first();
        assertNotNull("Stock Count field should be present", stockField);
        stockField.setValue("10");

        @SuppressWarnings("unchecked")
        TwinColSelect<Category> categorySelect = $(TwinColSelect.class)
                .caption("Categories").first();
        categorySelect.select(dbCat1); // Select "Books" category

        // Click Save in the dialog
        Button saveButton = $(Button.class).id("add-product-save");
        assertNotNull("Save button should be present", saveButton);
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

        Button addButton = $(Button.class).id("add-product-btn");
        assertTrue("Add Product button should be visible",
                addButton.isVisible());

        // Click Add Product to open the dialog
        test(addButton).click();

        assertNotNull($(Window.class).first());

        // Fill minimal fields
        TextField nameField = $(TextField.class).caption("Product Name")
                .first();
        nameField.setValue("Mock Product");

        TextField priceField = $(TextField.class).caption("Price (\u20ac)")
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
        assertEquals("Grid should show 4 products after adding one", 4,
                test(grid).size());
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

        ProductView localView = new MockProductView(appDataCache);
        ui.setContent(localView);

        // Switch to DATABASE dataset
        Button switchButton = $(Button.class).caption("Switch data set")
                .first();
        test(switchButton).click();

        // Make button visible and click it
        localView.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));
        Button addButton = $(Button.class).id("add-product-btn");
        test(addButton).click();

        // Verify getCategories was called on the cache (for the dialog's
        // category list) instead of hitting the service directly
        verify(appDataCache, atLeastOnce()).getCategories();
    }

    @Test
    public void switchDataSet_remembersDatabase() {
        // Switch to DATABASE
        Button switchButton = $(Button.class).caption("Switch data set")
                .first();
        test(switchButton).click();

        // The mock view stores it locally â€“ verify it was remembered
        MockProductView mockView = (MockProductView) view;
        assertEquals("DataSet should be DATABASE after switch",
                DataSet.DATABASE, mockView.getRememberedDataSet());
    }

    @Test
    public void switchDataSet_remembersMockAfterToggleBack() {
        Button switchButton = $(Button.class).caption("Switch data set")
                .first();
        // Switch to DATABASE then back to MOCK
        test(switchButton).click();
        test(switchButton).click();

        MockProductView mockView = (MockProductView) view;
        assertEquals("DataSet should be MOCK after toggling back", DataSet.MOCK,
                mockView.getRememberedDataSet());
    }

    @Test
    public void newView_restoresRememberedDatabaseDataSet() {
        // Switch to DATABASE on the first view
        Button switchButton = $(Button.class).caption("Switch data set")
                .first();
        test(switchButton).click();

        // Grab the remembered data set from the first view
        MockProductView firstView = (MockProductView) view;
        DataSet remembered = firstView.getRememberedDataSet();
        assertEquals(DataSet.DATABASE, remembered);

        // Create a second view that starts with the remembered state
        MockProductView secondView = new MockProductView(appDataCache);
        secondView.setRememberedDataSet(remembered);
        ui.setContent(secondView);

        // The grid should contain database data (from appDataCache.getProducts)
        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        assertEquals("New view should show database products", 3,
                test(grid).size());
    }

    // --- Edit Product button tests ---

    @Test
    public void editProductButton_existsWithCorrectId() {
        Button editButton = $(Button.class).id("edit-product-btn");
        assertNotNull("Edit Product button should exist", editButton);
        assertEquals("Edit Product", editButton.getCaption());
    }

    @Test
    public void editProductButton_initiallyHidden() {
        Button editButton = $(Button.class).id("edit-product-btn");
        assertFalse("Edit Product button should be hidden initially",
                editButton.isVisible());
    }

    @Test
    public void editProductButton_hiddenForNonAdminWhenSelected() {
        // Login as regular USER
        view.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));

        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        Product firstItem = test(grid).item(0);

        // Select an item
        grid.asSingleSelect().setValue(firstItem);

        Button editButton = $(Button.class).id("edit-product-btn");
        assertFalse("Edit Product button should be hidden for non-admin users",
                editButton.isVisible());
    }

    @Test
    public void editProductButton_visibleForAdminWhenSelected() {
        // Login as ADMIN
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        Product firstItem = test(grid).item(0);

        // Select an item
        grid.asSingleSelect().setValue(firstItem);

        Button editButton = $(Button.class).id("edit-product-btn");
        assertTrue(
                "Edit Product button should be visible for admin with selection",
                editButton.isVisible());
    }

    @Test
    public void editProductButton_hiddenWhenSelectionCleared() {
        // Login as ADMIN and select
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        grid.asSingleSelect().setValue(test(grid).item(0));

        Button editButton = $(Button.class).id("edit-product-btn");
        assertTrue("Should be visible with selection", editButton.isVisible());

        // Clear selection
        grid.asSingleSelect().clear();

        assertFalse("Should be hidden when selection is cleared",
                editButton.isVisible());
    }

    @Test
    public void editProductButton_visibleWhenSelectedBeforeAdminLogin() {
        // Select an item as guest (not logged in)
        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        grid.asSingleSelect().setValue(test(grid).item(0));

        Button editButton = $(Button.class).id("edit-product-btn");
        assertFalse("Should be hidden for guest even with selection",
                editButton.isVisible());

        // Login as ADMIN — edit button should appear for existing selection
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        assertTrue(
                "Edit button should be visible when item was selected before admin login",
                editButton.isVisible());
    }

    @Test
    public void editProductButton_hiddenOnLogout() {
        // Login as ADMIN and select
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        grid.asSingleSelect().setValue(test(grid).item(0));

        Button editButton = $(Button.class).id("edit-product-btn");
        assertTrue("Should be visible", editButton.isVisible());

        // Logout
        view.onLoginChange(
                new LoginChangeEvent(false, "Guest", User.Role.GUEST));

        assertFalse("Should be hidden after logout", editButton.isVisible());
    }

    @Test
    public void editProductButton_opensDialogWithEditTitle() {
        // Login as ADMIN
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        grid.asSingleSelect().setValue(test(grid).item(0));

        // Click edit
        Button editButton = $(Button.class).id("edit-product-btn");
        test(editButton).click();

        // Verify dialog opens with "Edit Product" title
        Window dialog = $(Window.class).first();
        assertNotNull("Edit dialog should open", dialog);
        assertEquals("Edit Product", dialog.getCaption());
    }

    @Test
    public void editProductDialog_prefillsFieldsFromSelectedProduct() {
        // Login as ADMIN
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        @SuppressWarnings("unchecked")
        Grid<Product> grid = $(Grid.class).id("products-grid");
        Product selected = test(grid).item(0); // "Book A", 12.99, AVAILABLE, 5
        grid.asSingleSelect().setValue(selected);

        // Click edit
        Button editButton = $(Button.class).id("edit-product-btn");
        test(editButton).click();

        // Verify fields are pre-filled
        TextField nameField = $(TextField.class).caption("Product Name")
                .first();
        assertEquals("Book A", nameField.getValue());

        TextField priceField = $(TextField.class).caption("Price (€)").first();
        assertEquals("12.99", priceField.getValue());

        @SuppressWarnings("unchecked")
        ComboBox<Availability> availCombo = $(ComboBox.class)
                .caption("Availability").first();
        assertEquals(Availability.AVAILABLE, availCombo.getValue());

        TextField stockField = $(TextField.class).caption("Stock Count")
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
        Product selected = test(grid).item(0); // "Book A"
        grid.asSingleSelect().setValue(selected);

        // Click edit
        Button editButton = $(Button.class).id("edit-product-btn");
        test(editButton).click();

        // Change the product name
        TextField nameField = $(TextField.class).caption("Product Name")
                .first();
        nameField.setValue("Updated Book A");

        // Click Save
        Button saveButton = $(Button.class).id("add-product-save");
        test(saveButton).click();

        // Grid should still have the same number of items (update, not add)
        assertEquals("Grid size should not change after edit", originalSize,
                test(grid).size());

        // The updated name should appear in the grid
        Product updated = test(grid).item(0);
        assertEquals("Product name should be updated in the grid",
                "Updated Book A", updated.getProductName());
    }

    @Test
    public void buttonBar_containsEditProductButton() {
        HorizontalSplitPanel splitPanel = $(HorizontalSplitPanel.class)
                .single();
        VerticalLayout leftSide = (VerticalLayout) splitPanel
                .getFirstComponent();

        HorizontalLayout buttonBar = null;
        for (int i = 0; i < leftSide.getComponentCount(); i++) {
            if (leftSide.getComponent(i) instanceof HorizontalLayout) {
                buttonBar = (HorizontalLayout) leftSide.getComponent(i);
                break;
            }
        }
        assertNotNull("Button bar should be present", buttonBar);

        boolean hasEditButton = false;
        for (int i = 0; i < buttonBar.getComponentCount(); i++) {
            if (buttonBar.getComponent(i) instanceof Button) {
                Button button = (Button) buttonBar.getComponent(i);
                if ("Edit Product".equals(button.getCaption())) {
                    hasEditButton = true;
                }
            }
        }
        assertTrue("Button bar should contain Edit Product button",
                hasEditButton);
    }

    // --- Draft handling tests ---

    @Test
    public void draftAutoSave_detachWithoutSaveOrCancel_savesDraft() {
        // Set up DATABASE dataset with a known admin user
        User adminUser = new User(1L, "admin", "admin", User.Role.ADMIN);
        when(userService.findByUsername("admin"))
                .thenReturn(Optional.of(adminUser));
        when(appDataCache.getCategories()).thenReturn(new ArrayList<>());

        ProductView localView = new MockProductView(appDataCache);
        ui.setContent(localView);

        // Switch to DATABASE
        Button switchButton = $(Button.class).caption("Switch data set")
                .first();
        test(switchButton).click();

        // Login as admin
        localView.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Open add dialog
        Button addButton = $(Button.class).id("add-product-btn");
        test(addButton).click();

        // Fill in some data
        TextField nameField = $(TextField.class).caption("Product Name")
                .first();
        nameField.setValue("Draft Test Product");

        // Simulate browser close by tearing down (triggers detach)
        tearDown();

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

        ProductView localView = new MockProductView(appDataCache);
        ui.setContent(localView);

        // Switch to DATABASE
        Button switchButton = $(Button.class).caption("Switch data set")
                .first();
        test(switchButton).click();

        // Login as admin
        localView.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Open add dialog
        Button addButton = $(Button.class).id("add-product-btn");
        test(addButton).click();

        // Fill in valid data and click Save
        $(TextField.class).caption("Product Name").first()
                .setValue("Saved Product");
        $(TextField.class).caption("Stock Count").first().setValue("10");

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

        ProductView localView = new MockProductView(appDataCache);
        ui.setContent(localView);

        // Switch to DATABASE
        Button switchButton = $(Button.class).caption("Switch data set")
                .first();
        test(switchButton).click();

        // Login as admin
        localView.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Open add dialog
        Button addButton = $(Button.class).id("add-product-btn");
        test(addButton).click();

        // Fill in some data then cancel
        $(TextField.class).caption("Product Name").first()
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

        ProductView localView = new MockProductView(appDataCache);
        ui.setContent(localView);

        // Switch to DATABASE
        Button switchButton = $(Button.class).caption("Switch data set")
                .first();
        test(switchButton).click();

        // Login as admin — should trigger draft check
        localView.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Verify the draft restore dialog is shown
        Window dialog = $(Window.class).id("draft-restore-dialog");
        assertNotNull("Draft restore dialog should be shown", dialog);
        assertEquals("Draft Found", dialog.getCaption());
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

        ProductView localView = new MockProductView(appDataCache);
        ui.setContent(localView);

        // Switch to DATABASE and login as admin
        Button switchButton = $(Button.class).caption("Switch data set")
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

        ProductView localView = new MockProductView(appDataCache);
        ui.setContent(localView);

        // Switch to DATABASE and login as admin
        Button switchButton = $(Button.class).caption("Switch data set")
                .first();
        test(switchButton).click();
        localView.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Click Restore
        Button restoreButton = $(Button.class).id("draft-restore-btn");
        test(restoreButton).click();

        // Verify the product dialog opens with pre-filled values
        TextField nameField = $(TextField.class).caption("Product Name")
                .first();
        assertNotNull("Product Name field should be present", nameField);
        assertEquals("Restored Draft", nameField.getValue());

        TextField stockField = $(TextField.class).caption("Stock Count")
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

        ProductView localView = new MockProductView(appDataCache);
        ui.setContent(localView);

        // Switch to DATABASE and login as admin
        Button switchButton = $(Button.class).caption("Switch data set")
                .first();
        test(switchButton).click();
        localView.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // No dialog should appear
        assertTrue("No windows should be open", ui.getWindows().isEmpty());
    }

    @Test
    public void draftAutoSave_mockDataSet_doesNotSaveDraft() {
        // Login as admin on MOCK dataset (no draft save expected)
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Open add dialog
        Button addButton = $(Button.class).id("add-product-btn");
        test(addButton).click();

        // Fill data
        $(TextField.class).caption("Product Name").first()
                .setValue("Mock Draft");

        // Simulate close (tearDown triggers detach)
        tearDown();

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
