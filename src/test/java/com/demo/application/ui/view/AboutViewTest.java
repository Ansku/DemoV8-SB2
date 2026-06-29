package com.demo.application.ui.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.demo.application.data.Message;
import com.demo.application.data.User;
import com.demo.application.service.AppDataCache;
import com.demo.application.service.MessageService;
import com.demo.application.service.UIDataCache;
import com.vaadin.browserless.BrowserlessTest;
import com.vaadin.browserless.internal.Routes;
import com.vaadin.featurepack.shared.ui.ContentMode;
import com.vaadin.featurepack.ui.Alignment;
import com.vaadin.featurepack.ui.FTabSheet;
import com.vaadin.featurepack.ui.HorizontalLayout;
import com.vaadin.featurepack.ui.Label;
import com.vaadin.featurepack.ui.VerticalLayout;
import com.vaadin.featurepack.util.V8Utils;
import com.vaadin.flow.component.BlurNotifier;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ComponentUtil;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.textfield.TextArea;

/**
 * UI unit tests for {@link AboutView}.
 */
public class AboutViewTest extends BrowserlessTest {

    /**
     * Disable Flow {@code @Route} auto-discovery. Otherwise
     * {@link BrowserlessTest} scans the classpath, finds {@code MainView} at
     * the empty route, and {@code MockVaadin.setup(...)} fails to instantiate
     * it (it has no public no-arg constructor). This test mounts the view
     * directly via {@code V8Utils.setContent}, so no routes are needed.
     */
    @Override
    protected Routes discoverRoutes() {
        return new Routes();
    }

    private UI ui;
    private UIDataCache uiDataCache;
    private AppDataCache appDataCache;
    private MessageService messageService;
    private AboutView view;

    @BeforeEach
    public void setUp() {
        ui = UI.getCurrent();
        messageService = mock(MessageService.class);
        uiDataCache = mock(UIDataCache.class);
        appDataCache = mock(AppDataCache.class);
        when(uiDataCache.getAppDataCache()).thenReturn(appDataCache);
        when(appDataCache.getMessageService()).thenReturn(messageService);
    }

    /**
     * Creates a new MockAboutView, sets it as UI content, and returns it.
     */
    private AboutView createView() {
        AboutView aboutView = new MockAboutView(uiDataCache);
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
     * Simulates a blur on the admin note text area by firing a server-side
     * {@link BlurNotifier.BlurEvent}. The browserless framework does not
     * propagate focus/blur across components when clicking, so the blur event
     * is dispatched directly to trigger the view's blur listener.
     */
    private void blurTextArea() {
        TextArea textArea = byId(TextArea.class, "admins-text-area");
        ComponentUtil.fireEvent(textArea,
                new BlurNotifier.BlurEvent<>(textArea, true));
    }

    /**
     * Finds a component by id within the mounted view, regardless of its
     * visibility. The browserless {@code $(...)} locator only returns
     * effectively-visible components, so it cannot be used to assert that a
     * component is hidden; this walks the view's component tree instead.
     */
    @SuppressWarnings("unchecked")
    private <T extends Component> T byId(Class<T> type, String id) {
        Component found = findById(view, id);
        if (found == null) {
            throw new java.util.NoSuchElementException(
                    "No component with id '" + id + "'");
        }
        return (T) found;
    }

    private static Component findById(Component root, String id) {
        if (root.getId().map(id::equals).orElse(false)) {
            return root;
        }
        return root.getChildren().map(child -> findById(child, id))
                .filter(match -> match != null).findFirst().orElse(null);
    }

    // --- Basic rendering ---

    @Test
    public void aboutView_renders() {
        view = createView();
        assertNotNull($(Label.class).first(), "AboutView should render");
    }

    @Test
    public void aboutView_hasNoMargin() {
        view = createView();
        assertFalse(view.getMargin().hasAll(),
                "AboutView should have no margin");
    }

    @Test
    public void aboutView_containsInfoLabel() {
        view = createView();
        Label infoLabel = $(Label.class).id("info-label");
        assertNotNull(infoLabel, "Info label should be present");
        assertEquals(ContentMode.HTML, infoLabel.getContentMode(),
                "Info label should use HTML content mode");
    }

    @Test
    public void aboutView_containsAdminsNoteLabel() {
        view = createView();
        Label adminsNote = byId(Label.class, "admins-note");
        assertNotNull(adminsNote, "Admin's note label should be present");
        assertEquals(ContentMode.HTML, adminsNote.getContentMode(),
                "Admin's note should use HTML content mode");
    }

    // --- Message display ---

    @Test
    public void noMessage_showsDefaultText() {
        when(messageService.getLastMessage()).thenReturn(null);
        view = createView();

        Label adminsNote = byId(Label.class, "admins-note");
        assertEquals("No admin note has been set.", adminsNote.getValue());
    }

    @Test
    public void existingMessage_displaysMessageText() {
        view = createViewWithMessage("Hello from admin");

        Label adminsNote = byId(Label.class, "admins-note");
        assertEquals("Hello from admin", adminsNote.getValue());
    }

    @Test
    public void existingMessage_displaysTimestamp() {
        view = createViewWithMessage("Hello from admin");

        Label adminsNote = byId(Label.class, "admins-note");
        assertNotNull(adminsNote.getCaption(),
                "Timestamp caption should be set");
        assertFalse(adminsNote.getCaption().isEmpty(),
                "Timestamp caption should not be empty");
    }

    // --- Edit button visibility ---

    @Test
    public void editButton_hiddenForGuest() {
        view = createViewWithMessage("Test");

        Button editButton = byId(Button.class, "admin-edit");
        assertFalse(editButton.isVisible(),
                "Edit button should be hidden for guest");
    }

    @Test
    public void editButton_hiddenForRegularUser() {
        view = createViewWithMessage("Test");
        view.onLoginChange(new LoginChangeEvent(true, "user1", User.Role.USER));

        Button editButton = byId(Button.class, "admin-edit");
        assertFalse(editButton.isVisible(),
                "Edit button should be hidden for regular user");
    }

    @Test
    public void editButton_visibleForAdmin() {
        view = createViewWithMessage("Test");
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        Button editButton = byId(Button.class, "admin-edit");
        assertTrue(editButton.isVisible(),
                "Edit button should be visible for admin");
    }

    @Test
    public void editButton_hiddenAfterLogout() {
        view = createViewWithMessage("Test");
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));
        assertTrue(byId(Button.class, "admin-edit").isVisible(),
                "Edit should be visible after admin login");

        view.onLoginChange(
                new LoginChangeEvent(false, "Guest", User.Role.GUEST));
        assertFalse(byId(Button.class, "admin-edit").isVisible(),
                "Edit should be hidden after logout");
    }

    // --- Editor open/close ---

    @Test
    public void clickEditButton_opensEditor() {
        view = createViewWithMessage("Test note");
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        test(byId(Button.class, "admin-edit")).click();

        TextArea textArea = byId(TextArea.class, "admins-text-area");
        assertTrue(textArea.isVisible(),
                "Text area should be visible after clicking edit");
        assertFalse(byId(Label.class, "admins-note").isVisible(),
                "Admin's note should be hidden while editing");
        assertFalse(byId(Button.class, "admin-edit").isVisible(),
                "Edit button should be hidden while editing");
    }

    @Test
    public void clickEditButton_prefillsTextArea() {
        view = createViewWithMessage("Existing note");
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        test(byId(Button.class, "admin-edit")).click();

        TextArea textArea = byId(TextArea.class, "admins-text-area");
        assertEquals("Existing note", textArea.getValue(),
                "Text area should be pre-filled with existing note");
    }

    @Test
    public void textArea_hiddenByDefault() {
        view = createViewWithMessage("Test");

        TextArea textArea = byId(TextArea.class, "admins-text-area");
        assertFalse(textArea.isVisible(),
                "Text area should be hidden by default");
    }

    @Test
    public void textArea_maxLengthIsConfigured() {
        view = createView();

        TextArea textArea = byId(TextArea.class, "admins-text-area");
        assertEquals(AboutView.MAX_MESSAGE_LENGTH, textArea.getMaxLength(),
                "Max length should match configured constant");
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
        test(byId(Button.class, "admin-edit")).click();
        TextArea textArea = byId(TextArea.class, "admins-text-area");
        textArea.setValue("New note");
        blurTextArea();

        // Verify save was called
        verify(messageService).updateMessage("New note");

        // Verify editor is closed
        assertFalse(textArea.isVisible(),
                "Text area should be hidden after save");
        assertTrue(byId(Label.class, "admins-note").isVisible(),
                "Admin's note should be visible after save");

        // Verify the label is updated
        assertEquals("New note", byId(Label.class, "admins-note").getValue());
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
        test(byId(Button.class, "admin-edit")).click();
        TextArea textArea = byId(TextArea.class, "admins-text-area");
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
        test(byId(Button.class, "admin-edit")).click();
        TextArea textArea = byId(TextArea.class, "admins-text-area");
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
        TextArea textArea = byId(TextArea.class, "admins-text-area");
        blurTextArea();

        verify(messageService, never()).updateMessage(anyString());
    }

    // --- Login change events ---

    @Test
    public void loginChange_adminLogin_showsEditButton() {
        view = createViewWithMessage("Test");

        assertFalse(byId(Button.class, "admin-edit").isVisible(),
                "Edit should be hidden before login");

        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        assertTrue(byId(Button.class, "admin-edit").isVisible(),
                "Edit should be visible after admin login");
    }

    @Test
    public void loginChange_userLogin_hidesEditButton() {
        view = createViewWithMessage("Test");
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));
        assertTrue(byId(Button.class, "admin-edit").isVisible(),
                "Edit should be visible for admin");

        view.onLoginChange(new LoginChangeEvent(true, "user1", User.Role.USER));
        assertFalse(byId(Button.class, "admin-edit").isVisible(),
                "Edit should be hidden for regular user");
    }

    @Test
    public void loginChange_whileEditing_hidesEditButton() {
        view = createViewWithMessage("Test");
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Open editor
        test(byId(Button.class, "admin-edit")).click();

        // Login change to another admin should not show edit button while
        // editing
        view.onLoginChange(
                new LoginChangeEvent(true, "admin2", User.Role.ADMIN));
        assertFalse(byId(Button.class, "admin-edit").isVisible(),
                "Edit button should stay hidden while text area is visible");
    }

    @Test
    public void aboutView_containsAboutLabel() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        boolean found = false;
        for (Label label : $(Label.class).all()) {
            if (label.getValue().contains("This is the About view.")) {
                found = true;
                break;
            }
        }
        assertTrue(found, "About label should be present");
    }

    @Test
    public void aboutView_containsTopRowWithLabelAndCheckbox() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        HorizontalLayout topRow = $(HorizontalLayout.class).first();
        assertNotNull(topRow, "Top row layout should be present");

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
        assertTrue(hasLabel, "Top row should contain a Label");
        assertTrue(hasCheckBox, "Top row should contain a CheckBox");
    }

    @Test
    public void aboutView_checkboxAlignment() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        HorizontalLayout topRow = $(HorizontalLayout.class).first();
        Checkbox checkbox = $(Checkbox.class).withCaption("Show details")
                .single();
        assertEquals(Alignment.BOTTOM_CENTER,
                topRow.getComponentAlignment(checkbox),
                "Checkbox should be aligned MIDDLE_LEFT");
    }

    @Test
    public void aboutView_containsCheckbox() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        Checkbox checkbox = $(Checkbox.class).withCaption("Show details")
                .single();
        assertNotNull(checkbox, "Show details checkbox should be present");
        assertFalse(checkbox.getValue(),
                "Checkbox should be unchecked by default");
    }

    @Test
    public void aboutView_containsTabSheetWithThreeTabs() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        FTabSheet tabSheet = $(FTabSheet.class).single();
        assertNotNull(tabSheet, "TabSheet should be present");
        assertEquals(3, tabSheet.getComponentCount(),
                "TabSheet should have 3 tabs");
    }

    @Test
    public void tabSheet_tabCaptionsAreCorrect() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        FTabSheet tabSheet = $(FTabSheet.class).single();
        assertEquals("Tab 1", tabSheet.getTab(0).getCaption());
        assertEquals("Tab 2", tabSheet.getTab(1).getCaption());
        assertEquals("Tab 3", tabSheet.getTab(2).getCaption());
    }

    @Test
    public void tabSheet_firstTabSelectedByDefault() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        FTabSheet tabSheet = $(FTabSheet.class).single();
        Component selectedTab = tabSheet.getSelectedTab();
        assertNotNull(selectedTab, "A tab should be selected");
        assertEquals("Tab 1", tabSheet.getTab(selectedTab).getCaption());
    }

    @Test
    public void tabSheet_eachTabContainsDummyContent() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        FTabSheet tabSheet = $(FTabSheet.class)
                .single();/*
                           * Auto-migration: TODO: The 1-1 mapping between a Tab
                           * and a Component no longer exist. Either use the tab
                           * directly or call getChildren() and work with the
                           * components returned from there.
                           */
        for (int tabIndex = 0; tabIndex < 3; tabIndex++) {
            Component tabContent = tabSheet.getTab(tabIndex).getComponent();
            assertTrue(tabContent instanceof VerticalLayout,
                    "Tab content should be a VerticalLayout");
            VerticalLayout layout = (VerticalLayout) tabContent;
            assertTrue(layout.getComponentCount() >= 2,
                    "Tab " + (tabIndex + 1)
                            + " should have at least a content label");
        }
    }

    @Test
    public void detailsLabels_hiddenByDefault() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        // Details labels are the ones containing "Dummy details for tab"
        for (Label label : $(Label.class).all()) {
            if (label.getValue().contains("Dummy details for tab")) {
                assertFalse(label.isVisible(),
                        "Details label '" + label.getValue()
                                + "' should be hidden by default");
            }
        }
    }

    @Test
    public void checkbox_checked_showsDetailsInAllTabs() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        Checkbox checkbox = $(Checkbox.class).withCaption("Show details")
                .single();
        test(checkbox).click();

        // The detail labels live in non-selected tab content, which is not
        // effectively visible, so $(Label.class).all() cannot see them. Inspect
        // each tab's content directly via the FTabSheet API instead.
        FTabSheet tabSheet = $(FTabSheet.class).single();
        int visibleDetailsCount = 0;
        for (int tabIndex = 0; tabIndex < tabSheet.getComponentCount();
                tabIndex++) {
            Label details = detailsLabelOfTab(tabSheet, tabIndex);
            assertTrue(details.isVisible(),
                    "Details label of tab " + (tabIndex + 1)
                            + " should be visible after checkbox checked");
            visibleDetailsCount++;
        }
        assertEquals(3, visibleDetailsCount,
                "All 3 detail labels should be visible");
    }

    /**
     * Returns the "details" label of the given tab (the second component in the
     * tab's content layout).
     */
    private static Label detailsLabelOfTab(FTabSheet tabSheet, int tabIndex) {
        VerticalLayout content = (VerticalLayout) tabSheet.getTab(tabIndex)
                .getComponent();
        return (Label) content.getComponent(1);
    }

    @Test
    public void checkbox_unchecked_hidesDetailsAgain() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        Checkbox checkbox = $(Checkbox.class).withCaption("Show details")
                .single();

        // Check then uncheck
        test(checkbox).click();
        test(checkbox).click();

        // All detail labels should be hidden again. Inspect each tab's content
        // directly since non-selected tab content is not effectively visible.
        FTabSheet tabSheet = $(FTabSheet.class).single();
        for (int tabIndex = 0; tabIndex < tabSheet.getComponentCount();
                tabIndex++) {
            Label details = detailsLabelOfTab(tabSheet, tabIndex);
            assertFalse(details.isVisible(),
                    "Details label of tab " + (tabIndex + 1)
                            + " should be hidden after checkbox unchecked");
        }
    }

    @Test
    public void tabSheet_clickingTab2_switchesContent() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        FTabSheet tabSheet = $(FTabSheet.class).single();
        tabSheet.setSelectedTab(1);

        Component selectedTab = tabSheet.getSelectedTab();
        assertEquals("Tab 2", tabSheet.getTab(selectedTab).getCaption(),
                "Tab 2 should be selected");
    }

    @Test
    public void tabSheet_clickingTab3_switchesContent() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        FTabSheet tabSheet = $(FTabSheet.class).single();
        tabSheet.setSelectedTab(2);

        Component selectedTab = tabSheet.getSelectedTab();
        assertEquals("Tab 3", tabSheet.getTab(selectedTab).getCaption(),
                "Tab 3 should be selected");
    }

    @Test
    public void checkbox_affectsAllTabsSimultaneously() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        Checkbox checkbox = $(Checkbox.class).withCaption("Show details")
                .single();
        FTabSheet tabSheet = $(FTabSheet.class).single();

        // Check the checkbox
        test(checkbox).click();

        // Switch through all tabs and verify details are visible in each
        for (int tabIndex = 0; tabIndex < 3; tabIndex++) {
            tabSheet.setSelectedTab(tabIndex);
            VerticalLayout tabContent = (VerticalLayout) tabSheet
                    .getSelectedTab();
            // The second component in each tab layout is the details label
            Component detailsComponent = tabContent.getComponent(1);
            assertTrue(detailsComponent.isVisible(),
                    "Details should be visible in Tab " + (tabIndex + 1));
        }
    }

    @Test
    public void contentLabels_alwaysVisible() {
        AboutView view = createView();
        V8Utils.setContent(ui, view);

        // Content labels (non-details) should always be visible
        for (Label label : $(Label.class).all()) {
            if (label.getValue().contains("dummy content for tab")) {
                assertTrue(label.isVisible(),
                        "Content label '" + label.getValue()
                                + "' should always be visible");
            }
        }
    }
}
