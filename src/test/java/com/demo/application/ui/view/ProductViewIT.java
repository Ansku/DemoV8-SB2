package com.demo.application.ui.view;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import com.vaadin.testbench.elements.ButtonElement;
import com.vaadin.testbench.elements.GridElement;
import com.vaadin.testbench.elements.TextFieldElement;

/**
 * E2E tests for ProductView — additions to the proof-of-concept in
 * ProductsViewIT, which is now superseded by this class.
 *
 * Requirements covered:
 *   R3    [functional · Bel 2.75] — authenticated user sees Add Product button
 *   R315  [functional]            — guest user does not see Add Product button
 *   R319  [functional · Bel 1.99] — filter.minimum_stock_zero shows all products
 */
public class ProductViewIT extends AbstractE2ETest {

    /**
     * R3 — Given user.authenticated, When navigation.restrict_view,
     *       Then show.add_product_button.
     *
     * Logged-in user navigates to Products — the Add Product button is visible.
     */
    @Test
    public void authenticatedUser_seesAddProductButton() {
        loginAs("User0");
        navigateTo("nav-products");

        ButtonElement addBtn = $(ButtonElement.class).id("add-product-btn");
        assertNotNull("Add Product button should be present", addBtn);
        assertTrue("Add Product button should be visible when logged in",
                addBtn.isDisplayed());
    }

    /**
     * Guest user navigates to Products — the Add Product button is hidden
     * (only visible to authenticated users per ProductView#onLoginChange).
     */
    @Test
    public void guestUser_addProductButtonHidden() {
        // No login — stay as guest
        navigateTo("nav-products");

        assertFalse("Add Product button should not exist for guests",
                elementExistsById("add-product-btn"));
    }

    /**
     * Products grid is visible to all users (no auth required to browse).
     */
    @Test
    public void productsGrid_visibleToGuest() {
        navigateTo("nav-products");

        GridElement grid = $(GridElement.class).id("products-grid");
        assertNotNull("Products grid should be present", grid);
        assertTrue("Products grid should be displayed", grid.isDisplayed());
        assertTrue("Products grid should have rows",
                grid.getRowCount() > 0);
    }

    /**
     * R319 — Given filter.minimum_stock_zero, When product.list,
     *         Then return.all_products.
     *
     * Entering 0 in the stock filter does not hide any products.
     */
    @Test
    public void stockFilter_zeroValue_showsAllProducts() {
        navigateTo("nav-products");

        GridElement grid = $(GridElement.class).id("products-grid");
        long totalRows = grid.getRowCount();

        // Type 0 in the min stock filter
        TextFieldElement stockFilter = $(TextFieldElement.class)
                .id("filter-stock-min");
        stockFilter.clear();
        stockFilter.setValue("0");

        long filteredRows = grid.getRowCount();
        org.junit.Assert.assertEquals("Zero stock filter should show all products",
                totalRows, filteredRows);
    }

    /**
     * Clearing the name filter restores all rows.
     */
    @Test
    public void nameFilter_cleared_showsAllProducts() {
        navigateTo("nav-products");

        GridElement grid = $(GridElement.class).id("products-grid");
        long totalRows = grid.getRowCount();

        TextFieldElement nameFilter = $(TextFieldElement.class)
                .id("filter-name");
        nameFilter.setValue("zzznomatch");
        nameFilter.clear();

        org.junit.Assert.assertEquals("Clearing name filter should restore all products",
                totalRows, grid.getRowCount());
    }

}
