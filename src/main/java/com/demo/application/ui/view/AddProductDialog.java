package com.demo.application.ui.view;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.vaadin.tatu.TwinColSelect;

import com.demo.application.data.Availability;
import com.demo.application.data.Category;
import com.demo.application.data.Product;
import com.vaadin.featurepack.ui.FormLayout;
import com.vaadin.featurepack.ui.HorizontalLayout;
import com.vaadin.featurepack.ui.Vaadin8ComboBox;
import com.vaadin.featurepack.util.V8Utils;
import com.vaadin.flow.component.ModalityMode;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.textfield.TextField;

/**
 * Dialog window for adding a new or editing an existing {@link Product}.
 * Provides fields for product name, price, availability, stock count, and
 * categories with input validation.
 */
public class AddProductDialog extends Dialog {

    private static final Logger LOGGER = LoggerFactory
            .getLogger(AddProductDialog.class);

    private static final int PRODUCT_NAME_MIN_LENGTH = 2;
    private static final int PRODUCT_NAME_MAX_LENGTH = 200;

    private final TextField productNameField;
    private final TextField priceField;
    private final Vaadin8ComboBox<Availability> availabilityCombo;
    private final TextField stockCountField;
    private final TwinColSelect<Category> categorySelect;

    /**
     * The product being edited, or {@code null} when creating a new product.
     */
    private final Product editingProduct;

    /**
     * Optional callback invoked on {@link #detach()} to auto-save the current
     * field values as a draft when the dialog is closed without an explicit
     * Save or Cancel (e.g. browser close, session timeout).
     */
    private Consumer<Product> draftSaveCallback;

    /**
     * Guard flag set to {@code true} when the user explicitly clicks Save or
     * Cancel. Prevents the {@link #detach()} hook from firing the draft save
     * callback for a normal dialog close.
     */
    private boolean completed;

    /**
     * Creates a new dialog for adding a product.
     *
     * @param availableCategories
     *            categories the user can choose from
     * @param onSave
     *            callback invoked with the new {@link Product} when the user
     *            clicks Save and validation passes
     */
    public AddProductDialog(Collection<Category> availableCategories,
            Consumer<Product> onSave) {
        this(availableCategories, onSave, null);
    }

    /**
     * Creates a dialog for adding a new product or editing an existing one. If
     * {@code existingProduct} is non-null, the dialog opens in edit mode with
     * fields pre-filled from the product and the title set to "Edit Product".
     *
     * @param availableCategories
     *            categories the user can choose from
     * @param onSave
     *            callback invoked with the (new or updated) {@link Product}
     *            when the user clicks Save and validation passes
     * @param existingProduct
     *            the product to edit, or {@code null} to create a new product
     */
    public AddProductDialog(Collection<Category> availableCategories,
            Consumer<Product> onSave, Product existingProduct) {
        super(existingProduct != null ? "Edit Product" : "Add Product");
        editingProduct = existingProduct;
        completed = false;
        setModality(ModalityMode.STRICT);
        setResizable(false);
        setWidth("500px");
        V8Utils.center(this);

        FormLayout form = new FormLayout();
        form.setMargin(true);

        productNameField = new TextField("Product Name");
        productNameField.setMaxLength(PRODUCT_NAME_MAX_LENGTH);
        productNameField.setWidth("100%");
        productNameField.setRequiredIndicatorVisible(true);

        priceField = new TextField("Price (€)");
        priceField.setWidth("100%");
        priceField.setRequiredIndicatorVisible(true);

        availabilityCombo = new Vaadin8ComboBox<>("Availability");
        availabilityCombo.setItems(Arrays.asList(Availability.values()));
        availabilityCombo.setClearButtonVisible(false);
        availabilityCombo.setValue(Availability.COMING);
        availabilityCombo.setWidth("100%");
        availabilityCombo.setRequiredIndicatorVisible(true);

        stockCountField = new TextField("Stock Count");
        stockCountField.setValue("0");
        stockCountField.setWidth("100%");
        stockCountField.setRequiredIndicatorVisible(true);

        categorySelect = new TwinColSelect<>();
        categorySelect.setLabel("Categories");
        categorySelect.setItems(availableCategories);
        categorySelect.setItemLabelGenerator(Category::getName);
        categorySelect.setWidth("100%");

        form.add(productNameField, priceField, availabilityCombo,
                stockCountField, categorySelect);

        // Pre-fill fields when editing an existing product
        if (editingProduct != null) {
            productNameField.setValue(editingProduct.getProductName() != null
                    ? editingProduct.getProductName()
                    : "");
            priceField.setValue(editingProduct.getPrice() != null
                    ? editingProduct.getPrice().toPlainString()
                    : "0");
            availabilityCombo.setValue(editingProduct.getAvailability() != null
                    ? editingProduct.getAvailability()
                    : Availability.COMING);
            stockCountField.setValue(editingProduct.getStockCount() != null
                    ? editingProduct.getStockCount().toString()
                    : "0");
            if (editingProduct.getCategories() != null) {
                categorySelect.setValue(editingProduct.getCategories());
            }
        }

        Button saveButton = new Button("Save", event -> {
            Product product = validateAndBuild();
            if (product != null) {
                completed = true;
                LOGGER.info("product_dialog_save: mode={}, productName={}",
                        editingProduct != null ? "edit" : "add",
                        product.getProductName());
                onSave.accept(product);
                close();
            }
        });
        saveButton.setId("add-product-save");

        Button cancelButton = new Button("Cancel", event -> {
            completed = true;
            LOGGER.debug("add_product_dialog_cancel");
            close();
        });
        cancelButton.setId("add-product-cancel");

        HorizontalLayout buttons = new HorizontalLayout(saveButton,
                cancelButton);

        form.add(buttons);
        add(form);
    }

    /**
     * Sets the callback invoked to auto-save the current form state as a draft
     * when the dialog is closed without an explicit Save or Cancel.
     *
     * @param draftSaveCallback
     *            callback that receives the partially-filled product, or
     *            {@code null} to disable draft auto-save
     */
    public void setDraftSaveCallback(Consumer<Product> draftSaveCallback) {
        this.draftSaveCallback = draftSaveCallback;
    }

    @Override
    public void close() {
        if (!completed && draftSaveCallback != null) {
            Product draft = buildDraftProduct();
            if (draft != null) {
                LOGGER.info(
                        "product_dialog_draft_autosave: mode={}, productName={}",
                        editingProduct != null ? "edit" : "add",
                        draft.getProductName());
                draftSaveCallback.accept(draft);
            }
        }
        super.close();
    }

    /**
     * Builds a {@link Product} from the current field values without
     * validation, preserving partial/invalid data for draft purposes. Returns
     * {@code null} if all fields are at their defaults (nothing to save).
     *
     * @return a product with the current field values, or {@code null}
     */
    private Product buildDraftProduct() {
        String name = productNameField.getValue();
        String priceStr = priceField.getValue();
        String stockStr = stockCountField.getValue();
        Availability availability = availabilityCombo.getValue();
        Set<Category> categories = new HashSet<>(categorySelect.getValue());

        // Skip saving an empty draft (all defaults, no user input)
        boolean nameEmpty = name == null || name.trim().isEmpty();
        boolean priceDefault = "".equals(priceStr) || "0".equals(priceStr);
        boolean stockDefault = "0".equals(stockStr);
        boolean availDefault = Availability.COMING.equals(availability);
        boolean catEmpty = categories.isEmpty();
        if (editingProduct == null && nameEmpty && priceDefault && stockDefault
                && availDefault && catEmpty) {
            return null;
        }

        Product product;
        if (editingProduct != null) {
            product = new Product(editingProduct);
        } else {
            product = new Product();
        }
        product.setProductName(name != null ? name.trim() : "");
        try {
            product.setPrice(new BigDecimal(priceStr.trim()));
        } catch (NumberFormatException e) {
            product.setPrice(BigDecimal.ZERO);
        }
        product.setAvailability(
                availability != null ? availability : Availability.COMING);
        try {
            product.setStockCount(Integer.parseInt(stockStr.trim()));
        } catch (NumberFormatException e) {
            product.setStockCount(0);
        }
        product.setCategories(categories);
        return product;
    }

    /**
     * Validates all input fields and builds a {@link Product} if validation
     * passes.
     *
     * @return a new {@link Product} or {@code null} if validation failed
     */
    private Product validateAndBuild() {
        String name = productNameField.getValue();
        if (name == null || name.trim().isEmpty()) {
            Notification.show("Product name is required.")
                    .addThemeVariants(NotificationVariant.LUMO_WARNING);
            return null;
        }
        name = name.trim();
        if (name.length() < PRODUCT_NAME_MIN_LENGTH
                || name.length() > PRODUCT_NAME_MAX_LENGTH) {
            Notification
                    .show("Product name must be between "
                            + PRODUCT_NAME_MIN_LENGTH + " and "
                            + PRODUCT_NAME_MAX_LENGTH + " characters.")
                    .addThemeVariants(NotificationVariant.LUMO_WARNING);
            return null;
        }

        BigDecimal price;
        try {
            price = new BigDecimal(priceField.getValue().trim());
            if (price.compareTo(BigDecimal.ZERO) < 0) {
                Notification.show("Price must not be negative.")
                        .addThemeVariants(NotificationVariant.LUMO_WARNING);
                return null;
            }
        } catch (NumberFormatException e) {
            Notification.show("Price must be a valid number.")
                    .addThemeVariants(NotificationVariant.LUMO_WARNING);
            return null;
        }

        Availability availability = availabilityCombo.getValue();
        if (availability == null) {
            Notification.show("Availability is required.")
                    .addThemeVariants(NotificationVariant.LUMO_WARNING);
            return null;
        }

        int stockCount;
        try {
            stockCount = Integer.parseInt(stockCountField.getValue().trim());
            if (stockCount < 0) {
                Notification.show("Stock count must not be negative.")
                        .addThemeVariants(NotificationVariant.LUMO_WARNING);
                return null;
            }
        } catch (NumberFormatException e) {
            Notification.show("Stock count must be a valid integer.")
                    .addThemeVariants(NotificationVariant.LUMO_WARNING);
            return null;
        }

        Set<Category> selectedCategories = new HashSet<>(
                categorySelect.getValue());

        Product product;
        if (editingProduct != null) {
            // Preserve identity (ID + version) so the update is applied to
            // the correct row and optimistic locking works correctly.
            product = new Product(editingProduct);
        } else {
            product = new Product();
        }
        product.setProductName(name);
        product.setPrice(price);
        product.setAvailability(availability);
        product.setStockCount(stockCount);
        product.setCategories(selectedCategories);

        return product;
    }

    /**
     * For test only
     * @return
     */
    public TwinColSelect<Category> getCategorySelect() {
        return categorySelect;
    }
}
