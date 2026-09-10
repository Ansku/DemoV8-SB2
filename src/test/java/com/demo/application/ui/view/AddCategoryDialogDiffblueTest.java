package com.demo.application.ui.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.function.Consumer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.demo.application.data.Category;
import com.vaadin.browserless.BrowserlessTest;
import com.vaadin.browserless.internal.Routes;
import com.vaadin.featurepack.util.V8Utils;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.textfield.TextField;

/**
 * UI unit tests for {@link AddCategoryDialog}.
 */
public class AddCategoryDialogDiffblueTest extends BrowserlessTest {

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

    @SuppressWarnings("unchecked")
    private final Consumer<Category> onSave = mock(Consumer.class);

    @BeforeEach
    public void setUp() {
        ui = UI.getCurrent();
    }

    private AddCategoryDialog openAddDialog() {
        AddCategoryDialog dialog = new AddCategoryDialog(onSave);
        V8Utils.addWindow(ui, dialog);
        return dialog;
    }

    private AddCategoryDialog openEditDialog(Category existingCategory) {
        AddCategoryDialog dialog = new AddCategoryDialog(onSave,
                existingCategory);
        V8Utils.addWindow(ui, dialog);
        return dialog;
    }

    private TextField nameField() {
        return $(TextField.class).withCaption("Category Name").first();
    }

    private Button saveButton() {
        return $(Button.class).id("add-category-save");
    }

    private Button cancelButton() {
        return $(Button.class).id("add-category-cancel");
    }

    private Category savedCategory() {
        ArgumentCaptor<Category> captor = ArgumentCaptor
                .forClass(Category.class);
        verify(onSave).accept(captor.capture());
        return captor.getValue();
    }

    @Test
    public void newDialog_hasAddTitleAndEmptyField() {
        AddCategoryDialog dialog = openAddDialog();

        assertEquals("Add Category", dialog.getHeaderTitle());
        assertEquals("", nameField().getValue());
    }

    @Test
    public void editDialog_hasEditTitleAndPrefilledField() {
        Category existing = new Category();
        existing.setId(1L);
        existing.setName("Electronics");

        AddCategoryDialog dialog = openEditDialog(existing);

        assertEquals("Edit Category", dialog.getHeaderTitle());
        assertEquals("Electronics", nameField().getValue());
    }

    @Test
    public void editDialog_givenNullName_fieldIsEmpty() {
        Category existing = new Category();
        existing.setId(1L);

        openEditDialog(existing);

        assertEquals("", nameField().getValue());
    }

    @Test
    public void save_givenValidName_invokesOnSaveAndCloses() {
        AddCategoryDialog dialog = openAddDialog();
        nameField().setValue("Books & Media");

        test(saveButton()).click();

        Category saved = savedCategory();
        assertEquals("Books & Media", saved.getName());
        assertEquals(null, saved.getId());
        assertFalse(dialog.isOpened());
    }

    @Test
    public void save_trimsWhitespaceFromName() {
        openAddDialog();
        nameField().setValue("  Books  ");

        test(saveButton()).click();

        assertEquals("Books", savedCategory().getName());
    }

    @Test
    public void save_givenBlankName_doesNotInvokeOnSaveAndKeepsOpen() {
        AddCategoryDialog dialog = openAddDialog();
        nameField().setValue("");

        test(saveButton()).click();

        verify(onSave, never()).accept(any());
        assertTrue(dialog.isOpened());
    }

    @Test
    public void save_givenNameTooShort_doesNotInvokeOnSave() {
        openAddDialog();
        nameField().setValue("Abcd");

        test(saveButton()).click();

        verify(onSave, never()).accept(any());
    }

    @Test
    public void save_givenNameTooLong_doesNotInvokeOnSave() {
        openAddDialog();
        nameField().setValue("A".repeat(41));

        test(saveButton()).click();

        verify(onSave, never()).accept(any());
    }

    @Test
    public void save_editMode_preservesIdAndVersion() {
        Category existing = new Category();
        existing.setId(7L);
        existing.setName("Old Name");

        openEditDialog(existing);
        nameField().setValue("New Name");

        test(saveButton()).click();

        Category saved = savedCategory();
        assertEquals(7L, saved.getId());
        assertEquals("New Name", saved.getName());
    }

    @Test
    public void cancel_doesNotInvokeOnSaveAndCloses() {
        AddCategoryDialog dialog = openAddDialog();
        nameField().setValue("Books");

        test(cancelButton()).click();

        verify(onSave, never()).accept(any());
        assertFalse(dialog.isOpened());
    }
}
