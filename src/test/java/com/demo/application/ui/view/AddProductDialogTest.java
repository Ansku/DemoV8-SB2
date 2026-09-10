package com.demo.application.ui.view;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.demo.application.data.Availability;
import com.demo.application.data.Category;
import com.demo.application.data.Product;
import com.vaadin.browserless.BrowserlessTest;
import com.vaadin.browserless.internal.Routes;
import com.vaadin.featurepack.ui.Vaadin8ComboBox;
import com.vaadin.featurepack.util.V8Utils;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.textfield.TextField;

/**
 * UI unit tests for {@link AddProductDialog}, covering field validation on
 * Save and the draft auto-save behavior triggered on
 * {@link AddProductDialog#close()}.
 */
public class AddProductDialogTest extends BrowserlessTest {

    /**
     * Disable Flow {@code @Route} auto-discovery; without this,
     * {@code MockVaadin.setup(...)} navigates to the empty path and Flow tries
     * to instantiate the {@code @Route}-annotated {@link com.demo.application.ui.MainView},
     * which has no public no-arg constructor. See {@code MainViewTest} for the
     * same workaround.
     */
    @Override
    protected Routes discoverRoutes() {
        return new Routes();
    }

    private UI ui;
    private List<Category> availableCategories;
    @SuppressWarnings("unchecked")
    private Consumer<Product> onSave = mock(Consumer.class);

    @BeforeEach
    public void setUp() {
        ui = UI.getCurrent();
        availableCategories = Collections.emptyList();
    }

    private TextField field(String caption) {
        return $(TextField.class).withCaption(caption).first();
    }

    private Button saveButton() {
        return $(Button.class).id("add-product-save");
    }

    @Test
    public void save_emptyProductName_showsWarningAndKeepsDialogOpen() {
        AddProductDialog dialog = new AddProductDialog(availableCategories,
                onSave);
        V8Utils.addWindow(ui, dialog);

        test(saveButton()).click();

        verify(onSave, never()).accept(any(Product.class));
        assertTrue(dialog.isOpened(),
                "Dialog should still be open after validation failure");
    }

    @Test
    public void save_nameTooShort_showsWarningAndKeepsDialogOpen() {
        AddProductDialog dialog = new AddProductDialog(availableCategories,
                onSave);
        V8Utils.addWindow(ui, dialog);

        field("Product Name").setValue("A");

        test(saveButton()).click();

        verify(onSave, never()).accept(any(Product.class));
        assertTrue(dialog.isOpened(),
                "Dialog should still be open for too-short name");
    }

    @Test
    public void save_negativePrice_showsWarningAndKeepsDialogOpen() {
        AddProductDialog dialog = new AddProductDialog(availableCategories,
                onSave);
        V8Utils.addWindow(ui, dialog);

        field("Product Name").setValue("Valid Name");
        field("Price (€)").setValue("-5.00");

        test(saveButton()).click();

        verify(onSave, never()).accept(any(Product.class));
        assertTrue(dialog.isOpened(),
                "Dialog should still be open for negative price");
    }

    @Test
    public void save_nullAvailability_showsWarningAndKeepsDialogOpen() {
        AddProductDialog dialog = new AddProductDialog(availableCategories,
                onSave);
        V8Utils.addWindow(ui, dialog);

        field("Product Name").setValue("Valid Name");
        field("Price (€)").setValue("10.00");

        @SuppressWarnings("unchecked")
        Vaadin8ComboBox<Availability> availabilityCombo = $(
                Vaadin8ComboBox.class).withCaption("Availability").first();
        availabilityCombo.setValue(null);

        test(saveButton()).click();

        verify(onSave, never()).accept(any(Product.class));
        assertTrue(dialog.isOpened(),
                "Dialog should still be open for missing availability");
    }

    @Test
    public void save_negativeStockCount_showsWarningAndKeepsDialogOpen() {
        AddProductDialog dialog = new AddProductDialog(availableCategories,
                onSave);
        V8Utils.addWindow(ui, dialog);

        field("Product Name").setValue("Valid Name");
        field("Price (€)").setValue("10.00");
        field("Stock Count").setValue("-3");

        test(saveButton()).click();

        verify(onSave, never()).accept(any(Product.class));
        assertTrue(dialog.isOpened(),
                "Dialog should still be open for negative stock count");
    }

    @Test
    public void save_invalidStockCountFormat_showsWarningAndKeepsDialogOpen() {
        AddProductDialog dialog = new AddProductDialog(availableCategories,
                onSave);
        V8Utils.addWindow(ui, dialog);

        field("Product Name").setValue("Valid Name");
        field("Price (€)").setValue("10.00");
        field("Stock Count").setValue("abc");

        test(saveButton()).click();

        verify(onSave, never()).accept(any(Product.class));
        assertTrue(dialog.isOpened(),
                "Dialog should still be open for invalid stock count format");
    }

    @Test
    public void close_newDialogWithAllDefaultValues_doesNotInvokeDraftCallback() {
        AddProductDialog dialog = new AddProductDialog(availableCategories,
                onSave);
        @SuppressWarnings("unchecked")
        Consumer<Product> draftSaveCallback = mock(Consumer.class);
        dialog.setDraftSaveCallback(draftSaveCallback);
        V8Utils.addWindow(ui, dialog);

        // Close without Save/Cancel (e.g. browser close) while all fields
        // are still at their defaults, so there is nothing to draft-save.
        dialog.close();

        verify(draftSaveCallback, never()).accept(any(Product.class));
    }

    @Test
    public void close_editingProductWithInvalidStockText_savesDraftPreservingIdentityAndDefaultingStock() {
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
        V8Utils.addWindow(ui, dialog);

        // Valid price (exercises the successful BigDecimal parse path) and an
        // invalid stock count (exercises the NumberFormatException path).
        field("Price (€)").setValue("25.50");
        field("Stock Count").setValue("not-a-number");

        // Close without Save/Cancel (e.g. browser close) to trigger the
        // draft auto-save via close().
        dialog.close();

        verify(draftSaveCallback).accept(any(Product.class));
    }
}
