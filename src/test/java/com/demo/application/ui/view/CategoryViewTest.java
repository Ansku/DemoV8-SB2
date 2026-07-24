package com.demo.application.ui.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.demo.application.data.Category;
import com.demo.application.data.User;
import com.demo.application.service.AppDataCache;
import com.demo.application.service.ProductDataService;
import com.demo.application.service.UIDataCache;
import com.vaadin.browserless.BrowserlessTest;
import com.vaadin.browserless.internal.Routes;
import com.vaadin.featurepack.ui.Label;
import com.vaadin.featurepack.ui.Vaadin8ComboBox;
import com.vaadin.featurepack.ui.VerticalLayout;
import com.vaadin.featurepack.util.V8Utils;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.accordion.Accordion;
import com.vaadin.flow.component.accordion.AccordionPanel;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.textfield.TextField;

/**
 * UI unit tests for {@link CategoryView}.
 */
public class CategoryViewTest extends BrowserlessTest {

    /**
     * Disable Flow {@code @Route} auto-discovery. Otherwise
     * {@link BrowserlessTest} scans the classpath, finds {@code MainView} at
     * the empty route, and {@code MockVaadin.setup(...)} fails to instantiate
     * it (it has no public no-arg constructor). This test mounts the view
     * directly, so no routes are needed.
     */
    @Override
    protected Routes discoverRoutes() {
        return new Routes();
    }

    private UI ui;
    private ProductDataService productDataService;
    private UIDataCache uiDataCache;
    private AppDataCache appDataCache;
    private CategoryView view;

    @BeforeEach
    public void setUp() {
        ui = UI.getCurrent();
        productDataService = mock(ProductDataService.class);
        uiDataCache = mock(UIDataCache.class);
        appDataCache = mock(AppDataCache.class);

        when(uiDataCache.getAppDataCache()).thenReturn(appDataCache);
        when(appDataCache.getProductDataService())
                .thenReturn(productDataService);
        when(appDataCache.getCategories()).thenReturn(Collections.emptyList());
        view = new MockCategoryView(uiDataCache);
        V8Utils.setContent(ui, view);
    }

    /**
     * Finds a component by id within the currently mounted UI, regardless of
     * its visibility. The browserless {@code $(...)} locator only returns
     * effectively-visible components, so it cannot be used to assert that a
     * component (e.g. the initially hidden action buttons) is hidden; this
     * walks the UI's component tree instead.
     */
    @SuppressWarnings("unchecked")
    private <T extends Component> T byId(Class<T> type, String id) {
        Component found = findById(ui, id);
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

    @Test
    public void categoryView_renders() {
        assertNotNull($(Label.class).first(), "CategoryView should render");
    }

    @Test
    public void categoryView_containsWelcomeLabel() {
        Label welcomeLabel = $(Label.class).first();
        assertNotNull(welcomeLabel, "Welcome label should be present");
        assertTrue(
                welcomeLabel.getValue()
                        .contains("Welcome to the Categories view!"),
                "Welcome label should contain expected text");
    }

    @Test
    public void categoryView_hasNoMargin() {
        assertFalse(view.getMargin().hasAll(),
                "CategoryView should have no margin");
    }

    @Test
    public void categoryView_containsAccordionWithThreeCategories() {
        Accordion accordion = $(Accordion.class).single();
        assertNotNull(accordion, "Accordion should be present");
        assertEquals(3, accordion.getChildren().mapToInt(e -> {
            return 1;
        }).sum(), "Accordion should have 3 tabs");
    }

    @Test
    public void accordion_firstCategorySelectedByDefault() {
        Accordion accordion = $(Accordion.class).single();
        AccordionPanel selectedTab = accordion.getOpenedPanel().get();
        assertNotNull(selectedTab,
                "A category should be selected by default");
        assertEquals("Books", selectedTab.getSummaryText(),
                "First category should be selected");
    }

    @Test
    public void accordion_categoryContainsDummyContent() {
        Accordion accordion = $(Accordion.class).single();

        // Verify each category tab has content
        int count = 0;
        for (Component tab : accordion.getChildren()
                .collect(Collectors.toList())) {
            if (tab instanceof AccordionPanel) {
                AccordionPanel panel = (AccordionPanel) tab;
                Component content = panel.getContent().findFirst().orElse(null);
                assertNotNull(content, "Tab content should not be null");
                assertTrue(content instanceof VerticalLayout,
                        "Tab content should be a VerticalLayout");
                VerticalLayout layout = (VerticalLayout) content;
                assertTrue(layout.getComponentCount() > 0,
                        "Category tab should have at least one component");
                count++;
            }
        }
        assertEquals(3, count, "Should have checked 3 category tabs");
    }

    @Test
    public void accordion_tabCaptionsAreCorrect() {
        Accordion accordion = $(Accordion.class).single();
        List<Component> tabs = accordion.getChildren()
                .collect(Collectors.toList());
        assertEquals("Books", ((AccordionPanel) tabs.get(0)).getSummaryText());
        assertEquals("Electronics",
                ((AccordionPanel) tabs.get(1)).getSummaryText());
        assertEquals("Garden",
                ((AccordionPanel) tabs.get(2)).getSummaryText());
    }

    @SuppressWarnings("unchecked")
    @Test
    public void categoryView_containsComboBox() {
        Vaadin8ComboBox<String> comboBox = $(Vaadin8ComboBox.class)
                .withCaption("Open section").single();
        assertNotNull(comboBox, "ComboBox should be present");
        assertEquals("Books", comboBox.getValue(),
                "ComboBox should default to Books");
    }

    @Test
    public void comboBox_selectingElectronics_updatesAccordion() {
        @SuppressWarnings("unchecked")
        Vaadin8ComboBox<String> comboBox = $(Vaadin8ComboBox.class)
                .withCaption("Open section").single();
        Accordion accordion = $(Accordion.class).single();

        test(comboBox).selectItem("Electronics");

        AccordionPanel selectedTab = accordion.getOpenedPanel().get();
        assertEquals("Electronics", selectedTab.getSummaryText(),
                "Accordion should show Electronics");
    }

    @Test
    public void comboBox_selectingGarden_updatesAccordion() {
        @SuppressWarnings("unchecked")
        Vaadin8ComboBox<String> comboBox = $(Vaadin8ComboBox.class)
                .withCaption("Open section").single();
        Accordion accordion = $(Accordion.class).single();

        test(comboBox).selectItem("Garden");

        AccordionPanel selectedTab = accordion.getOpenedPanel().get();
        assertEquals("Garden", selectedTab.getSummaryText(),
                "Accordion should show Garden");
    }

    @Test
    public void accordion_clickingCategory_updatesComboBox() {
        @SuppressWarnings("unchecked")
        Vaadin8ComboBox<String> comboBox = $(Vaadin8ComboBox.class)
                .withCaption("Open section").single();
        Accordion accordion = $(Accordion.class).single();

        // Click on Electronics via the TabSheet tester
        Component component = accordion.getChildren()
                .collect(Collectors.toList()).get(1);
        accordion.open((AccordionPanel) component);

        assertEquals("Electronics", comboBox.getValue(),
                "ComboBox should update to Electronics");
    }

    @Test
    public void accordion_clickingGarden_updatesComboBox() {
        @SuppressWarnings("unchecked")
        Vaadin8ComboBox<String> comboBox = $(Vaadin8ComboBox.class)
                .withCaption("Open section").single();
        Accordion accordion = $(Accordion.class).single();

        Component component = accordion.getChildren()
                .collect(Collectors.toList()).get(2);
        accordion.open((AccordionPanel) component);

        assertEquals("Garden", comboBox.getValue(),
                "ComboBox should update to Garden");
    }

    @Test
    public void comboBox_roundTrip_electronicsThenBackToBooks() {
        @SuppressWarnings("unchecked")
        Vaadin8ComboBox<String> comboBox = $(Vaadin8ComboBox.class)
                .withCaption("Open section").single();
        Accordion accordion = $(Accordion.class).single();

        // Switch to Electronics
        test(comboBox).selectItem("Electronics");
        AccordionPanel selectedTab = accordion.getOpenedPanel().get();
        assertEquals("Electronics", selectedTab.getSummaryText());

        // Switch back to Books
        test(comboBox).selectItem("Books");
        selectedTab = accordion.getOpenedPanel().get();
        assertEquals("Books", selectedTab.getSummaryText());
    }

    @Test
    public void categoryView_containsSwitchDataButton() {
        Button switchButton = $(Button.class).withCaption("Switch data set")
                .first();
        assertNotNull(switchButton,
                "Switch data set button should be present");
    }

    @Test
    public void switchDataButton_togglesToDatabaseCategories() {
        Category dbCat1 = new Category();
        dbCat1.setId(10L);
        dbCat1.setName("Furniture");
        Category dbCat2 = new Category();
        dbCat2.setId(20L);
        dbCat2.setName("Clothing");
        List<Category> dbCategories = Arrays.asList(dbCat1, dbCat2);

        when(appDataCache.getCategories()).thenReturn(dbCategories);

        CategoryView localView = new MockCategoryView(uiDataCache);
        V8Utils.setContent(ui, localView);

        // Initially mock data: 3 tabs
        Accordion accordion = $(Accordion.class).single();
        assertEquals(3, accordion.getChildren().mapToInt(e -> {
            return 1;
        }).sum(), "Should start with 3 mock tabs");

        // Switch to database data
        Button switchButton = $(Button.class).withCaption("Switch data set")
                .first();
        test(switchButton).click();

        List<Component> children = accordion.getChildren()
                .filter(c -> c instanceof AccordionPanel)
                .collect(Collectors.toList());

        // Now should have 2 database tabs
        assertEquals(2, children.size(), "Should have 2 database tabs");
        assertEquals("Furniture",
                ((AccordionPanel) children.get(0)).getSummaryText());
        assertEquals("Clothing",
                ((AccordionPanel) children.get(1)).getSummaryText());
    }

    @Test
    public void switchDataButton_togglesBackToMockCategories() {
        Category dbCat = new Category();
        dbCat.setId(10L);
        dbCat.setName("Furniture");
        List<Category> dbCategories = Arrays.asList(dbCat);

        when(appDataCache.getCategories()).thenReturn(dbCategories);

        CategoryView localView = new MockCategoryView(uiDataCache);
        V8Utils.setContent(ui, localView);

        Button switchButton = $(Button.class).withCaption("Switch data set")
                .first();

        // Switch to database
        test(switchButton).click();
        Accordion accordion = $(Accordion.class).single();
        assertEquals(1, accordion.getChildren().mapToInt(e -> {
            return 1;
        }).sum(), "Should have 1 database tab");

        // Switch back to mock
        test(switchButton).click();

        List<Component> children = accordion.getChildren()
                .filter(c -> c instanceof AccordionPanel)
                .collect(Collectors.toList());

        // Now should have 2 database tabs
        assertEquals(3, children.size(), "Should have 3 mock tabs again");
        assertEquals("Books",
                ((AccordionPanel) children.get(0)).getSummaryText());
        assertEquals("Electronics",
                ((AccordionPanel) children.get(1)).getSummaryText());
        assertEquals("Garden",
                ((AccordionPanel) children.get(2)).getSummaryText());
    }

    @Test
    public void categoryView_implementsLoginChangeListener() {
        assertTrue(view instanceof LoginChangeListener,
                "CategoryView should implement LoginChangeListener");
    }

    @Test
    public void addCategoryButton_existsWithCorrectId() {
        Button addButton = byId(Button.class, "add-category-btn");
        assertNotNull(addButton, "Add Category button should exist");
        assertEquals("Add Category", addButton.getText());
    }

    @Test
    public void addCategoryButton_initiallyHiddenWhenNotLoggedIn() {
        Button addButton = byId(Button.class, "add-category-btn");
        assertNotNull(addButton, "Add Category button should exist");
        assertFalse(addButton.isVisible(),
                "Add Category button should be hidden for guest users");
    }

    @Test
    public void onLoginChange_showsAddCategoryButton_whenLoggedIn() {
        // Initially hidden
        Button addButton = byId(Button.class, "add-category-btn");
        assertFalse(addButton.isVisible(),
                "Add Category button should start hidden");

        // Simulate login
        view.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));

        assertTrue(addButton.isVisible(),
                "Add Category button should be visible after login");
    }

    @Test
    public void onLoginChange_hidesAddCategoryButton_whenLoggedOut() {
        // Simulate login first
        view.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));
        Button addButton = byId(Button.class, "add-category-btn");
        assertTrue(addButton.isVisible(),
                "Add Category button should be visible after login");

        // Simulate logout
        view.onLoginChange(
                new LoginChangeEvent(false, "Guest", User.Role.GUEST));

        assertFalse(addButton.isVisible(),
                "Add Category button should be hidden after logout");
    }

    @Test
    public void onLoginChange_togglesVisibilityOnRepeatedChanges() {
        Button addButton = byId(Button.class, "add-category-btn");
        assertFalse(addButton.isVisible(), "Should start hidden");

        // Login
        view.onLoginChange(new LoginChangeEvent(true, "user1", User.Role.USER));
        assertTrue(addButton.isVisible(), "Should be visible after login");

        // Logout
        view.onLoginChange(
                new LoginChangeEvent(false, "Guest", User.Role.GUEST));
        assertFalse(addButton.isVisible(), "Should be hidden after logout");

        // Login again
        view.onLoginChange(new LoginChangeEvent(true, "user2", User.Role.USER));
        assertTrue(addButton.isVisible(),
                "Should be visible after second login");
    }

    @Test
    public void addCategoryButton_opensDialog_whenLoggedIn() {
        // Simulate login
        view.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));

        Button addButton = byId(Button.class, "add-category-btn");
        assertTrue(addButton.isVisible(),
                "Add Category button should be visible");

        // Click Add Category to open the dialog
        test(addButton).click();

        Dialog dialog = $(Dialog.class).first();
        assertNotNull(dialog, "Dialog should be open");
        assertEquals("Add Category", dialog.getHeaderTitle());
    }

    @Test
    public void addCategory_mockDataSet_addsToAccordion() {
        // Make Add Category button visible (still on MOCK dataset)
        view.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));

        Button addButton = byId(Button.class, "add-category-btn");
        assertTrue(addButton.isVisible(),
                "Add Category button should be visible");

        // Click Add Category to open the dialog
        test(addButton).click();

        assertNotNull($(Dialog.class).first());

        // Fill in the category name (min 5 chars per entity constraint)
        TextField nameField = $(TextField.class).withCaption("Category Name")
                .first();
        assertNotNull(nameField, "Category Name field should be present");
        nameField.setValue("Toys and Games");

        // Click Save
        Button saveButton = $(Button.class).id("add-category-save");
        test(saveButton).click();

        // Verify updateCategory was NOT called (mock dataset)
        verify(productDataService, never()).updateCategory(any(Category.class));

        // Verify the accordion now has 4 tabs (3 mock + 1 new)
        Accordion accordion = $(Accordion.class).single();

        List<Component> children = accordion.getChildren()
                .filter(c -> c instanceof AccordionPanel)
                .collect(Collectors.toList());
        assertEquals(4, children.size(),
                "Accordion should show 4 categories after adding one");
        assertEquals("Toys and Games",
                ((AccordionPanel) children.get(3)).getSummaryText());
    }

    @Test
    public void addCategory_databaseDataSet_persistsCategory() {
        when(productDataService.updateCategory(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CategoryView localView = new MockCategoryView(uiDataCache);
        V8Utils.setContent(ui, localView);

        // Switch to DATABASE dataset
        Button switchButton = $(Button.class).withCaption("Switch data set")
                .first();
        test(switchButton).click();

        // Make Add Category button visible
        localView.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));

        Button addButton = byId(Button.class, "add-category-btn");
        assertTrue(addButton.isVisible(),
                "Add Category button should be visible after login");

        // Click Add Category to open the dialog
        test(addButton).click();

        // Fill in the category name
        TextField nameField = $(TextField.class).withCaption("Category Name")
                .first();
        assertNotNull(nameField, "Category Name field should be present");
        nameField.setValue("Sporting Goods");

        // Click Save
        Button saveButton = $(Button.class).id("add-category-save");
        test(saveButton).click();

        // Verify that updateCategory was called (category was persisted)
        verify(productDataService).updateCategory(any(Category.class));
    }

    @Test
    public void addCategory_dialog_validatesEmptyName() {
        // Simulate login
        view.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));

        Button addButton = byId(Button.class, "add-category-btn");
        test(addButton).click();

        // Leave name empty and click Save
        Button saveButton = $(Button.class).id("add-category-save");
        test(saveButton).click();

        // Dialog should still be open (validation failed)
        assertNotNull($(Dialog.class).first(),
                "Dialog should still be open after validation failure");
    }

    @Test
    public void addCategory_dialog_validatesTooShortName() {
        // Simulate login
        view.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));

        Button addButton = byId(Button.class, "add-category-btn");
        test(addButton).click();

        // Set name shorter than 5 chars
        TextField nameField = $(TextField.class).withCaption("Category Name")
                .first();
        nameField.setValue("Ab");

        // Click Save
        Button saveButton = $(Button.class).id("add-category-save");
        test(saveButton).click();

        // Dialog should still be open (validation failed)
        assertNotNull($(Dialog.class).first(),
                "Dialog should still be open for too-short name");
    }

    @Test
    public void addCategory_dialog_cancelClosesWithoutAdding() {
        // Simulate login
        view.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));

        Button addButton = byId(Button.class, "add-category-btn");
        test(addButton).click();

        assertNotNull($(Dialog.class).first(), "Dialog should be open");

        // Click Cancel
        Button cancelButton = $(Button.class).id("add-category-cancel");
        test(cancelButton).click();

        // Accordion should still have only 3 mock tabs
        Accordion accordion = $(Accordion.class).single();
        assertEquals(3, accordion.getChildren().mapToInt(e -> {
            return 1;
        }).sum(), "Accordion should still have 3 tabs");
    }

    @Test
    public void switchDataSet_remembersDatabase() {
        // Switch to DATABASE
        Button switchButton = $(Button.class).withCaption("Switch data set")
                .first();
        test(switchButton).click();

        // The mock view stores it locally â€“ verify it was remembered
        MockCategoryView mockView = (MockCategoryView) view;
        assertEquals(DataSet.DATABASE, mockView.getRememberedDataSet(),
                "DataSet should be DATABASE after switch");
    }

    @Test
    public void switchDataSet_remembersMockAfterToggleBack() {
        Button switchButton = $(Button.class).withCaption("Switch data set")
                .first();
        // Switch to DATABASE then back to MOCK
        test(switchButton).click();
        test(switchButton).click();

        MockCategoryView mockView = (MockCategoryView) view;
        assertEquals(DataSet.MOCK, mockView.getRememberedDataSet(),
                "DataSet should be MOCK after toggling back");
    }

    @Test
    public void newView_restoresRememberedDatabaseDataSet() {
        Category dbCat = new Category();
        dbCat.setId(10L);
        dbCat.setName("Furniture");
        List<Category> dbCategories = Arrays.asList(dbCat);
        when(appDataCache.getCategories()).thenReturn(dbCategories);

        // Switch to DATABASE on the first view
        CategoryView firstView = new MockCategoryView(uiDataCache);
        V8Utils.setContent(ui, firstView);

        Button switchButton = $(Button.class).withCaption("Switch data set")
                .first();
        test(switchButton).click();

        // Grab the remembered data set from the first view
        MockCategoryView firstMock = (MockCategoryView) firstView;
        DataSet remembered = firstMock.getRememberedDataSet();
        assertEquals(DataSet.DATABASE, remembered);

        // Create a second view that starts with the remembered state
        MockCategoryView secondView = new MockCategoryView(uiDataCache);
        secondView.setRememberedDataSet(remembered);
        V8Utils.setContent(ui, secondView);

        // The accordion should contain database data
        Accordion accordion = $(Accordion.class).single();
        List<Component> children = accordion.getChildren()
                .filter(c -> c instanceof AccordionPanel)
                .collect(Collectors.toList());
        assertEquals(1, children.size(),
                "New view should show database categories");
        assertEquals("Furniture",
                ((AccordionPanel) children.get(0)).getSummaryText());
    }

    // --- Edit category tests ---

    @Test
    public void editCategoryButton_existsWithCorrectId() {
        Button editButton = byId(Button.class, "edit-category-btn");
        assertNotNull(editButton, "Edit Category button should exist");
        assertEquals("Edit Category", editButton.getText());
    }

    @Test
    public void editCategoryButton_initiallyHidden() {
        Button editButton = byId(Button.class, "edit-category-btn");
        assertFalse(editButton.isVisible(),
                "Edit Category button should be hidden initially");
    }

    @Test
    public void editCategoryButton_hiddenForNonAdminWithSelection() {
        // Login as regular USER
        view.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));

        Button editButton = byId(Button.class, "edit-category-btn");
        assertFalse(editButton.isVisible(),
                "Edit Category button should be hidden for non-admin users");
    }

    @Test
    public void editCategoryButton_visibleForAdminWithSelection() {
        // Login as ADMIN — accordion has a default selection ("Books")
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        Button editButton = byId(Button.class, "edit-category-btn");
        assertTrue(editButton.isVisible(),
                "Edit Category button should be visible for admin with selection");
    }

    @Test
    public void editCategoryButton_hiddenOnLogout() {
        // Login as ADMIN
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        Button editButton = byId(Button.class, "edit-category-btn");
        assertTrue(editButton.isVisible(), "Should be visible for admin");

        // Logout
        view.onLoginChange(
                new LoginChangeEvent(false, "Guest", User.Role.GUEST));

        assertFalse(editButton.isVisible(), "Should be hidden after logout");
    }

    @Test
    public void editCategoryButton_opensDialogWithEditTitle() {
        // Login as ADMIN
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Click edit
        Button editButton = byId(Button.class, "edit-category-btn");
        test(editButton).click();

        // Verify dialog opens with "Edit Category" title
        Dialog dialog = $(Dialog.class).first();
        assertNotNull(dialog, "Edit dialog should open");
        assertEquals("Edit Category", dialog.getHeaderTitle());
    }

    @Test
    public void editCategoryDialog_prefillsFieldFromSelectedCategory() {
        // Login as ADMIN
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Click edit (default selection is "Books")
        Button editButton = byId(Button.class, "edit-category-btn");
        test(editButton).click();

        // Verify field is pre-filled with "Books"
        TextField nameField = $(TextField.class).withCaption("Category Name")
                .first();
        assertEquals("Books", nameField.getValue());
    }

    @Test
    public void editCategory_mockDataSet_updatesExistingCategoryInAccordion() {
        // Login as ADMIN
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        Accordion accordion = $(Accordion.class).single();
        int originalCount = accordion.getChildren().mapToInt(e -> {
            return 1;
        }).sum();

        // Click edit (default selection is "Books")
        Button editButton = byId(Button.class, "edit-category-btn");
        test(editButton).click();

        // Change the category name
        TextField nameField = $(TextField.class).withCaption("Category Name")
                .first();
        nameField.setValue("Updated Books");

        // Click Save
        Button saveButton = $(Button.class).id("add-category-save");
        test(saveButton).click();

        List<Component> children = accordion.getChildren()
                .filter(c -> c instanceof AccordionPanel)
                .collect(Collectors.toList());

        // Accordion should still have the same number of tabs (update, not add)
        assertEquals(originalCount, children.size(),
                "Accordion size should not change after edit");

        // The updated name should appear in the accordion
        assertEquals("Updated Books",
                ((AccordionPanel) children.get(0)).getSummaryText(),
                "Category name should be updated in the accordion");

        // The edited category should remain selected
        @SuppressWarnings("unchecked")
        Vaadin8ComboBox<String> comboBox = $(Vaadin8ComboBox.class)
                .withCaption("Open section").single();
        assertEquals("Updated Books", comboBox.getValue(),
                "Edited category should stay selected in ComboBox");
        assertEquals("Updated Books",
                accordion.getOpenedPanel().get().getSummaryText(),
                "Edited category should stay selected in Accordion");
    }

    @Test
    public void editCategory_databaseDataSet_persistsCategory() {
        when(productDataService.updateCategory(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Category dbCat1 = new Category();
        dbCat1.setId(10L);
        dbCat1.setName("Furniture");
        Category dbCat2 = new Category();
        dbCat2.setId(20L);
        dbCat2.setName("Clothing");
        List<Category> dbCategories = Arrays.asList(dbCat1, dbCat2);
        when(appDataCache.getCategories()).thenReturn(dbCategories);

        CategoryView localView = new MockCategoryView(uiDataCache);
        V8Utils.setContent(ui, localView);

        // Switch to DATABASE dataset
        Button switchButton = $(Button.class).withCaption("Switch data set")
                .first();
        test(switchButton).click();

        // Login as ADMIN
        localView.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Click edit (default selection is "Furniture")
        Button editButton = byId(Button.class, "edit-category-btn");
        assertTrue(editButton.isVisible(), "Edit button should be visible");
        test(editButton).click();

        // Change the category name
        TextField nameField = $(TextField.class).withCaption("Category Name")
                .first();
        assertEquals("Furniture", nameField.getValue());
        nameField.setValue("Furniture Updated");

        // Click Save
        Button saveButton = $(Button.class).id("add-category-save");
        test(saveButton).click();

        // Verify that updateCategory was called (category was persisted)
        verify(productDataService).updateCategory(any(Category.class));
    }

    @Test
    public void editCategoryButton_updatesVisibilityOnAccordionTabChange() {
        // Login as ADMIN
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        Button editButton = byId(Button.class, "edit-category-btn");
        assertTrue(editButton.isVisible(),
                "Edit button should be visible with default selection");

        // Switch to another tab — edit button should remain visible
        Accordion accordion = $(Accordion.class).single();
        Component component = accordion.getChildren()
                .collect(Collectors.toList()).get(1);
        accordion.open((AccordionPanel) component);

        assertTrue(editButton.isVisible(),
                "Edit button should still be visible after switching tabs");
    }

    @Test
    public void editCategoryDialog_selectDifferentTabThenEdit() {
        // Login as ADMIN
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Switch to "Electronics" tab
        Accordion accordion = $(Accordion.class).single();
        Component component = accordion.getChildren()
                .collect(Collectors.toList()).get(1);
        accordion.open((AccordionPanel) component);

        // Click edit
        Button editButton = byId(Button.class, "edit-category-btn");
        test(editButton).click();

        // Verify field is pre-filled with "Electronics"
        TextField nameField = $(TextField.class).withCaption("Category Name")
                .first();
        assertEquals("Electronics", nameField.getValue());
    }

    @Test
    public void editCategory_nonFirstTab_staysSelectedAfterSave() {
        // Login as ADMIN
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Switch to "Electronics" tab (index 1)
        Accordion accordion = $(Accordion.class).single();
        Component component = accordion.getChildren()
                .collect(Collectors.toList()).get(1);
        accordion.open((AccordionPanel) component);

        // Click edit
        Button editButton = byId(Button.class, "edit-category-btn");
        test(editButton).click();

        // Change the category name
        TextField nameField = $(TextField.class).withCaption("Category Name")
                .first();
        assertEquals("Electronics", nameField.getValue());
        nameField.setValue("Updated Electronics");

        // Click Save
        Button saveButton = $(Button.class).id("add-category-save");
        test(saveButton).click();

        // The edited category should remain selected (not jump to first tab)
        @SuppressWarnings("unchecked")
        Vaadin8ComboBox<String> comboBox = $(Vaadin8ComboBox.class)
                .withCaption("Open section").single();
        assertEquals("Updated Electronics", comboBox.getValue(),
                "Edited category should stay selected in ComboBox");
        assertEquals("Updated Electronics",
                accordion.getOpenedPanel().get().getSummaryText(),
                "Edited category should stay selected in Accordion");
    }
}
