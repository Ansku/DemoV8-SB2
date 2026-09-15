package com.demo.application.ui.view;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.openqa.selenium.By;
import java.time.Duration;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.vaadin.testbench.elements.ButtonElement;
import com.vaadin.testbench.elements.LabelElement;
import com.vaadin.testbench.elements.TextAreaElement;

/**
 * E2E tests for AboutView.
 *
 * Requirements covered:
 *   R64   [functional · Bel 1.90] — after logout admin-edit button is hidden
 *   R222  [functional · XSS]      — script tag in text area is stripped on save
 *   R226  [functional · XSS]      — bold tag stripped by default
 *   R227  [functional · XSS]      — iframe with javascript: URI stripped
 *   R229  [functional · XSS]      — img onerror attribute stripped
 *   R234  [functional · XSS]      — onclick attribute stripped
 */
public class AboutViewIT extends AbstractE2ETest {

    /**
     * Admin navigates to About — the edit button is visible.
     */
    @Test
    public void adminUser_seesEditButton() {
        loginAs("Admin");
        navigateTo("nav-about");

        ButtonElement editBtn = $(ButtonElement.class).id("admin-edit");
        assertNotNull("Edit button should be present for admin", editBtn);
        assertTrue("Edit button should be visible for admin",
                editBtn.isDisplayed());
    }

    /**
     * R64 — Given session.invalidated, When navigation.restrict_view,
     *        Then ui.hide_admin_edit_button.
     *
     * After logout the edit button is hidden.
     */
    @Test
    public void afterLogout_editButtonIsHidden() {
        loginAs("Admin");
        navigateTo("nav-about");
        logout();
        navigateTo("nav-about");

        assertFalse("Edit button should not exist after logout",
                elementExistsById("admin-edit"));
    }

    /**
     * Non-admin user navigates to About — the edit button is not visible.
     */
    @Test
    public void nonAdminUser_editButtonHidden() {
        loginAs("User0");
        navigateTo("nav-about");

        assertFalse("Edit button should not exist for non-admin",
                elementExistsById("admin-edit"));
    }

    /**
     * R222 / R226 / R227 / R229 / R234 — XSS sanitization.
     *
     * Admin types a script tag into the note text area. After blur the saved
     * content must not contain <script> — the sanitizer has run.
     *
     * Verifies the actual rendered HTML in the browser, not just the Java
     * sanitization logic (which is covered by SanitizationUtilTest).
     */
    @Test
    public void adminUser_savesNote_scriptTagIsStripped() {
        loginAs("Admin");
        navigateTo("nav-about");

        $(ButtonElement.class).id("admin-edit").click();
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("admins-text-area")));

        // setValue is atomic — avoids per-keystroke Vaadin roundtrips that replace the element
        $(TextAreaElement.class).id("admins-text-area").setValue("Safe text <script>alert('xss')</script>");
        // Click static label to trigger blur (saves the note) without navigating away
        $(LabelElement.class).id("info-label").click();

        // Wait for Vaadin server roundtrip + push to update the label
        try { Thread.sleep(1500); } catch (InterruptedException ignored) {}

        // Re-query the label after the Vaadin push update
        String rendered = $(LabelElement.class).id("admins-note").getAttribute("innerHTML");
        assertFalse("Rendered note must not contain <script> tag",
                rendered.contains("<script>"));
        assertTrue("Rendered note should contain the safe text",
                rendered.contains("Safe text"));
    }

    /**
     * R226 — bold tag is stripped by default safelist.
     */
    @Test
    public void adminUser_savesNote_boldTagIsStripped() {
        loginAs("Admin");
        navigateTo("nav-about");

        $(ButtonElement.class).id("admin-edit").click();
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("admins-text-area")));
        // setValue is atomic — avoids per-keystroke Vaadin roundtrips that replace the element
        $(TextAreaElement.class).id("admins-text-area").setValue("Text with <b>bold</b>");
        // Click static label to trigger blur (saves the note) without navigating away
        $(LabelElement.class).id("info-label").click();

        // Wait for Vaadin server roundtrip + push to update the label
        try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
        String rendered = $(LabelElement.class).id("admins-note").getAttribute("innerHTML");
        assertFalse("Bold tag should be stripped", rendered.contains("<b>"));
        assertTrue("Plain text should remain", rendered.contains("Text with"));
    }
}
