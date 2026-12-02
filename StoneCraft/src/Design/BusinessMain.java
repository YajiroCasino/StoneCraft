package Design;

import DataBaseManagementConnection.DataAccessObject;
import Main.CustomRequest;
import Main.Product;
import Main.OverViewStats;
import Main.Purchase;
import Main.Main;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

import static Main.Main.products;

public class BusinessMain extends MainDesign {

    public OverViewStats ov;

    private static final String[] STATUSES = {
            "Pending", "Accepted", "In Progress", "Completed", "Declined"
    };

    private static final String[] CATEGORIES = {
            "Home Decor", "Garden", "Kitchen", "Sculptures"
    };

    public JTextField searchField;
    public JButton profileButton;
    public JButton logoutButton;

    public JButton addButton;

    public JTextField nameField, priceField, stockField, dateField;
    public JComboBox<String> categoryBox;

    public JMenuItem accountItem, logoutItem;

    public int choice;

    public ArrayList<CustomRequest> customRequests;

    private JPanel overviewPage;
    private JPanel productsPage;
    private JPanel requestsPage;
    private JPanel ordersPage;
    private JPanel profilePage;

    private final Map<String, JButton> menuButtons = new LinkedHashMap<>();

    private String currentPage = "Overview";


    private JPanel statsPanel;
    private JPanel recentPanel;


    private DefaultTableModel productTableModel;
    private JTable productTable;

    private DefaultTableModel orderTableModel;

    private final ArrayList<Product> visibleProducts = new ArrayList<>();


    public JComboBox<String> statusFilterBox;

    private JPanel profileCardsPanel;
    private JPanel profileDetailsPanel;

    public String profileName;
    public String profilePhone;
    public String profileEmail;

    public JDialog dialog;
    public JTextField editNameField;
    public JTextField editPhoneField;

    public JButton saveButton = new JButton("Save Changes");

    public BusinessMain() {

        setTitle("StoneCraft - Business Management System");

        products = new ArrayList<>();
        customRequests = new ArrayList<>();

        Main.loadProducts();
        createHeader();
        createSidebar();
        createPages();

        dashboardPanel = new JPanel(new BorderLayout());
        dashboardPanel.setBackground(backgroundColor);

        JPanel bodyPanel = new JPanel(new BorderLayout());
        bodyPanel.setBackground(backgroundColor);

        bodyPanel.add(sidebarPanel, BorderLayout.WEST);
        bodyPanel.add(pagesPanel, BorderLayout.CENTER);

        dashboardPanel.add(headerPanel, BorderLayout.NORTH);
        dashboardPanel.add(bodyPanel, BorderLayout.CENTER);

        setContentPane(dashboardPanel);

        showPage("Overview");

        setVisible(true);
    }


    public void createSidebar() {

        sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setPreferredSize(new Dimension(215, 0));
        sidebarPanel.setBackground(darkColor);
        sidebarPanel.setBorder(BorderFactory.createEmptyBorder(25, 12, 20, 12));

        addSidebarTitle("WORKSPACE");
        addMenuButton("Dashboard", "Overview");

        addSidebarTitle("MANAGEMENT");
        addMenuButton("My Products", "Products");
        addMenuButton("Custom Requests", "Requests");
        addMenuButton("Customer Order", "Orders");

        sidebarPanel.add(Box.createVerticalGlue());

        addSidebarTitle("ACCOUNT");

        profileButton = new JButton("Profile");
        styleSidebarButton(profileButton);
        profileButton.addActionListener(e -> showProfileAccount());

        sidebarPanel.add(profileButton);

        logoutButton = new JButton("Log Out");
        styleSidebarLogoutButton(logoutButton);
        logoutButton.addActionListener(e -> logout());

        sidebarPanel.add(Box.createVerticalStrut(8));
        sidebarPanel.add(logoutButton);
    }


    public void addMenuButton(String buttonText, String pageName) {

        JButton menuButton = new JButton(buttonText);

        menuButton.setFont(mainFont);
        menuButton.setForeground(Color.WHITE);
        menuButton.setBackground(darkColor);
        menuButton.setHorizontalAlignment(SwingConstants.LEFT);
        menuButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        menuButton.setPreferredSize(new Dimension(190, 42));
        menuButton.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 5));
        menuButton.setFocusPainted(false);
        menuButton.setOpaque(true);
        menuButton.setBorderPainted(false);
        menuButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        menuButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        menuButton.addActionListener(e -> showPage(pageName));

        menuButtons.put(pageName, menuButton);
        sidebarPanel.add(menuButton);
    }

    public void updateSidebarSelection() {

        for (Map.Entry<String, JButton> entry : menuButtons.entrySet()) {

            boolean selected = entry.getKey().equals(currentPage);
            JButton menuButton = entry.getValue();

            menuButton.setBackground(selected ? copperColor : darkColor);
            menuButton.setForeground(Color.WHITE);
        }
    }

    // =========================================
    // PAGES
    // =========================================

    private void createPages() {

        cardLayout = new CardLayout();

        pagesPanel = new JPanel(cardLayout);
        pagesPanel.setBackground(backgroundColor);

        createOverviewPage();
        createProductsPage();
        createRequestsPage();
        createOrdersPage();
        createProfilePage();

        pagesPanel.add(overviewPage, "Overview");
        pagesPanel.add(productsPage, "Products");
        pagesPanel.add(requestsPage, "Requests");
        pagesPanel.add(ordersPage, "Orders");
        pagesPanel.add(profilePage, "Profile");
    }

    public void showPage(String pageName) {

        currentPage = pageName;

        switch (pageName) {

            case "Overview":
                refreshOverview();
                break;

            case "Products":
                refreshProducts();
                break;

            case "Requests":
                refreshRequests();   // naglo-load na ng requests mula sa database
                break;

            case "Orders":
                refreshOrders();
                break;

            case "Profile":
                refreshProfile();
                break;

            default:
                return;
        }

        cardLayout.show(pagesPanel, pageName);
        updateSidebarSelection();
    }

    // =========================================
    // LOAD CUSTOM REQUESTS (FIX)
    // =========================================

    /**
     * Kinukuha ang lahat ng custom requests direkta sa database at
     * inilalagay sa sariling list ng BusinessMain. Dati, walang
     * nagpapasok ng data sa customRequests kaya laging walang laman.
     */
    private void loadCustomRequests() {

        customRequests.clear();

        List<CustomRequest> fromDatabase = DataAccessObject.getAllCustomProduct();

        if (fromDatabase != null) {
            customRequests.addAll(fromDatabase);
        }
    }

    /** Ligtas na pangalan ng customer (hindi mag-e-error kahit null ang customer). */
    private String customerDisplayName(CustomRequest request) {

        if (request.getCustomer() != null && request.getCustomer().getName() != null) {
            return request.getCustomer().getName();
        }

        return "Unknown";
    }


    // =========================================
    // OVERVIEW PAGE
    // =========================================

    private void createOverviewPage() {

        overviewPage = new JPanel(new BorderLayout(15, 20));
        overviewPage.setBackground(backgroundColor);
        overviewPage.setBorder(BorderFactory.createEmptyBorder(25, 25, 20, 25));

        JPanel topPanel = new JPanel(new BorderLayout(0, 20));
        topPanel.setBackground(backgroundColor);

        statsPanel = new JPanel(new GridLayout(1, 4, 15, 15));
        statsPanel.setBackground(backgroundColor);
        statsPanel.setPreferredSize(new Dimension(0, 110));

        topPanel.add(
                createPageTitle("Business Dashboard", "A quick look at your StoneCraft shop."),
                BorderLayout.NORTH
        );

        topPanel.add(statsPanel, BorderLayout.CENTER);

        recentPanel = new JPanel(new GridLayout(1, 1, 15, 0));
        recentPanel.setBackground(backgroundColor);

        overviewPage.add(topPanel, BorderLayout.NORTH);
        overviewPage.add(recentPanel, BorderLayout.CENTER);
    }

    public void refreshOverview() {

        Main.loadCustomRequest();     // para tama ang bilang sa stats (kung ginagamit ng Main)
        loadCustomRequests();         // para sa Recent Custom Requests

        this.ov = Main.computeStats();
        statsPanel.removeAll();

        statsPanel.add(createStatCard("Total Products", String.valueOf(ov.getTotalProduct())));
        statsPanel.add(createStatCard("Low Stock", String.valueOf(ov.getTotalStock())));
        statsPanel.add(createStatCard("Pending Requests", String.valueOf(ov.getTotalPending())));
        statsPanel.add(createStatCard("In Progress", String.valueOf(ov.getTotalInProgress())));

        recentPanel.removeAll();
        recentPanel.add(createRecentRequestsPanel());

        statsPanel.revalidate();
        recentPanel.revalidate();

        statsPanel.repaint();
        recentPanel.repaint();
    }

    private JPanel createStatCard(String title, String value) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(borderColor),
                        BorderFactory.createEmptyBorder(15, 18, 15, 18)
                )
        );

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(mainFont);
        titleLabel.setForeground(labelColor);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 28));
        valueLabel.setForeground(copperColor);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(valueLabel);

        return card;
    }

    private JPanel createRecentRequestsPanel() {

        JPanel panel = createWhiteCard();
        panel.setLayout(new BorderLayout(0, 15));

        JLabel titleLabel = new JLabel("Recent Custom Requests");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(mainTextColor);

        panel.add(titleLabel, BorderLayout.NORTH);

        if (customRequests.isEmpty()) {

            JLabel emptyLabel = new JLabel("No requests available.");
            emptyLabel.setFont(mainFont);
            emptyLabel.setForeground(labelColor);

            panel.add(emptyLabel, BorderLayout.CENTER);
            return panel;
        }

        DefaultTableModel recentModel = new DefaultTableModel(
                new String[]{"Customer", "Sculpture Name", "Preferred Size", "Status"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // Pinakabago muna, hanggang 10 lang
        int count = 0;

        for (int i = customRequests.size() - 1; i >= 0 && count < 10; i--) {

            CustomRequest request = customRequests.get(i);

            recentModel.addRow(new Object[]{
                    customerDisplayName(request),
                    request.getProductName(),
                    request.getProductSize(),
                    request.getStatus()
            });

            count++;
        }

        JTable recentTable = new JTable(recentModel);
        styleTable(recentTable);
        centerTableContent(recentTable);
        recentTable.setFillsViewportHeight(true);
        recentTable.getTableHeader().setResizingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(recentTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(borderColor));
        scrollPane.getViewport().setBackground(Color.WHITE);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // =========================================
    // MY PRODUCTS PAGE
    // =========================================

    private void createProductsPage() {

        productsPage = new JPanel(new BorderLayout(15, 15));
        productsPage.setBackground(backgroundColor);
        productsPage.setBorder(BorderFactory.createEmptyBorder(25, 25, 20, 25));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(backgroundColor);

        topPanel.add(
                createPageTitle("My Products", "Add, edit, and manage the products you sell."),
                BorderLayout.WEST
        );

        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        searchPanel.setOpaque(false);
        searchPanel.setPreferredSize(new Dimension(330, 38));

        searchField = createFormField();
        searchField.setToolTipText("Search products");

        JButton searchButton = new JButton("Search");

        styleButton(searchButton, copperColor, Color.WHITE);

        searchButton.addActionListener(e -> searchProducts());
        searchField.addActionListener(e -> searchProducts());

        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        JPanel searchHolder = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        searchHolder.setBackground(backgroundColor);
        searchHolder.add(searchPanel);

        topPanel.add(searchHolder, BorderLayout.CENTER);

        addButton = new JButton("Add Product");
        styleButton(addButton, copperColor, Color.WHITE);

        // ADD PRODUCT BUTTON ACTION
        addButton.addActionListener(e -> addProduct());

        JPanel addButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 10));
        addButtonPanel.setBackground(backgroundColor);
        addButtonPanel.add(addButton);

        topPanel.add(addButtonPanel, BorderLayout.EAST);

        productTableModel = new DefaultTableModel(
                new String[]{"Product Name", "Category", "Price", "Stock", "Stock Status"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productTable = new JTable(productTableModel);
        styleTable(productTable);
        centerTableContent(productTable);   // CENTER ANG LAMAN NG TABLE

        productTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader productHeader = productTable.getTableHeader();
        productHeader.setReorderingAllowed(false);
        productHeader.setResizingAllowed(false);

        productTable.setFillsViewportHeight(true);

        TableColumnModel productColumns = productTable.getColumnModel();
        productColumns.getColumn(0).setPreferredWidth(260);
        productColumns.getColumn(1).setPreferredWidth(180);
        productColumns.getColumn(2).setPreferredWidth(130);
        productColumns.getColumn(3).setPreferredWidth(100);
        productColumns.getColumn(4).setPreferredWidth(150);

        JScrollPane tableScrollPane = new JScrollPane(productTable);
        tableScrollPane.setBorder(BorderFactory.createLineBorder(borderColor));
        tableScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        tableScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        tableScrollPane.getViewport().setBackground(Color.WHITE);

        JPanel tableCard = createWhiteCard();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(tableScrollPane, BorderLayout.CENTER);

        JButton editButton = new JButton("Edit Selected");
        JButton deleteButton = new JButton("Delete Selected");

        styleButton(editButton, darkColor, Color.WHITE);
        styleButton(deleteButton, deleteColor, Color.WHITE);

        editButton.addActionListener(e -> editProduct());
        deleteButton.addActionListener(e -> deleteProduct());

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionPanel.setBackground(backgroundColor);
        actionPanel.add(editButton);
        actionPanel.add(deleteButton);

        productsPage.add(topPanel, BorderLayout.NORTH);
        productsPage.add(tableCard, BorderLayout.CENTER);
        productsPage.add(actionPanel, BorderLayout.SOUTH);
    }

    private void refreshProducts() {

        if (productTableModel == null) {
            return;
        }

        String keyword = "";

        if (searchField != null) {
            keyword = searchField.getText().trim();
        }

        List<Product> found = Main.searchProduct(keyword);

        productTableModel.setRowCount(0);
        visibleProducts.clear();
        visibleProducts.addAll(found);

        for (Product product : found) {

            String stockStatus =
                    product.getProductQuantity() <= 3 ? "Low Stock" : "Available";

            productTableModel.addRow(new Object[]{
                    product.getProductName(),
                    product.getProductCategory(),
                    "\u20B1" + String.format("%.2f", product.getProductPrice()),
                    product.getProductQuantity(),
                    stockStatus
            });
        }

        productTable.clearSelection();
    }

    private void searchProducts() {
        showPage("Products");
    }

    private Product getSelectedProduct() {

        int selectedRow = productTable.getSelectedRow();

        if (selectedRow < 0) {
            return null;
        }

        int modelRow = productTable.convertRowIndexToModel(selectedRow);

        if (modelRow < 0 || modelRow >= visibleProducts.size()) {
            return null;
        }

        return visibleProducts.get(modelRow);
    }

    public void addProduct() {

        // Ang dialog ay sarado na pagbalik nito (valid na input o cancel)
        Product newProduct = showProductDialog(null);

        if (newProduct != null) {

            int newId = DataAccessObject.insertProduct(newProduct);

            if (newId <= 0) {
                showDatabaseError("Failed to save the product to the database.");
                return;
            }

            newProduct.setProductId(newId);
            products.add(newProduct);

            searchField.setText("");

            refreshProducts();
            refreshOverview();

            int row = visibleProducts.indexOf(newProduct);

            if (row >= 0) {
                productTable.setRowSelectionInterval(row, row);
                productTable.scrollRectToVisible(productTable.getCellRect(row, 0, true));
            }
        }
    }

    private void editProduct() {

        Product selectedProduct = getSelectedProduct();

        if (selectedProduct == null) {
            showWarning("Please select a product to edit.");
            return;
        }

        Product editedProduct = showProductDialog(selectedProduct);

        if (editedProduct != null) {

            selectedProduct.setProductName(editedProduct.getProductName());
            selectedProduct.setProductCategory(editedProduct.getProductCategory());
            selectedProduct.setProductPrice(editedProduct.getProductPrice());
            selectedProduct.setProductQuantity(editedProduct.getProductQuantity());

            int updated = DataAccessObject.editProduct(selectedProduct);

            if (updated <= 0) {
                showDatabaseError("Failed to update the product in the database.");
                Main.loadProducts();
            }

            refreshProducts();
            refreshOverview();
        }
    }

    private void deleteProduct() {

        Product selectedProduct = getSelectedProduct();

        if (selectedProduct == null) {
            showWarning("Please select a product to delete.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete \""
                        + selectedProduct.getProductName() + "\"?",
                "Delete Product",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {

            int result = DataAccessObject.deleteProduct(selectedProduct.getProductId());

            if (result == -2) {
                showDatabaseError("This product can't be deleted because customers "
                        + "have already ordered it.");
                return;
            }

            if (result <= 0) {
                showDatabaseError("Failed to delete the product from the database.");
                return;
            }

            int deletedId = selectedProduct.getProductId();
            products.removeIf(p -> p.getProductId() == deletedId);

            refreshProducts();
            refreshOverview();
        }
    }

    private Product showProductDialog(Product existingProduct) {

        nameField = createFormField();
        priceField = createFormField();
        stockField = createFormField();

        categoryBox = new JComboBox<>(CATEGORIES);
        styleComboBox(categoryBox);

        if (existingProduct != null) {
            nameField.setText(existingProduct.getProductName());
            categoryBox.setSelectedItem(existingProduct.getProductCategory());
            priceField.setText(String.valueOf(existingProduct.getProductPrice()));
            stockField.setText(String.valueOf(existingProduct.getProductQuantity()));
        }

        final Product[] result = {null};

        JDialog productDialog = new JDialog(
                this,
                existingProduct == null ? "Add Product" : "Edit Product",
                true
        );
        productDialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        productDialog.setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 12));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 15, 25));

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);
        formPanel.setPreferredSize(new Dimension(340, 300));

        addFormRow(formPanel, "Product Name", nameField);
        addFormRow(formPanel, "Category", categoryBox);
        addFormRow(formPanel, "Price (\u20B1)", priceField);
        addFormRow(formPanel, "Stock", stockField);

        // Error message sa loob ng form
        JLabel errorLabel = new JLabel(" ");
        errorLabel.setFont(mainFont);
        errorLabel.setForeground(deleteColor);

        JPanel bottomPanel = new JPanel(new BorderLayout(0, 8));
        bottomPanel.setBackground(Color.WHITE);

        JButton cancelButton = new JButton("Cancel");
        JButton confirmButton = new JButton("Confirm");

        styleButton(cancelButton, new Color(235, 233, 229), mainTextColor);
        styleButton(confirmButton, copperColor, Color.WHITE);

        cancelButton.setPreferredSize(new Dimension(100, 38));
        confirmButton.setPreferredSize(new Dimension(110, 38));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(cancelButton);
        buttonPanel.add(confirmButton);

        bottomPanel.add(errorLabel, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        confirmButton.addActionListener(e -> {

            String name = nameField.getText().trim();

            if (name.isEmpty()) {
                errorLabel.setText("Please enter a product name.");
                return;
            }

            double price;
            int stock;

            try {
                price = Double.parseDouble(priceField.getText().trim());
                stock = Integer.parseInt(stockField.getText().trim());
            } catch (NumberFormatException ex) {
                errorLabel.setText("Price and stock must be valid numbers.");
                return;
            }

            if (price <= 0 || stock < 0) {
                errorLabel.setText("Price must be above 0 and stock cannot be negative.");
                return;
            }

            result[0] = new Product(
                    name,
                    (String) categoryBox.getSelectedItem(),
                    price,
                    stock
            );

            // AGAD NA MAWAWALA ANG FORM
            productDialog.dispose();
        });

        cancelButton.addActionListener(e -> productDialog.dispose());

        productDialog.setContentPane(mainPanel);
        productDialog.getRootPane().setDefaultButton(confirmButton);
        productDialog.pack();
        productDialog.setLocationRelativeTo(this);
        productDialog.setVisible(true);   // naghihintay dito hanggang ma-dispose

        return result[0];
    }

    // =========================================
    // CUSTOM REQUESTS PAGE (TABLE)
    // =========================================

    private DefaultTableModel requestTableModel;
    private JTable requestTable;
    private JComboBox<String> requestStatusBox;
    private final ArrayList<CustomRequest> visibleRequests = new ArrayList<>();

    private void createRequestsPage() {

        requestsPage = new JPanel(new BorderLayout(15, 15));
        requestsPage.setBackground(backgroundColor);
        requestsPage.setBorder(BorderFactory.createEmptyBorder(25, 25, 20, 25));

        JPanel topPanel = new JPanel(new BorderLayout(10, 15));
        topPanel.setBackground(backgroundColor);

        topPanel.add(
                createPageTitle("Custom Requests", "Review and update customer sculpture requests."),
                BorderLayout.NORTH
        );

        // FILTER

        JPanel filterPanel = new JPanel(new BorderLayout());
        filterPanel.setBackground(backgroundColor);

        JLabel filterLabel = new JLabel("Customer Requests");
        filterLabel.setFont(boldFont);
        filterLabel.setForeground(mainTextColor);

        String[] filterOptions = new String[STATUSES.length + 1];
        filterOptions[0] = "All Statuses";
        System.arraycopy(STATUSES, 0, filterOptions, 1, STATUSES.length);

        statusFilterBox = new JComboBox<>(filterOptions);
        styleComboBox(statusFilterBox);
        statusFilterBox.addActionListener(e -> renderRequests());

        filterPanel.add(filterLabel, BorderLayout.WEST);
        filterPanel.add(statusFilterBox, BorderLayout.EAST);

        topPanel.add(filterPanel, BorderLayout.SOUTH);

        // TABLE

        requestTableModel = new DefaultTableModel(
                new String[]{"Customer", "Sculpture Name", "Preferred Size", "Design", "Status"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        requestTable = new JTable(requestTableModel);
        styleTable(requestTable);
        centerTableContent(requestTable);
        requestTable.setFillsViewportHeight(true);
        requestTable.getTableHeader().setResizingAllowed(false);

        // Pag may pinili na row, ipakita ang status niya sa dropdown sa baba
        requestTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                CustomRequest selected = getSelectedRequest();
                if (selected != null && selected.getStatus() != null) {
                    requestStatusBox.setSelectedItem(selected.getStatus());
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(requestTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(borderColor));
        scrollPane.getViewport().setBackground(Color.WHITE);

        JPanel tableCard = createWhiteCard();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(scrollPane, BorderLayout.CENTER);

        // ACTIONS (para sa napiling row)

        JLabel statusLabel = new JLabel("Change status of selected request:");
        statusLabel.setFont(mainFont);
        statusLabel.setForeground(labelColor);

        requestStatusBox = new JComboBox<>(STATUSES);
        styleComboBox(requestStatusBox);
        requestStatusBox.setPreferredSize(new Dimension(150, 36));

        JButton updateButton = new JButton("Update Status");

        styleButton(updateButton, copperColor, Color.WHITE);


        updateButton.addActionListener(e -> updateSelectedRequestStatus());

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionPanel.setBackground(backgroundColor);
        actionPanel.add(statusLabel);
        actionPanel.add(requestStatusBox);
        actionPanel.add(updateButton);

        requestsPage.add(topPanel, BorderLayout.NORTH);
        requestsPage.add(tableCard, BorderLayout.CENTER);
        requestsPage.add(actionPanel, BorderLayout.SOUTH);
    }

    /** Kumukuha ng bagong data sa database, tapos ipapakita sa table. */
    public void refreshRequests() {

        Main.loadCustomRequest();   // iniwan para sa Main.computeStats()
        loadCustomRequests();

        renderRequests();
    }

    /** Pinupuno ang table gamit ang customRequests (may filter). */
    private void renderRequests() {

        if (requestTableModel == null || statusFilterBox == null) {
            return;
        }

        String filter = (String) statusFilterBox.getSelectedItem();

        requestTableModel.setRowCount(0);
        visibleRequests.clear();

        for (CustomRequest request : customRequests) {

            if ("All Statuses".equals(filter)
                    || (filter != null && filter.equals(request.getStatus()))) {

                visibleRequests.add(request);

                requestTableModel.addRow(new Object[]{
                        customerDisplayName(request),
                        request.getProductName(),
                        request.getProductSize(),
                        request.getProductPreferredDesign(),
                        request.getStatus()
                });
            }
        }

        requestTable.clearSelection();
    }

    private CustomRequest getSelectedRequest() {

        int selectedRow = requestTable.getSelectedRow();

        if (selectedRow < 0) {
            return null;
        }

        int modelRow = requestTable.convertRowIndexToModel(selectedRow);

        if (modelRow < 0 || modelRow >= visibleRequests.size()) {
            return null;
        }

        return visibleRequests.get(modelRow);
    }

    private void updateSelectedRequestStatus() {

        CustomRequest selected = getSelectedRequest();

        if (selected == null) {
            showWarning("Please select a request to update.");
            return;
        }

        String newStatus = (String) requestStatusBox.getSelectedItem();

        selected.setStatus(newStatus);
        DataAccessObject.updateRequestStatus(selected, newStatus);

        refreshRequests();
        refreshOverview();
    }

    private void showRequestDetails(CustomRequest request) {

        String details =
                "Customer: " + customerDisplayName(request)
                        + "\n\nSculpture Name: " + request.getProductName()
                        + "\n\nDescription: " + request.getProductDescription()
                        + "\n\nPreferred Size: " + request.getProductSize()
                        + "\n\nDesign: " + request.getProductPreferredDesign()
                        + "\n\nStatus: " + request.getStatus();

        JOptionPane.showMessageDialog(
                this,
                details,
                "Custom Request Details",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // =========================================
    // CUSTOMER ORDERS PAGE
    // =========================================

    private void createOrdersPage() {

        ordersPage = new JPanel(new BorderLayout(15, 15));
        ordersPage.setBackground(backgroundColor);
        ordersPage.setBorder(BorderFactory.createEmptyBorder(25, 25, 20, 25));

        ordersPage.add(
                createPageTitle("Customer Orders", "Products ordered by your customers."),
                BorderLayout.NORTH
        );

        orderTableModel = new DefaultTableModel(
                new String[]{"Customer Name", "Product Name", "Quantity", "Price"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable orderTable = new JTable(orderTableModel);
        styleTable(orderTable);
        centerTableContent(orderTable);   // CENTER ANG LAMAN NG TABLE
        orderTable.setFillsViewportHeight(true);
        orderTable.setAutoCreateRowSorter(true);
        orderTable.getTableHeader().setResizingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(orderTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(borderColor));
        scrollPane.getViewport().setBackground(Color.WHITE);

        JPanel tableCard = createWhiteCard();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(scrollPane, BorderLayout.CENTER);

        ordersPage.add(tableCard, BorderLayout.CENTER);
    }

    private void refreshOrders() {

        if (orderTableModel == null) {
            return;
        }

        orderTableModel.setRowCount(0);

        for (Purchase order : DataAccessObject.getAllPurchase()) {

            String customerName = order.getCustomerName().getName() != null
                    ? order.getCustomerName().getName(): "Unknown";

            String productName = order.getProduct() != null
                    ? order.getProduct().getProductName() : "Deleted product";

            orderTableModel.addRow(new Object[]{
                    customerName,
                    productName,
                    order.getQuantity(),
                    "\u20B1" + String.format("%.2f", order.getPrice() * order.getQuantity())
            });
        }
    }

    // =========================================
    // PROFILE PAGE
    // =========================================

    private void createProfilePage() {

        profilePage = new JPanel(new BorderLayout(20, 20));
        profilePage.setBackground(backgroundColor);
        profilePage.setBorder(BorderFactory.createEmptyBorder(30, 35, 25, 35));

        JPanel topPanel = new JPanel(new BorderLayout(0, 20));
        topPanel.setOpaque(false);

        topPanel.add(
                createPageTitle(
                        "My Profile",
                        "Manage your personal and StoneCraft business information."
                ),
                BorderLayout.NORTH
        );

        profileCardsPanel = new JPanel(new GridLayout(1, 3, 15, 15));
        profileCardsPanel.setOpaque(false);
        profileCardsPanel.setPreferredSize(new Dimension(0, 105));

        topPanel.add(profileCardsPanel, BorderLayout.CENTER);

        profileDetailsPanel = new JPanel(new GridLayout(1, 1));
        profileDetailsPanel.setOpaque(false);

        profilePage.add(topPanel, BorderLayout.NORTH);
        profilePage.add(profileDetailsPanel, BorderLayout.CENTER);
    }

    public void refreshProfile() {

        profileCardsPanel.removeAll();

        profileCardsPanel.add(createProfileCard("FULL NAME", profileName));
        profileCardsPanel.add(createProfileCard("PHONE NUMBER", profilePhone));
        profileCardsPanel.add(createProfileCard("EMAIL ADDRESS", profileEmail));

        profileDetailsPanel.removeAll();
        profileDetailsPanel.add(createProfileDetailsPanel());

        profileCardsPanel.revalidate();
        profileDetailsPanel.revalidate();

        profileCardsPanel.repaint();
        profileDetailsPanel.repaint();
    }

    private JPanel createProfileCard(String title, String value) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(borderColor),
                        BorderFactory.createEmptyBorder(18, 20, 18, 20)
                )
        );

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 11));
        titleLabel.setForeground(labelColor);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 17));
        valueLabel.setForeground(mainTextColor);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(valueLabel);

        return card;
    }

    private JPanel createProfileDetailsPanel() {

        JPanel mainPanel = new JPanel(new BorderLayout(20, 0));
        mainPanel.setOpaque(false);

        // LEFT SIDE - ACCOUNT OVERVIEW

        JPanel accountPanel = createWhiteCard();
        accountPanel.setLayout(new BoxLayout(accountPanel, BoxLayout.Y_AXIS));
        accountPanel.setPreferredSize(new Dimension(280, 0));

        JLabel accountHeading = new JLabel("ACCOUNT OVERVIEW");
        accountHeading.setFont(new Font("Arial", Font.BOLD, 11));
        accountHeading.setForeground(labelColor);
        accountHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel accountName = new JLabel(profileName);
        accountName.setFont(new Font("Arial", Font.BOLD, 21));
        accountName.setForeground(mainTextColor);
        accountName.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel accountType = new JLabel("Business Account");
        accountType.setFont(mainFont);
        accountType.setForeground(copperColor);
        accountType.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel shopBox = new JPanel();
        shopBox.setLayout(new BoxLayout(shopBox, BoxLayout.Y_AXIS));
        shopBox.setBackground(fieldColor);
        shopBox.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        shopBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        shopBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        JLabel shopLabel = new JLabel("SHOP NAME");
        shopLabel.setFont(new Font("Arial", Font.BOLD, 10));
        shopLabel.setForeground(labelColor);

        JLabel shopName = new JLabel("StoneCraft");
        shopName.setFont(new Font("Arial", Font.BOLD, 17));
        shopName.setForeground(mainTextColor);

        shopBox.add(shopLabel);
        shopBox.add(Box.createVerticalStrut(8));
        shopBox.add(shopName);

        JLabel productCount = new JLabel("Products Listed");
        productCount.setFont(mainFont);
        productCount.setForeground(labelColor);
        productCount.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel productValue = new JLabel(String.valueOf(products.size()));
        productValue.setFont(new Font("Arial", Font.BOLD, 25));
        productValue.setForeground(copperColor);
        productValue.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel requestCount = new JLabel("Custom Requests");
        requestCount.setFont(mainFont);
        requestCount.setForeground(labelColor);
        requestCount.setAlignmentX(Component.LEFT_ALIGNMENT);

        loadCustomRequests();   // para tama ang bilang sa profile

        JLabel requestValue = new JLabel(String.valueOf(customRequests.size()));
        requestValue.setFont(new Font("Arial", Font.BOLD, 25));
        requestValue.setForeground(copperColor);
        requestValue.setAlignmentX(Component.LEFT_ALIGNMENT);

        accountPanel.add(accountHeading);
        accountPanel.add(Box.createVerticalStrut(22));
        accountPanel.add(accountName);
        accountPanel.add(Box.createVerticalStrut(6));
        accountPanel.add(accountType);
        accountPanel.add(Box.createVerticalStrut(25));
        accountPanel.add(shopBox);
        accountPanel.add(Box.createVerticalStrut(25));
        accountPanel.add(productCount);
        accountPanel.add(Box.createVerticalStrut(4));
        accountPanel.add(productValue);
        accountPanel.add(Box.createVerticalStrut(15));
        accountPanel.add(requestCount);
        accountPanel.add(Box.createVerticalStrut(4));
        accountPanel.add(requestValue);
        accountPanel.add(Box.createVerticalGlue());

        // RIGHT SIDE - PERSONAL INFORMATION

        JPanel informationPanel = createWhiteCard();
        informationPanel.setLayout(new BoxLayout(informationPanel, BoxLayout.Y_AXIS));

        JLabel informationTitle = new JLabel("Personal Information");
        informationTitle.setFont(new Font("Arial", Font.BOLD, 18));
        informationTitle.setForeground(mainTextColor);
        informationTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel informationDescription = new JLabel(
                "Your registered contact and account details."
        );
        informationDescription.setFont(mainFont);
        informationDescription.setForeground(labelColor);
        informationDescription.setAlignmentX(Component.LEFT_ALIGNMENT);

        informationPanel.add(informationTitle);
        informationPanel.add(Box.createVerticalStrut(5));
        informationPanel.add(informationDescription);
        informationPanel.add(Box.createVerticalStrut(20));

        informationPanel.add(createProfileRow("Full Name", profileName));
        informationPanel.add(createProfileRow("Phone Number", profilePhone));
        informationPanel.add(createProfileRow("Email Address", profileEmail));
        informationPanel.add(createProfileRow("Account Type", "Business Account"));

        informationPanel.add(Box.createVerticalStrut(25));

        JButton editProfileButton = new JButton("Edit Profile");
        styleButton(editProfileButton, copperColor, Color.WHITE);

        editProfileButton.setPreferredSize(new Dimension(130, 40));
        editProfileButton.setMaximumSize(new Dimension(150, 40));
        editProfileButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        editProfileButton.addActionListener(e -> editProfile());

        informationPanel.add(editProfileButton);
        informationPanel.add(Box.createVerticalGlue());

        mainPanel.add(accountPanel, BorderLayout.WEST);
        mainPanel.add(informationPanel, BorderLayout.CENTER);

        return mainPanel;
    }

    // =========================================
    // EDIT PROFILE - WITHOUT EMAIL FIELD
    // =========================================

    private void editProfile() {

        dialog = new JDialog(this, "Edit Profile", true);

        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setSize(500, 370);
        dialog.setMinimumSize(new Dimension(500, 370));
        dialog.setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 20, 30));

        // HEADER

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Edit Profile");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 23));
        titleLabel.setForeground(mainTextColor);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel descriptionLabel = new JLabel(
                "Update your personal and contact information."
        );
        descriptionLabel.setFont(mainFont);
        descriptionLabel.setForeground(labelColor);
        descriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(6));
        headerPanel.add(descriptionLabel);

        // FORM FIELDS

        editNameField = createFormField();
        editPhoneField = createFormField();

        editNameField.setText("Not set".equals(profileName) ? "" : profileName);
        editPhoneField.setText("Not set".equals(profilePhone) ? "" : profilePhone);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 5, 0);

        JLabel nameLabel = createFormLabel("Full Name");
        JLabel phoneLabel = createFormLabel("Phone Number");

        editNameField.setPreferredSize(new Dimension(420, 40));
        editPhoneField.setPreferredSize(new Dimension(420, 40));

        gbc.gridy = 0;
        formPanel.add(nameLabel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 15, 0);
        formPanel.add(editNameField, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 5, 0);
        formPanel.add(phoneLabel, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 0, 0);
        formPanel.add(editPhoneField, gbc);

        // FOOTER BUTTONS

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(Color.WHITE);

        JButton cancelButton = new JButton("Cancel");

        styleButton(cancelButton, new Color(235, 233, 229), mainTextColor);
        styleButton(saveButton, copperColor, Color.WHITE);

        cancelButton.setPreferredSize(new Dimension(105, 40));
        saveButton.setPreferredSize(new Dimension(135, 40));

        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);

        // ADD COMPONENTS

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setContentPane(mainPanel);

        // CANCEL BUTTON

        cancelButton.addActionListener(e -> dialog.dispose());

        dialog.getRootPane().setDefaultButton(saveButton);

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private JPanel createProfileRow(String labelText, String valueText) {

        JPanel row = new JPanel(new BorderLayout(15, 0));
        row.setBackground(Color.WHITE);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        row.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(1, 0, 0, 0, borderColor),
                        BorderFactory.createEmptyBorder(13, 0, 13, 0)
                )
        );

        JLabel label = new JLabel(labelText);
        label.setFont(mainFont);
        label.setForeground(labelColor);
        label.setPreferredSize(new Dimension(160, 20));

        JLabel value = new JLabel(valueText);
        value.setFont(boldFont);
        value.setForeground(mainTextColor);

        row.add(label, BorderLayout.WEST);
        row.add(value, BorderLayout.CENTER);

        return row;
    }

    // =========================================
    // PROFILE MENU
    // =========================================

    public void showProfile() {
        showPage("Profile");
    }

    public void showProfileAccount() {
        showPage("Profile");
    }

    // =========================================
    // LOG OUT
    // =========================================

    public void logout() {

        choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to log out?",
                "Log Out",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            Main.currentAccount = null;
            dispose();
            Main.loginProcess();
        }
    }

    // =========================================
    // DESIGN HELPERS
    // =========================================

    private void styleTable(JTable table) {

        table.setFont(mainFont);
        table.setRowHeight(40);
        table.setForeground(mainTextColor);
        table.setBackground(Color.WHITE);
        table.setGridColor(borderColor);
        table.setSelectionBackground(selectionColor);
        table.setSelectionForeground(mainTextColor);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);

        JTableHeader tableHeader = table.getTableHeader();
        tableHeader.setFont(boldFont);
        tableHeader.setBackground(darkColor);
        tableHeader.setForeground(Color.WHITE);
        tableHeader.setPreferredSize(new Dimension(0, 42));
        tableHeader.setReorderingAllowed(false);
    }

    /**
     * Ginagawang naka-center ang laman ng table at ang header text.
     * Tawagin ito PAGKATAPOS ng styleTable().
     */
    private void centerTableContent(JTable table) {

        // CELLS
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // HEADER (custom renderer para hindi mawala ang dark na kulay)
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        headerRenderer.setBackground(darkColor);
        headerRenderer.setForeground(Color.WHITE);
        headerRenderer.setFont(boldFont);
        headerRenderer.setOpaque(true);

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }
    }

    private void addFormRow(JPanel panel, String labelText, JComponent field) {

        JLabel label = createFormLabel(labelText);

        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setPreferredSize(new Dimension(300, 36));
        field.setMinimumSize(new Dimension(100, 36));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        panel.add(label);
        panel.add(Box.createVerticalStrut(4));
        panel.add(field);
        panel.add(Box.createVerticalStrut(10));
    }

    private void showDatabaseError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

}