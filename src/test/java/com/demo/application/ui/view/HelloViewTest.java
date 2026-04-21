package com.demo.application.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Method;
import java.time.LocalDate;

import org.junit.Before;
import org.junit.Test;
import com.vaadin.data.Binder;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Image;
import com.vaadin.featurepack.util.V8Utils;
import com.vaadin.flow.component.UI;
import com.vaadin.featurepack.ui.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.featurepack.ui.Label;

/**
 * UI unit tests for {@link HelloView} after moving login UI to
 * {@code MainView}.
 */
public class HelloViewTest extends UIUnitTest {

    private UI ui;

    @Before
    public void setUp() throws ServiceException {
        ui = mockVaadin();
    }

    @Test
    public void helloView_renders() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        // Basic smoke: the intro label exists.
        assertNotNull($(Label.class).first());
    }

    @Test
    public void helloView_containsIntroLabel() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        Label introLabel = $(Label.class).first();
        assertNotNull("Intro label should be present", introLabel);
        assertTrue("Intro label should contain greeting text",
                introLabel.getValue().contains("Hello!"));
    }

    @Test
    public void helloView_containsResponsiveLayout() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        HorizontalLayout responsiveRow = $(HorizontalLayout.class)
                .styleName("hello-content").single();
        assertNotNull("Responsive row with hello-content style should exist",
                responsiveRow);
    }

    @Test
    public void helloView_containsImage() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        Image image = $(Image.class).first();
        assertNotNull("Image should be present", image);
        assertTrue("Image should have hello-image style",
                image.getClassName().contains("hello-image"));
    }

    @Test
    public void helloView_containsNameAndDateInputFields() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        TextField nameInput = $(TextField.class).caption("Type your name here:")
                .single();
        assertNotNull("Name input field should be present", nameInput);

        DateTimePicker dateInput = $(DateTimePicker.class).caption("Select a date:")
                .single();
        assertNotNull("Date input field should be present", dateInput);
        assertEquals("Date field should default to today", LocalDate.now(),
                dateInput.getValue());
    }

    @Test
    public void helloView_containsButton() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        Button button = $(Button.class).caption("Add a line of text below")
                .single();
        assertNotNull("Button should be present", button);
    }

    @Test
    public void buttonClick_withName_addsLabelWithName() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        TextField nameInput = $(TextField.class).caption("Type your name here:")
                .single();
        DateTimePicker dateInput = $(DateTimePicker.class).caption("Select a date:")
                .single();
        Button button = $(Button.class).caption("Add a line of text below")
                .single();

        LocalDate testDate = LocalDate.of(2025, 6, 15);
        test(nameInput).setValue("Alice");
        test(dateInput).setValue(testDate);
        test(button).click();

        // Verify a label was added with the expected text
        boolean found = false;
        for (Label label : $(Label.class)) {
            if (label.getValue().contains("Alice")
                    && label.getValue().contains(testDate.toString())) {
                found = true;
                break;
            }
        }
        assertTrue(
                "A label with name 'Alice' and selected date should be added",
                found);
    }

    @Test
    public void buttonClick_withEmptyName_usesStranger() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        TextField nameInput = $(TextField.class).caption("Type your name here:")
                .single();
        Button button = $(Button.class).caption("Add a line of text below")
                .single();

        // Leave name input empty
        test(nameInput).setValue("");
        test(button).click();

        boolean found = false;
        for (Label label : $(Label.class)) {
            if (label.getValue().contains("Stranger")) {
                found = true;
                break;
            }
        }
        assertTrue("A label with default name 'Stranger' should be added",
                found);
    }

    @Test
    public void buttonClick_multipleClicks_addsMultipleLabels() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        TextField nameInput = $(TextField.class).caption("Type your name here:")
                .single();
        Button button = $(Button.class).caption("Add a line of text below")
                .single();

        test(nameInput).setValue("Bob");
        test(button).click();
        test(button).click();

        int matchCount = 0;
        for (Label label : $(Label.class)) {
            if (label.getValue().contains("Bob")) {
                matchCount++;
            }
        }
        assertEquals("Two labels containing 'Bob' should be added", 2,
                matchCount);
    }

    @Test
    public void requiredFields_arePresent() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        TextField styledRequired = $(TextField.class)
                .caption("Styled required field").single();
        assertNotNull("Styled required field should be present",
                styledRequired);
        assertTrue("Styled required field should show required indicator",
                styledRequired.isRequiredIndicatorVisible());

        TextField normalRequired = $(TextField.class)
                .caption("Normal required field").single();
        assertNotNull("Normal required field should be present",
                normalRequired);
        assertTrue("Normal required field should show required indicator",
                normalRequired.isRequiredIndicatorVisible());
    }

    @Test
    public void progressBar_initiallyZero() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        ProgressBar progressBar = $(ProgressBar.class).first();
        assertNotNull("Progress bar should be present", progressBar);
        assertEquals("Progress bar should start at 0.0", 0.0f,
                progressBar.getValue(), 0.001f);
    }

    @Test
    public void progressBar_halfWhenOneRequiredFieldFilled() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        TextField styledRequired = $(TextField.class)
                .caption("Styled required field").single();

        test(styledRequired).setValue("some value");

        ProgressBar progressBar = $(ProgressBar.class).first();
        assertEquals("Progress bar should be 0.5 when one field filled", 0.5f,
                progressBar.getValue(), 0.001f);
    }

    @Test
    public void progressBar_halfWhenOtherRequiredFieldFilled() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        TextField normalRequired = $(TextField.class)
                .caption("Normal required field").single();

        test(normalRequired).setValue("something");

        ProgressBar progressBar = $(ProgressBar.class).first();
        assertEquals("Progress bar should be 0.5 when one field filled", 0.5f,
                progressBar.getValue(), 0.001f);
    }

    @Test
    public void progressBar_fullWhenBothRequiredFieldsFilled() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        TextField styledRequired = $(TextField.class)
                .caption("Styled required field").single();
        TextField normalRequired = $(TextField.class)
                .caption("Normal required field").single();

        test(styledRequired).setValue("value1");
        test(normalRequired).setValue("value2");

        ProgressBar progressBar = $(ProgressBar.class).first();
        assertEquals("Progress bar should be 1.0 when both fields filled", 1.0f,
                progressBar.getValue(), 0.001f);
    }

    @Test
    public void progressBar_resetsWhenFieldCleared() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        TextField styledRequired = $(TextField.class)
                .caption("Styled required field").single();
        TextField normalRequired = $(TextField.class)
                .caption("Normal required field").single();

        // Fill both
        test(styledRequired).setValue("value1");
        test(normalRequired).setValue("value2");

        ProgressBar progressBar = $(ProgressBar.class).first();
        assertEquals("Progress bar should be 1.0 when both filled", 1.0f,
                progressBar.getValue(), 0.001f);

        // Clear one
        test(styledRequired).setValue("");

        assertEquals("Progress bar should drop to 0.5 when one cleared", 0.5f,
                progressBar.getValue(), 0.001f);

        // Clear both
        test(normalRequired).setValue("");

        assertEquals("Progress bar should be 0.0 when both cleared", 0.0f,
                progressBar.getValue(), 0.001f);
    }

    @Test
    public void requiredFieldValidation_triggeredOnButtonClick() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        Button button = $(Button.class).caption("Add a line of text below")
                .single();

        // Click button without filling required fields - triggers validation
        test(button).click();

        // After clicking, the binders should have been validated and
        // the button click should still produce a label line
        boolean found = false;
        for (Label label : $(Label.class)) {
            if (label.getValue().contains("Stranger")) {
                found = true;
                break;
            }
        }
        assertTrue("Button click should still add label even with empty "
                + "required fields", found);
    }

    @Test
    public void dateField_hasCorrectFormat() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        DateTimePicker dateInput = $(DateTimePicker.class).caption("Select a date:")
                .single();
        assertEquals("Date format should be yyyy-MM-dd", "yyyy-MM-dd",
                dateInput.getDateFormat());
    }

    @Test
    public void styledRequiredField_hasBorderlessStyle() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        TextField styledRequired = $(TextField.class)
                .caption("Styled required field").single();
        assertTrue("Styled required field should have borderless style",
                styledRequired.getClassName().contains("borderless"));
        assertTrue("Styled required field should have custom-bg style",
                styledRequired.getClassName().contains("custom-bg"));
    }

    @Test
    public void normalRequiredField_hasPlaceholder() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        TextField normalRequired = $(TextField.class)
                .caption("Normal required field").single();
        assertEquals("Normal required field should have placeholder",
                "Just type something.", normalRequired.getPlaceholder());
    }

    @Test
    public void createNoOpBinder_writeBackToBean_invokesNoOpSetter()
            throws Exception {
        HelloView view = new HelloView();
        ui.setContent(view);

        TextField field = new TextField("Reflection test field");

        // createNoOpBinder is private and its Binder is never exposed, so the
        // no-op setter binding (lines 134-139) can only be exercised via
        // reflection plus setBean(), which is what actually invokes the
        // setter lambda on a field value change.
        Method createNoOpBinder = HelloView.class
                .getDeclaredMethod("createNoOpBinder", TextField.class);
        createNoOpBinder.setAccessible(true);

        @SuppressWarnings("unchecked")
        Binder<String> binder = (Binder<String>) createNoOpBinder
                .invoke(view, field);

        binder.setBean("initial");
        field.setValue("some value");

        assertTrue("Binder should remain valid once a required value is set",
                binder.isValid());
    }

    @Test
    public void helloView_hasNoMargin() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        assertFalse("HelloView should have no margin since mainView "
                + "already has margin", view.getMargin().hasAll());
    }
}
