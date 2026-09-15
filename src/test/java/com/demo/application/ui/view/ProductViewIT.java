package com.demo.application.ui.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.vaadin.flow.component.button.testbench.ButtonElement;
import com.vaadin.flow.component.grid.testbench.GridElement;
import com.vaadin.flow.component.textfield.testbench.TextFieldElement;

/**
 * E2E tests for ProductView — additions to the proof-of-concept in
 * ProductsViewIT, which is now superseded by this class.
 *
 * Requirements covered:
 *   R3    [functional · Bel 2.75] — authenticated user sees Add Product button
 *   R315  [functional]            — guest user does not see Add Product button
 *   R319  [functional · Bel 1.99] — filter.minimum_stock_zero shows all products
 */
class ProductViewIT extends AbstractE2ETest {

    /**
     * R3 — Given user.authenticated, When navigation.restrict_view,
     *       Then show.add_product_button.
     *
     * Logged-in user navigates to Products — the Add Product button is visible.
     */
    @Test
    void authenticatedUser_seesAddProductButton() {
        loginAs("User0");
        navigateTo("nav-products");

        ButtonElement addBtn = $(ButtonElement.class).id("add-product-btn");
        assertNotNull(addBtn, "Add Product button should be present");
        assertTrue(addBtn.isDisplayed(), "Add Product button should be visible when logged in");
    }

    /**
     * Guest user navigates to Products — the Add Product button is hidden
     * (only visible to authenticated users per ProductView#onLoginChange).
     */
    @Test
    void guestUser_addProductButtonHidden() {
        // No login — stay as guest
        navigateTo("nav-products");

        assertFalse(elementExistsById("add-product-btn"), "Add Product button should not exist for guests");
    }

    /**
     * Products grid is visible to all users (no auth required to browse).
     */
    @Test
    void productsGrid_visibleToGuest() {
        navigateTo("nav-products");

        GridElement grid = $(GridElement.class).id("products-grid");
        assertNotNull(grid, "Products grid should be present");
        assertTrue(grid.isDisplayed(), "Products grid should be displayed");
        assertTrue(grid.getRowCount() > 0, "Products grid should have rows");
    }

    /**
     * R319 — Given filter.minimum_stock_zero, When product.list,
     *         Then return.all_products.
     *
     * Entering 0 in the stock filter does not hide any products.
     */
    @Test
    void stockFilter_zeroValue_showsAllProducts() {
        navigateTo("nav-products");

        GridElement grid = $(GridElement.class).id("products-grid");
        long totalRows = grid.getRowCount();

        // Type 0 in the min stock filter
        TextFieldElement stockFilter = $(TextFieldElement.class)
                .id("filter-stock-min");
        stockFilter.setValue("");
        stockFilter.setValue("0");

        long filteredRows = grid.getRowCount();
        assertEquals(totalRows, filteredRows, "Zero stock filter should show all products");
    }

    /**
     * Clearing the name filter restores all rows.
     */
    @Test
    void nameFilter_cleared_showsAllProducts() {
        navigateTo("nav-products");

        GridElement grid = $(GridElement.class).id("products-grid");
        long totalRows = grid.getRowCount();

        TextFieldElement nameFilter = $(TextFieldElement.class)
                .id("filter-name");
        nameFilter.setValue("zzznomatch");
        nameFilter.setValue("");

        assertEquals(totalRows, grid.getRowCount(), "Clearing name filter should restore all products");
    }

}
