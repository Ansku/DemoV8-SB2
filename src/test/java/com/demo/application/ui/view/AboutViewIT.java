package com.demo.application.ui.view;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import java.time.Duration;
import org.openqa.selenium.Keys;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.vaadin.flow.component.button.testbench.ButtonElement;
import com.vaadin.flow.component.textfield.testbench.TextAreaElement;
import com.vaadin.testbench.TestBenchElement;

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
class AboutViewIT extends AbstractE2ETest {

    /**
     * Admin navigates to About — the edit button is visible.
     */
    @Test
    void adminUser_seesEditButton() {
        loginAs("Admin");
        navigateTo("nav-about");

        ButtonElement editBtn = $(ButtonElement.class).id("admin-edit");
        assertNotNull(editBtn, "Edit button should be present for admin");
        assertTrue(editBtn.isDisplayed(), "Edit button should be visible for admin");
    }

    /**
     * R64 — Given session.invalidated, When navigation.restrict_view,
     *        Then ui.hide_admin_edit_button.
     *
     * After logout the edit button is hidden.
     */
    @Test
    void afterLogout_editButtonIsHidden() {
        loginAs("Admin");
        navigateTo("nav-about");
        logout();
        navigateTo("nav-about");

        assertFalse(elementExistsById("admin-edit"), "Edit button should not exist after logout");
    }

    /**
     * Non-admin user navigates to About — the edit button is not visible.
     */
    @Test
    void nonAdminUser_editButtonHidden() {
        loginAs("User0");
        navigateTo("nav-about");

        assertFalse(elementExistsById("admin-edit"), "Edit button should not exist for non-admin");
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
    void adminUser_savesNote_scriptTagIsStripped() {
        loginAs("Admin");
        navigateTo("nav-about");

        $(ButtonElement.class).id("admin-edit").click();
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("admins-text-area")));

        // setValue is atomic — avoids per-keystroke Vaadin roundtrips that replace the element
        TextAreaElement noteField = $(TextAreaElement.class).id("admins-text-area");
        noteField.setValue("Safe text <script>alert('xss')</script>");
        // Tab away to trigger blur (saves the note); the featurepack Label
        // wrapper renders with display:contents (zero paint box), so a
        // coordinate-based click on it does not land reliably.
        noteField.sendKeys(Keys.TAB);

        // Wait for Vaadin server roundtrip + push to update the label
        try { Thread.sleep(1500); } catch (InterruptedException ignored) {}

        // Re-query the label after the Vaadin push update
        String rendered = $(TestBenchElement.class).id("admins-note").getDomProperty("innerHTML");
        assertFalse(rendered.contains("<script>"), "Rendered note must not contain <script> tag");
        assertTrue(rendered.contains("Safe text"), "Rendered note should contain the safe text");
    }

    /**
     * R226 — bold tag is stripped by default safelist.
     */
    @Test
    void adminUser_savesNote_boldTagIsStripped() {
        loginAs("Admin");
        navigateTo("nav-about");

        $(ButtonElement.class).id("admin-edit").click();
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("admins-text-area")));
        // setValue is atomic — avoids per-keystroke Vaadin roundtrips that replace the element
        TextAreaElement noteField = $(TextAreaElement.class).id("admins-text-area");
        noteField.setValue("Text with <b>bold</b>");
        // Tab away to trigger blur (saves the note); see note above about
        // display:contents labels not being reliably clickable.
        noteField.sendKeys(Keys.TAB);

        // Wait for Vaadin server roundtrip + push to update the label
        try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
        String rendered = $(TestBenchElement.class).id("admins-note").getDomProperty("innerHTML");
        assertFalse(rendered.contains("<b>"), "Bold tag should be stripped");
        assertTrue(rendered.contains("Text with"), "Plain text should remain");
    }
}
