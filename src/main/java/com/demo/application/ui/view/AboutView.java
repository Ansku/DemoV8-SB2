package com.demo.application.ui.view;

import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Arrays;
import java.util.Collection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.demo.application.data.Message;
import com.demo.application.service.MessageService;
import com.demo.application.service.UIDataCache;
import com.demo.application.ui.AppDataBroadcaster;
import com.demo.application.ui.AppDataBroadcaster.DataChangeListener;
import com.demo.application.ui.AppDataBroadcaster.EntityType;
import com.demo.application.util.SanitizationUtil;
import com.vaadin.featurepack.shared.ui.ContentMode;
import com.vaadin.featurepack.ui.Alignment;
import com.vaadin.featurepack.ui.FTabSheet;
import com.vaadin.featurepack.ui.HorizontalLayout;
import com.vaadin.featurepack.ui.Label;
import com.vaadin.featurepack.ui.MarginInfo;
import com.vaadin.featurepack.ui.VerticalLayout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.theme.lumo.LumoUtility;

/**
 * About view that displays an admin-editable note (message of the day).
 * <p>
 * All users see the latest admin note. Admins can edit the note via an inline
 * text area. Changes are persisted via {@link MessageService} and broadcast to
 * all connected UIs via {@link AppDataBroadcaster}.
 * <p>
 * User input is sanitized with JSoup before display to prevent XSS.
 */
public class AboutView extends VerticalLayout implements LoginChangeListener {

    private static final Logger LOGGER = LoggerFactory
            .getLogger(AboutView.class);

    /** Maximum length for the admin note text. */
    static final int MAX_MESSAGE_LENGTH = 250;

    private static final String NO_MESSAGE_TEXT = "No admin note has been set.";

    private transient final MessageService messageService;
    private transient final UIDataCache uiDataCache;

    private Label adminsNote;
    private TextArea adminsNoteField;
    private Button editButton;

    /**
     * Listener registered with the {@link AppDataBroadcaster} to receive
     * cross-UI message change notifications. Stored as a field so the same
     * instance can be unregistered on detach.
     */
    private final DataChangeListener broadcastListener = new DataChangeListener() {
        @Override
        public void onDataChanged(EntityType... changedTypes) {
            AboutView.this.onMessageDataChanged();
        }

        @Override
        public Collection<EntityType> registeredTypes() {
            return Arrays.asList(EntityType.MESSAGE);
        }
    };

    private HorizontalLayout noteLayout;

    /**
     * Creates a new AboutView.
     *
     * @param uiDataCache
     *            the shared UI data cache that also provides access to
     *            {@link MessageService}
     */
    public AboutView(UIDataCache uiDataCache) {
        super();
        setMargin(false);
        this.uiDataCache = uiDataCache;
        messageService = uiDataCache.getAppDataCache().getMessageService();
    }

    @Override
    public void attach() {
        init();
        AppDataBroadcaster.register(broadcastListener);
    }

    @Override
    public void detach() {
        AppDataBroadcaster.unregister(broadcastListener);
    }

    private void init() {
        removeAll();

        // A horizontal layout for the top row
        final HorizontalLayout aboutRow = new HorizontalLayout();
        aboutRow.setWidthFull();

        Label aboutLabel = new Label(
                "This is the About view.<br>"
                        + "Tab or detail selections never persist, "
                        + "message edits always do.<br>"
                        + "Login as Admin or Super to edit the message.",
                ContentMode.HTML);
        Checkbox aboutCheckbox = new Checkbox("Show details");

        // TabSheet with dummy data below
        FTabSheet tabSheet = new FTabSheet();

        // Tab 1 layout
        VerticalLayout tab1Layout = new VerticalLayout();
        tab1Layout.setMargin(new MarginInfo(true, false, false, false));
        Label tab1Label = new Label("This is dummy content for tab 1.");
        Label tab1Details = new Label("Dummy details for tab 1.");
        tab1Details.setVisible(false);
        tab1Layout.add(tab1Label, tab1Details);
        // Tab 2 layout
        VerticalLayout tab2Layout = new VerticalLayout();
        tab2Layout.setMargin(new MarginInfo(true, false, false, false));
        Label tab2Label = new Label("This is dummy content for tab 2.");
        Label tab2Details = new Label("Dummy details for tab 2.");
        tab2Details.setVisible(false);
        tab2Layout.add(tab2Label, tab2Details);
        // Tab 3 layout
        VerticalLayout tab3Layout = new VerticalLayout();
        tab3Layout.setMargin(new MarginInfo(true, false, false, false));
        Label tab3Label = new Label("This is dummy content for tab 3.");
        Label tab3Details = new Label("Dummy details for tab 3.");
        tab3Details.setVisible(false);
        tab3Layout.add(tab3Label, tab3Details);

        tabSheet.addTab(tab1Layout, "Tab 1");
        tabSheet.addTab(tab2Layout, "Tab 2");
        tabSheet.addTab(tab3Layout, "Tab 3");

        // Build the view
        aboutRow.add(aboutLabel, aboutCheckbox);
        aboutRow.setComponentAlignment(aboutCheckbox, Alignment.BOTTOM_CENTER);
        add(aboutRow, tabSheet);

        // Listen to checkbox changes
        aboutCheckbox.addValueChangeListener(event -> {
            boolean checked = event.getValue();
            tab1Details.setVisible(checked);
            tab2Details.setVisible(checked);
            tab3Details.setVisible(checked);
        });

        // Info label
        Label infoLabel = new Label(
                VaadinIcon.INFO_CIRCLE.create().getElement().getOuterHTML()
                        + " About this application");
        infoLabel.setContentMode(ContentMode.HTML);
        infoLabel.setId("info-label");

        // Admin's note display
        adminsNote = new Label();
        adminsNote.setContentMode(ContentMode.HTML);
        adminsNote.setId("admins-note");
        adminsNote.addClassName("align-center");
        adminsNote.setWidth("500px");

        // Admin's note editor (hidden by default)
        adminsNoteField = new TextArea();
        adminsNoteField.setId("admins-text-area");
        adminsNoteField.setMaxLength(MAX_MESSAGE_LENGTH);
        adminsNoteField.setWidth("500px");
        adminsNoteField.setMaxRows(4);
        adminsNoteField.setMinRows(4);
        adminsNoteField.setPlaceholder(
                "Enter admin note (max " + MAX_MESSAGE_LENGTH + " chars)");
        adminsNoteField.setVisible(false);

        // Edit button (admin-only, hidden by default)
        editButton = new Button();
        editButton.setId("admin-edit");
        editButton.setIcon(new Icon(VaadinIcon.EDIT));
        editButton.addClassNames(LumoUtility.Border.NONE,
                LumoUtility.FontSize.SMALL);
        editButton.setTooltipText("Edit admin note");
        editButton.setVisible(false);

        editButton.addClickListener(click -> {
            adminsNoteField.setVisible(true);
            adminsNote.setVisible(false);
            editButton.setVisible(false);
            adminsNoteField.setValue(adminsNote.getValue());
            adminsNoteField.focus();
        });

        // Save on blur
        adminsNoteField.addBlurListener(blurEvent -> saveAndCloseEditor());

        noteLayout = new HorizontalLayout();
        noteLayout.addClassName("admin-note-layout");
        noteLayout.add(adminsNote, adminsNoteField, editButton);
        noteLayout.setComponentAlignment(adminsNote, Alignment.MIDDLE_CENTER);
        noteLayout.setComponentAlignment(adminsNoteField,
                Alignment.MIDDLE_CENTER);
        noteLayout.setComponentAlignment(editButton, Alignment.TOP_RIGHT);
        if (isAdmin()) {
            noteLayout.setMargin(new MarginInfo(false, false, false, true));
        } else {
            noteLayout.setMargin(false);
        }

        add(infoLabel, noteLayout);
        setComponentAlignment(infoLabel, Alignment.MIDDLE_CENTER);
        setComponentAlignment(noteLayout, Alignment.MIDDLE_CENTER);

        // Load the latest message
        loadMessage();

        // Show edit button for admins
        updateEditButtonVisibility();
    }

    /**
     * Loads the latest message from the database and displays it.
     */
    private void loadMessage() {
        Message message = messageService.getLastMessage();
        if (message != null) {
            adminsNote.setCaption(formatTimestamp(message));
            adminsNote.setValue(message.getMessage());
        } else {
            adminsNote.setValue(NO_MESSAGE_TEXT);
        }
    }

    /**
     * Saves the editor content, sanitizes it, broadcasts the change, and closes
     * the editor.
     */
    private void saveAndCloseEditor() {
        if (!adminsNoteField.isVisible()) {
            return;
        }

        String unsanitized = adminsNoteField.getValue();
        if (unsanitized != null) {
            unsanitized = unsanitized.trim();
        }
        // Sanitize user input with JSoup to prevent XSS
        String sanitized = SanitizationUtil.sanitizeHtml(unsanitized);

        Message saved = messageService.updateMessage(sanitized);
        adminsNote.setCaption(formatTimestamp(saved));
        adminsNote.setValue(saved.getMessage());
        LOGGER.info("admin_message_updated: messageLength={}",
                sanitized.length());

        // Broadcast to all UIs
        AppDataBroadcaster.broadcast(EntityType.MESSAGE);

        closeEditor();
    }

    /**
     * Closes the editor and shows the note label again.
     */
    private void closeEditor() {
        adminsNote.setVisible(true);
        adminsNoteField.setVisible(false);
        updateEditButtonVisibility();
    }

    /**
     * Triggered by the {@link #broadcastListener} when any user changes message
     * data. Refreshes the displayed note using {@code UI.access()} so the
     * update is pushed to the browser.
     */
    private void onMessageDataChanged() {
        final UI ui = getUI().orElse(null);
        if (ui == null) {
            return;
        }
        ui.access(() -> {
            Message message = messageService.getLastMessage();
            if (message != null) {
                adminsNote.setCaption(formatTimestamp(message));
                adminsNote.setValue(message.getMessage());
            }
            // If the editor is open, close it since another user updated
            if (adminsNoteField.isVisible()) {
                closeEditor();
            }
            LOGGER.info("about_view_refreshed_via_broadcast");
        });
    }

    /**
     * Shows/hides the edit button based on the current user's admin status.
     */
    private void updateEditButtonVisibility() {
        boolean adminAndNoteVisible = isAdmin() && adminsNote.isVisible();
        editButton.setVisible(adminAndNoteVisible);
    }

    /**
     * Formats a {@link Message}'s timestamp for display as a label caption.
     *
     * @param message
     *            the message whose timestamp to format
     * @return a formatted date/time string
     */
    private static String formatTimestamp(Message message) {
        if (message.getDateStamp() == null) {
            return "";
        }
        return message.getDateStamp().format(
                DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM));
    }

    /**
     * Checks whether a real user (not guest) is currently logged in. Helper
     * method for querying the login status from the UI.
     *
     * @return {@code true} if the current user is authenticated
     */
    protected boolean isLoggedIn() {
        if (uiDataCache != null) {
            return uiDataCache.isLoggedIn();
        }
        return false;
    }

    /**
     * Checks whether the currently authenticated user has the ADMIN role.
     *
     * @return {@code true} if the current user is an admin
     */
    protected boolean isAdmin() {
        if (uiDataCache != null) {
            return uiDataCache.isAdmin();
        }
        return false;
    }

    /** {@inheritDoc} */
    @Override
    public void onLoginChange(LoginChangeEvent event) {
        LOGGER.info("login_change: loggedIn={}, username={}",
                event.isLoggedIn(), event.getUsername());
        boolean admin = isAdmin();
        // Only show edit button when admin and note is visible (not editing)
        editButton.setVisible(admin && adminsNote.isVisible());
        if (admin) {
            noteLayout.setMargin(new MarginInfo(false, false, false, true));
        } else {
            noteLayout.setMargin(false);
        }
    }
}
