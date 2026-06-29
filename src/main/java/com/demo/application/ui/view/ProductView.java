package com.demo.application.ui.view;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.demo.application.data.Availability;
import com.demo.application.data.Category;
import com.demo.application.data.Product;
import com.demo.application.data.User;
import com.demo.application.service.AppDataCache;
import com.demo.application.service.ProductDataService;
import com.demo.application.service.UIDataCache;
import com.demo.application.service.UserService;
import com.demo.application.ui.AppDataBroadcaster;
import com.demo.application.ui.AppDataBroadcaster.DataChangeListener;
import com.demo.application.ui.AppDataBroadcaster.EntityType;
import com.vaadin.featurepack.shared.ui.ContentMode;
import com.vaadin.featurepack.ui.HorizontalLayout;
import com.vaadin.featurepack.ui.Label;
import com.vaadin.featurepack.ui.Vaadin8ComboBox;
import com.vaadin.featurepack.ui.VerticalLayout;
import com.vaadin.featurepack.util.V8Utils;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.charts.Chart;
import com.vaadin.flow.component.charts.model.ChartType;
import com.vaadin.flow.component.charts.model.Configuration;
import com.vaadin.flow.component.charts.model.Cursor;
import com.vaadin.flow.component.charts.model.DataSeries;
import com.vaadin.flow.component.charts.model.DataSeriesItem;
import com.vaadin.flow.component.charts.model.PlotOptionsPie;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.Grid.Column;
import com.vaadin.flow.component.grid.HeaderRow;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.ListDataProvider;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.theme.lumo.LumoUtility;

/**
 * Dummy implementation for ProductView.
 */
public class ProductView extends VerticalLayout implements LoginChangeListener {

    private static final Logger LOGGER = LoggerFactory
            .getLogger(ProductView.class);

    private transient final UIDataCache uiDataCache;
    private transient final AppDataCache appDataCache;
    private transient final UserService userService;
    private transient final ProductDataService productDataService;

    private DataSet currentDataSet = DataSet.MOCK;
    private List<Product> mockProducts;
    private Product detailsItem = null;
    private Button addProductButton;
    private Button editProductButton;

    private Grid<Product> grid;
    private Chart pieChart;
    private Button switchDataButton;
    private Button clearFiltersButton;

    // Filter state fields
    private String nameFilter = "";
    private BigDecimal priceMinFilter;
    private BigDecimal priceMaxFilter;
    private Availability availabilityFilter;
    private Integer stockMinFilter;
    private Category categoryFilter;

    // Filter UI widgets (stored for clear-filters reset and category refresh)
    private TextField nameFilterField;
    private TextField priceMinField;
    private TextField priceMaxField;
    private Vaadin8ComboBox<Availability> availabilityComboBox;
    private TextField stockMinField;
    private Vaadin8ComboBox<Category> categoryComboBox;

    /**
     * The currently open Add/Edit Product dialog, if any. Tracked so that the
     * draft auto-save can be triggered when the view is detached (e.g. the
     * browser is closed) while a dialog is still open with unsaved changes.
     */
    private AddProductDialog openDialog;

    /**
     * Listener registered with the {@link AppDataBroadcaster} to receive
     * cross-UI data change notifications. Stored as a field so the same
     * instance can be unregistered on detach.
     */
    private final AppDataBroadcaster.DataChangeListener broadcastListener = new DataChangeListener() {
        @Override
        public void onDataChanged(EntityType... changedTypes) {
            // This listener is only registered for category and product
            // changes, so no need to check the types. But they are there if we
            // want to fine-tune the functionality to care which one it is.
            onCategoryOrProductDataChanged();
        }

        @Override
        public List<EntityType> registeredTypes() {
            return Arrays.asList(EntityType.CATEGORY, EntityType.PRODUCT);
        }
    };

    /**
     * Creates a new ProductView.
     *
     * @param uiDataCache
     *            the shared application data cache (also provides access to
     *            {@link ProductDataService} for writes and {@link UserService}
     *            for login status)
     */
    public ProductView(UIDataCache uiDataCache) {
        super();
        setMargin(false);

        this.uiDataCache = uiDataCache;
        appDataCache = uiDataCache.getAppDataCache();
        userService = appDataCache.getUserService();
        productDataService = appDataCache.getProductDataService();
        mockProducts = sortedProducts();
    }

    @Override
    public void attach() {
        currentDataSet = getRememberedDataSet();
        init();
        // Ensure the login status is correct when the view is attached
        addProductButton.setVisible(isLoggedIn());
        editProductButton.setVisible(false);
        AppDataBroadcaster.register(broadcastListener);
    }

    @Override
    public void detach() {
        AppDataBroadcaster.unregister(broadcastListener);
        // If a dialog is still open with unsaved changes (e.g. the browser was
        // closed), closing it triggers the draft auto-save callback.
        if (openDialog != null) {
            openDialog.close();
            openDialog = null;
        }
    }

    private void init() {
        removeAll();
        add(new Label(
                "This is the Products view.<br>"
                        + "Admin and Super users can edit the products.",
                ContentMode.HTML));

        SplitLayout splitPanel = new SplitLayout();
        splitPanel.setWidth("100%");

        // left side: container for grid and controls
        VerticalLayout leftSide = new VerticalLayout();
        leftSide.setMargin(false);

        Label gridTitle = new Label("Products");
        gridTitle.setId("grid-title");

        // Grid setup
        grid = new Grid<>();
        grid.setId("products-grid");
        grid.setSizeFull();

        grid.addColumn(Product::getProductName).setHeader("Product Name")
                .setKey("productName").setResizable(true);
        grid.addColumn(product -> String.format("%.2f €", product.getPrice()))
                .setHeader("Price").setKey("price")
                .setWidth(String.valueOf(150) + "px").setResizable(true)
                .setPartNameGenerator(item -> "v-align-right");
        grid.addColumn(product -> product.getAvailability() != null
                ? product.getAvailability().toString()
                : "").setHeader("Availability").setKey("availability")
                .setResizable(true);
        grid.addColumn(product -> product.getStockCount() == 0 ? "-"
                : product.getStockCount().toString()).setHeader("In Stock")
                .setKey("stock").setWidth(String.valueOf(90) + "px")
                .setResizable(true)
                .setPartNameGenerator(item -> "v-align-right");
        grid.addColumn(product -> product.getCategories() != null
                ? joinCategoryNames(product.getCategories())
                : "").setHeader("Categories").setKey("categories")
                .setResizable(true);

        // Add details generator for dummy details row
        grid.setItemDetailsRenderer(
                new ComponentRenderer<Component, Product>(item -> {
                    VerticalLayout detailsLayout = new VerticalLayout();
                    detailsLayout.setMargin(false);
                    // detailsLayout.setSpacing(false);
                    detailsLayout.add(new Label(
                            "Dummy details for: " + item.getProductName()));
                    detailsLayout
                            .add(new Label("This is a dummy details row."));
                    return detailsLayout;
                }));
        grid.addItemClickListener(event -> {
            Product item = event.getItem();
            boolean currentlyVisible = grid.isDetailsVisible(item);
            if (!currentlyVisible) {
                if (detailsItem != null && detailsItem != item) {
                    grid.setDetailsVisible(detailsItem, false);
                }
                detailsItem = item;
            } else if (detailsItem == item) {
                detailsItem = null;
            }
            grid.setDetailsVisible(item, !currentlyVisible);
        });

        grid.setItems(currentProducts());

        // Add filter row to the grid header
        createFilterHeaderRow();

        // Button below the grid
        switchDataButton = new Button("Switch data set");

        clearFiltersButton = new Button("Clear Filters");
        clearFiltersButton.setId("clear-filters-btn");
        clearFiltersButton.addClickListener(e -> clearAllFilters());

        // Right side: pie chart only
        VerticalLayout rightSide = new VerticalLayout();

        // Pie chart for right side
        pieChart = new Chart(ChartType.PIE);
        pieChart.setWidth("100%");
        pieChart.setHeight("400px");
        updatePieChart(pieChart, currentProducts());

        // build the view
        addProductButton = new Button("Add Product");
        addProductButton.setId("add-product-btn");
        addProductButton.setVisible(isLoggedIn());
        addProductButton.addClickListener(event -> {
            if (!isLoggedIn()) {
                Notification.show("You must be logged in to add a product.")
                        .addThemeVariants(NotificationVariant.LUMO_WARNING);
                addProductButton.setVisible(false);
                return;
            }
            Collection<Category> availableCategories = collectAvailableCategories();
            AddProductDialog dialog = new AddProductDialog(availableCategories,
                    product -> {
                        addProductToCurrentDataSet(product, grid, pieChart);
                    });
            configureDraftSave(dialog);
            openDialog = dialog;
            dialog.addDetachListener(e -> {
                if (openDialog == dialog) {
                    openDialog = null;
                }
            });
            V8Utils.addWindow(UI.getCurrent(), dialog);
        });

        editProductButton = new Button("Edit Product");
        editProductButton.setId("edit-product-btn");
        editProductButton.setVisible(false);
        editProductButton.addClickListener(event -> {
            Product selected = grid.asSingleSelect().getValue();
            if (selected == null) {
                return;
            }
            Collection<Category> availableCategories = collectAvailableCategories();
            AddProductDialog dialog = new AddProductDialog(availableCategories,
                    product -> {

                        updateProductInCurrentDataSet(selected, product, grid,
                                pieChart);
                    }, selected);
            configureDraftSave(dialog);
            openDialog = dialog;
            dialog.addDetachListener(e -> {
                if (openDialog == dialog) {
                    openDialog = null;
                }
            });
            V8Utils.addWindow(UI.getCurrent(), dialog);
        });

        grid.asSingleSelect().addValueChangeListener(event -> {
            boolean hasSelection = event.getValue() != null;
            editProductButton.setVisible(hasSelection && isAdmin());
        });

        HorizontalLayout buttonBar = new HorizontalLayout(switchDataButton,
                clearFiltersButton, addProductButton, editProductButton);
        leftSide.add(gridTitle, grid, buttonBar);
        leftSide.setExpandRatio(grid, 1);
        rightSide.add(pieChart);


        splitPanel.addToPrimary(leftSide);
        splitPanel.addToSecondary(rightSide);
        splitPanel.setSplitterPosition(80d);

        add(splitPanel);

        add(new Label("Click 'Switch data set' to load from the "
                + "database, and click again to toggle back to the default "
                + "data set.<br>"
                + "Data set selection persists between views (this and "
                + "Categories) but not across different UI instances.<br><br>"
                + "Default data set is local to this view instance "
                + "and no changes to it persist.<br>"
                + "If database is in use, product changes get persisted and "
                + "broadcast to all views and UI instances that use the "
                + "database data set.<br><br>"
                + "Product selection and filters never persist.",
                ContentMode.HTML));

        // Update pie chart when data set is switched
        switchDataButton.addClickListener(e -> {
            addProductButton.setVisible(isLoggedIn());
            if (DataSet.MOCK.equals(currentDataSet)) {
                List<Product> dbProducts = appDataCache.getProducts();
                grid.setItems(dbProducts);
                currentDataSet = DataSet.DATABASE;
                switchDataButton.setText("Switch data set");
            } else {
                grid.setItems(mockProducts);
                currentDataSet = DataSet.MOCK;
                switchDataButton.setText("Switch data set");
            }
            refreshCategoryComboBox();
            applyFilters();
            setRememberedDataSet(currentDataSet);
        });
    }

    /**
     * Called by the {@link AppDataBroadcaster} when any user changes
     * application data. Refreshes the grid and pie chart if the DATABASE data
     * set is currently displayed; uses {@code UI.access()} so the update is
     * pushed to the browser.
     */
    private void onCategoryOrProductDataChanged() {
        final UI ui = getUI().orElse(null);
        if (ui == null) {
            return;
        }
        ui.access(() -> {
            if (DataSet.DATABASE.equals(currentDataSet)) {
                List<Product> dbProducts = appDataCache.getProducts();
                grid.setItems(dbProducts);
                refreshCategoryComboBox();
                applyFilters();
                LOGGER.info(
                        "product_view_refreshed_via_broadcast: productCount={}",
                        dbProducts.size());
            }
        });
    }

    // ── Filtering ──────────────────────────────────────────────────────

    /**
     * Creates a second header row in the grid and populates it with filter
     * widgets for each column.
     */
    private void createFilterHeaderRow() {
        HeaderRow filterRow = grid.appendHeaderRow();

        // Product Name — free-text, case-insensitive substring match
        nameFilterField = new TextField();
        nameFilterField.setId("filter-name");
        nameFilterField.addClassName(LumoUtility.FontSize.SMALL);
        nameFilterField.setPlaceholder("Filter\u2026");
        nameFilterField.setWidth("100%");
        nameFilterField.addValueChangeListener(event -> {
            nameFilter = event.getValue() != null ? event.getValue().trim()
                    : "";
            applyFilters();
        });
        Column<Product> productNameColumn = grid.getColumnByKey("productName");
        filterRow.getCell(productNameColumn).setComponent(nameFilterField);

        // Price Min
        priceMinField = new TextField();
        priceMinField.setId("filter-price-min");
        priceMinField.addClassName(LumoUtility.FontSize.SMALL);
        priceMinField.setPlaceholder("Min");
        priceMinField.setWidth("100%");
        priceMinField.addValueChangeListener(event -> {
            priceMinFilter = parseBigDecimal(event.getValue());
            applyFilters();
        });

        // Price Max
        priceMaxField = new TextField();
        priceMaxField.setId("filter-price-max");
        priceMaxField.addClassName(LumoUtility.FontSize.SMALL);
        priceMaxField.setPlaceholder("Max");
        priceMaxField.setWidth("100%");
        priceMaxField.addValueChangeListener(event -> {
            priceMaxFilter = parseBigDecimal(event.getValue());
            applyFilters();
        });

        HorizontalLayout priceLayout = new HorizontalLayout(priceMinField,
                priceMaxField);
        priceLayout.setWidth("100%");
        priceLayout.setSpacing(false);
        priceLayout.setExpandRatio(priceMinField, 1);
        priceLayout.setExpandRatio(priceMaxField, 1);
        Column<Product> priceColumn = grid.getColumnByKey("price");
        filterRow.getCell(priceColumn).setComponent(priceLayout);

        // Availability — combo box with all enum values
        availabilityComboBox = new Vaadin8ComboBox<>();
        availabilityComboBox.setId("filter-availability");
        availabilityComboBox.addClassName(LumoUtility.FontSize.SMALL);
        availabilityComboBox.setItems(Availability.values());
        availabilityComboBox.setPlaceholder("All");
        availabilityComboBox.setClearButtonVisible(true);
        availabilityComboBox.setWidth("100%");
        availabilityComboBox.addValueChangeListener(event -> {
            availabilityFilter = event.getValue();
            applyFilters();
        });
        Column<Product> availabilityColumn = grid
                .getColumnByKey("availability");
        filterRow.getCell(availabilityColumn)
                .setComponent(availabilityComboBox);

        // In Stock — minimum threshold
        stockMinField = new TextField();
        stockMinField.setId("filter-stock-min");
        stockMinField.addClassName(LumoUtility.FontSize.SMALL);
        stockMinField.setPlaceholder("Min");
        stockMinField.setWidth("100%");
        stockMinField.addValueChangeListener(event -> {
            stockMinFilter = parsePositiveInteger(event.getValue());
            applyFilters();
        });
        Column<Product> stockColumn = grid.getColumnByKey("stock");
        filterRow.getCell(stockColumn).setComponent(stockMinField);

        // Categories — combo box populated from current products
        categoryComboBox = new Vaadin8ComboBox<>();
        categoryComboBox.setId("filter-category");
        categoryComboBox.addClassName(LumoUtility.FontSize.SMALL);
        categoryComboBox.setPlaceholder("All");
        categoryComboBox.setClearButtonVisible(true);
        categoryComboBox.setItemCaptionGenerator(Category::getName);
        categoryComboBox.setWidth("100%");
        refreshCategoryComboBox();
        categoryComboBox.addValueChangeListener(event -> {
            categoryFilter = event.getValue();
            applyFilters();
        });
        Column<Product> categoriesColumn = grid.getColumnByKey("categories");
        filterRow.getCell(categoriesColumn).setComponent(categoryComboBox);
    }

    /**
     * Applies the current filter state to the grid's {@link ListDataProvider}
     * and updates the pie chart to reflect the filtered data.
     */
    @SuppressWarnings("unchecked")
    private void applyFilters() {
        if (grid.getDataProvider() instanceof ListDataProvider) {
            ((ListDataProvider<Product>) grid.getDataProvider())
                    .setFilter(this::matchesAllFilters);
        }
        updatePieChart(pieChart, getFilteredProducts());
        LOGGER.debug(
                "filters_applied: name='{}', priceMin={}, priceMax={}, "
                        + "availability={}, stockMin={}, category={}",
                nameFilter, priceMinFilter, priceMaxFilter, availabilityFilter,
                stockMinFilter,
                categoryFilter != null ? categoryFilter.getName() : null);
    }

    /**
     * Tests whether a product passes all currently active filters. A
     * {@code null} or empty filter value means "no constraint" for that column.
     *
     * @param product
     *            the product to test
     * @return {@code true} if the product passes every filter
     */
    private boolean matchesAllFilters(Product product) {
        // Product Name — case-insensitive substring
        if (!nameFilter.isEmpty() && !product.getProductName().toLowerCase()
                .contains(nameFilter.toLowerCase())) {
            return false;
        }
        // Price min
        if (priceMinFilter != null
                && product.getPrice().compareTo(priceMinFilter) < 0) {
            return false;
        }
        // Price max
        if (priceMaxFilter != null
                && product.getPrice().compareTo(priceMaxFilter) > 0) {
            return false;
        }
        // Availability
        if (availabilityFilter != null
                && product.getAvailability() != availabilityFilter) {
            return false;
        }
        // Stock min
        if (stockMinFilter != null
                && product.getStockCount() < stockMinFilter) {
            return false;
        }
        // Category
        if (categoryFilter != null && product.getCategories() != null) {
            boolean found = false;
            for (Category cat : product.getCategories()) {
                if (categoryFilter.getName() != null
                        && categoryFilter.getName().equals(cat.getName())) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                return false;
            }
        } else if (categoryFilter != null) {
            // product has no categories but filter requires one
            return false;
        }
        return true;
    }

    /**
     * Returns the products currently visible in the grid (i.e. after filtering
     * and sorting). Used to keep the pie chart in sync with the grid.
     *
     * @return the filtered product list
     */
    @SuppressWarnings("unchecked")
    private List<Product> getFilteredProducts() {
        if (grid.getDataProvider() instanceof ListDataProvider) {
            ListDataProvider<Product> dataProvider = (ListDataProvider<Product>) grid
                    .getDataProvider();
            return dataProvider.getItems().stream()
                    .filter(this::matchesAllFilters)
                    .collect(Collectors.toList());
        }
        return currentProducts();
    }

    /**
     * Resets all filter fields and filter state to their defaults and
     * re-applies (effectively removing all filters).
     */
    private void clearAllFilters() {
        nameFilterField.clear();
        priceMinField.clear();
        priceMaxField.clear();
        availabilityComboBox.clear();
        stockMinField.clear();
        categoryComboBox.clear();
        // State fields are reset by the value-change listeners triggered
        // by clear(), but ensure they are reset explicitly for safety
        nameFilter = "";
        priceMinFilter = null;
        priceMaxFilter = null;
        availabilityFilter = null;
        stockMinFilter = null;
        categoryFilter = null;
        applyFilters();
    }

    /**
     * Refreshes the category {@link ComboBox} items from the current data set
     * so that only relevant categories are offered.
     */
    private void refreshCategoryComboBox() {
        if (categoryComboBox == null) {
            return;
        }
        Set<Category> categories = collectCategoriesFromProducts(
                currentProducts());
        categoryComboBox.setItems(categories);
    }

    /**
     * Collects all distinct categories referenced by the given products.
     *
     * @param products
     *            the product list to scan
     * @return the set of categories
     */
    private Set<Category> collectCategoriesFromProducts(
            List<Product> products) {
        Set<Category> categories = new HashSet<>();
        for (Product product : products) {
            if (product.getCategories() != null) {
                categories.addAll(product.getCategories());
            }
        }
        return categories;
    }

    /**
     * Parses a string as a non-negative {@link BigDecimal}. Returns
     * {@code null} for blank or invalid input.
     *
     * @param value
     *            the raw text from the filter field
     * @return the parsed value, or {@code null}
     */
    private static BigDecimal parseBigDecimal(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            BigDecimal parsed = new BigDecimal(value.trim());
            return parsed.signum() >= 0 ? parsed : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Parses a string as a non-negative integer. Returns {@code null} for blank
     * or invalid input.
     *
     * @param value
     *            the raw text from the filter field
     * @return the parsed value, or {@code null}
     */
    private static Integer parsePositiveInteger(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            int parsed = Integer.parseInt(value.trim());
            return parsed >= 0 ? parsed : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Returns the product list for the currently active data set.
     *
     * @return mock products or database products depending on
     *         {@link #currentDataSet}
     */
    private List<Product> currentProducts() {
        if (DataSet.DATABASE.equals(currentDataSet)) {
            return appDataCache.getProducts();
        }
        return mockProducts;
    }

    private static List<Product> sortedProducts() {
        List<Product> products = new ArrayList<>();
        Category cat1 = new Category();
        cat1.setName("Books");
        Category cat2 = new Category();
        cat2.setName("Electronics");
        Product p1 = new Product();
        p1.setProductName("Book A");
        p1.setPrice(new BigDecimal("12.99"));
        p1.setAvailability(Availability.AVAILABLE);
        p1.setStockCount(5);
        p1.setCategories(new HashSet<>(Arrays.asList(cat1)));
        Product p2 = new Product();
        p2.setProductName("Gadget B");
        p2.setPrice(new BigDecimal("99.00"));
        p2.setAvailability(Availability.COMING);
        p2.setStockCount(0);
        p2.setCategories(new HashSet<>(Arrays.asList(cat2)));
        Product p3 = new Product();
        p3.setProductName("Book C");
        p3.setPrice(new BigDecimal("7.50"));
        p3.setAvailability(Availability.DISCONTINUED);
        p3.setStockCount(2);
        p3.setCategories(new HashSet<>(Arrays.asList(cat1, cat2)));
        products.add(p1);
        products.add(p2);
        products.add(p3);
        return products;
    }

    private static String joinCategoryNames(Set<Category> categories) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (Category cat : categories) {
            if (cat != null && cat.getName() != null) {
                if (!first) {
                    sb.append(", ");
                }
                sb.append(cat.getName());
                first = false;
            }
        }
        return sb.toString();
    }

    /**
     * Updates the pie chart to show the relative size (by stock count) of
     * products within each category. If a category has no products in stock, a
     * small sliver is still shown for it.
     */
    private void updatePieChart(Chart pieChart, List<Product> products) {
        Map<String, Integer> categoryStock = new HashMap<>();
        Set<String> allCategories = new HashSet<>();
        for (Product p : products) {
            if (p.getCategories() != null) {
                for (Category cat : p.getCategories()) {
                    allCategories.add(cat.getName());
                    int stock = p.getStockCount() != null ? p.getStockCount()
                            : 0;
                    categoryStock.put(cat.getName(),
                            categoryStock.getOrDefault(cat.getName(), 0)
                                    + stock);
                }
            }
        }
        DataSeries series = new DataSeries();
        series.setName("Stock");
        for (String cat : allCategories) {
            int stock = categoryStock.getOrDefault(cat, 0);
            double value = stock > 0 ? stock : 0.5;
            series.add(new DataSeriesItem(cat, value));
        }
        Configuration conf = pieChart.getConfiguration();
        conf.setTitle("Stock by Category");
        conf.setSeries(series);
        PlotOptionsPie opts = new PlotOptionsPie();
        opts.setAllowPointSelect(true);
        opts.setCursor(Cursor.POINTER);
        conf.setPlotOptions(opts);
        pieChart.drawChart();
    }

    /**
     * Collects available categories for the current dataset. When the current
     * dataset is {@link DataSet#DATABASE}, categories are served from the
     * shared cache to avoid extra database round-trips and ensure consistency
     * with the cached product list. When the current dataset is
     * {@link DataSet#MOCK}, categories are collected from both mock products
     * and the cache.
     *
     * @return all available categories for the current dataset
     */
    private Collection<Category> collectAvailableCategories() {
        if (DataSet.DATABASE.equals(currentDataSet)) {
            // Only offer cached DB categories for the DATABASE dataset
            List<Category> cached = appDataCache.getCategories();
            if (cached != null && !cached.isEmpty()) {
                return cached;
            }
            return new HashSet<>();
        }

        // MOCK dataset: collect from both mock products and the cache
        Set<Category> categories = new HashSet<>();
        for (Product product : mockProducts) {
            if (product.getCategories() != null) {
                categories.addAll(product.getCategories());
            }
        }
        List<Product> cachedProducts = appDataCache.getProducts();
        for (Product product : cachedProducts) {
            if (product.getCategories() != null) {
                categories.addAll(product.getCategories());
            }
        }
        List<Category> cachedCategories = appDataCache.getCategories();
        if (cachedCategories != null) {
            categories.addAll(cachedCategories);
        }
        return categories;
    }

    /**
     * Adds a product to the current dataset's in-memory list, refreshes the
     * grid and pie chart, and persists to the database if the current dataset
     * is {@link DataSet#DATABASE}.
     *
     * @param product
     *            the product to add
     * @param grid
     *            the grid to refresh
     * @param pieChart
     *            the pie chart to refresh
     */
    private void addProductToCurrentDataSet(Product product, Grid<Product> grid,
            Chart pieChart) {
        if (DataSet.DATABASE.equals(currentDataSet)) {
            try {
                // Resolve categories to managed DB entities so that
                // Hibernate does not encounter transient references.
                Set<Category> managed = resolveManagedCategories(
                        product.getCategories());
                product.setCategories(managed);

                Product saved = productDataService.updateProduct(product);
                LOGGER.info("add_product_persisted: productName={}",
                        saved.getProductName());

                // Refresh the shared cache and broadcast to all UIs
                appDataCache.refreshProducts();
            } catch (Exception exception) {
                LOGGER.error("add_product_persist_failed", exception);
                Notification
                        .show("Failed to save product: "
                                + exception.getMessage())
                        .addThemeVariants(NotificationVariant.ERROR);
            }
        } else {
            mockProducts.add(product);
            grid.setItems(mockProducts);
            updatePieChart(pieChart, mockProducts);
            LOGGER.info("add_product_mock: productName={}",
                    product.getProductName());
        }
    }

    /**
     * Resolves the given set of categories to managed database entities. Only
     * categories with a non-null ID that exist in the database are included.
     * This prevents Hibernate from encountering transient (unsaved) category
     * references when persisting a new product.
     *
     * @param selected
     *            the categories selected by the user (may contain transient
     *            objects)
     * @return a set of managed category entities
     */
    private Set<Category> resolveManagedCategories(Set<Category> selected) {
        if (selected == null || selected.isEmpty()) {
            return new HashSet<>();
        }
        Set<Long> ids = new HashSet<>();
        for (Category category : selected) {
            if (category.getId() != null) {
                ids.add(category.getId());
            }
        }
        if (ids.isEmpty()) {
            return new HashSet<>();
        }
        return productDataService.findCategoriesByIds(ids);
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

    /**
     * Updates an existing product in the current dataset, refreshes the grid
     * and pie chart, and persists to the database if the current dataset is
     * {@link DataSet#DATABASE}.
     *
     * @param original
     *            the original product instance that is being edited (used to
     *            locate the entry in the in-memory list)
     * @param product
     *            the product with updated fields (must have a non-null ID for
     *            database updates)
     * @param grid
     *            the grid to refresh
     * @param pieChart
     *            the pie chart to refresh
     */
    private void updateProductInCurrentDataSet(Product original,
            Product product, Grid<Product> grid, Chart pieChart) {
        if (DataSet.DATABASE.equals(currentDataSet)) {
            try {
                Set<Category> managed = resolveManagedCategories(
                        product.getCategories());
                product.setCategories(managed);

                Product saved = productDataService.updateProduct(product);
                LOGGER.info(
                        "edit_product_persisted: productId={}, productName={}",
                        saved.getId(), saved.getProductName());

                // Refresh the shared cache and broadcast to all UIs
                appDataCache.refreshProducts();
            } catch (Exception exception) {
                LOGGER.error("edit_product_persist_failed", exception);
                Notification
                        .show("Failed to update product: "
                                + exception.getMessage())
                        .addThemeVariants(NotificationVariant.ERROR);
            }
        } else {
            // For mock data, find and replace the product in the list.
            // Use the original reference for identity matching since mock
            // products have no ID.
            for (int i = 0; i < mockProducts.size(); i++) {
                if (mockProducts.get(i) == original
                        || (product.getId() != null && product.getId()
                                .equals(mockProducts.get(i).getId()))) {
                    mockProducts.set(i, product);
                    break;
                }
            }
            grid.setItems(mockProducts);
            updatePieChart(pieChart, mockProducts);
            LOGGER.info("edit_product_mock: productName={}",
                    product.getProductName());
        }
    }

    /** {@inheritDoc} */
    @Override
    public void onLoginChange(LoginChangeEvent event) {
        LOGGER.info("login_change: loggedIn={}, username={}",
                event.isLoggedIn(), event.getUsername());
        addProductButton.setVisible(event.isLoggedIn());
        // Re-evaluate edit button: visible only for admins with a selection
        boolean hasSelection = grid.asSingleSelect().getValue() != null;
        boolean admin = event.isLoggedIn()
                && event.getRole() == User.Role.ADMIN;
        editProductButton.setVisible(hasSelection && admin);

        // Check for saved drafts when an admin logs in (DATABASE mode only)
        if (event.isLoggedIn() && event.getRole() == User.Role.ADMIN
                && DataSet.DATABASE.equals(currentDataSet)) {
            checkForDraft(event.getUsername());
        }
    }

    /**
     * Wires the draft auto-save callback onto the given dialog so that unsaved
     * changes are persisted as a draft when the browser closes. Only active for
     * the DATABASE data set and when the current user can be resolved.
     *
     * @param dialog
     *            the dialog to configure
     */
    private void configureDraftSave(AddProductDialog dialog) {
        if (!DataSet.DATABASE.equals(currentDataSet)) {
            return;
        }
        dialog.setDraftSaveCallback(draftProduct -> {
            User user = resolveCurrentUser();
            if (user != null) {
                try {
                    productDataService.saveDraft(user, draftProduct);
                    LOGGER.info("draft_autosaved: userId={}", user.getId());
                } catch (Exception e) {
                    LOGGER.error("draft_autosave_failed: userId={}",
                            user.getId(), e);
                }
            }
        });
    }

    /**
     * Checks whether the given user has a saved draft and, if so, shows a
     * confirmation dialog offering to restore or discard it.
     *
     * @param username
     *            the username to check for drafts
     */
    private void checkForDraft(String username) {
        User user = resolveUser(username);
        if (user == null) {
            return;
        }
        Product draftProduct;
        try {
            draftProduct = productDataService.findDraft(user);
        } catch (Exception e) {
            LOGGER.error("draft_check_failed: userId={}", user.getId(), e);
            return;
        }
        if (draftProduct == null) {
            return;
        }
        LOGGER.info("draft_found: userId={}, productName={}", user.getId(),
                draftProduct.getProductName());
        showDraftRestoreDialog(user, draftProduct);
    }

    /**
     * Shows a confirmation dialog asking the user whether to restore or discard
     * a previously saved draft.
     *
     * @param user
     *            the user who owns the draft
     * @param draftProduct
     *            the draft product data
     */
    private void showDraftRestoreDialog(User user, Product draftProduct) {
        Dialog dialog = new Dialog("Draft Found");
        dialog.setId("draft-restore-dialog");
        dialog.setModal(true);
        dialog.setResizable(false);
        V8Utils.setClosable(dialog, false);
        dialog.setWidth("400px");
        V8Utils.center(dialog);

        VerticalLayout content = new VerticalLayout();
        content.setMargin(true);
        content.add(new Label(
                "You have unsaved product data from a previous session. "
                        + "Would you like to restore it?"));

        Button restoreButton = new Button("Restore", event -> {
            dialog.close();
            LOGGER.info("draft_restore: userId={}", user.getId());
            openDialogFromDraft(user, draftProduct);
        });
        restoreButton.setId("draft-restore-btn");

        Button discardButton = new Button("Discard", event -> {
            dialog.close();
            LOGGER.info("draft_discard: userId={}", user.getId());
            try {
                productDataService.saveDraft(user, null);
            } catch (Exception e) {
                LOGGER.error("draft_discard_failed: userId={}", user.getId(),
                        e);
            }
        });
        discardButton.setId("draft-discard-btn");

        content.add(new HorizontalLayout(restoreButton, discardButton));
        dialog.add(content);
        V8Utils.addWindow(UI.getCurrent(), dialog);
    }

    /**
     * Opens an Add/Edit Product dialog pre-populated with the draft data. If
     * the draft references an existing product (has an ID), the dialog opens in
     * edit mode. The draft is deleted from the database after the dialog opens
     * regardless of the user's subsequent action.
     *
     * @param user
     *            the user who owns the draft
     * @param draftProduct
     *            the draft product data
     */
    private void openDialogFromDraft(User user, Product draftProduct) {
        Collection<Category> availableCategories = collectAvailableCategories();
        boolean isEdit = draftProduct.getId() != null;
        AddProductDialog dialog;
        if (isEdit) {
            dialog = new AddProductDialog(availableCategories, product -> {
                // Find the original in the grid for reference matching
                Product original = findProductInGrid(product.getId());
                if (original != null) {
                    updateProductInCurrentDataSet(original, product, grid,
                            pieChart);
                } else {
                    // Original was deleted — save as new
                    product.setId(null);
                    addProductToCurrentDataSet(product, grid, pieChart);
                }
            }, draftProduct);
        } else {
            dialog = new AddProductDialog(availableCategories, product -> {
                addProductToCurrentDataSet(product, grid, pieChart);
            }, draftProduct);
        }
        configureDraftSave(dialog);
        V8Utils.addWindow(UI.getCurrent(), dialog);

        // Remove the draft from the database now that it's been loaded
        try {
            productDataService.saveDraft(user, null);
        } catch (Exception e) {
            LOGGER.error("draft_delete_after_restore_failed: userId={}",
                    user.getId(), e);
        }
    }

    /**
     * Finds a product in the current grid items by ID.
     *
     * @param productId
     *            the product ID to search for
     * @return the product, or {@code null} if not found
     */
    private Product findProductInGrid(Long productId) {
        if (productId == null) {
            return null;
        }
        for (Product p : currentProducts()) {
            if (productId.equals(p.getId())) {
                return p;
            }
        }
        return null;
    }

    /**
     * Resolves the current user from the UI's authentication context. Returns
     * {@code null} if the user cannot be resolved.
     *
     * @return the current {@link User} entity, or {@code null}
     */
    protected User resolveCurrentUser() {
        String username = getCurrentUsername();
        return resolveUser(username);
    }

    /**
     * Resolves a {@link User} entity by username. Returns {@code null} if the
     * username is null, empty, or not found.
     *
     * @param username
     *            the username to resolve
     * @return the user, or {@code null}
     */
    private User resolveUser(String username) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }
        Optional<User> user = userService.findByUsername(username);
        return user.orElse(null);
    }

    /**
     * Returns the currently authenticated username. Can be overridden in tests.
     *
     * @return the current username, or {@code null} if not available
     */
    protected String getCurrentUsername() {
        if (uiDataCache != null) {
            return uiDataCache.getCurrentUsername();
        }
        return null;
    }

    /**
     * For test only
     * @return
     */
    protected Button getAddProductButton() {
        return addProductButton;
    }

    /**
     * For test only
     * @return
     */
    protected Button getEditProductButton() {
        return editProductButton;
    }
}
