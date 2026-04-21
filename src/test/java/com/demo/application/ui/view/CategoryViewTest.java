package com.demo.application.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

import com.demo.application.data.Category;
import com.demo.application.data.User;
import com.demo.application.service.AppDataCache;
import com.demo.application.service.ProductDataService;
import com.vaadin.featurepack.ui.Vaadin8ComboBox;
import com.vaadin.flow.component.button.Button;
import com.vaadin.featurepack.util.V8Utils;
import com.vaadin.flow.component.Component;
import com.vaadin.featurepack.ui.VerticalLayout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.featurepack.ui.Label;

/**
 * UI unit tests for {@link CategoryView}.
 */
public class CategoryViewTest extends UIUnitTest {

    private UI ui;
    private ProductDataService productDataService;
    private AppDataCache appDataCache;
    private CategoryView view;

    @Before
    public void setUp() throws ServiceException {
        ui = mockVaadin();
        productDataService = mock(ProductDataService.class);
        appDataCache = mock(AppDataCache.class);
        when(appDataCache.getProductDataService())
                .thenReturn(productDataService);
        when(appDataCache.getCategories()).thenReturn(Collections.emptyList());
        view = new MockCategoryView(appDataCache);
        V8Utils.setContent(ui, view);
    }

    @Test
    public void categoryView_renders() {
        assertNotNull("CategoryView should render", $(Label.class).first());
    }

    @Test
    public void categoryView_containsWelcomeLabel() {
        Label welcomeLabel = $(Label.class).first();
        assertNotNull("Welcome label should be present", welcomeLabel);
        assertTrue("Welcome label should contain expected text", welcomeLabel
                .getValue().contains("Welcome to the Categories view!"));
    }

    @Test
    public void categoryView_hasNoMargin() {
        assertFalse("CategoryView should have no margin",
                view.getMargin().hasAll());
    }

    @Test
    public void categoryView_containsAccordionWithThreeCategories() {
        Accordion accordion = $(Accordion.class).single();
        assertNotNull("Accordion should be present", accordion);
        assertEquals("Accordion should have 3 tabs", 3,
                accordion.getChildren().mapToInt(e -> {
                    return 1;
                }).sum());
    }

    @Test
    public void accordion_firstCategorySelectedByDefault() {
        Accordion accordion = $(Accordion.class).single();
        Component selectedTab = accordion.getSelectedTab();
        assertNotNull("A category should be selected by default", selectedTab);
        assertEquals("First category should be selected", "Books",
                accordion.getTab(selectedTab).getLabel());
    }

    @Test
    public void accordion_categoryContainsDummyContent() {
        Accordion accordion = $(Accordion.class).single();

        // Verify each category tab has content/* Auto-migration: TODO: The 1-1 mapping between a Tab and a Component no longer exist. Either use the tab directly or call getChildren() and work with the components returned from there. */
        for (int tabIndex = 0; tabIndex < 3; tabIndex++) {
            Component tabContent = accordion.getTabAt(tabIndex).getComponent();
            assertTrue("Tab content should be a VerticalLayout",
                    tabContent instanceof VerticalLayout);
            VerticalLayout layout = (VerticalLayout) tabContent;
            assertTrue("Category tab should have at least one component",
                    layout.getComponentCount() > 0);
        }
    }

    @Test
    public void accordion_tabCaptionsAreCorrect() {
        Accordion accordion = $(Accordion.class).single();
        assertEquals("Books", accordion.getTabAt(0).getLabel());
        assertEquals("Electronics", accordion.getTabAt(1).getLabel());
        assertEquals("Garden", accordion.getTabAt(2).getLabel());
    }

    @SuppressWarnings("unchecked")
    @Test
    public void categoryView_containsComboBox() {
        Vaadin8ComboBox<String> comboBox = $(Vaadin8ComboBox.class).caption("Open section")
                .single();
        assertNotNull("ComboBox should be present", comboBox);
        assertEquals("ComboBox should default to Books", "Books",
                comboBox.getValue());
    }

    @Test
    public void comboBox_selectingElectronics_updatesAccordion() {
        @SuppressWarnings("unchecked")
        Vaadin8ComboBox<String> comboBox = $(Vaadin8ComboBox.class).caption("Open section")
                .single();
        Accordion accordion = $(Accordion.class).single();

        test(comboBox).clickItem("Electronics");

        Component selectedTab = accordion.getSelectedTab();
        assertEquals("Accordion should show Electronics", "Electronics",
                accordion.getTab(selectedTab).getLabel());
    }

    @Test
    public void comboBox_selectingGarden_updatesAccordion() {
        @SuppressWarnings("unchecked")
        Vaadin8ComboBox<String> comboBox = $(Vaadin8ComboBox.class).caption("Open section")
                .single();
        Accordion accordion = $(Accordion.class).single();

        test(comboBox).clickItem("Garden");

        Component selectedTab = accordion.getSelectedTab();
        assertEquals("Accordion should show Garden", "Garden",
                accordion.getTab(selectedTab).getLabel());
    }

    @Test
    public void accordion_clickingCategory_updatesComboBox() {
        @SuppressWarnings("unchecked")
        Vaadin8ComboBox<String> comboBox = $(Vaadin8ComboBox.class).caption("Open section")
                .single();
        Accordion accordion = $(Accordion.class).single();

        // Click on Electronics via the TabSheet tester
        test(accordion).click(1);

        assertEquals("ComboBox should update to Electronics", "Electronics",
                comboBox.getValue());
    }

    @Test
    public void accordion_clickingGarden_updatesComboBox() {
        @SuppressWarnings("unchecked")
        Vaadin8ComboBox<String> comboBox = $(Vaadin8ComboBox.class).caption("Open section")
                .single();
        Accordion accordion = $(Accordion.class).single();

        test(accordion).click(2);

        assertEquals("ComboBox should update to Garden", "Garden",
                comboBox.getValue());
    }

    @Test
    public void comboBox_roundTrip_electronicsThenBackToBooks() {
        @SuppressWarnings("unchecked")
        Vaadin8ComboBox<String> comboBox = $(Vaadin8ComboBox.class).caption("Open section")
                .single();
        Accordion accordion = $(Accordion.class).single();

        // Switch to Electronics
        test(comboBox).clickItem("Electronics");
        Component selectedTab = accordion.getSelectedTab();
        assertEquals("Electronics", accordion.getTab(selectedTab).getLabel());

        // Switch back to Books
        test(comboBox).clickItem("Books");
        selectedTab = accordion.getSelectedTab();
        assertEquals("Books", accordion.getTab(selectedTab).getLabel());
    }

    @Test
    public void categoryView_containsSwitchDataButton() {
        Button switchButton = $(Button.class).caption("Switch data set")
                .first();
        assertNotNull("Switch data set button should be present", switchButton);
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

        CategoryView localView = new MockCategoryView(appDataCache);
        V8Utils.setContent(ui, localView);

        // Initially mock data: 3 tabs
        Accordion accordion = $(Accordion.class).single();
        assertEquals("Should start with 3 mock tabs", 3,
                accordion.getChildren().mapToInt(e -> {
                    return 1;
                }).sum());

        // Switch to database data
        Button switchButton = $(Button.class).caption("Switch data set")
                .first();
        test(switchButton).click();

        // Now should have 2 database tabs
        assertEquals("Should have 2 database tabs", 2,
                accordion.getChildren().mapToInt(e -> {
                    return 1;
                }).sum());
        assertEquals("Furniture", accordion.getTabAt(0).getLabel());
        assertEquals("Clothing", accordion.getTabAt(1).getLabel());
    }

    @Test
    public void switchDataButton_togglesBackToMockCategories() {
        Category dbCat = new Category();
        dbCat.setId(10L);
        dbCat.setName("Furniture");
        List<Category> dbCategories = Arrays.asList(dbCat);

        when(appDataCache.getCategories()).thenReturn(dbCategories);

        CategoryView localView = new MockCategoryView(appDataCache);
        V8Utils.setContent(ui, localView);

        Button switchButton = $(Button.class).caption("Switch data set")
                .first();

        // Switch to database
        test(switchButton).click();
        Accordion accordion = $(Accordion.class).single();
        assertEquals("Should have 1 database tab", 1,
                accordion.getChildren().mapToInt(e -> {
                    return 1;
                }).sum());

        // Switch back to mock
        test(switchButton).click();
        assertEquals("Should have 3 mock tabs again", 3,
                accordion.getChildren().mapToInt(e -> {
                    return 1;
                }).sum());
        assertEquals("Books", accordion.getTabAt(0).getLabel());
        assertEquals("Electronics", accordion.getTabAt(1).getLabel());
        assertEquals("Garden", accordion.getTabAt(2).getLabel());
    }

    @Test
    public void categoryView_implementsLoginChangeListener() {
        assertTrue("CategoryView should implement LoginChangeListener",
                view instanceof LoginChangeListener);
    }

    @Test
    public void addCategoryButton_existsWithCorrectId() {
        Button addButton = $(Button.class).id("add-category-btn");
        assertNotNull("Add Category button should exist", addButton);
        assertEquals("Add Category", addButton.getCaption());
    }

    @Test
    public void addCategoryButton_initiallyHiddenWhenNotLoggedIn() {
        Button addButton = $(Button.class).id("add-category-btn");
        assertNotNull("Add Category button should exist", addButton);
        assertFalse("Add Category button should be hidden for guest users",
                addButton.isVisible());
    }

    @Test
    public void onLoginChange_showsAddCategoryButton_whenLoggedIn() {
        // Initially hidden
        Button addButton = $(Button.class).id("add-category-btn");
        assertFalse("Add Category button should start hidden",
                addButton.isVisible());

        // Simulate login
        view.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));

        assertTrue("Add Category button should be visible after login",
                addButton.isVisible());
    }

    @Test
    public void onLoginChange_hidesAddCategoryButton_whenLoggedOut() {
        // Simulate login first
        view.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));
        Button addButton = $(Button.class).id("add-category-btn");
        assertTrue("Add Category button should be visible after login",
                addButton.isVisible());

        // Simulate logout
        view.onLoginChange(
                new LoginChangeEvent(false, "Guest", User.Role.GUEST));

        assertFalse("Add Category button should be hidden after logout",
                addButton.isVisible());
    }

    @Test
    public void onLoginChange_togglesVisibilityOnRepeatedChanges() {
        Button addButton = $(Button.class).id("add-category-btn");
        assertFalse("Should start hidden", addButton.isVisible());

        // Login
        view.onLoginChange(new LoginChangeEvent(true, "user1", User.Role.USER));
        assertTrue("Should be visible after login", addButton.isVisible());

        // Logout
        view.onLoginChange(
                new LoginChangeEvent(false, "Guest", User.Role.GUEST));
        assertFalse("Should be hidden after logout", addButton.isVisible());

        // Login again
        view.onLoginChange(new LoginChangeEvent(true, "user2", User.Role.USER));
        assertTrue("Should be visible after second login",
                addButton.isVisible());
    }

    @Test
    public void addCategoryButton_opensDialog_whenLoggedIn() {
        // Simulate login
        view.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));

        Button addButton = $(Button.class).id("add-category-btn");
        assertTrue("Add Category button should be visible",
                addButton.isVisible());

        // Click Add Category to open the dialog
        test(addButton).click();

        Dialog dialog = $(Dialog.class).first();
        assertNotNull("Dialog should be open", dialog);
        assertEquals("Add Category", dialog.getCaption());
    }

    @Test
    public void addCategory_mockDataSet_addsToAccordion() {
        // Make Add Category button visible (still on MOCK dataset)
        view.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));

        Button addButton = $(Button.class).id("add-category-btn");
        assertTrue("Add Category button should be visible",
                addButton.isVisible());

        // Click Add Category to open the dialog
        test(addButton).click();

        assertNotNull($(Dialog.class).first());

        // Fill in the category name (min 5 chars per entity constraint)
        TextField nameField = $(TextField.class).caption("Category Name")
                .first();
        assertNotNull("Category Name field should be present", nameField);
        nameField.setValue("Toys and Games");

        // Click Save
        Button saveButton = $(Button.class).id("add-category-save");
        test(saveButton).click();

        // Verify updateCategory was NOT called (mock dataset)
        verify(productDataService, never()).updateCategory(any(Category.class));

        // Verify the accordion now has 4 tabs (3 mock + 1 new)
        Accordion accordion = $(Accordion.class).single();
        assertEquals("Accordion should show 4 categories after adding one", 4,
                accordion.getChildren().mapToInt(e -> {
                    return 1;
                }).sum());
        assertEquals("Toys and Games", accordion.getTabAt(3).getLabel());
    }

    @Test
    public void addCategory_databaseDataSet_persistsCategory() {
        when(productDataService.updateCategory(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CategoryView localView = new MockCategoryView(appDataCache);
        V8Utils.setContent(ui, localView);

        // Switch to DATABASE dataset
        Button switchButton = $(Button.class).caption("Switch data set")
                .first();
        test(switchButton).click();

        // Make Add Category button visible
        localView.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));

        Button addButton = $(Button.class).id("add-category-btn");
        assertTrue("Add Category button should be visible after login",
                addButton.isVisible());

        // Click Add Category to open the dialog
        test(addButton).click();

        // Fill in the category name
        TextField nameField = $(TextField.class).caption("Category Name")
                .first();
        assertNotNull("Category Name field should be present", nameField);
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

        Button addButton = $(Button.class).id("add-category-btn");
        test(addButton).click();

        // Leave name empty and click Save
        Button saveButton = $(Button.class).id("add-category-save");
        test(saveButton).click();

        // Dialog should still be open (validation failed)
        assertNotNull("Dialog should still be open after validation failure",
                $(Dialog.class).first());
    }

    @Test
    public void addCategory_dialog_validatesTooShortName() {
        // Simulate login
        view.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));

        Button addButton = $(Button.class).id("add-category-btn");
        test(addButton).click();

        // Set name shorter than 5 chars
        TextField nameField = $(TextField.class).caption("Category Name")
                .first();
        nameField.setValue("Ab");

        // Click Save
        Button saveButton = $(Button.class).id("add-category-save");
        test(saveButton).click();

        // Dialog should still be open (validation failed)
        assertNotNull("Dialog should still be open for too-short name",
                $(Dialog.class).first());
    }

    @Test
    public void addCategory_dialog_cancelClosesWithoutAdding() {
        // Simulate login
        view.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));

        Button addButton = $(Button.class).id("add-category-btn");
        test(addButton).click();

        assertNotNull("Dialog should be open", $(Dialog.class).first());

        // Click Cancel
        Button cancelButton = $(Button.class).id("add-category-cancel");
        test(cancelButton).click();

        // Accordion should still have only 3 mock tabs
        Accordion accordion = $(Accordion.class).single();
        assertEquals("Accordion should still have 3 tabs", 3,
                accordion.getChildren().mapToInt(e -> {
                    return 1;
                }).sum());
    }

    @Test
    public void switchDataSet_remembersDatabase() {
        // Switch to DATABASE
        Button switchButton = $(Button.class).caption("Switch data set")
                .first();
        test(switchButton).click();

        // The mock view stores it locally â€“ verify it was remembered
        MockCategoryView mockView = (MockCategoryView) view;
        assertEquals("DataSet should be DATABASE after switch",
                DataSet.DATABASE, mockView.getRememberedDataSet());
    }

    @Test
    public void switchDataSet_remembersMockAfterToggleBack() {
        Button switchButton = $(Button.class).caption("Switch data set")
                .first();
        // Switch to DATABASE then back to MOCK
        test(switchButton).click();
        test(switchButton).click();

        MockCategoryView mockView = (MockCategoryView) view;
        assertEquals("DataSet should be MOCK after toggling back", DataSet.MOCK,
                mockView.getRememberedDataSet());
    }

    @Test
    public void newView_restoresRememberedDatabaseDataSet() {
        Category dbCat = new Category();
        dbCat.setId(10L);
        dbCat.setName("Furniture");
        List<Category> dbCategories = Arrays.asList(dbCat);
        when(appDataCache.getCategories()).thenReturn(dbCategories);

        // Switch to DATABASE on the first view
        CategoryView firstView = new MockCategoryView(appDataCache);
        V8Utils.setContent(ui, firstView);

        Button switchButton = $(Button.class).caption("Switch data set")
                .first();
        test(switchButton).click();

        // Grab the remembered data set from the first view
        MockCategoryView firstMock = (MockCategoryView) firstView;
        DataSet remembered = firstMock.getRememberedDataSet();
        assertEquals(DataSet.DATABASE, remembered);

        // Create a second view that starts with the remembered state
        MockCategoryView secondView = new MockCategoryView(appDataCache);
        secondView.setRememberedDataSet(remembered);
        V8Utils.setContent(ui, secondView);

        // The accordion should contain database data
        Accordion accordion = $(Accordion.class).single();
        assertEquals("New view should show database categories", 1,
                accordion.getChildren().mapToInt(e -> {
                    return 1;
                }).sum());
        assertEquals("Furniture", accordion.getTabAt(0).getLabel());
    }

    // --- Edit category tests ---

    @Test
    public void editCategoryButton_existsWithCorrectId() {
        Button editButton = $(Button.class).id("edit-category-btn");
        assertNotNull("Edit Category button should exist", editButton);
        assertEquals("Edit Category", editButton.getCaption());
    }

    @Test
    public void editCategoryButton_initiallyHidden() {
        Button editButton = $(Button.class).id("edit-category-btn");
        assertFalse("Edit Category button should be hidden initially",
                editButton.isVisible());
    }

    @Test
    public void editCategoryButton_hiddenForNonAdminWithSelection() {
        // Login as regular USER
        view.onLoginChange(
                new LoginChangeEvent(true, "testuser", User.Role.USER));

        Button editButton = $(Button.class).id("edit-category-btn");
        assertFalse("Edit Category button should be hidden for non-admin users",
                editButton.isVisible());
    }

    @Test
    public void editCategoryButton_visibleForAdminWithSelection() {
        // Login as ADMIN — accordion has a default selection ("Books")
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        Button editButton = $(Button.class).id("edit-category-btn");
        assertTrue(
                "Edit Category button should be visible for admin with selection",
                editButton.isVisible());
    }

    @Test
    public void editCategoryButton_hiddenOnLogout() {
        // Login as ADMIN
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        Button editButton = $(Button.class).id("edit-category-btn");
        assertTrue("Should be visible for admin", editButton.isVisible());

        // Logout
        view.onLoginChange(
                new LoginChangeEvent(false, "Guest", User.Role.GUEST));

        assertFalse("Should be hidden after logout", editButton.isVisible());
    }

    @Test
    public void editCategoryButton_opensDialogWithEditTitle() {
        // Login as ADMIN
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Click edit
        Button editButton = $(Button.class).id("edit-category-btn");
        test(editButton).click();

        // Verify dialog opens with "Edit Category" title
        Dialog dialog = $(Dialog.class).first();
        assertNotNull("Edit dialog should open", dialog);
        assertEquals("Edit Category", dialog.getCaption());
    }

    @Test
    public void editCategoryDialog_prefillsFieldFromSelectedCategory() {
        // Login as ADMIN
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Click edit (default selection is "Books")
        Button editButton = $(Button.class).id("edit-category-btn");
        test(editButton).click();

        // Verify field is pre-filled with "Books"
        TextField nameField = $(TextField.class).caption("Category Name")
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
        Button editButton = $(Button.class).id("edit-category-btn");
        test(editButton).click();

        // Change the category name
        TextField nameField = $(TextField.class).caption("Category Name")
                .first();
        nameField.setValue("Updated Books");

        // Click Save
        Button saveButton = $(Button.class).id("add-category-save");
        test(saveButton).click();

        // Accordion should still have the same number of tabs (update, not add)
        assertEquals("Accordion size should not change after edit",
                originalCount, accordion.getChildren().mapToInt(e -> {
                    return 1;
                }).sum());

        // The updated name should appear in the accordion
        assertEquals("Category name should be updated in the accordion",
                "Updated Books", accordion.getTabAt(0).getLabel());

        // The edited category should remain selected
        @SuppressWarnings("unchecked")
        Vaadin8ComboBox<String> comboBox = $(Vaadin8ComboBox.class).caption("Open section")
                .single();
        assertEquals("Edited category should stay selected in ComboBox",
                "Updated Books", comboBox.getValue());
        assertEquals("Edited category should stay selected in Accordion",
                "Updated Books",
                accordion.getTab(accordion.getSelectedTab()).getLabel());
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

        CategoryView localView = new MockCategoryView(appDataCache);
        V8Utils.setContent(ui, localView);

        // Switch to DATABASE dataset
        Button switchButton = $(Button.class).caption("Switch data set")
                .first();
        test(switchButton).click();

        // Login as ADMIN
        localView.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Click edit (default selection is "Furniture")
        Button editButton = $(Button.class).id("edit-category-btn");
        assertTrue("Edit button should be visible", editButton.isVisible());
        test(editButton).click();

        // Change the category name
        TextField nameField = $(TextField.class).caption("Category Name")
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

        Button editButton = $(Button.class).id("edit-category-btn");
        assertTrue("Edit button should be visible with default selection",
                editButton.isVisible());

        // Switch to another tab — edit button should remain visible
        Accordion accordion = $(Accordion.class).single();
        test(accordion).click(1);

        assertTrue("Edit button should still be visible after switching tabs",
                editButton.isVisible());
    }

    @Test
    public void editCategoryDialog_selectDifferentTabThenEdit() {
        // Login as ADMIN
        view.onLoginChange(
                new LoginChangeEvent(true, "admin", User.Role.ADMIN));

        // Switch to "Electronics" tab
        Accordion accordion = $(Accordion.class).single();
        test(accordion).click(1);

        // Click edit
        Button editButton = $(Button.class).id("edit-category-btn");
        test(editButton).click();

        // Verify field is pre-filled with "Electronics"
        TextField nameField = $(TextField.class).caption("Category Name")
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
        test(accordion).click(1);

        // Click edit
        Button editButton = $(Button.class).id("edit-category-btn");
        test(editButton).click();

        // Change the category name
        TextField nameField = $(TextField.class).caption("Category Name")
                .first();
        assertEquals("Electronics", nameField.getValue());
        nameField.setValue("Updated Electronics");

        // Click Save
        Button saveButton = $(Button.class).id("add-category-save");
        test(saveButton).click();

        // The edited category should remain selected (not jump to first tab)
        @SuppressWarnings("unchecked")
        Vaadin8ComboBox<String> comboBox = $(Vaadin8ComboBox.class).caption("Open section")
                .single();
        assertEquals("Edited category should stay selected in ComboBox",
                "Updated Electronics", comboBox.getValue());
        assertEquals("Edited category should stay selected in Accordion",
                "Updated Electronics",
                accordion.getTab(accordion.getSelectedTab()).getLabel());
    }
}