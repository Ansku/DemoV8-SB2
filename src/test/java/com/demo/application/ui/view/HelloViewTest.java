package com.demo.application.ui.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.vaadin.browserless.BrowserlessTest;
import com.vaadin.browserless.internal.Routes;
import com.vaadin.featurepack.ui.HorizontalLayout;
import com.vaadin.featurepack.ui.Label;
import com.vaadin.featurepack.util.V8Utils;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;

/**
 * UI unit tests for {@link HelloView} after moving login UI to
 * {@code MainView}.
 */
public class HelloViewTest extends BrowserlessTest {

    /**
     * Disable Flow {@code @Route} auto-discovery; without this,
     * {@code MockVaadin.setup(...)} navigates to the empty path and Flow tries
     * to instantiate the {@code @Route}-annotated
     * {@link com.demo.application.ui.MainView}, which has no public no-arg
     * constructor.
     */
    @Override
    protected Routes discoverRoutes() {
        return new Routes();
    }

    private UI ui;

    @BeforeEach
    public void setUp() {
        ui = UI.getCurrent();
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
        assertNotNull(introLabel, "Intro label should be present");
        assertTrue(introLabel.getValue().contains("Hello!"),
                "Intro label should contain greeting text");
    }

    @Test
    public void helloView_containsResponsiveLayout() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        List<HorizontalLayout> layouts = $(HorizontalLayout.class).all()
                .stream().filter(c -> c.hasClassName("hello-content"))
                .collect(Collectors.toList());
        assertEquals(1, layouts.size(),
                "There should be exactly one layout with hello-content style");
    }

    @Test
    public void helloView_containsImage() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        Image image = $(Image.class).first();
        assertNotNull(image, "Image should be present");
        assertTrue(image.getClassName().contains("hello-image"),
                "Image should have hello-image style");
    }

    @Test
    public void helloView_containsNameAndDateInputFields() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        TextField nameInput = $(TextField.class)
                .withCaption("Type your name here:").single();
        assertNotNull(nameInput, "Name input field should be present");

        DatePicker dateInput = $(DatePicker.class)
                .withCaption("Select a date:").single();
        assertNotNull(dateInput, "Date input field should be present");
        assertEquals(LocalDate.now(), dateInput.getValue(),
                "Date field should default to today");
    }

    @Test
    public void helloView_containsButton() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        Button button = $(Button.class).withCaption("Add a line of text below")
                .single();
        assertNotNull(button, "Button should be present");
    }

    @Test
    public void buttonClick_withName_addsLabelWithName() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        TextField nameInput = $(TextField.class)
                .withCaption("Type your name here:").single();
        DatePicker dateInput = $(DatePicker.class).withCaption("Select a date:")
                .single();
        Button button = $(Button.class).withCaption("Add a line of text below")
                .single();

        LocalDate testDate = LocalDate.of(2025, 6, 15);
        test(nameInput).setValue("Alice");
        test(dateInput).setValue(testDate);
        test(button).click();

        // Verify a label was added with the expected text
        boolean found = false;
        for (Label label : $(Label.class).all()) {
            if (label.getValue().contains("Alice")
                    && label.getValue().contains(testDate.toString())) {
                found = true;
                break;
            }
        }
        assertTrue(found,
                "A label with name 'Alice' and selected date should be added");
    }

    @Test
    public void buttonClick_withEmptyName_usesStranger() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        TextField nameInput = $(TextField.class)
                .withCaption("Type your name here:").single();
        Button button = $(Button.class).withCaption("Add a line of text below")
                .single();

        // Leave name input empty
        test(nameInput).setValue("");
        test(button).click();

        boolean found = false;
        for (Label label : $(Label.class).all()) {
            if (label.getValue().contains("Stranger")) {
                found = true;
                break;
            }
        }
        assertTrue(found,
                "A label with default name 'Stranger' should be added");
    }

    @Test
    public void buttonClick_multipleClicks_addsMultipleLabels() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        TextField nameInput = $(TextField.class)
                .withCaption("Type your name here:").single();
        Button button = $(Button.class).withCaption("Add a line of text below")
                .single();

        test(nameInput).setValue("Bob");
        test(button).click();
        test(button).click();

        int matchCount = 0;
        for (Label label : $(Label.class).all()) {
            if (label.getValue().contains("Bob")) {
                matchCount++;
            }
        }
        assertEquals(2, matchCount,
                "Two labels containing 'Bob' should be added");
    }

    @Test
    public void requiredFields_arePresent() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        TextField styledRequired = $(TextField.class)
                .withCaption("Styled required field").single();
        assertNotNull(styledRequired,
                "Styled required field should be present");
        assertTrue(styledRequired.isRequiredIndicatorVisible(),
                "Styled required field should show required indicator");

        TextField normalRequired = $(TextField.class)
                .withCaption("Normal required field").single();
        assertNotNull(normalRequired,
                "Normal required field should be present");
        assertTrue(normalRequired.isRequiredIndicatorVisible(),
                "Normal required field should show required indicator");
    }

    @Test
    public void progressBar_initiallyZero() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        ProgressBar progressBar = $(ProgressBar.class).first();
        assertNotNull(progressBar, "Progress bar should be present");
        assertEquals(0.0f, progressBar.getValue(), 0.001f,
                "Progress bar should start at 0.0");
    }

    @Test
    public void progressBar_halfWhenOneRequiredFieldFilled() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        TextField styledRequired = $(TextField.class)
                .withCaption("Styled required field").single();

        test(styledRequired).setValue("some value");

        ProgressBar progressBar = $(ProgressBar.class).first();
        assertEquals(0.5f, progressBar.getValue(), 0.001f,
                "Progress bar should be 0.5 when one field filled");
    }

    @Test
    public void progressBar_halfWhenOtherRequiredFieldFilled() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        TextField normalRequired = $(TextField.class)
                .withCaption("Normal required field").single();

        test(normalRequired).setValue("something");

        ProgressBar progressBar = $(ProgressBar.class).first();
        assertEquals(0.5f, progressBar.getValue(), 0.001f,
                "Progress bar should be 0.5 when one field filled");
    }

    @Test
    public void progressBar_fullWhenBothRequiredFieldsFilled() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        TextField styledRequired = $(TextField.class)
                .withCaption("Styled required field").single();
        TextField normalRequired = $(TextField.class)
                .withCaption("Normal required field").single();

        test(styledRequired).setValue("value1");
        test(normalRequired).setValue("value2");

        ProgressBar progressBar = $(ProgressBar.class).first();
        assertEquals(1.0f, progressBar.getValue(), 0.001f,
                "Progress bar should be 1.0 when both fields filled");
    }

    @Test
    public void progressBar_resetsWhenFieldCleared() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        TextField styledRequired = $(TextField.class)
                .withCaption("Styled required field").single();
        TextField normalRequired = $(TextField.class)
                .withCaption("Normal required field").single();

        // Fill both
        test(styledRequired).setValue("value1");
        test(normalRequired).setValue("value2");

        ProgressBar progressBar = $(ProgressBar.class).first();
        assertEquals(1.0f, progressBar.getValue(), 0.001f,
                "Progress bar should be 1.0 when both filled");

        // Clear one
        test(styledRequired).setValue("");

        assertEquals(0.5f, progressBar.getValue(), 0.001f,
                "Progress bar should drop to 0.5 when one cleared");

        // Clear both
        test(normalRequired).setValue("");

        assertEquals(0.0f, progressBar.getValue(), 0.001f,
                "Progress bar should be 0.0 when both cleared");
    }

    @Test
    public void requiredFieldValidation_triggeredOnButtonClick() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        Button button = $(Button.class).withCaption("Add a line of text below")
                .single();

        // Click button without filling required fields - triggers validation
        test(button).click();

        // After clicking, the binders should have been validated and
        // the button click should still produce a label line
        boolean found = false;
        for (Label label : $(Label.class).all()) {
            if (label.getValue().contains("Stranger")) {
                found = true;
                break;
            }
        }
        assertTrue(found, "Button click should still add label even with empty "
                + "required fields");
    }

    // @Test
    // public void dateField_hasCorrectFormat() {
    // HelloView view = new HelloView();
    // V8Utils.setContent(ui, view);
    //
    // DateTimePicker dateInput = $(DateTimePicker.class).withCaption("Select a
    // date:")
    // .single();
    // assertEquals("Date format should be yyyy-MM-dd", "yyyy-MM-dd",
    // dateInput.getDateFormat());
    // }

    @Test
    public void styledRequiredField_hasBorderlessStyle() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        TextField styledRequired = $(TextField.class)
                .withCaption("Styled required field").single();
        assertTrue(styledRequired.getClassName().contains("border-0"),
                "Styled required field should have border-0 style");
        assertTrue(styledRequired.getClassName().contains("custom-bg"),
                "Styled required field should have custom-bg style");
    }

    @Test
    public void normalRequiredField_hasPlaceholder() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        TextField normalRequired = $(TextField.class)
                .withCaption("Normal required field").single();
        assertEquals("Just type something.", normalRequired.getPlaceholder(),
                "Normal required field should have placeholder");
    }

    @Test
    public void createNoOpBinder_writeBackToBean_invokesNoOpSetter()
            throws Exception {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        TextField field = new TextField("Reflection test field");

        // createNoOpBinder is private and its Binder is never exposed, so the
        // no-op setter binding can only be exercised via reflection plus
        // setBean(), which is what actually invokes the setter lambda on a
        // field value change.
        Method createNoOpBinder = HelloView.class
                .getDeclaredMethod("createNoOpBinder", TextField.class);
        createNoOpBinder.setAccessible(true);

        @SuppressWarnings("unchecked")
        Binder<String> binder = (Binder<String>) createNoOpBinder.invoke(view,
                field);

        binder.setBean("initial");
        field.setValue("some value");

        assertTrue(binder.isValid(),
                "Binder should remain valid once a required value is set");
    }

    @Test
    public void helloView_hasNoMargin() {
        HelloView view = new HelloView();
        V8Utils.setContent(ui, view);

        assertFalse(view.getMargin().hasAll(),
                "HelloView should have no margin since mainView "
                        + "already has margin");
    }
}
