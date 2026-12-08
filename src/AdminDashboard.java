

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

// The administrator screen. 
// TABS: Dashboard, Manage Medicines, Manage Suppliers, Manage Users and Reports.
public class AdminDashboard extends JFrame {

    // The admin who is logged in 
    private int loggedInUserId;
    private String loggedInName;

    private JTabbedPane tabs;

    // Dashboard tab 
    private JLabel totalMedicinesLabel = new JLabel("0");
    private JLabel lowStockLabel = new JLabel("0");
    private JLabel expiringLabel = new JLabel("0");
    private JLabel todaySalesLabel = new JLabel("R 0.00");

    // Medicines tab 
    private JTextField medIdField, medNameField, medCompanyField, medPriceField;
    private JTextField medQuantityField, medReorderField, medExpiryField;
    private JComboBox<String> medTypeCombo;
    private JComboBox<String> medSupplierCombo;
    private ArrayList<Integer> supplierIds = new ArrayList<Integer>();   // supplier ids in the same order as the combo box
    private JTable medicineTable;
    private DefaultTableModel medicineModel;

    // Suppliers tab 
    private JTextField supIdField, supNameField, supContactField, supPhoneField, supEmailField;
    private JTextArea supAddressArea;
    private JTable supplierTable;
    private DefaultTableModel supplierModel;

    // Users tab 
    private JTextField userIdField, usernameField, fullNameField;
    private JPasswordField userPasswordField;
    private JComboBox<String> roleCombo;
    private JTable userTable;
    private DefaultTableModel userModel;

    // Reports tab
    private JTabbedPane reportTabs;
    private JTextField salesFromField, salesToField, itemFromField, itemToField;
    private JTable salesTable, itemTable, lowStockTable, expiringTable, expiredTable;
    private JLabel salesSummaryLabel;

    public AdminDashboard(int userId, String fullName) {
        this.loggedInUserId = userId;
        this.loggedInName = fullName;

        setTitle("HealthFirst Pharmacy - Administrator");
        setSize(1150, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Header with the logout button
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> logout());
        add(Utils.createHeader("HealthFirst Pharmacy - Administrator", "Logged in as: " + loggedInName, logoutButton),
                BorderLayout.NORTH);

        // The five tabs
        tabs = new JTabbedPane();
        tabs.addTab("Dashboard", createDashboardTab());
        tabs.addTab("Manage Medicines", createMedicineTab());
        tabs.addTab("Manage Suppliers", createSupplierTab());
        tabs.addTab("Manage Users", createUserTab());
        tabs.addTab("Reports", createReportsTab());
        add(tabs, BorderLayout.CENTER);

        // Load the data into the screens
        loadDashboardCards();
        loadSupplierCombo();
        loadMedicines();
        loadSuppliers();
        loadUsers();

        // Refresh the data in events the admin switches tab
        tabs.addChangeListener(e -> tabChanged());
    }

    private void logout() {
        if (Utils.confirm("Are you sure you want to logout?")) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }

    // Reload the data of the tab that was just opened 
    private void tabChanged() {
        int index = tabs.getSelectedIndex();
        if (index == 0) {
            loadDashboardCards();
        } else if (index == 1) {
            loadSupplierCombo();
            loadMedicines();
        } else if (index == 4) {
            loadAllReports();
        }
    }

    // Puts a label and its field into a GridBagLayout panel (x = column pair, y = row)
    private void addField(JPanel panel, String labelText, JComponent field, int x, int y) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = x * 2;
        gbc.gridy = y;
        panel.add(new JLabel(labelText), gbc);

        gbc.gridx = x * 2 + 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    // DASHBOARD TAB

    private JPanel createDashboardTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel welcomeLabel = new JLabel("Welcome, " + loggedInName);
        welcomeLabel.setFont(new Font(Utils.FONT_NAME, Font.BOLD, 22));

        // Four summary cards
        JPanel cardPanel = new JPanel(new GridLayout(1, 4, 15, 15));
        cardPanel.add(createCard("Total Medicines", totalMedicinesLabel, new Color(0, 121, 107)));
        cardPanel.add(createCard("Low Stock Items", lowStockLabel, new Color(230, 126, 34)));
        cardPanel.add(createCard("Expiring Within 1 Month", expiringLabel, new Color(192, 57, 43)));
        cardPanel.add(createCard("Today's Sales", todaySalesLabel, new Color(41, 128, 185)));

        JPanel topPanel = new JPanel(new BorderLayout(0, 15));
        topPanel.add(welcomeLabel, BorderLayout.NORTH);
        topPanel.add(cardPanel, BorderLayout.CENTER);

        JLabel helpLabel = new JLabel("<html><br>Use the tabs above to work with the system:<br><br>"
                + "&bull; <b>Manage Medicines</b> - add, edit and delete medicines<br>"
                + "&bull; <b>Manage Suppliers</b> - keep the supplier details up to date<br>"
                + "&bull; <b>Manage Users</b> - create and remove cashier accounts<br>"
                + "&bull; <b>Reports</b> - sales, item-wise, low stock and expiry reports</html>");
        helpLabel.setVerticalAlignment(JLabel.TOP);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadDashboardCards());
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomPanel.add(refreshButton);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(helpLabel, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }

    // One coloured box with a title and a big number
    private JPanel createCard(String title, JLabel valueLabel, Color color) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(Color.WHITE);
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setFont(new Font(Utils.FONT_NAME, Font.BOLD, 30));

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    // Fills the four cards with numbers from the database
    private void loadDashboardCards() {
        totalMedicinesLabel.setText(getSingleValue("SELECT COUNT(*) FROM medicines"));

        // Low stock means the quantity it must be reordered
        lowStockLabel.setText(getSingleValue(
                "SELECT COUNT(*) FROM medicines WHERE quantity_in_stock <= reorder_level"));

        // Not expired yet but will expire within the next month
        expiringLabel.setText(getSingleValue(
                "SELECT COUNT(*) FROM medicines WHERE expiry_date >= CURDATE() "
                + "AND expiry_date <= DATE_ADD(CURDATE(), INTERVAL 1 MONTH)"));

        // Total of all sales made today
        String today = getSingleValue(
                "SELECT COALESCE(SUM(total_amount), 0) FROM sales WHERE DATE(sale_date) = CURDATE()");
        todaySalesLabel.setText(Utils.formatMoney(Double.parseDouble(today)));
    }

    // Runs a query that returns one value (like a COUNT) and gives it back as text
    private String getSingleValue(String sql) {
        try (Connection connection = DB.getConnection();
             Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getString(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "0";
    }

    // MANAGE MEDICINES TAB


    private JPanel createMedicineTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Form 
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Medicine Details"));

        medIdField = new JTextField(15);
        medIdField.setEditable(false);          // this ID is given by the database
        medNameField = new JTextField(15);
        medCompanyField = new JTextField(15);
        medTypeCombo = new JComboBox<String>(new String[] {
                "Tablet", "Capsule", "Syrup", "Injection", "Cream", "Inhaler", "Drops", "Other" });
        medTypeCombo.setEditable(true);         
        medPriceField = new JTextField(15);
        medQuantityField = new JTextField(15);
        medReorderField = new JTextField(15);
        medExpiryField = new JTextField(15);
        medSupplierCombo = new JComboBox<String>();

        addField(form, "Medicine ID:", medIdField, 0, 0);
        addField(form, "Name:", medNameField, 1, 0);
        addField(form, "Company:", medCompanyField, 0, 1);
        addField(form, "Medicine Type:", medTypeCombo, 1, 1);
        addField(form, "Price (R):", medPriceField, 0, 2);
        addField(form, "Quantity in Stock:", medQuantityField, 1, 2);
        addField(form, "Reorder Level:", medReorderField, 0, 3);
        addField(form, "Expiry Date (yyyy-MM-dd):", medExpiryField, 1, 3);
        addField(form, "Supplier:", medSupplierCombo, 0, 4);

        // Buttons 
        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");
        JButton refreshButton = new JButton("Refresh");
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(refreshButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(form, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Table 
        medicineModel = Utils.createModel(new String[] {
                "ID", "Name", "Company", "Type", "Price", "Stock", "Reorder Level", "Expiry Date", "Supplier" });
        medicineTable = new JTable(medicineModel);
        Utils.styleTable(medicineTable);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(medicineTable), BorderLayout.CENTER);

        // Actions 
        addButton.addActionListener(e -> addMedicine());
        updateButton.addActionListener(e -> updateMedicine());
        deleteButton.addActionListener(e -> deleteMedicine());
        clearButton.addActionListener(e -> clearMedicineForm());
        refreshButton.addActionListener(e -> {
            loadSupplierCombo();
            loadMedicines();
        });

        // When a row is selected, fill the form with that medicine's details
        medicineTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillMedicineForm();
            }
        });

        return panel;
    }

    // Load the medicines into the table (joined with suppliers name)
    private void loadMedicines() {
        medicineModel.setRowCount(0);

        String sql = "SELECT m.medicine_id, m.name, m.company, m.medicine_type, m.price, "
                + "m.quantity_in_stock, m.reorder_level, m.expiry_date, s.name AS supplier_name "
                + "FROM medicines m LEFT JOIN suppliers s ON m.supplier_id = s.supplier_id "
                + "ORDER BY m.name";

        try (Connection connection = DB.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Object[] row = new Object[9];
                row[0] = rs.getInt("medicine_id");
                row[1] = rs.getString("name");
                row[2] = rs.getString("company");
                row[3] = rs.getString("medicine_type");
                row[4] = Utils.formatMoney(rs.getDouble("price"));
                row[5] = rs.getInt("quantity_in_stock");
                row[6] = rs.getInt("reorder_level");
                row[7] = rs.getDate("expiry_date");
                row[8] = rs.getString("supplier_name");
                medicineModel.addRow(row);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            Utils.showError("Could not load the medicines.\n" + e.getMessage());
        }
    }

    // Fill the supplier combo box 
    private void loadSupplierCombo() {
        supplierIds.clear();
        medSupplierCombo.removeAllItems();
        medSupplierCombo.addItem("-- Select Supplier --");
        supplierIds.add(0);

        String sql = "SELECT supplier_id, name FROM suppliers ORDER BY name";

        try (Connection connection = DB.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                supplierIds.add(rs.getInt("supplier_id"));
                medSupplierCombo.addItem(rs.getString("name"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            Utils.showError("Could not load the suppliers.\n" + e.getMessage());
        }
    }

    // When a row is selected, read that medicine from the database and show it in the form
    private void fillMedicineForm() {
        int row = medicineTable.getSelectedRow();
        if (row == -1) {
            return;
        }
        int medicineId = Integer.parseInt(medicineModel.getValueAt(row, 0).toString());

        String sql = "SELECT * FROM medicines WHERE medicine_id = ?";

        try (Connection connection = DB.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, medicineId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                medIdField.setText(String.valueOf(medicineId));
                medNameField.setText(rs.getString("name"));
                medCompanyField.setText(rs.getString("company"));
                medTypeCombo.setSelectedItem(rs.getString("medicine_type"));
                medPriceField.setText(rs.getString("price"));
                medQuantityField.setText(rs.getString("quantity_in_stock"));
                medReorderField.setText(rs.getString("reorder_level"));
                medExpiryField.setText(rs.getString("expiry_date"));

                // Find the supplier in the combo box using the id list
                int index = supplierIds.indexOf(rs.getInt("supplier_id"));
                if (index == -1) {
                    index = 0;
                }
                medSupplierCombo.setSelectedIndex(index);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            Utils.showError("Could not load the medicine.\n" + e.getMessage());
        }
    }

    private void clearMedicineForm() {
        medIdField.setText("");
        medNameField.setText("");
        medCompanyField.setText("");
        medTypeCombo.setSelectedIndex(0);
        medPriceField.setText("");
        medQuantityField.setText("");
        medReorderField.setText("");
        medExpiryField.setText("");
        medSupplierCombo.setSelectedIndex(0);
        medicineTable.clearSelection();
    }

    // Checks every field in the medicine form. Returns an error message, or null if everything is fine.
    private String checkMedicineForm() {
        if (Utils.isEmpty(medNameField.getText())) {
            return "Please enter the medicine name.";
        }
        if (Utils.isEmpty(medCompanyField.getText())) {
            return "Please enter the company.";
        }
        Object type = medTypeCombo.getSelectedItem();
        if (type == null || Utils.isEmpty(type.toString())) {
            return "Please select the medicine type.";
        }

        String price = medPriceField.getText().trim();
        if (!Utils.isDecimal(price)) {
            return "Price must be a number.";
        }
        if (Double.parseDouble(price) < 0) {
            return "Price cannot be negative.";
        }

        String quantity = medQuantityField.getText().trim();
        if (!Utils.isInt(quantity)) {
            return "Quantity must be a whole number.";
        }
        if (Integer.parseInt(quantity) < 0) {
            return "Quantity cannot be negative.";
        }

        String reorder = medReorderField.getText().trim();
        if (!Utils.isInt(reorder)) {
            return "Reorder level must be a whole number.";
        }
        if (Integer.parseInt(reorder) < 0) {
            return "Reorder level cannot be negative.";
        }

        if (Utils.parseDate(medExpiryField.getText()) == null) {
            return "Please enter a valid expiry date (yyyy-MM-dd).";
        }
        if (medSupplierCombo.getSelectedIndex() <= 0) {
            return "Please select a supplier.";
        }
        return null;
    }

    // Add a new medicine
    private void addMedicine() {
        String error = checkMedicineForm();
        if (error != null) {
            Utils.showError(error);
            return;
        }

        String sql = "INSERT INTO medicines (name, company, medicine_type, price, quantity_in_stock, "
                + "reorder_level, expiry_date, supplier_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DB.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, medNameField.getText().trim());
            ps.setString(2, medCompanyField.getText().trim());
            ps.setString(3, medTypeCombo.getSelectedItem().toString().trim());
            ps.setDouble(4, Double.parseDouble(medPriceField.getText().trim()));
            ps.setInt(5, Integer.parseInt(medQuantityField.getText().trim()));
            ps.setInt(6, Integer.parseInt(medReorderField.getText().trim()));
            ps.setDate(7, Utils.parseDate(medExpiryField.getText()));
            ps.setInt(8, supplierIds.get(medSupplierCombo.getSelectedIndex()));
            ps.executeUpdate();

            Utils.showInfo("Medicine added successfully.");
            clearMedicineForm();
            loadMedicines();

        } catch (SQLException e) {
            e.printStackTrace();
            Utils.showError("Could not add the medicine.\n" + e.getMessage());
        }
    }

    // Save the changes made to the selected medicine
    private void updateMedicine() {
        if (Utils.isEmpty(medIdField.getText())) {
            Utils.showError("Please select a medicine from the table first.");
            return;
        }
        String error = checkMedicineForm();
        if (error != null) {
            Utils.showError(error);
            return;
        }

        String sql = "UPDATE medicines SET name = ?, company = ?, medicine_type = ?, price = ?, "
                + "quantity_in_stock = ?, reorder_level = ?, expiry_date = ?, supplier_id = ? "
                + "WHERE medicine_id = ?";

        try (Connection connection = DB.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, medNameField.getText().trim());
            ps.setString(2, medCompanyField.getText().trim());
            ps.setString(3, medTypeCombo.getSelectedItem().toString().trim());
            ps.setDouble(4, Double.parseDouble(medPriceField.getText().trim()));
            ps.setInt(5, Integer.parseInt(medQuantityField.getText().trim()));
            ps.setInt(6, Integer.parseInt(medReorderField.getText().trim()));
            ps.setDate(7, Utils.parseDate(medExpiryField.getText()));
            ps.setInt(8, supplierIds.get(medSupplierCombo.getSelectedIndex()));
            ps.setInt(9, Integer.parseInt(medIdField.getText()));
            ps.executeUpdate();

            Utils.showInfo("Medicine updated successfully.");
            clearMedicineForm();
            loadMedicines();

        } catch (SQLException e) {
            e.printStackTrace();
            Utils.showError("Could not update the medicine.\n" + e.getMessage());
        }
    }

    // Delete the selected medicine (with admin confirmation). 
    private void deleteMedicine() {
        if (Utils.isEmpty(medIdField.getText())) {
            Utils.showError("Please select a medicine from the table first.");
            return;
        }
        if (!Utils.confirm("Are you sure you want to delete " + medNameField.getText() + "?")) {
            return;
        }

        String sql = "DELETE FROM medicines WHERE medicine_id = ?";

        try (Connection connection = DB.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, Integer.parseInt(medIdField.getText()));
            ps.executeUpdate();

            Utils.showInfo("Medicine deleted.");
            clearMedicineForm();
            loadMedicines();

        } catch (SQLIntegrityConstraintViolationException e) {
            // The medicine is used in sale_items, so the foreign key stops the delete
            Utils.showError("This medicine cannot be deleted because it appears in past sales.");
        } catch (SQLException e) {
            e.printStackTrace();
            Utils.showError("Could not delete the medicine.\n" + e.getMessage());
        }
    }

    // MANAGE SUPPLIERS TAB


    private JPanel createSupplierTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Form 
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Supplier Details"));

        supIdField = new JTextField(15);
        supIdField.setEditable(false);
        supNameField = new JTextField(15);
        supContactField = new JTextField(15);
        supPhoneField = new JTextField(15);
        supEmailField = new JTextField(15);
        supAddressArea = new JTextArea(3, 15);
        supAddressArea.setLineWrap(true);
        supAddressArea.setWrapStyleWord(true);

        addField(form, "Supplier ID:", supIdField, 0, 0);
        addField(form, "Name:", supNameField, 1, 0);
        addField(form, "Contact Person:", supContactField, 0, 1);
        addField(form, "Phone:", supPhoneField, 1, 1);
        addField(form, "Email:", supEmailField, 0, 2);
        addField(form, "Address:", new JScrollPane(supAddressArea), 1, 2);

        // Buttons 
        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");
        JButton refreshButton = new JButton("Refresh");
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(refreshButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(form, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Table 
        supplierModel = Utils.createModel(new String[] {
                "ID", "Name", "Contact Person", "Phone", "Email", "Address" });
        supplierTable = new JTable(supplierModel);
        Utils.styleTable(supplierTable);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(supplierTable), BorderLayout.CENTER);

        // Actions 
        addButton.addActionListener(e -> addSupplier());
        updateButton.addActionListener(e -> updateSupplier());
        deleteButton.addActionListener(e -> deleteSupplier());
        clearButton.addActionListener(e -> clearSupplierForm());
        refreshButton.addActionListener(e -> loadSuppliers());

        // Selecting a row copies the values into the form
        supplierTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillSupplierForm();
            }
        });

        return panel;
    }

    private void loadSuppliers() {
        supplierModel.setRowCount(0);

        String sql = "SELECT supplier_id, name, contact_person, phone, email, address FROM suppliers ORDER BY name";

        try (Connection connection = DB.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Object[] row = new Object[6];
                row[0] = rs.getInt("supplier_id");
                row[1] = rs.getString("name");
                row[2] = rs.getString("contact_person");
                row[3] = rs.getString("phone");
                row[4] = rs.getString("email");
                row[5] = rs.getString("address");
                supplierModel.addRow(row);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            Utils.showError("Could not load the suppliers.\n" + e.getMessage());
        }
    }

    private void fillSupplierForm() {
        int row = supplierTable.getSelectedRow();
        if (row == -1) {
            return;
        }
        supIdField.setText(getCell(supplierModel, row, 0));
        supNameField.setText(getCell(supplierModel, row, 1));
        supContactField.setText(getCell(supplierModel, row, 2));
        supPhoneField.setText(getCell(supplierModel, row, 3));
        supEmailField.setText(getCell(supplierModel, row, 4));
        supAddressArea.setText(getCell(supplierModel, row, 5));
    }

    // Gets a table cell as text
    private String getCell(DefaultTableModel model, int row, int column) {
        Object value = model.getValueAt(row, column);
        if (value == null) {
            return "";
        }
        return value.toString();
    }

    private void clearSupplierForm() {
        supIdField.setText("");
        supNameField.setText("");
        supContactField.setText("");
        supPhoneField.setText("");
        supEmailField.setText("");
        supAddressArea.setText("");
        supplierTable.clearSelection();
    }

    // Returns an error message if the supplier form is not valid, otherwise null
    private String checkSupplierForm() {
        if (Utils.isEmpty(supNameField.getText())) {
            return "Please enter the supplier name.";
        }
        if (Utils.isEmpty(supPhoneField.getText())) {
            return "Please enter the phone number.";
        }
        if (!supPhoneField.getText().trim().matches("[0-9 +()-]+")) {
            return "The phone number can only contain digits, spaces and + ( ) -";
        }
        String email = supEmailField.getText().trim();
        if (!email.isEmpty() && (!email.contains("@") || !email.contains("."))) {
            return "Please enter a valid email address.";
        }
        return null;
    }

    private void addSupplier() {
        String error = checkSupplierForm();
        if (error != null) {
            Utils.showError(error);
            return;
        }

        String sql = "INSERT INTO suppliers (name, contact_person, phone, email, address) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DB.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, supNameField.getText().trim());
            ps.setString(2, supContactField.getText().trim());
            ps.setString(3, supPhoneField.getText().trim());
            ps.setString(4, supEmailField.getText().trim());
            ps.setString(5, supAddressArea.getText().trim());
            ps.executeUpdate();

            Utils.showInfo("Supplier added successfully.");
            clearSupplierForm();
            loadSuppliers();
            loadSupplierCombo();       

        } catch (SQLException e) {
            e.printStackTrace();
            Utils.showError("Could not add the supplier.\n" + e.getMessage());
        }
    }

    private void updateSupplier() {
        if (Utils.isEmpty(supIdField.getText())) {
            Utils.showError("Please select a supplier from the table first.");
            return;
        }
        String error = checkSupplierForm();
        if (error != null) {
            Utils.showError(error);
            return;
        }

        String sql = "UPDATE suppliers SET name = ?, contact_person = ?, phone = ?, email = ?, address = ? "
                + "WHERE supplier_id = ?";

        try (Connection connection = DB.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, supNameField.getText().trim());
            ps.setString(2, supContactField.getText().trim());
            ps.setString(3, supPhoneField.getText().trim());
            ps.setString(4, supEmailField.getText().trim());
            ps.setString(5, supAddressArea.getText().trim());
            ps.setInt(6, Integer.parseInt(supIdField.getText()));
            ps.executeUpdate();

            Utils.showInfo("Supplier updated successfully.");
            clearSupplierForm();
            loadSuppliers();
            loadSupplierCombo();
            loadMedicines();           

        } catch (SQLException e) {
            e.printStackTrace();
            Utils.showError("Could not update the supplier.\n" + e.getMessage());
        }
    }

    private void deleteSupplier() {
        if (Utils.isEmpty(supIdField.getText())) {
            Utils.showError("Please select a supplier from the table first.");
            return;
        }
        if (!Utils.confirm("Are you sure you want to delete " + supNameField.getText() + "?")) {
            return;
        }

        String sql = "DELETE FROM suppliers WHERE supplier_id = ?";

        try (Connection connection = DB.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, Integer.parseInt(supIdField.getText()));
            ps.executeUpdate();

            Utils.showInfo("Supplier deleted.");
            clearSupplierForm();
            loadSuppliers();
            loadSupplierCombo();

        } catch (SQLIntegrityConstraintViolationException e) {
            Utils.showError("This supplier cannot be deleted because medicines are still linked to it.");
        } catch (SQLException e) {
            e.printStackTrace();
            Utils.showError("Could not delete the supplier.\n" + e.getMessage());
        }
    }

    
    // MANAGE USERS TAB
    private JPanel createUserTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Form 
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("User Details"));

        userIdField = new JTextField(15);
        userIdField.setEditable(false);
        usernameField = new JTextField(15);
        userPasswordField = new JPasswordField(15);
        fullNameField = new JTextField(15);
        roleCombo = new JComboBox<String>(new String[] { "Cashier", "Admin" });

        addField(form, "User ID:", userIdField, 0, 0);
        addField(form, "Full Name:", fullNameField, 1, 0);
        addField(form, "Username:", usernameField, 0, 1);
        addField(form, "Role:", roleCombo, 1, 1);
        addField(form, "Password:", userPasswordField, 0, 2);

        JLabel noteLabel = new JLabel("When updating a user, leave the password empty to keep the old password.");
        noteLabel.setFont(new Font(Utils.FONT_NAME, Font.ITALIC, 12));
        noteLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 5, 0));

        // Buttons 
        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");
        JButton refreshButton = new JButton("Refresh");
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(refreshButton);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(noteLabel, BorderLayout.NORTH);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(form, BorderLayout.CENTER);
        topPanel.add(southPanel, BorderLayout.SOUTH);

        // Table (the password hidden) 
        userModel = Utils.createModel(new String[] { "ID", "Username", "Full Name", "Role" });
        userTable = new JTable(userModel);
        Utils.styleTable(userTable);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(userTable), BorderLayout.CENTER);

        // Actions 
        addButton.addActionListener(e -> addUser());
        updateButton.addActionListener(e -> updateUser());
        deleteButton.addActionListener(e -> deleteUser());
        clearButton.addActionListener(e -> clearUserForm());
        refreshButton.addActionListener(e -> loadUsers());

        userTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillUserForm();
            }
        });

        return panel;
    }

    private void loadUsers() {
        userModel.setRowCount(0);

        String sql = "SELECT user_id, username, full_name, role FROM users ORDER BY role, username";

        try (Connection connection = DB.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Object[] row = new Object[4];
                row[0] = rs.getInt("user_id");
                row[1] = rs.getString("username");
                row[2] = rs.getString("full_name");
                row[3] = rs.getString("role");
                userModel.addRow(row);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            Utils.showError("Could not load the users.\n" + e.getMessage());
        }
    }

    private void fillUserForm() {
        int row = userTable.getSelectedRow();
        if (row == -1) {
            return;
        }
        userIdField.setText(getCell(userModel, row, 0));
        usernameField.setText(getCell(userModel, row, 1));
        fullNameField.setText(getCell(userModel, row, 2));
        roleCombo.setSelectedItem(getCell(userModel, row, 3));
        userPasswordField.setText("");
    }

    private void clearUserForm() {
        userIdField.setText("");
        usernameField.setText("");
        fullNameField.setText("");
        userPasswordField.setText("");
        roleCombo.setSelectedIndex(0);
        userTable.clearSelection();
    }

    // Checks if a username is already used by a different user
    private boolean usernameExists(Connection connection, String username, int ignoreUserId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ? AND user_id <> ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setInt(2, ignoreUserId);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        }
    }

    private void addUser() {
        String username = usernameField.getText().trim();
        String password = new String(userPasswordField.getPassword());
        String fullName = fullNameField.getText().trim();
        String role = (String) roleCombo.getSelectedItem();

        if (username.isEmpty()) {
            Utils.showError("Please enter a username.");
            return;
        }
        if (password.isEmpty()) {
            Utils.showError("Please enter a password.");
            return;
        }
        if (password.length() < 4) {
            Utils.showError("The password must be at least 4 characters long.");
            return;
        }
        if (fullName.isEmpty()) {
            Utils.showError("Please enter the full name.");
            return;
        }
        if (role == null) {
            Utils.showError("Please select a role.");
            return;
        }

        String sql = "INSERT INTO users (username, password, role, full_name) VALUES (?, ?, ?, ?)";

        try (Connection connection = DB.getConnection()) {

            // Usernames must be unique
            if (usernameExists(connection, username, 0)) {
                Utils.showError("That username is already taken.");
                return;
            }

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, username);
                ps.setString(2, Utils.hashPassword(password));    // only the hash is saved
                ps.setString(3, role);
                ps.setString(4, fullName);
                ps.executeUpdate();
            }

            Utils.showInfo("User added successfully.");
            clearUserForm();
            loadUsers();

        } catch (SQLException e) {
            e.printStackTrace();
            Utils.showError("Could not add the user.\n" + e.getMessage());
        }
    }

    private void updateUser() {
        if (Utils.isEmpty(userIdField.getText())) {
            Utils.showError("Please select a user from the table first.");
            return;
        }
        int userId = Integer.parseInt(userIdField.getText());
        String username = usernameField.getText().trim();
        String password = new String(userPasswordField.getPassword());
        String fullName = fullNameField.getText().trim();
        String role = (String) roleCombo.getSelectedItem();

        if (username.isEmpty()) {
            Utils.showError("Please enter a username.");
            return;
        }
        if (fullName.isEmpty()) {
            Utils.showError("Please enter the full name.");
            return;
        }
        // An empty password means "keep the old one", otherwise it must be long enough
        if (!password.isEmpty() && password.length() < 4) {
            Utils.showError("The password must be at least 4 characters long.");
            return;
        }
        // The admin cannot take away his own admin role (the system must always have an admin)
        if (userId == loggedInUserId && !role.equals("Admin")) {
            Utils.showError("You cannot change your own role.");
            return;
        }

        try (Connection connection = DB.getConnection()) {

            if (usernameExists(connection, username, userId)) {
                Utils.showError("That username is already taken.");
                return;
            }

            if (password.isEmpty()) {
                // Keep the current password
                String sql = "UPDATE users SET username = ?, role = ?, full_name = ? WHERE user_id = ?";
                try (PreparedStatement ps = connection.prepareStatement(sql)) {
                    ps.setString(1, username);
                    ps.setString(2, role);
                    ps.setString(3, fullName);
                    ps.setInt(4, userId);
                    ps.executeUpdate();
                }
            } else {
                // Change the password
                String sql = "UPDATE users SET username = ?, password = ?, role = ?, full_name = ? WHERE user_id = ?";
                try (PreparedStatement ps = connection.prepareStatement(sql)) {
                    ps.setString(1, username);
                    ps.setString(2, Utils.hashPassword(password));
                    ps.setString(3, role);
                    ps.setString(4, fullName);
                    ps.setInt(5, userId);
                    ps.executeUpdate();
                }
            }

            Utils.showInfo("User updated successfully.");
            clearUserForm();
            loadUsers();

        } catch (SQLException e) {
            e.printStackTrace();
            Utils.showError("Could not update the user.\n" + e.getMessage());
        }
    }

    private void deleteUser() {
        if (Utils.isEmpty(userIdField.getText())) {
            Utils.showError("Please select a user from the table first.");
            return;
        }
        int userId = Integer.parseInt(userIdField.getText());

        // Never delete the account that is logged in, so there is always at least one admin
        if (userId == loggedInUserId) {
            Utils.showError("You cannot delete the account you are logged in with.");
            return;
        }
        if (!Utils.confirm("Are you sure you want to delete user " + usernameField.getText() + "?")) {
            return;
        }

        String sql = "DELETE FROM users WHERE user_id = ?";

        try (Connection connection = DB.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.executeUpdate();

            Utils.showInfo("User deleted.");
            clearUserForm();
            loadUsers();

        } catch (SQLIntegrityConstraintViolationException e) {
            
            Utils.showError("This user has already processed sales, so the account cannot be deleted.");
        } catch (SQLException e) {
            e.printStackTrace();
            Utils.showError("Could not delete the user.\n" + e.getMessage());
        }
    }

    // REPORTS TAB ( queries in ReportService)


    private JPanel createReportsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        reportTabs = new JTabbedPane();
        reportTabs.addTab("Sales", createSalesReportPanel());
        reportTabs.addTab("Item-Wise", createItemReportPanel());
        reportTabs.addTab("Low Stock", createLowStockPanel());
        reportTabs.addTab("Expiry", createExpiryPanel());

        panel.add(reportTabs, BorderLayout.CENTER);
        return panel;
    }

    // Sales report
    private JPanel createSalesReportPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        salesFromField = new JTextField(10);
        salesToField = new JTextField(10);
        JButton showButton = new JButton("Show Report");
        JButton clearButton = new JButton("Clear Dates");

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        filterPanel.add(new JLabel("From (yyyy-MM-dd):"));
        filterPanel.add(salesFromField);
        filterPanel.add(new JLabel("To (yyyy-MM-dd):"));
        filterPanel.add(salesToField);
        filterPanel.add(showButton);
        filterPanel.add(clearButton);

        salesTable = new JTable();
        Utils.styleTable(salesTable);

        salesSummaryLabel = new JLabel(" ");
        salesSummaryLabel.setFont(new Font(Utils.FONT_NAME, Font.BOLD, 14));
        salesSummaryLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 0, 0));

        panel.add(filterPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(salesTable), BorderLayout.CENTER);
        panel.add(salesSummaryLabel, BorderLayout.SOUTH);

        showButton.addActionListener(e -> loadSalesReport());
        clearButton.addActionListener(e -> {
            salesFromField.setText("");
            salesToField.setText("");
            loadSalesReport();
        });
        return panel;
    }

    // Item-wise report
    private JPanel createItemReportPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        itemFromField = new JTextField(10);
        itemToField = new JTextField(10);
        JButton showButton = new JButton("Show Report");
        JButton clearButton = new JButton("Clear Dates");

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        filterPanel.add(new JLabel("From (yyyy-MM-dd):"));
        filterPanel.add(itemFromField);
        filterPanel.add(new JLabel("To (yyyy-MM-dd):"));
        filterPanel.add(itemToField);
        filterPanel.add(showButton);
        filterPanel.add(clearButton);

        itemTable = new JTable();
        Utils.styleTable(itemTable);

        panel.add(filterPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(itemTable), BorderLayout.CENTER);

        showButton.addActionListener(e -> loadItemReport());
        clearButton.addActionListener(e -> {
            itemFromField.setText("");
            itemToField.setText("");
            loadItemReport();
        });
        return panel;
    }

    // Low stock report
    private JPanel createLowStockPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton refreshButton = new JButton("Refresh");
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        topPanel.add(new JLabel("Medicines with stock at or below the reorder level:"));
        topPanel.add(refreshButton);

        lowStockTable = new JTable();
        Utils.styleTable(lowStockTable);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(lowStockTable), BorderLayout.CENTER);

        refreshButton.addActionListener(e -> lowStockTable.setModel(ReportService.getLowStockReport()));
        return panel;
    }

    // Expiry report
    private JPanel createExpiryPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton refreshButton = new JButton("Refresh");
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        topPanel.add(refreshButton);

        expiringTable = new JTable();
        Utils.styleTable(expiringTable);
        JScrollPane expiringScroll = new JScrollPane(expiringTable);
        expiringScroll.setBorder(BorderFactory.createTitledBorder("Expiring within the next month"));

        expiredTable = new JTable();
        Utils.styleTable(expiredTable);
        JScrollPane expiredScroll = new JScrollPane(expiredTable);
        expiredScroll.setBorder(BorderFactory.createTitledBorder("Already expired"));

        JPanel tablesPanel = new JPanel(new GridLayout(2, 1, 0, 10));
        tablesPanel.add(expiringScroll);
        tablesPanel.add(expiredScroll);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(tablesPanel, BorderLayout.CENTER);

        refreshButton.addActionListener(e -> loadExpiryReport());
        return panel;
    }

    private void loadAllReports() {
        loadSalesReport();
        loadItemReport();
        lowStockTable.setModel(ReportService.getLowStockReport());
        loadExpiryReport();
    }

    // Checks that the two date boxes are empty or contain real dates (and that From is not after To)
    private boolean datesAreValid(JTextField fromField, JTextField toField) {
        Date from = Utils.parseDate(fromField.getText());
        Date to = Utils.parseDate(toField.getText());

        if (!Utils.isEmpty(fromField.getText()) && from == null) {
            Utils.showError("The From date is not valid. Please use the format yyyy-MM-dd.");
            return false;
        }
        if (!Utils.isEmpty(toField.getText()) && to == null) {
            Utils.showError("The To date is not valid. Please use the format yyyy-MM-dd.");
            return false;
        }
        if (from != null && to != null && from.after(to)) {
            Utils.showError("The From date cannot be after the To date.");
            return false;
        }
        return true;
    }

    private void loadSalesReport() {
        if (!datesAreValid(salesFromField, salesToField)) {
            return;
        }
        Date from = Utils.parseDate(salesFromField.getText());
        Date to = Utils.parseDate(salesToField.getText());

        salesTable.setModel(ReportService.getSalesReport(from, to));
        salesSummaryLabel.setText(ReportService.getSalesSummary(from, to));
    }

    private void loadItemReport() {
        if (!datesAreValid(itemFromField, itemToField)) {
            return;
        }
        Date from = Utils.parseDate(itemFromField.getText());
        Date to = Utils.parseDate(itemToField.getText());

        itemTable.setModel(ReportService.getItemWiseReport(from, to));
    }

    private void loadExpiryReport() {
        expiringTable.setModel(ReportService.getExpiringSoonReport());
        expiredTable.setModel(ReportService.getExpiredReport());
    }
}
