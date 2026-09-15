package com.demo.application.ui.view;

import java.util.function.Consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.demo.application.data.Category;
import com.vaadin.featurepack.ui.FormLayout;
import com.vaadin.featurepack.ui.HorizontalLayout;
import com.vaadin.featurepack.util.V8Utils;
import com.vaadin.flow.component.ModalityMode;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.textfield.TextField;

/**
 * Dialog window for adding a new or editing an existing {@link Category}.
 * Provides a field for the category name with input validation matching the
 * entity constraints ({@code min = 5, max = 40}).
 */
public class AddCategoryDialog extends Dialog {

    private static final Logger LOGGER = LoggerFactory
            .getLogger(AddCategoryDialog.class);

    /** Minimum length for category name (matches entity constraint). */
    private static final int CATEGORY_NAME_MIN_LENGTH = 5;

    /** Maximum length for category name (matches entity constraint). */
    private static final int CATEGORY_NAME_MAX_LENGTH = 40;

    private final TextField categoryNameField;

    /**
     * The category being edited, or {@code null} when creating a new category.
     */
    private final Category editingCategory;

    /**
     * Creates a new dialog for adding a category.
     *
     * @param onSave
     *            callback invoked with the new {@link Category} when the user
     *            clicks Save and validation passes
     */
    public AddCategoryDialog(Consumer<Category> onSave) {
        this(onSave, null);
    }

    /**
     * Creates a dialog for adding a new category or editing an existing one. If
     * {@code existingCategory} is non-null, the dialog opens in edit mode with
     * the name field pre-filled and the title set to "Edit Category".
     *
     * @param onSave
     *            callback invoked with the (new or updated) {@link Category}
     *            when the user clicks Save and validation passes
     * @param existingCategory
     *            the category to edit, or {@code null} to create a new category
     */
    public AddCategoryDialog(Consumer<Category> onSave,
            Category existingCategory) {
        super(existingCategory != null ? "Edit Category" : "Add Category");
        editingCategory = existingCategory;
        setModality(ModalityMode.STRICT);
        setResizable(false);
        setWidth("400px");
        V8Utils.center(this);

        FormLayout form = new FormLayout();
        form.setMargin(true);

        categoryNameField = new TextField("Category Name");
        categoryNameField.setMaxLength(CATEGORY_NAME_MAX_LENGTH);
        categoryNameField.setWidth("100%");
        categoryNameField.setRequiredIndicatorVisible(true);

        form.add(categoryNameField);

        // Pre-fill field when editing an existing category
        if (editingCategory != null) {
            categoryNameField.setValue(editingCategory.getName() != null
                    ? editingCategory.getName()
                    : "");
        }

        Button saveButton = new Button("Save", event -> {
            Category category = validateAndBuild();
            if (category != null) {
                LOGGER.info("category_dialog_save: mode={}, categoryName={}",
                        editingCategory != null ? "edit" : "add",
                        category.getName());
                onSave.accept(category);
                close();
            }
        });
        saveButton.setId("add-category-save");

        Button cancelButton = new Button("Cancel", event -> {
            LOGGER.debug("add_category_dialog_cancel");
            close();
        });
        cancelButton.setId("add-category-cancel");

        HorizontalLayout buttons = new HorizontalLayout(saveButton,
                cancelButton);

        form.add(buttons);
        add(form);
    }

    /**
     * Validates the category name field and builds a {@link Category} if
     * validation passes.
     *
     * @return a new {@link Category} or {@code null} if validation failed
     */
    private Category validateAndBuild() {
        String name = categoryNameField.getValue();
        if (name == null || name.trim().isEmpty()) {
            Notification.show("Category name is required.")
                    .addThemeVariants(NotificationVariant.LUMO_WARNING);
            return null;
        }
        name = name.trim();
        if (name.length() < CATEGORY_NAME_MIN_LENGTH
                || name.length() > CATEGORY_NAME_MAX_LENGTH) {
            Notification
                    .show("Category name must be between "
                            + CATEGORY_NAME_MIN_LENGTH + " and "
                            + CATEGORY_NAME_MAX_LENGTH + " characters.")
                    .addThemeVariants(NotificationVariant.LUMO_WARNING);
            return null;
        }

        Category category;
        if (editingCategory != null) {
            // Preserve identity (ID + version) so the update is applied to
            // the correct row and optimistic locking works correctly.
            category = new Category(editingCategory);
        } else {
            category = new Category();
        }
        category.setName(name);
        return category;
    }
}
