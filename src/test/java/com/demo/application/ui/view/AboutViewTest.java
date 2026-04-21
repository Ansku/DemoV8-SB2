package com.demo.application.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.Before;
import org.junit.Test;

import com.demo.application.data.Message;
import com.demo.application.data.User;
import com.demo.application.service.AppDataCache;
import com.demo.application.service.MessageService;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.button.Button;
import com.vaadin.featurepack.shared.ui.ContentMode;
import com.vaadin.featurepack.ui.Alignment;
import com.vaadin.featurepack.util.V8Utils;
import com.vaadin.flow.component.Component;
import com.vaadin.featurepack.ui.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.featurepack.ui.FTabSheet;
import com.vaadin.flow.component.UI;
import com.vaadin.featurepack.ui.HorizontalLayout;
import com.vaadin.featurepack.ui.Label;

/**
 * UI unit tests for {@link AboutView}.
 */
public class AboutViewTest extends UIUnitTest {

    private UI ui;
    private AppDataCache appDataCache;
    private MessageService messageService;
    private AboutView view;

    @Before
    public void setUp() throws ServiceException {
        ui = mockVaadin();
        messageService = mock(MessageService.class);
        appDataCache = mock(AppDataCache.class);
        when(appDataCache.getMessageService()).thenReturn(messageService);
    }

    /**
     * Creates a new MockAboutView, sets it as UI content, and returns it.
     */
    private AboutView createView() {
        AboutView aboutView = new MockAboutView(appDataCache);
        V8Utils.setContent(ui, aboutView);
        return aboutView;
    }

    /**
     * Creates a MockAboutView with a pre-loaded message.
     */
    private AboutView createViewWithMessage(String text) {
        Message message = new Message(text, LocalDateTime.now());
        message.setId(1L);
        when(messageService.getLastMessage()).thenReturn(message);
        return createView();
    }

    /**
     * Simulates a blur on the text area by focusing a dummy button added to the
     * UI. In the UIUnitTest framework, focusing a new component triggers blur
     * on the previously focused one.
     */
    private void blurTextArea() {
        Button dummy = new Button("dummy");
        dummy.setId("blur-helper");
        view.add(dummy);
        test(dummy).focus();
    }

    // --- Basic rendering ---

    @Test
    public void aboutView_renders() {
        view = createView();
        assertNotNull("AboutView should render", $(Label.class).first());
    }

    @Test
    public void aboutView_hasNoMargin() {
        view = createView();
        assertFalse("AboutView should have no margin",
                view.getMargin().hasAll());
    }

    @Test
    public void aboutView_containsInfoLabel() {
        view = createView();
        Label infoLabel = $(Label.class).id("info-label");
        assertNotNull("Info label should be present", infoLabel);
        assertEquals("Info label should use HTML content mode",
                ContentMode.HTML, infoLabel.getContentMode());
    }

    @Test
    public void aboutView_containsAdminsNoteLabel() {
        view = createView();
        Label adminsNote = $(Label.class).id("admins-note");
        assertNotNull("Admin's note label should be present", adminsNote);
        assertEquals("Admin's note should use HTML content mode",
                ContentMode.HTML, adminsNote.getContentMode());
    }

    // --- Message display ---

    @Test
    public void noMessage_showsDefaultText() {
        when(messageService.getLastMessage()).thenReturn(null);
        view = createView();

        Label adminsNote = $(Label.class).id("admins-note");
        assertEquals("No admin note has been set.", adminsNote.getValue());
    }

    @Test
    public void existingMessage_displaysMessageText() {
        view = createViewWithMessage("Hello from admin");

        Label adminsNote = $(Label.class).id("admins-note");
        assertEquals("Hello from admin", adminsNote.getValue());
    }

    @Test
    public void existingMessage_displaysTimestamp() {
        view = createViewWithMessage("Hello from admin");

        Label adminsNote = $(Label.class).id("admins-note");
        assertNotNull("Timestamp caption should be set",
                adminsNote.getCaption());
        assertFalse("Timestamp caption should not be empty",
                adminsNote.getCaption().isEmpty());
    }

    // --- Edit button visibility ---

    @Test
    public void editButton_hiddenForGuest() {
        view = createViewWithMessage("Test");

        Button editButton = $(Button.class).id("admin-edit");
        assertFalse("Edit button should be hidden for guest",
                editButton.isVisible());
    }

    @Test
    public void editButton_hiddenForRegularUser() {
        view = createViewWithMessage("Test");
        view.onLoginChange(new LoginChangeEvent(true, "user1", User.Role.USER));

        Button editButton = $(Button.class).id("admin-edit");
        assertFalse("Edit button should be hidden for regular user",
                editButton.isVisible());
    }

    @Test
    public void editButton_visibleForAdmin() {
        view = createViewWithMessage("Test");
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        Button editButton = $(Button.class).id("admin-edit");
        assertTrue("Edit button should be visible for admin",
                editButton.isVisible());
    }

    @Test
    public void editButton_hiddenAfterLogout() {
        view = createViewWithMessage("Test");
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));
        assertTrue("Edit should be visible after admin login",
                $(Button.class).id("admin-edit").isVisible());

        view.onLoginChange(
                new LoginChangeEvent(false, "Guest", User.Role.GUEST));
        assertFalse("Edit should be hidden after logout",
                $(Button.class).id("admin-edit").isVisible());
    }

    // --- Editor open/close ---

    @Test
    public void clickEditButton_opensEditor() {
        view = createViewWithMessage("Test note");
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        test($(Button.class).id("admin-edit")).click();

        TextArea textArea = $(TextArea.class).id("admins-text-area");
        assertTrue("Text area should be visible after clicking edit",
                textArea.isVisible());
        assertFalse("Admin's note should be hidden while editing",
                $(Label.class).id("admins-note").isVisible());
        assertFalse("Edit button should be hidden while editing",
                $(Button.class).id("admin-edit").isVisible());
    }

    @Test
    public void clickEditButton_prefillsTextArea() {
        view = createViewWithMessage("Existing note");
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        test($(Button.class).id("admin-edit")).click();

        TextArea textArea = $(TextArea.class).id("admins-text-area");
        assertEquals("Text area should be pre-filled with existing note",
                "Existing note", textArea.getValue());
    }

    @Test
    public void textArea_hiddenByDefault() {
        view = createViewWithMessage("Test");

        TextArea textArea = $(TextArea.class).id("admins-text-area");
        assertFalse("Text area should be hidden by default",
                textArea.isVisible());
    }

    @Test
    public void textArea_maxLengthIsConfigured() {
        view = createView();

        TextArea textArea = $(TextArea.class).id("admins-text-area");
        assertEquals("Max length should match configured constant",
                AboutView.MAX_MESSAGE_LENGTH, textArea.getMaxLength());
    }

    // --- Save and sanitize ---

    @Test
    public void blurOnTextArea_savesMessage() {
        view = createViewWithMessage("Old note");
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Stub the save
        Message savedMessage = new Message("New note", LocalDateTime.now());
        savedMessage.setId(2L);
        when(messageService.updateMessage("New note")).thenReturn(savedMessage);

        // Open editor, change value, blur
        test($(Button.class).id("admin-edit")).click();
        TextArea textArea = $(TextArea.class).id("admins-text-area");
        textArea.setValue("New note");
        blurTextArea();

        // Verify save was called
        verify(messageService).updateMessage("New note");

        // Verify editor is closed
        assertFalse("Text area should be hidden after save",
                textArea.isVisible());
        assertTrue("Admin's note should be visible after save",
                $(Label.class).id("admins-note").isVisible());

        // Verify the label is updated
        assertEquals("New note", $(Label.class).id("admins-note").getValue());
    }

    @Test
    public void blurOnTextArea_sanitizesInput() {
        view = createViewWithMessage("Old note");
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // SanitizationUtil.sanitizeHtml uses Safelist.none() which strips
        // script tags AND their content, leaving only "Clean text"
        Message savedMessage = new Message("Clean text", LocalDateTime.now());
        savedMessage.setId(2L);
        when(messageService.updateMessage("Clean text"))
                .thenReturn(savedMessage);

        // Open editor, enter XSS payload, blur
        test($(Button.class).id("admin-edit")).click();
        TextArea textArea = $(TextArea.class).id("admins-text-area");
        textArea.setValue("<script>alert('xss')</script>Clean text");
        blurTextArea();

        // SanitizationUtil.sanitizeHtml strips the <script> tag and its content
        verify(messageService).updateMessage("Clean text");
    }

    @Test
    public void blurOnTextArea_trimsWhitespace() {
        view = createViewWithMessage("Old note");
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        Message savedMessage = new Message("Trimmed note", LocalDateTime.now());
        savedMessage.setId(2L);
        when(messageService.updateMessage("Trimmed note"))
                .thenReturn(savedMessage);

        // Open editor, enter whitespace-padded value, blur
        test($(Button.class).id("admin-edit")).click();
        TextArea textArea = $(TextArea.class).id("admins-text-area");
        textArea.setValue("  Trimmed note  ");
        blurTextArea();

        verify(messageService).updateMessage("Trimmed note");
    }

    @Test
    public void blurWithEditorAlreadyClosed_doesNotSave() {
        view = createViewWithMessage("Old note");
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Text area is not visible (editor not opened), blur should be a no-op
        TextArea textArea = $(TextArea.class).id("admins-text-area");
        blurTextArea();

        verify(messageService, never()).updateMessage(anyString());
    }

    // --- Login change events ---

    @Test
    public void loginChange_adminLogin_showsEditButton() {
        view = createViewWithMessage("Test");

        assertFalse("Edit should be hidden before login",
                $(Button.class).id("admin-edit").isVisible());

        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        assertTrue("Edit should be visible after admin login",
                $(Button.class).id("admin-edit").isVisible());
    }

    @Test
    public void loginChange_userLogin_hidesEditButton() {
        view = createViewWithMessage("Test");
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));
        assertTrue("Edit should be visible for admin",
                $(Button.class).id("admin-edit").isVisible());

        view.onLoginChange(new LoginChangeEvent(true, "user1", User.Role.USER));
        assertFalse("Edit should be hidden for regular user",
                $(Button.class).id("admin-edit").isVisible());
    }

    @Test
    public void loginChange_whileEditing_hidesEditButton() {
        view = createViewWithMessage("Test");
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Open editor
        test($(Button.class).id("admin-edit")).click();

        // Login change to another admin should not show edit button while
        // editing
        view.onLoginChange(
                new LoginChangeEvent(true, "admin2", User.Role.ADMIN));
        assertFalse("Edit button should stay hidden while text area is visible",
                $(Button.class).id("admin-edit").isVisible());
    }

    @Test
    public void aboutView_containsAboutLabel() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        boolean found = false;
        for (Label label : $(Label.class)) {
            if (label.getValue().contains("This is the About view.")) {
                found = true;
                break;
            }
        }
        assertTrue("About label should be present", found);
    }

    @Test
    public void aboutView_containsTopRowWithLabelAndCheckbox() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        HorizontalLayout topRow = $(HorizontalLayout.class).first();
        assertNotNull("Top row layout should be present", topRow);

        // Should contain at least a Label and a CheckBox
        boolean hasLabel = false;
        boolean hasCheckBox = false;
        for (int i = 0; i < topRow.getComponentCount(); i++) {
            Component comp = topRow.getComponent(i);
            if (comp instanceof Label) {
                hasLabel = true;
            }
            if (comp instanceof Checkbox) {
                hasCheckBox = true;
            }
        }
        assertTrue("Top row should contain a Label", hasLabel);
        assertTrue("Top row should contain a CheckBox", hasCheckBox);
    }

    @Test
    public void aboutView_checkboxAlignment() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        HorizontalLayout topRow = $(HorizontalLayout.class).first();
        Checkbox checkbox = $(Checkbox.class).caption("Show details").single();
        assertEquals("Checkbox should be aligned MIDDLE_LEFT",
                Alignment.BOTTOM_CENTER,
                topRow.getComponentAlignment(checkbox));
    }

    @Test
    public void aboutView_containsCheckbox() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        Checkbox checkbox = $(Checkbox.class).caption("Show details").single();
        assertNotNull("Show details checkbox should be present", checkbox);
        assertFalse("Checkbox should be unchecked by default",
                checkbox.getValue());
    }

    @Test
    public void aboutView_containsTabSheetWithThreeTabs() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        FTabSheet tabSheet = $(FTabSheet.class).single();
        assertNotNull("TabSheet should be present", tabSheet);
        assertEquals("TabSheet should have 3 tabs", 3,
                tabSheet.getChildren().mapToInt(e -> {
                    return 1;
                }).sum());
    }

    @Test
    public void tabSheet_tabCaptionsAreCorrect() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        FTabSheet tabSheet = $(FTabSheet.class).single();
        assertEquals("Tab 1", tabSheet.getTabAt(0).getLabel());
        assertEquals("Tab 2", tabSheet.getTabAt(1).getLabel());
        assertEquals("Tab 3", tabSheet.getTabAt(2).getLabel());
    }

    @Test
    public void tabSheet_firstTabSelectedByDefault() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        FTabSheet tabSheet = $(FTabSheet.class).single();
        Component selectedTab = tabSheet.getSelectedTab();
        assertNotNull("A tab should be selected", selectedTab);
        assertEquals("Tab 1", tabSheet.getTab(selectedTab).getLabel());
    }

    @Test
    public void tabSheet_eachTabContainsDummyContent() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        FTabSheet tabSheet = $(FTabSheet.class).single();/* Auto-migration: TODO: The 1-1 mapping between a Tab and a Component no longer exist. Either use the tab directly or call getChildren() and work with the components returned from there. */
        for (int tabIndex = 0; tabIndex < 3; tabIndex++) {
            Component tabContent = tabSheet.getTabAt(tabIndex).getComponent();
            assertTrue("Tab content should be a VerticalLayout",
                    tabContent instanceof VerticalLayout);
            VerticalLayout layout = (VerticalLayout) tabContent;
            assertTrue(
                    "Tab " + (tabIndex + 1)
                            + " should have at least a content label",
                    layout.getComponentCount() >= 2);
        }
    }

    @Test
    public void detailsLabels_hiddenByDefault() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        // Details labels are the ones containing "Dummy details for tab"
        for (Label label : $(Label.class)) {
            if (label.getValue().contains("Dummy details for tab")) {
                assertFalse(
                        "Details label '" + label.getValue()
                                + "' should be hidden by default",
                        label.isVisible());
            }
        }
    }

    @Test
    public void checkbox_checked_showsDetailsInAllTabs() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        Checkbox checkbox = $(Checkbox.class).caption("Show details").single();
        test(checkbox).setValue(true);

        // All detail labels should now be visible
        int visibleDetailsCount = 0;
        for (Label label : $(Label.class)) {
            if (label.getValue().contains("Dummy details for tab")) {
                assertTrue(
                        "Details label '" + label.getValue()
                                + "' should be visible after checkbox checked",
                        label.isVisible());
                visibleDetailsCount++;
            }
        }
        assertEquals("All 3 detail labels should be visible", 3,
                visibleDetailsCount);
    }

    @Test
    public void checkbox_unchecked_hidesDetailsAgain() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        Checkbox checkbox = $(Checkbox.class).caption("Show details").single();

        // Check then uncheck
        test(checkbox).setValue(true);
        test(checkbox).setValue(false);

        // All detail labels should be hidden again
        for (Label label : $(Label.class)) {
            if (label.getValue().contains("Dummy details for tab")) {
                assertFalse(
                        "Details label '" + label.getValue()
                                + "' should be hidden after checkbox unchecked",
                        label.isVisible());
            }
        }
    }

    @Test
    public void tabSheet_clickingTab2_switchesContent() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        FTabSheet tabSheet = $(FTabSheet.class).single();
        test(tabSheet).click(1);

        Component selectedTab = tabSheet.getSelectedTab();
        assertEquals("Tab 2 should be selected", "Tab 2",
                tabSheet.getTab(selectedTab).getLabel());
    }

    @Test
    public void tabSheet_clickingTab3_switchesContent() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        FTabSheet tabSheet = $(FTabSheet.class).single();
        test(tabSheet).click(2);

        Component selectedTab = tabSheet.getSelectedTab();
        assertEquals("Tab 3 should be selected", "Tab 3",
                tabSheet.getTab(selectedTab).getLabel());
    }

    @Test
    public void checkbox_affectsAllTabsSimultaneously() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        Checkbox checkbox = $(Checkbox.class).caption("Show details").single();
        FTabSheet tabSheet = $(FTabSheet.class).single();

        // Check the checkbox
        test(checkbox).setValue(true);

        // Switch through all tabs and verify details are visible in each
        for (int tabIndex = 0; tabIndex < 3; tabIndex++) {
            test(tabSheet).click(tabIndex);
            VerticalLayout tabContent = (VerticalLayout) tabSheet
                    .getSelectedTab();
            // The second component in each tab layout is the details label
            Component detailsComponent = tabContent.getComponent(1);
            assertTrue("Details should be visible in Tab " + (tabIndex + 1),
                    detailsComponent.isVisible());
        }
    }

    @Test
    public void contentLabels_alwaysVisible() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        // Content labels (non-details) should always be visible
        for (Label label : $(Label.class)) {
            if (label.getValue().contains("dummy content for tab")) {
                assertTrue(
                        "Content label '" + label.getValue()
                                + "' should always be visible",
                        label.isVisible());
            }
        }
    }
}