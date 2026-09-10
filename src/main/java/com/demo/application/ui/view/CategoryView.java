package com.demo.application.ui.view;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.demo.application.data.Category;
import com.demo.application.data.User;
import com.demo.application.service.AppDataCache;
import com.demo.application.service.ProductDataService;
import com.demo.application.service.UIDataCache;
import com.demo.application.ui.AppDataBroadcaster;
import com.demo.application.ui.AppDataBroadcaster.DataChangeListener;
import com.demo.application.ui.AppDataBroadcaster.EntityType;
import com.vaadin.featurepack.shared.ui.ContentMode;
import com.vaadin.featurepack.ui.Alignment;
import com.vaadin.featurepack.ui.HorizontalLayout;
import com.vaadin.featurepack.ui.Label;
import com.vaadin.featurepack.ui.Vaadin8ComboBox;
import com.vaadin.featurepack.ui.VerticalLayout;
import com.vaadin.featurepack.util.V8Utils;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.accordion.Accordion;
import com.vaadin.flow.component.accordion.AccordionPanel;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;

/**
 * Category view that displays categories in an Accordion with a ComboBox for
 * navigation. Supports toggling between mock data and database data.
 */
public class CategoryView extends VerticalLayout
        implements LoginChangeListener {

    private static final Logger LOGGER = LoggerFactory
            .getLogger(CategoryView.class);

    private DataSet currentDataSet = DataSet.MOCK;
    private transient final List<Category> mockCategories;
    private transient final AppDataCache appDataCache;
    private transient final UIDataCache uiDataCache;
    private ProductDataService productDataService;

    private Accordion accordion;
    private Vaadin8ComboBox<String> select;
    private Button switchDataButton;
    private Button addCategoryButton;
    private Button editCategoryButton;

    /** The currently selected category, tracked via the accordion selection. */
    private Category selectedCategory;

    /**
     * Name of the category that should be re-selected after the next
     * broadcast-triggered refresh. Set before broadcasting to preserve the
     * user's selection; cleared after use.
     */
    private String pendingSelectionName;

    /**
     * Listener registered with the {@link AppDataBroadcaster} to receive
     * cross-UI data change notifications. Stored as a field so the same
     * instance can be unregistered on detach.
     */
    private final DataChangeListener broadcastListener = new DataChangeListener() {
        @Override
        public void onDataChanged(EntityType... changedTypes) {
            // This listener is only registered for Category changes, so no need
            // to check the types.
            CategoryView.this.onCategoryDataChanged();
        }

        @Override
        public List<EntityType> registeredTypes() {
            return Arrays.asList(EntityType.CATEGORY);
        }
    };

    /**
     * Creates a new CategoryView.
     *
     * @param uiDataCache
     *            the shared UI data cache
     */
    public CategoryView(UIDataCache uiDataCache) {
        super();
        setMargin(false);

        this.uiDataCache = uiDataCache;
        appDataCache = uiDataCache.getAppDataCache();
        productDataService = appDataCache.getProductDataService();
        mockCategories = createMockCategories();
    }

    @Override
    public void attach() {
        currentDataSet = getRememberedDataSet();
        init();
        // Ensure the login status is correct when the view is attached
        addCategoryButton.setVisible(isLoggedIn());
        editCategoryButton.setVisible(false);
        AppDataBroadcaster.register(broadcastListener);
    }

    @Override
    public void detach() {
        AppDataBroadcaster.unregister(broadcastListener);
    }

    private void init() {
        removeAll();

        add(new Label(
                "Welcome to the Categories view!<br>"
                        + "Admin and Super users can edit the categories.",
                ContentMode.HTML));

        // Accordion with category tabs
        accordion = new Accordion();
        add(accordion);

        // ComboBox for section navigation
        select = new Vaadin8ComboBox<>();
        select.setLabel("Open section");

        // Button to toggle between mock and database data
        switchDataButton = new Button("Switch data set");

        // build the view
        addCategoryButton = new Button("Add Category");
        addCategoryButton.setId("add-category-btn");
        addCategoryButton.setVisible(isLoggedIn());
        addCategoryButton.addClickListener(event -> {
            if (!isLoggedIn()) {
                Notification.show("You must be logged in to add a category.")
                        .addThemeVariants(NotificationVariant.LUMO_WARNING);
                addCategoryButton.setVisible(false);
                return;
            }
            AddCategoryDialog dialog = new AddCategoryDialog(
                    category -> addCategoryToCurrentDataSet(category));
            V8Utils.addWindow(UI.getCurrent(), dialog);
        });

        editCategoryButton = new Button("Edit Category");
        editCategoryButton.setId("edit-category-btn");
        editCategoryButton.setVisible(false);
        editCategoryButton.addClickListener(event -> {
            if (selectedCategory == null) {
                return;
            }
            AddCategoryDialog dialog = new AddCategoryDialog(
                    category -> updateCategoryInCurrentDataSet(selectedCategory,
                            category),
                    selectedCategory);
            V8Utils.addWindow(UI.getCurrent(), dialog);
        });

        HorizontalLayout controlBar = new HorizontalLayout(select,
                switchDataButton, addCategoryButton, editCategoryButton);
        controlBar.setComponentAlignment(switchDataButton,
                Alignment.BOTTOM_LEFT);
        controlBar.setComponentAlignment(addCategoryButton,
                Alignment.BOTTOM_LEFT);
        controlBar.setComponentAlignment(editCategoryButton,
                Alignment.BOTTOM_LEFT);
        add(controlBar);

        add(new Label("Click 'Switch data set' to load from the "
                + "database, and click again to toggle back to the default "
                + "data set.<br>"
                + "Data set selection persists between views (this and "
                + "Products) but not across different UI instances.<br><br>"
                + "Default data set is local to this view instance "
                + "and no changes to it persist.<br>"
                + "If database is in use, category changes get persisted and "
                + "broadcast to all views and UI instances that use the "
                + "database data set.<br><br>"
                + "Category selection never persists.", ContentMode.HTML));

        // Initialize selectedCategory from the first category
        List<Category> initialCategories = currentCategories();
        selectedCategory = initialCategories.isEmpty() ? null
                : initialCategories.get(0);

        // Update Accordion when ComboBox changes
        select.addValueChangeListener(event -> {
            String value = event.getValue();
            if (value == null) {
                selectedCategory = null;
                editCategoryButton.setVisible(false);
                return;
            }
            selectTab(value);
        });

        // Update ComboBox when Accordion tab changes
        accordion.addOpenedChangeListener(event -> {
            accordion.getOpenedPanel().ifPresentOrElse(panel -> {
                String caption = panel.getSummaryText();
                select.setValue(caption);
                selectedCategory = findCategoryByName(caption);
            }, () -> {
                select.setValue("");
                selectedCategory = null;
            });
            editCategoryButton
                    .setVisible(selectedCategory != null && isAdmin());
        });

        // Toggle data set on button click
        switchDataButton.addClickListener(e -> {
            if (DataSet.MOCK.equals(currentDataSet)) {
                List<Category> dbCategories = appDataCache.getCategories();
                currentDataSet = DataSet.DATABASE;
                refreshView(dbCategories);
                LOGGER.info(
                        "category_view_switched_to_database: categoryCount={}",
                        dbCategories.size());
            } else {
                currentDataSet = DataSet.MOCK;
                refreshView(mockCategories);
                LOGGER.info("category_view_switched_to_mock: categoryCount={}",
                        mockCategories.size());
            }
            setRememberedDataSet(currentDataSet);
        });

        // Populate with the remembered data set
        refreshView(currentCategories());
    }

    /**
     * Triggered by the {@link #broadcastListener} when any user changes
     * category data. Refreshes the accordion if the DATABASE data set is
     * currently displayed; uses {@code UI.access()} so the update is pushed to
     * the browser.
     */
    private void onCategoryDataChanged() {
        final UI ui = getUI().orElse(null);
        if (ui == null) {
            return;
        }
        ui.access(() -> {
            if (DataSet.DATABASE.equals(currentDataSet)) {
                List<Category> dbCategories = appDataCache.getCategories();
                String reselect = pendingSelectionName;
                pendingSelectionName = null;
                refreshView(dbCategories, reselect);
                LOGGER.info(
                        "category_view_refreshed_via_broadcast: categoryCount={}",
                        dbCategories.size());
            }
        });
    }

    /**
     * Returns the category list for the currently active data set.
     *
     * @return mock categories or database categories depending on
     *         {@link #currentDataSet}
     */
    private List<Category> currentCategories() {
        if (DataSet.DATABASE.equals(currentDataSet)) {
            return appDataCache.getCategories();
        }
        return mockCategories;
    }

    /**
     * Repopulates the accordion and combo box with the given categories.
     *
     * @param categories
     *            the categories to display
     */
    private void refreshView(List<Category> categories) {
        refreshView(categories, null);
    }

    /**
     * Repopulates the accordion and combo box with the given categories,
     * optionally re-selecting a category by name.
     *
     * @param categories
     *            the categories to display
     * @param selectName
     *            the name of the category to select after rebuilding, or
     *            {@code null} to select the first category
     */
    private void refreshView(List<Category> categories, String selectName) {
        populateAccordion(categories);
        populateComboBox(categories, selectName);
    }

    /**
     * Clears and rebuilds the accordion tabs from the given categories.
     *
     * @param categories
     *            the categories to display as accordion tabs
     */
    private void populateAccordion(List<Category> categories) {
        accordion.getChildren().collect(Collectors.toList()).forEach(e -> {
            accordion.remove(e);
        });
        for (Category category : categories) {
            String name = category.getName();
            VerticalLayout content = new VerticalLayout(
                    new Label("This is dummy content for " + name + "."));
            accordion.add(name, content);
        }
    }

    /**
     * Sets the combo box items from the given categories and selects the
     * specified item, or the first item if no specific name is given.
     *
     * @param categories
     *            the categories to populate
     * @param selectName
     *            the name of the category to select, or {@code null} to select
     *            the first category
     */
    private void populateComboBox(List<Category> categories,
            String selectName) {
        List<String> names = new ArrayList<>();
        for (Category category : categories) {
            names.add(category.getName());
        }
        select.setItems(names);
        if (selectName != null && names.contains(selectName)) {
            select.setValue(selectName);
        } else if (!names.isEmpty()) {
            select.setValue(names.get(0));
        }
    }

    /**
     * Selects the AccordionPanel matching the given caption. If no match is
     * found, the selection is not changed.
     *
     * @param caption
     *            the tab caption to search for
     */
    private void selectTab(String caption) {
        Stream<Component> children = accordion.getChildren();
        Stream<Component> filtered = children.filter(e -> {
            return e instanceof AccordionPanel
                    && caption.equals(((AccordionPanel) e).getSummaryText());
        });
        Optional<Component> firstMatch = filtered.findFirst();
        firstMatch.ifPresent(component -> {
            accordion.open((AccordionPanel) component);
            // Accordion.open() only sets the server-side "opened" property;
            // the OpenedChangeEvent that would normally update
            // selectedCategory only fires for client-originated changes
            // (e.g. the user clicking a panel directly), not for this
            // programmatic open. Update it here too so selection state stays
            // correct when triggered via the ComboBox or a data set refresh.
            selectedCategory = findCategoryByName(caption);
            editCategoryButton.setVisible(selectedCategory != null && isAdmin());
        });
    }

    /**
     * Creates mock categories for the default data set.
     *
     * @return list of mock categories
     */
    private static List<Category> createMockCategories() {
        List<Category> categories = new ArrayList<>();
        Category cat1 = new Category();
        cat1.setName("Books");
        Category cat2 = new Category();
        cat2.setName("Electronics");
        Category cat3 = new Category();
        cat3.setName("Garden");
        categories.add(cat1);
        categories.add(cat2);
        categories.add(cat3);
        return categories;
    }

    /**
     * Adds a category to the current dataset, refreshes the accordion and combo
     * box, and persists to the database if the current dataset is
     * {@link DataSet#DATABASE}.
     *
     * @param category
     *            the category to add
     */
    private void addCategoryToCurrentDataSet(Category category) {
        if (DataSet.DATABASE.equals(currentDataSet)) {
            try {
                Category saved = productDataService.updateCategory(category);
                LOGGER.info("add_category_persisted: categoryName={}",
                        saved.getName());

                // Refresh the shared cache and broadcast to all UIs
                appDataCache.refreshCategories();
            } catch (Exception exception) {
                LOGGER.error("add_category_persist_failed", exception);
                Notification
                        .show("Failed to save category: "
                                + exception.getMessage())
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        } else {
            mockCategories.add(category);
            refreshView(mockCategories);
            LOGGER.info("add_category_mock: categoryName={}",
                    category.getName());
        }
    }

    /**
     * Updates an existing category in the current dataset, refreshes the
     * accordion and combo box, and persists to the database if the current
     * dataset is {@link DataSet#DATABASE}.
     *
     * @param original
     *            the original category instance that is being edited (used to
     *            locate the entry in the in-memory list)
     * @param category
     *            the category with updated fields (must have a non-null ID for
     *            database updates)
     */
    private void updateCategoryInCurrentDataSet(Category original,
            Category category) {
        if (DataSet.DATABASE.equals(currentDataSet)) {
            try {
                Category saved = productDataService.updateCategory(category);
                LOGGER.info(
                        "edit_category_persisted: categoryId={}, categoryName={}",
                        saved.getId(), saved.getName());

                // Remember the edited category name so the broadcast refresh
                // re-selects it instead of jumping to the first tab.
                pendingSelectionName = saved.getName();

                // Refresh the shared cache and broadcast to all UIs,
                // must update Products as well to ensure the category
                // references stay consistent.
                appDataCache.refreshCategoriesAndProducts();
            } catch (Exception exception) {
                LOGGER.error("edit_category_persist_failed", exception);
                Notification
                        .show("Failed to update category: "
                                + exception.getMessage())
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        } else {
            // For mock data, find and replace the category in the list.
            // Use the original reference for identity matching since mock
            // categories have no ID.
            for (int i = 0; i < mockCategories.size(); i++) {
                if (mockCategories.get(i) == original
                        || (category.getId() != null && category.getId()
                                .equals(mockCategories.get(i).getId()))) {
                    mockCategories.set(i, category);
                    break;
                }
            }
            refreshView(mockCategories, category.getName());
            LOGGER.info("edit_category_mock: categoryName={}",
                    category.getName());
        }
    }

    /**
     * Finds a category by name in the current dataset.
     *
     * @param name
     *            the category name to search for
     * @return the category, or {@code null} if not found
     */
    private Category findCategoryByName(String name) {
        if (name == null) {
            return null;
        }
        for (Category category : currentCategories()) {
            if (name.equals(category.getName())) {
                return category;
            }
        }
        return null;
    }

    /**
     * Returns the remembered {@link DataSet} from the current UI, shared across
     * all views. Can be overridden in tests where no {@link UIDataCache} is
     * available.
     *
     * @return the active data set, or {@link DataSet#MOCK} for a fresh UI
     */
    protected DataSet getRememberedDataSet() {
        if (uiDataCache != null) {
            return uiDataCache.getActiveDataSet();
        }
        return null;
    }

    /**
     * Stores the active {@link DataSet} in the current UI so that all views
     * share the same data source. Can be overridden in tests where no
     * {@link UIDataCache} is available.
     *
     * @param dataSet
     *            the data set to remember
     */
    protected void setRememberedDataSet(DataSet dataSet) {
        if (uiDataCache != null) {
            uiDataCache.setActiveDataSet(dataSet);
        }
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
        addCategoryButton.setVisible(event.isLoggedIn());
        // Re-evaluate edit button: visible only for admins with a selection
        boolean hasSelection = selectedCategory != null;
        boolean admin = event.isLoggedIn()
                && event.getRole() == User.Role.ADMIN;
        editCategoryButton.setVisible(hasSelection && admin);
    }
}
