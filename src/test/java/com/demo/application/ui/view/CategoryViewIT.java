package com.demo.application.ui.view;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

import com.vaadin.testbench.elements.ButtonElement;
import com.vaadin.testbench.elements.TextFieldElement;
import com.vaadin.testbench.elements.WindowElement;

/**
 * E2E tests for CategoryView.
 *
 * Requirements covered:
 *   R224  [functional · Bel 1.45] — category name too short is rejected
 *   R466  [functional]            — authenticated user sees Add Category button
 *   R315-equiv                    — guest does not see Add Category button
 */
public class CategoryViewIT extends AbstractE2ETest {

    /**
     * Authenticated user navigates to Categories — Add Category button is visible.
     */
    @Test
    public void authenticatedUser_seesAddCategoryButton() {
        loginAs("User0");
        navigateTo("nav-categories");

        ButtonElement addBtn = $(ButtonElement.class).id("add-category-btn");
        assertNotNull("Add Category button should be present", addBtn);
        assertTrue("Add Category button should be visible when logged in",
                addBtn.isDisplayed());
    }

    /**
     * Guest user does not see the Add Category button.
     */
    @Test
    public void guestUser_addCategoryButtonHidden() {
        navigateTo("nav-categories");

        assertFalse("Add Category button should not exist for guests",
                elementExistsById("add-category-btn"));
    }

    /**
     * R224 — Given field.category_name (too short), When validation.reject_input,
     *         Then require.min_length_five_characters.
     *
     * Opening the Add Category dialog and submitting a name shorter than 5
     * characters must not close the dialog — validation rejects it.
     */
    @Test
    public void addCategoryDialog_shortName_isRejected() {
        loginAs("User0");
        navigateTo("nav-categories");

        $(ButtonElement.class).id("add-category-btn").click();

        // Wait for Vaadin window animation to complete before asserting
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.className("v-window")));
        WindowElement dialog = $(WindowElement.class).first();
        assertTrue("Dialog should be displayed", dialog.isDisplayed());

        // Enter a name that is too short (< 5 chars)
        TextFieldElement nameField = dialog.$(TextFieldElement.class).first();
        nameField.setValue("AB");

        // Try to save
        $(ButtonElement.class).id("add-category-save").click();

        // Dialog should still be open (validation prevented save)
        assertTrue("Dialog should remain open after short name",
                $(WindowElement.class).exists());
    }

    /**
     * Opening the Add Category dialog and clicking Cancel closes it cleanly.
     */
    @Test
    public void addCategoryDialog_cancel_closesDialog() {
        loginAs("User0");
        navigateTo("nav-categories");

        $(ButtonElement.class).id("add-category-btn").click();
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.className("v-window")));
        assertTrue("Dialog should open", $(WindowElement.class).exists());

        $(ButtonElement.class).id("add-category-cancel").click();
        assertFalse("Dialog should close after Cancel",
                $(WindowElement.class).exists());
    }
}
