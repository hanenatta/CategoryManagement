package com.shop.ui;

import com.shop.dao.CategoryDAO;
import com.shop.dao.ProductDAO;
import com.shop.model.Category;
import com.shop.model.Product;
import com.shop.util.Session;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Categories screen (extends JPanel for CardLayout integration in MainFrame).
 */
public class CategoryFrame extends JPanel {

    private JTextField txtCategoryName;
    private JTextField txtDescription;
    private JTextField txtSearch;
    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;
    private JButton btnSearch;
    private JTable tblCategories;
    private JTable tblCategoryProducts;
    private DefaultTableModel tableModel;
    private DefaultTableModel productsTableModel;
    private JLabel lblProductCount;
    private CategoryDAO categoryDAO;
    private ProductDAO productDAO;
    private int selectedCategoryId = -1;

    private JLabel lblRoleStatus;

    public CategoryFrame() {
        this.categoryDAO = new CategoryDAO();
        this.productDAO = new ProductDAO();
        initComponents();
        loadCategories();
        applyPermissions();
    }

    private void initComponents() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UIComponents.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        // Top header + search bar
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);

        JPanel titleBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleBox.setOpaque(false);
        JLabel lblTitle = new JLabel("Category Management");
        lblTitle.setFont(UIComponents.FONT_TITLE);
        lblTitle.setForeground(UIComponents.TEXT_DARK);
        lblRoleStatus = new JLabel();
        lblRoleStatus.setFont(UIComponents.FONT_REGULAR);
        lblRoleStatus.setForeground(UIComponents.TEXT_MUTED);
        titleBox.add(lblTitle);
        titleBox.add(lblRoleStatus);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);
        JLabel lblSearch = new JLabel("Search:");
        UIComponents.styleLabel(lblSearch, true);
        txtSearch = new JTextField(18);
        UIComponents.styleTextField(txtSearch);
        txtSearch.setToolTipText("Search by category name or description");
        btnSearch = UIComponents.createButton("Search", UIComponents.PRIMARY);
        JButton btnShowAll = UIComponents.createButton("Show All", UIComponents.SECONDARY);

        searchPanel.add(lblSearch);
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnShowAll);

        topPanel.add(titleBox, BorderLayout.WEST);
        topPanel.add(searchPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // Left panel: category form
        JPanel formCard = new JPanel(new BorderLayout(10, 10));
        formCard.setBackground(UIComponents.CARD_BG);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIComponents.BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        formCard.setPreferredSize(new Dimension(320, 0));

        JLabel lblFormHeader = new JLabel("Category Details");
        lblFormHeader.setFont(UIComponents.FONT_SUBTITLE);
        lblFormHeader.setForeground(UIComponents.TEXT_DARK);
        formCard.add(lblFormHeader, BorderLayout.NORTH);

        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        JLabel lblName = new JLabel("Category Name *");
        UIComponents.styleLabel(lblName, true);
        gbc.gridy = 0;
        fieldsPanel.add(lblName, gbc);

        txtCategoryName = new JTextField();
        UIComponents.styleTextField(txtCategoryName);
        gbc.gridy = 1;
        fieldsPanel.add(txtCategoryName, gbc);

        JLabel lblDesc = new JLabel("Description (Optional)");
        UIComponents.styleLabel(lblDesc, true);
        gbc.gridy = 2;
        fieldsPanel.add(lblDesc, gbc);

        txtDescription = new JTextField();
        UIComponents.styleTextField(txtDescription);
        gbc.gridy = 3;
        fieldsPanel.add(txtDescription, gbc);

        JPanel buttonsPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        buttonsPanel.setOpaque(false);
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        btnAdd = UIComponents.createButton("Add", UIComponents.SUCCESS);
        btnUpdate = UIComponents.createButton("Update", UIComponents.WARNING);
        btnDelete = UIComponents.createButton("Delete", UIComponents.DANGER);
        btnClear = UIComponents.createButton("Clear", UIComponents.SECONDARY);

        buttonsPanel.add(btnAdd);
        buttonsPanel.add(btnUpdate);
        buttonsPanel.add(btnDelete);
        buttonsPanel.add(btnClear);

        gbc.gridy = 4;
        fieldsPanel.add(buttonsPanel, gbc);

        gbc.gridy = 5;
        gbc.weighty = 1.0;
        fieldsPanel.add(new JPanel() {{ setOpaque(false); }}, gbc);

        formCard.add(fieldsPanel, BorderLayout.CENTER);
        add(formCard, BorderLayout.WEST);

        // Right split: categories table on top, linked products table on bottom
        tableModel = new DefaultTableModel(new String[]{"ID", "Category Name", "Description"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblCategories = new JTable(tableModel);
        UIComponents.styleTable(tblCategories);
        tblCategories.getColumnModel().getColumn(0).setPreferredWidth(55);
        tblCategories.getColumnModel().getColumn(0).setMaxWidth(80);
        tblCategories.getColumnModel().getColumn(1).setPreferredWidth(180);
        tblCategories.getColumnModel().getColumn(2).setPreferredWidth(320);

        JPanel categoriesPanel = new JPanel(new BorderLayout(6, 6));
        categoriesPanel.setBackground(UIComponents.CARD_BG);
        categoriesPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIComponents.BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        JLabel lblCatTableTitle = new JLabel("Categories");
        lblCatTableTitle.setFont(UIComponents.FONT_SUBTITLE);
        lblCatTableTitle.setForeground(UIComponents.TEXT_DARK);
        categoriesPanel.add(lblCatTableTitle, BorderLayout.NORTH);
        categoriesPanel.add(new JScrollPane(tblCategories), BorderLayout.CENTER);

        productsTableModel = new DefaultTableModel(
                new String[]{"Product ID", "Product Name", "Price", "Quantity", "Reorder Level"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblCategoryProducts = new JTable(productsTableModel);
        UIComponents.styleTable(tblCategoryProducts);
        tblCategoryProducts.getColumnModel().getColumn(0).setPreferredWidth(80);
        tblCategoryProducts.getColumnModel().getColumn(0).setMaxWidth(100);

        JPanel productsPanel = new JPanel(new BorderLayout(6, 6));
        productsPanel.setBackground(UIComponents.CARD_BG);
        productsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIComponents.BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        lblProductCount = new JLabel("Products in selected category: 0 (Select a category above)");
        lblProductCount.setFont(UIComponents.FONT_SUBTITLE);
        lblProductCount.setForeground(UIComponents.TEXT_DARK);
        productsPanel.add(lblProductCount, BorderLayout.NORTH);
        productsPanel.add(new JScrollPane(tblCategoryProducts), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, categoriesPanel, productsPanel);
        splitPane.setResizeWeight(0.55);
        splitPane.setDividerSize(8);
        splitPane.setBorder(null);
        splitPane.setOpaque(false);
        add(splitPane, BorderLayout.CENTER);

        // Event wiring
        btnAdd.addActionListener(e -> handleAdd());
        btnUpdate.addActionListener(e -> handleUpdate());
        btnDelete.addActionListener(e -> handleDelete());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> handleSearch());
        txtSearch.addActionListener(e -> handleSearch());
        btnShowAll.addActionListener(e -> {
            txtSearch.setText("");
            loadCategories();
        });

        tblCategories.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                onRowSelected();
            }
        });
    }

    /**
     * Reads all rows with categoryDAO.getAll() and fills the table.
     */
    public void loadCategories() {
        List<Category> categories = categoryDAO.getAll();
        fillTable(categories);
        if (selectedCategoryId > 0) {
            showProductsOfCategory(selectedCategoryId);
        } else {
            showProductsOfCategory(-1);
        }
    }

    /**
     * Clears tableModel and adds one row per Category item.
     */
    public void fillTable(List<Category> categories) {
        tableModel.setRowCount(0);
        if (categories == null) {
            return;
        }
        for (Category c : categories) {
            tableModel.addRow(new Object[]{
                c.getId(),
                c.getName(),
                c.getDescription() != null ? c.getDescription() : ""
            });
        }
    }

    /**
     * Validates input, adds a new category via DAO, shows feedback, and reloads the table.
     */
    public void handleAdd() {
        if (!validateInput()) {
            return;
        }
        Category category = readForm();
        // Ensure Add always blocks duplicate names even if a row was currently selected
        if (selectedCategoryId != -1 && categoryDAO.existsByName(category.getName())) {
            UIComponents.showError(this, "A category with this name already exists.");
            txtCategoryName.requestFocusInWindow();
            return;
        }
        if (categoryDAO.add(category)) {
            UIComponents.showSuccess(this, "Category added successfully.");
            clearForm();
            loadCategories();
        } else {
            UIComponents.showError(this, "Failed to add category.");
        }
    }

    /**
     * Validates input and updates the selected category via DAO.
     */
    public void handleUpdate() {
        if (selectedCategoryId == -1) {
            UIComponents.showError(this, "Please select a category from the table to update.");
            return;
        }
        if (!validateInput()) {
            return;
        }
        Category category = readForm();
        category.setId(selectedCategoryId);
        if (categoryDAO.update(category)) {
            UIComponents.showSuccess(this, "Category updated successfully.");
            clearForm();
            loadCategories();
        } else {
            UIComponents.showError(this, "Failed to update category.");
        }
    }

    /**
     * Checks product link rule, confirms with user, and deletes the selected category.
     */
    public void handleDelete() {
        if (selectedCategoryId == -1) {
            UIComponents.showError(this, "Please select a category from the table to delete.");
            return;
        }
        int productCount = categoryDAO.countProducts(selectedCategoryId);
        if (productCount > 0) {
            UIComponents.showError(
                    this,
                    "Cannot delete this category because it still has " + productCount
                    + " linked product(s). Please reassign or remove them first."
            );
            return;
        }
        if (!UIComponents.confirm(this, "Are you sure you want to delete this category?")) {
            return;
        }
        if (categoryDAO.delete(selectedCategoryId)) {
            UIComponents.showSuccess(this, "Category deleted successfully.");
            clearForm();
            loadCategories();
        } else {
            UIComponents.showError(this, "Could not delete category.");
        }
    }

    /**
     * Searches categories using txtSearch; empty keyword shows all categories.
     */
    public void handleSearch() {
        String keyword = txtSearch.getText() != null ? txtSearch.getText().trim() : "";
        List<Category> results = keyword.isEmpty() ? categoryDAO.getAll() : categoryDAO.search(keyword);
        fillTable(results);
        selectedCategoryId = -1;
        showProductsOfCategory(-1);
    }

    /**
     * Validates form fields according to the business rules.
     */
    public boolean validateInput() {
        String name = txtCategoryName.getText() != null ? txtCategoryName.getText().trim() : "";
        if (name.isEmpty()) {
            UIComponents.showError(this, "Category name is required.");
            txtCategoryName.requestFocusInWindow();
            return false;
        }

        if (selectedCategoryId == -1) {
            if (categoryDAO.existsByName(name)) {
                UIComponents.showError(this, "A category with this name already exists.");
                txtCategoryName.requestFocusInWindow();
                return false;
            }
        } else {
            Category current = categoryDAO.getById(selectedCategoryId);
            boolean sameName = current != null && current.getName() != null
                    && current.getName().trim().equalsIgnoreCase(name);
            if (!sameName && categoryDAO.existsByName(name)) {
                UIComponents.showError(this, "A category with this name already exists.");
                txtCategoryName.requestFocusInWindow();
                return false;
            }
        }
        return true;
    }

    /**
     * Builds a Category object from the form fields.
     */
    public Category readForm() {
        Category category = new Category();
        category.setName(txtCategoryName.getText().trim());
        category.setDescription(txtDescription.getText() != null ? txtDescription.getText().trim() : "");
        return category;
    }

    /**
     * Populates form fields, stores selectedCategoryId, and loads linked products when a table row is selected.
     */
    public void onRowSelected() {
        int row = tblCategories.getSelectedRow();
        if (row < 0) {
            return;
        }
        Object idVal = tableModel.getValueAt(row, 0);
        if (idVal instanceof Number) {
            selectedCategoryId = ((Number) idVal).intValue();
        } else {
            selectedCategoryId = Integer.parseInt(String.valueOf(idVal));
        }
        txtCategoryName.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        Object descVal = tableModel.getValueAt(row, 2);
        txtDescription.setText(descVal != null ? String.valueOf(descVal) : "");
        showProductsOfCategory(selectedCategoryId);
    }

    /**
     * Empties all form fields, clears table selection, and resets selectedCategoryId to -1.
     */
    public void clearForm() {
        txtCategoryName.setText("");
        txtDescription.setText("");
        selectedCategoryId = -1;
        tblCategories.clearSelection();
        showProductsOfCategory(-1);
    }

    /**
     * Loads productDAO.getByCategory(categoryId) into tblCategoryProducts and updates lblProductCount.
     */
    public void showProductsOfCategory(int categoryId) {
        productsTableModel.setRowCount(0);
        if (categoryId <= 0) {
            lblProductCount.setText("Products in selected category: 0 (Select a category above)");
            return;
        }
        List<Product> products = productDAO.getByCategory(categoryId);
        for (Product p : products) {
            productsTableModel.addRow(new Object[]{
                p.getId(),
                p.getName(),
                String.format("%.2f", p.getPrice()),
                p.getQuantity(),
                p.getReorderLevel()
            });
        }
        lblProductCount.setText("Products in selected category: " + products.size());
    }

    /**
     * Hides add/update/delete buttons for non-Admin users (Staff = view only).
     */
    public void applyPermissions() {
        boolean isAdmin = Session.isAdmin();
        btnAdd.setVisible(isAdmin);
        btnUpdate.setVisible(isAdmin);
        btnDelete.setVisible(isAdmin);
        txtCategoryName.setEditable(isAdmin);
        txtDescription.setEditable(isAdmin);
        lblRoleStatus.setText(isAdmin ? "(Role: Admin - Full Access)" : "(Role: Staff - View Only)");
    }
}
