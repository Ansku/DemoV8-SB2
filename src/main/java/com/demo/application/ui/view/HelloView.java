package com.demo.application.ui.view;

import java.time.LocalDate;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.vaadin.featurepack.shared.ui.ContentMode;
import com.vaadin.featurepack.ui.HorizontalLayout;
import com.vaadin.featurepack.ui.Label;
import com.vaadin.featurepack.ui.VerticalLayout;
import com.vaadin.flow.component.AbstractField.ComponentValueChangeEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasValue.ValueChangeListener;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.theme.lumo.LumoUtility;

/**
 * Dummy implementation for HelloView.
 */
public class HelloView extends VerticalLayout implements LoginChangeListener {

    private static final Logger LOGGER = LoggerFactory
            .getLogger(HelloView.class);

    public HelloView() {
        setMargin(false); // mainView already has margin

        add(new Label(
                "Hello! Here are some random components to play with "
                        + "(and some cute deer).<br>No changes persist within "
                        + "this view, see the other views for that.<br>"
                        + "Login as Admin or Super to see Users view.",
                ContentMode.HTML));

        // responsive layout for a makeshift form and an image
        final HorizontalLayout responsiveRow = new HorizontalLayout();
        responsiveRow.setStyleName("hello-content"); // custom styles

        // form content on the left
        final Component formContent = createLeftSide();
        formContent.addClassNames("hello-form"); // custom styles

        // image on the right, screenshot from Brownville's Food Pantry for Deer
        Image image = new Image("images/image.png", null);
        image.setClassName("hello-image"); // custom styles

        // build the view
        responsiveRow.add(formContent, image);
        add(responsiveRow);
    }

    @Override
    public void attach() {
        LOGGER.info("attached");
    }

    private Component createLeftSide() {
        // this is not a 'real' form, so no FormLayout
        final VerticalLayout formContent = new VerticalLayout();
        formContent.setMargin(false);

        // container for two input fields side by side
        final HorizontalLayout inputRow = new HorizontalLayout();
        inputRow.setSpacing(true);

        // input fields
        TextField nameInput = new TextField("Type your name here:");
        DatePicker dateInput = new DatePicker("Select a date:");
        dateInput.setValue(LocalDate.now());
        dateInput.setLocale(Locale.forLanguageTag("sv-SE"));
        // dateInput.setDateFormat("yyyy-MM-dd");/* Auto-migration: TODO:
        // setDateFormat is no longer support. Please refactor to use
        // 'setLocale' instead. */

        // button below the fields for doing random stuff with the input
        Button button = new Button("Add a line of text below");

        // container for added lines based on the input
        final VerticalLayout linesContainer = new VerticalLayout();
        linesContainer.setMargin(false);

        // Container for some required fields and a progress bar
        VerticalLayout requiredFieldsAndProgress = new VerticalLayout();
        requiredFieldsAndProgress.setMargin(false);
        requiredFieldsAndProgress.setWidthUndefined();

        // container for the required fields side by side
        HorizontalLayout requiredFieldsRow = new HorizontalLayout();

        // two required fields, the values aren't actually used
        final TextField required1 = new TextField("Styled required field");
        required1.addClassNames(LumoUtility.Border.NONE);
        // borderless style also removes the background
        required1.addClassName("custom-bg"); // custom styles
        required1.setRequiredIndicatorVisible(true);

        final TextField required2 = new TextField("Normal required field");
        required2.setRequiredIndicatorVisible(true);
        required2.setPlaceholder("Just type something.");

        // a progress bar below required fields
        final ProgressBar progressBar = new ProgressBar();
        progressBar.setSizeFull();

        // build the form content
        inputRow.add(nameInput, dateInput);

        requiredFieldsRow.add(required1, required2);
        requiredFieldsAndProgress.add(requiredFieldsRow);
        requiredFieldsAndProgress
                .add(new Text("Progress of filling required fields:"));
        requiredFieldsAndProgress.add(progressBar);

        formContent.add(inputRow, button, linesContainer,
                requiredFieldsAndProgress);

        // form logic, such as it is

        // required fields need validation, so Binder is in use
        Binder<String> binder1 = createNoOpBinder(required1);
        Binder<String> binder2 = createNoOpBinder(required2);

        handleProgressBarUpdates(progressBar, required1, required2);
        handleInputFieldValuesAndValidateRequiredFields(button, nameInput,
                dateInput, linesContainer, binder1, binder2);

        return formContent;
    }

    private Binder<String> createNoOpBinder(final TextField requiredField) {
        Binder<String> binder1 = new Binder<>();
        binder1.forField(requiredField).asRequired("This field is required.")
                .bind(s -> s, (s, v) -> {
                    // NO-OP binding, just for validation
                });
        return binder1;
    }

    private void handleInputFieldValuesAndValidateRequiredFields(Button button,
            TextField nameInput, DatePicker dateInput,
            final VerticalLayout linesContainer, Binder<String> binder1,
            Binder<String> binder2) {
        button.addClickListener(e -> {
            binder1.validate();
            binder2.validate();
            String name = nameInput.getValue();
            if (name == null || name.trim().isEmpty()) {
                name = "Stranger";
            }
            LocalDate date = dateInput.getValue();
            linesContainer.add(new Label(
                    "Thanks, " + name + ", your date selection: " + date));
        });
    }

    private void handleProgressBarUpdates(final ProgressBar progressBar,
            final TextField requiredField1, final TextField requiredField2) {
        ValueChangeListener<ComponentValueChangeEvent<TextField, String>> progressListener = e -> {
            String value1 = requiredField1.getValue();
            String value2 = requiredField2.getValue();

            boolean filled1 = value1 != null && !value1.trim().isEmpty();
            boolean filled2 = value2 != null && !value2.trim().isEmpty();

            if (filled1 && filled2) {
                progressBar.setValue(1.0f);
            } else if (filled1 || filled2) {
                progressBar.setValue(0.5f);
            } else {
                progressBar.setValue(0.0f);
            }
        };

        requiredField1.addValueChangeListener(progressListener);
        requiredField2.addValueChangeListener(progressListener);

        // initialize progress bar
        progressListener.valueChanged(null);
    }

    /** {@inheritDoc} */
    @Override
    public void onLoginChange(LoginChangeEvent event) {
        LOGGER.info("login_change: loggedIn={}, username={}",
                event.isLoggedIn(), event.getUsername());
    }
}
