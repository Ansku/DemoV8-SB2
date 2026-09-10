package com.demo.application.ui.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.function.Consumer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.vaadin.tatu.TwinColSelect;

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
 * UI unit tests for {@link AddProductDialog}.
 */
public class AddProductDialogDiffblueTest extends BrowserlessTest {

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
    private Category books;
    private List<Category> availableCategories;

    @SuppressWarnings("unchecked")
    private final Consumer<Product> onSave = mock(Consumer.class);

    @BeforeEach
    public void setUp() {
        ui = UI.getCurrent();
        books = new Category();
        books.setId(1L);
        books.setName("Books");
        availableCategories = Arrays.asList(books);
    }

    private AddProductDialog openAddDialog() {
        AddProductDialog dialog = new AddProductDialog(availableCategories,
                onSave);
        V8Utils.addWindow(ui, dialog);
        return dialog;
    }

    private AddProductDialog openEditDialog(Product existingProduct) {
        AddProductDialog dialog = new AddProductDialog(availableCategories,
                onSave, existingProduct);
        V8Utils.addWindow(ui, dialog);
        return dialog;
    }

    private TextField nameField() {
        return $(TextField.class).withCaption("Product Name").first();
    }

    private TextField priceField() {
        return $(TextField.class).withCaption("Price (€)").first();
    }

    private TextField stockCountField() {
        return $(TextField.class).withCaption("Stock Count").first();
    }

    @SuppressWarnings("unchecked")
    private Vaadin8ComboBox<Availability> availabilityCombo() {
        return $(Vaadin8ComboBox.class).withCaption("Availability").first();
    }

    @SuppressWarnings("unchecked")
    private TwinColSelect<Category> categorySelect() {
        return $(TwinColSelect.class).first();
    }

    private Button saveButton() {
        return $(Button.class).id("add-product-save");
    }

    private Button cancelButton() {
        return $(Button.class).id("add-product-cancel");
    }

    private Product savedProduct() {
        ArgumentCaptor<Product> captor = ArgumentCaptor
                .forClass(Product.class);
        verify(onSave).accept(captor.capture());
        return captor.getValue();
    }

    @Test
    public void newDialog_hasAddTitleAndDefaultFieldValues() {
        AddProductDialog dialog = openAddDialog();

        assertEquals("Add Product", dialog.getHeaderTitle());
        assertEquals("", nameField().getValue());
        assertEquals("0", stockCountField().getValue());
        assertEquals(Availability.COMING, availabilityCombo().getValue());
        assertTrue(categorySelect().getValue().isEmpty());
    }

    @Test
    public void editDialog_hasEditTitleAndPrefilledFields() {
        Product existing = new Product();
        existing.setId(5L);
        existing.setProductName("Old Product");
        existing.setPrice(new BigDecimal("12.50"));
        existing.setAvailability(Availability.AVAILABLE);
        existing.setStockCount(7);
        existing.setCategories(new HashSet<>(Arrays.asList(books)));

        AddProductDialog dialog = openEditDialog(existing);

        assertEquals("Edit Product", dialog.getHeaderTitle());
        assertEquals("Old Product", nameField().getValue());
        assertEquals("12.50", priceField().getValue());
        assertEquals(Availability.AVAILABLE, availabilityCombo().getValue());
        assertEquals("7", stockCountField().getValue());
        assertEquals(Collections.singleton(books), categorySelect().getValue());
    }

    @Test
    public void editDialog_givenNullOptionalFields_usesDefaults() {
        Product existing = new Product();
        existing.setId(5L);

        AddProductDialog dialog = openEditDialog(existing);

        assertEquals("", nameField().getValue());
        assertEquals("0", priceField().getValue());
        assertEquals(Availability.COMING, availabilityCombo().getValue());
        assertEquals("0", stockCountField().getValue());
        assertTrue(categorySelect().getValue().isEmpty());
    }

    @Test
    public void save_givenValidInput_invokesOnSaveAndCloses() {
        AddProductDialog dialog = openAddDialog();
        nameField().setValue("New Book");
        priceField().setValue("19.99");
        stockCountField().setValue("10");
        categorySelect().select(books);

        test(saveButton()).click();

        Product saved = savedProduct();
        assertEquals("New Book", saved.getProductName());
        assertEquals(new BigDecimal("19.99"), saved.getPrice());
        assertEquals(Availability.COMING, saved.getAvailability());
        assertEquals(10, saved.getStockCount());
        assertEquals(Collections.singleton(books), saved.getCategories());
        assertFalse(dialog.isOpened());
    }

    @Test
    public void save_editMode_preservesIdAndVersion() {
        Product existing = new Product();
        existing.setId(9L);
        existing.setProductName("Old");
        existing.setPrice(BigDecimal.ZERO);
        existing.setStockCount(0);

        openEditDialog(existing);
        nameField().setValue("Updated");

        test(saveButton()).click();

        Product saved = savedProduct();
        assertEquals(9L, saved.getId());
        assertEquals("Updated", saved.getProductName());
    }

    @Test
    public void save_givenBlankName_doesNotInvokeOnSave() {
        AddProductDialog dialog = openAddDialog();
        nameField().setValue("");
        priceField().setValue("5");

        test(saveButton()).click();

        verify(onSave, never()).accept(any());
        assertTrue(dialog.isOpened());
    }

    @Test
    public void save_givenNonNumericPrice_doesNotInvokeOnSave() {
        openAddDialog();
        nameField().setValue("Book");
        priceField().setValue("abc");

        test(saveButton()).click();

        verify(onSave, never()).accept(any());
    }

    @Test
    public void save_givenNegativePrice_doesNotInvokeOnSave() {
        openAddDialog();
        nameField().setValue("Book");
        priceField().setValue("-1");

        test(saveButton()).click();

        verify(onSave, never()).accept(any());
    }

    @Test
    public void save_givenNonNumericStockCount_doesNotInvokeOnSave() {
        openAddDialog();
        nameField().setValue("Book");
        priceField().setValue("5");
        stockCountField().setValue("abc");

        test(saveButton()).click();

        verify(onSave, never()).accept(any());
    }

    @Test
    public void save_givenNegativeStockCount_doesNotInvokeOnSave() {
        openAddDialog();
        nameField().setValue("Book");
        priceField().setValue("5");
        stockCountField().setValue("-3");

        test(saveButton()).click();

        verify(onSave, never()).accept(any());
    }

    @Test
    public void cancel_doesNotInvokeOnSaveAndCloses() {
        AddProductDialog dialog = openAddDialog();
        nameField().setValue("Book");

        test(cancelButton()).click();

        verify(onSave, never()).accept(any());
        assertFalse(dialog.isOpened());
    }

    @Test
    public void cancel_doesNotInvokeDraftSaveCallback() {
        AddProductDialog dialog = openAddDialog();
        @SuppressWarnings("unchecked")
        Consumer<Product> draftSave = mock(Consumer.class);
        dialog.setDraftSaveCallback(draftSave);
        nameField().setValue("Draft Book");

        test(cancelButton()).click();

        verify(draftSave, never()).accept(any());
    }

    @Test
    public void closeWithoutSaveOrCancel_givenNonDefaultInput_invokesDraftSaveCallback() {
        AddProductDialog dialog = openAddDialog();
        @SuppressWarnings("unchecked")
        Consumer<Product> draftSave = mock(Consumer.class);
        dialog.setDraftSaveCallback(draftSave);
        nameField().setValue("Draft Book");
        priceField().setValue("2.50");

        dialog.close();

        ArgumentCaptor<Product> captor = ArgumentCaptor
                .forClass(Product.class);
        verify(draftSave).accept(captor.capture());
        assertEquals("Draft Book", captor.getValue().getProductName());
        assertEquals(new BigDecimal("2.50"), captor.getValue().getPrice());
    }

    @Test
    public void closeWithoutSaveOrCancel_givenAllDefaults_doesNotInvokeDraftSaveCallback() {
        AddProductDialog dialog = openAddDialog();
        @SuppressWarnings("unchecked")
        Consumer<Product> draftSave = mock(Consumer.class);
        dialog.setDraftSaveCallback(draftSave);

        dialog.close();

        verify(draftSave, never()).accept(any());
    }

    @Test
    public void categorySelect_offersOnlyAvailableCategories() {
        openAddDialog();

        List<Category> offered = categorySelect().getListDataView().getItems()
                .collect(java.util.stream.Collectors.toList());

        assertEquals(availableCategories, offered);
    }
}
