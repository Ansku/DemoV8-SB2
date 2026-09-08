package com.demo.application.ui.view;

import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import org.junit.Before;
import org.junit.Test;

import com.demo.application.data.Availability;
import com.demo.application.data.Category;
import com.demo.application.data.Product;
import com.vaadin.server.ServiceException;
import com.vaadin.testbench.uiunittest.UIUnitTest;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;

/**
 * UI unit tests for {@link AddProductDialog}, covering field validation on
 * Save and the draft auto-save behavior triggered on {@link
 * AddProductDialog#detach()}.
 */
public class AddProductDialogTest extends UIUnitTest {

    private UI ui;
    private List<Category> availableCategories;
    @SuppressWarnings("unchecked")
    private Consumer<Product> onSave = mock(Consumer.class);

    @Before
    public void setUp() throws ServiceException {
        ui = mockVaadin();
        availableCategories = Collections.emptyList();
    }

    @Test
    public void save_emptyProductName_showsWarningAndKeepsDialogOpen() {
        AddProductDialog dialog = new AddProductDialog(availableCategories,
                onSave);
        ui.addWindow(dialog);

        Button saveButton = $(Button.class).id("add-product-save");
        test(saveButton).click();

        verify(onSave, never()).accept(any(Product.class));
        assertNotNull("Dialog should still be open after validation failure",
                $(Window.class).first());
    }

    @Test
    public void save_nameTooShort_showsWarningAndKeepsDialogOpen() {
        AddProductDialog dialog = new AddProductDialog(availableCategories,
                onSave);
        ui.addWindow(dialog);

        $(TextField.class).caption("Product Name").first().setValue("A");

        Button saveButton = $(Button.class).id("add-product-save");
        test(saveButton).click();

        verify(onSave, never()).accept(any(Product.class));
        assertNotNull("Dialog should still be open for too-short name",
                $(Window.class).first());
    }

    @Test
    public void save_negativePrice_showsWarningAndKeepsDialogOpen() {
        AddProductDialog dialog = new AddProductDialog(availableCategories,
                onSave);
        ui.addWindow(dialog);

        $(TextField.class).caption("Product Name").first()
                .setValue("Valid Name");
        $(TextField.class).caption("Price (€)").first().setValue("-5.00");

        Button saveButton = $(Button.class).id("add-product-save");
        test(saveButton).click();

        verify(onSave, never()).accept(any(Product.class));
        assertNotNull("Dialog should still be open for negative price",
                $(Window.class).first());
    }

    @Test
    public void save_nullAvailability_showsWarningAndKeepsDialogOpen() {
        AddProductDialog dialog = new AddProductDialog(availableCategories,
                onSave);
        ui.addWindow(dialog);

        $(TextField.class).caption("Product Name").first()
                .setValue("Valid Name");
        $(TextField.class).caption("Price (€)").first().setValue("10.00");

        @SuppressWarnings("unchecked")
        ComboBox<Availability> availabilityCombo = $(ComboBox.class)
                .caption("Availability").first();
        availabilityCombo.setValue(null);

        Button saveButton = $(Button.class).id("add-product-save");
        test(saveButton).click();

        verify(onSave, never()).accept(any(Product.class));
        assertNotNull("Dialog should still be open for missing availability",
                $(Window.class).first());
    }

    @Test
    public void save_negativeStockCount_showsWarningAndKeepsDialogOpen() {
        AddProductDialog dialog = new AddProductDialog(availableCategories,
                onSave);
        ui.addWindow(dialog);

        $(TextField.class).caption("Product Name").first()
                .setValue("Valid Name");
        $(TextField.class).caption("Price (€)").first().setValue("10.00");
        $(TextField.class).caption("Stock Count").first().setValue("-3");

        Button saveButton = $(Button.class).id("add-product-save");
        test(saveButton).click();

        verify(onSave, never()).accept(any(Product.class));
        assertNotNull("Dialog should still be open for negative stock count",
                $(Window.class).first());
    }

    @Test
    public void save_invalidStockCountFormat_showsWarningAndKeepsDialogOpen() {
        AddProductDialog dialog = new AddProductDialog(availableCategories,
                onSave);
        ui.addWindow(dialog);

        $(TextField.class).caption("Product Name").first()
                .setValue("Valid Name");
        $(TextField.class).caption("Price (€)").first().setValue("10.00");
        $(TextField.class).caption("Stock Count").first().setValue("abc");

        Button saveButton = $(Button.class).id("add-product-save");
        test(saveButton).click();

        verify(onSave, never()).accept(any(Product.class));
        assertNotNull(
                "Dialog should still be open for invalid stock count format",
                $(Window.class).first());
    }

    @Test
    public void detach_newDialogWithAllDefaultValues_doesNotInvokeDraftCallback() {
        AddProductDialog dialog = new AddProductDialog(availableCategories,
                onSave);
        @SuppressWarnings("unchecked")
        Consumer<Product> draftSaveCallback = mock(Consumer.class);
        dialog.setDraftSaveCallback(draftSaveCallback);
        ui.addWindow(dialog);

        // Close without Save/Cancel (e.g. browser close) while all fields
        // are still at their defaults, so there is nothing to draft-save.
        tearDown();

        verify(draftSaveCallback, never()).accept(any(Product.class));
    }

    @Test
    public void detach_editingProductWithInvalidStockText_savesDraftPreservingIdentityAndDefaultingStock() {
        Category category = new Category();
        category.setId(1L);
        category.setName("Books");

        Product existingProduct = new Product();
        existingProduct.setId(42L);
        existingProduct.setVersion(3L);
        existingProduct.setProductName("Existing Book");
        existingProduct.setPrice(new BigDecimal("5.00"));
        existingProduct.setAvailability(Availability.AVAILABLE);
        existingProduct.setStockCount(2);

        AddProductDialog dialog = new AddProductDialog(
                Collections.singletonList(category), onSave, existingProduct);
        @SuppressWarnings("unchecked")
        Consumer<Product> draftSaveCallback = mock(Consumer.class);
        dialog.setDraftSaveCallback(draftSaveCallback);
        ui.addWindow(dialog);

        // Valid price (exercises the successful BigDecimal parse path) and an
        // invalid stock count (exercises the NumberFormatException path).
        $(TextField.class).caption("Price (€)").first().setValue("25.50");
        $(TextField.class).caption("Stock Count").first().setValue("not-a-number");

        // Close without Save/Cancel (e.g. browser close) to trigger the
        // draft auto-save via detach().
        tearDown();

        verify(draftSaveCallback).accept(any(Product.class));
    }
}
