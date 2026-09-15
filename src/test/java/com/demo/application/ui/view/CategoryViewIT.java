package com.demo.application.ui.view;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.flow.component.dialog.testbench.DialogElement;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

import com.vaadin.flow.component.button.testbench.ButtonElement;
import com.vaadin.flow.component.textfield.testbench.TextFieldElement;

/**
 * E2E tests for CategoryView.
 *
 * Requirements covered:
 *   R224  [functional · Bel 1.45] — category name too short is rejected
 *   R466  [functional]            — authenticated user sees Add Category button
 *   R315-equiv                    — guest does not see Add Category button
 */
class CategoryViewIT extends AbstractE2ETest {

    /**
     * Authenticated user navigates to Categories — Add Category button is visible.
     */
    @Test
    void authenticatedUser_seesAddCategoryButton() {
        loginAs("User0");
        navigateTo("nav-categories");

        ButtonElement addBtn = $(ButtonElement.class).id("add-category-btn");
        assertNotNull(addBtn, "Add Category button should be present");
        assertTrue(addBtn.isDisplayed(), "Add Category button should be visible when logged in");
    }

    /**
     * Guest user does not see the Add Category button.
     */
    @Test
    void guestUser_addCategoryButtonHidden() {
        navigateTo("nav-categories");

        assertFalse(elementExistsById("add-category-btn"), "Add Category button should not exist for guests");
    }

    /**
     * R224 — Given field.category_name (too short), When validation.reject_input,
     *         Then require.min_length_five_characters.
     *
     * Opening the Add Category dialog and submitting a name shorter than 5
     * characters must not close the dialog — validation rejects it.
     */
    @Test
    void addCategoryDialog_shortName_isRejected() {
        loginAs("User0");
        navigateTo("nav-categories");

        $(ButtonElement.class).id("add-category-btn").click();

        // Wait for the dialog overlay to render before asserting
        DialogElement dialog = $(DialogElement.class).waitForFirst();
        assertTrue(dialog.isOpen(), "Dialog should be displayed");

        // Enter a name that is too short (< 5 chars)
        TextFieldElement nameField = dialog.$(TextFieldElement.class).first();
        nameField.setValue("AB");

        // Try to save
        $(ButtonElement.class).id("add-category-save").click();

        // Dialog should still be open (validation prevented save)
        assertTrue($(DialogElement.class).exists(), "Dialog should remain open after short name");
    }

    /**
     * Opening the Add Category dialog and clicking Cancel closes it cleanly.
     */
    @Test
    void addCategoryDialog_cancel_closesDialog() {
        loginAs("User0");
        navigateTo("nav-categories");

        $(ButtonElement.class).id("add-category-btn").click();
        // Wait for the dialog overlay to render before asserting
        DialogElement dialog = $(DialogElement.class).waitForFirst();
        assertTrue(dialog.isOpen(), "Dialog should be displayed");

        $(ButtonElement.class).id("add-category-cancel").click();
        // Closing detaches the <vaadin-dialog> from the DOM asynchronously.
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(d -> !$(DialogElement.class).first().isOpen());
        assertFalse($(DialogElement.class).exists(), "Dialog should close after Cancel");
    }
}
