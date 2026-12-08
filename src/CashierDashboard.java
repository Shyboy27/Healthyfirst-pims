

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

// The cashier screen (point of sale) 
//NB- check out and get a bill. The cashier can search medicines, fill a cart

public class CashierDashboard extends JFrame {

    
    private static class CartItem {
        int medicineId;
        String name;
        double price;
        int quantity;

        CartItem(int medicineId, String name, double price, int quantity) {
            this.medicineId = medicineId;
            this.name = name;
            this.price = price;
            this.quantity = quantity;
        }

        double getSubtotal() {
            return price * quantity;
        }
    }

    // saving logged on cashier 
    private int userId;
    private String cashierName;

    private ArrayList<CartItem> cart = new ArrayList<CartItem>();

    private JTextField searchField;
    private JTable medicineTable;
    private DefaultTableModel medicineModel;
    private JLabel infoLabel;
    private JSpinner quantitySpinner;
    private JTable cartTable;
    private DefaultTableModel cartModel;
    private JLabel totalLabel;

    public CashierDashboard(int userId, String fullName) {
        this.userId = userId;
        this.cashierName = fullName;

        setTitle("HealthFirst Pharmacy - Point of Sale");
        setSize(1150, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // TOP section = header and search bar
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> logout());

        searchField = new JTextField(25);
        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        searchPanel.add(new JLabel("Search by name, company or type:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(Utils.createHeader("HealthFirst Pharmacy", "Cashier: " + cashierName, logoutButton),
                BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        //LEFT section = medicines viewing 
        medicineModel = Utils.createModel(new String[] {
                "ID", "Medicine", "Company", "Type", "Price", "In Stock", "Expiry Date" });
        medicineTable = new JTable(medicineModel);
        Utils.styleTable(medicineTable);

        infoLabel = new JLabel("Select a medicine to see its price and stock.");
        infoLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 0, 0));

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBorder(BorderFactory.createTitledBorder("Available Medicines"));
        leftPanel.add(new JScrollPane(medicineTable), BorderLayout.CENTER);
        leftPanel.add(infoLabel, BorderLayout.SOUTH);

        // RIGHT section = shopping cart 
        cartModel = Utils.createModel(new String[] { "Medicine", "Price", "Quantity", "Subtotal" });
        cartTable = new JTable(cartModel);
        Utils.styleTable(cartTable);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder("Shopping Cart"));
        rightPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(640);
        splitPane.setResizeWeight(0.6);
        splitPane.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        add(splitPane, BorderLayout.CENTER);

        //BOTTOM section = adding to cart, totals and check out buttons 
        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
        JButton addButton = new JButton("Add to Cart");
        JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        addPanel.add(new JLabel("Quantity:"));
        addPanel.add(quantitySpinner);
        addPanel.add(addButton);

        totalLabel = new JLabel("TOTAL: R 0.00", SwingConstants.RIGHT);
        totalLabel.setFont(new Font(Utils.FONT_NAME, Font.BOLD, 22));
        totalLabel.setForeground(Utils.HEADER_COLOR);

        JButton removeButton = new JButton("Remove");
        JButton changeButton = new JButton("Change Quantity");
        JButton clearButton = new JButton("Clear Cart");
        JButton checkoutButton = new JButton("Checkout");
        checkoutButton.setFont(new Font(Utils.FONT_NAME, Font.BOLD, 14));
        checkoutButton.setMargin(new Insets(6, 20, 6, 20));
        JPanel cartButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        cartButtonPanel.add(removeButton);
        cartButtonPanel.add(changeButton);
        cartButtonPanel.add(clearButton);
        cartButtonPanel.add(checkoutButton);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 5, 10));
        bottomPanel.add(addPanel, BorderLayout.WEST);
        bottomPanel.add(totalLabel, BorderLayout.CENTER);
        bottomPanel.add(cartButtonPanel, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        // Button actions 
        searchButton.addActionListener(e -> searchMedicines());
        searchField.addActionListener(e -> searchMedicines());       // Enter key
        showAllButton.addActionListener(e -> {
            searchField.setText("");
            searchMedicines();
        });
        addButton.addActionListener(e -> addToCart());
        removeButton.addActionListener(e -> removeFromCart());
        changeButton.addActionListener(e -> changeQuantity());
        clearButton.addActionListener(e -> clearCart());
        checkoutButton.addActionListener(e -> checkout());

        // Allows details of the selected medicine to previewed below
        medicineTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedInfo();
            }
        });

        // Double click to add to cart
        medicineTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    addToCart();
                }
            }
        });

        // Display the medicines when the screen opens
        searchMedicines();
    }

    private void logout() {
        if (Utils.confirm("Are you sure you want to logout? Anything in the cart will be lost.")) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }

    // SEARCH / STOCK CHECK

    // Search the medicines by info
    private void searchMedicines() {
        medicineModel.setRowCount(0);
        String pattern = "%" + searchField.getText().trim() + "%";

        String sql = "SELECT medicine_id, name, company, medicine_type, price, quantity_in_stock, expiry_date "
                + "FROM medicines WHERE name LIKE ? OR company LIKE ? OR medicine_type LIKE ? "
                + "ORDER BY name";

        try (Connection connection = DB.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Object[] row = new Object[7];
                row[0] = rs.getInt("medicine_id");
                row[1] = rs.getString("name");
                row[2] = rs.getString("company");
                row[3] = rs.getString("medicine_type");
                row[4] = Utils.formatMoney(rs.getDouble("price"));
                row[5] = rs.getInt("quantity_in_stock");
                row[6] = rs.getDate("expiry_date");
                medicineModel.addRow(row);
            }
            infoLabel.setText(medicineModel.getRowCount() + " medicine(s) found.");

        } catch (SQLException e) {
            e.printStackTrace();
            Utils.showError("Could not search the medicines.\n" + e.getMessage());
        }
    }

    // Shows price, stock and expiry status of the selected medicine
    private void showSelectedInfo() {
        int row = medicineTable.getSelectedRow();
        if (row == -1) {
            return;
        }
        String text = medicineModel.getValueAt(row, 1) + "  |  Price: " + medicineModel.getValueAt(row, 4)
                + "  |  Available: " + medicineModel.getValueAt(row, 5);

        LocalDate expiry = LocalDate.parse(medicineModel.getValueAt(row, 6).toString());
        if (expiry.isBefore(LocalDate.now())) {
            text = text + "  |  EXPIRED - cannot be sold";
        }
        infoLabel.setText(text);
    }


    // CART

    // Add the selected medicine to the cart
    private void addToCart() {
        int row = medicineTable.getSelectedRow();
        if (row == -1) {
            Utils.showError("Please select a medicine.");
            return;
        }
        int medicineId = Integer.parseInt(medicineModel.getValueAt(row, 0).toString());
        int quantity = (Integer) quantitySpinner.getValue();

        // Get the latest price and stock from the database (another cashier may have sold some)
        String sql = "SELECT name, price, quantity_in_stock, expiry_date FROM medicines WHERE medicine_id = ?";

        try (Connection connection = DB.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, medicineId);
            ResultSet rs = ps.executeQuery();

            // Check if the medicine exists
            if (!rs.next()) {
                Utils.showError("That medicine no longer exists.");
                searchMedicines();
                return;
            }
            String name = rs.getString("name");
            double price = rs.getDouble("price");
            int stock = rs.getInt("quantity_in_stock");
            Date expiryDate = rs.getDate("expiry_date");

            // Prevent selling expired medicine
            if (expiryDate.toLocalDate().isBefore(LocalDate.now())) {
                Utils.showError(name + " has expired and cannot be sold.");
                return;
            }

            // If it is already in the cart, update the quantity instead of adding a new line
            CartItem existing = null;
            for (CartItem item : cart) {
                if (item.medicineId == medicineId) {
                    existing = item;
                }
            }
            int alreadyInCart = 0;
            if (existing != null) {
                alreadyInCart = existing.quantity;
            }

            // Do not allow more than the stock
            if (alreadyInCart + quantity > stock) {
                Utils.showError("Not enough stock available.\nIn stock: " + stock
                        + ", already in cart: " + alreadyInCart);
                return;
            }

            if (existing != null) {
                existing.quantity = existing.quantity + quantity;
            } else {
                cart.add(new CartItem(medicineId, name, price, quantity));
            }
            refreshCart();
            quantitySpinner.setValue(1);

        } catch (SQLException e) {
            e.printStackTrace();
            Utils.showError("Could not add the medicine to the cart.\n" + e.getMessage());
        }
    }

    // Change the quantity of the selected cart item
    private void changeQuantity() {
        int row = cartTable.getSelectedRow();
        if (row == -1) {
            Utils.showError("Please select an item in the cart.");
            return;
        }
        CartItem item = cart.get(row);

        String input = JOptionPane.showInputDialog(this, "New quantity for " + item.name + ":", item.quantity);
        if (input == null) {
            return;      // cancelled
        }
        if (!Utils.isInt(input) || Integer.parseInt(input.trim()) <= 0) {
            Utils.showError("Please enter a whole number greater than 0. Use Remove to take the item out.");
            return;
        }
        int newQuantity = Integer.parseInt(input.trim());

        // Check the stock again
        String sql = "SELECT quantity_in_stock FROM medicines WHERE medicine_id = ?";

        try (Connection connection = DB.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, item.medicineId);
            ResultSet rs = ps.executeQuery();

            if (rs.next() && newQuantity > rs.getInt("quantity_in_stock")) {
                Utils.showError("Not enough stock available. Only " + rs.getInt("quantity_in_stock") + " in stock.");
                return;
            }
            item.quantity = newQuantity;
            refreshCart();

        } catch (SQLException e) {
            e.printStackTrace();
            Utils.showError("Could not check the stock.\n" + e.getMessage());
        }
    }

    // Remove the selected item from cart
    private void removeFromCart() {
        int row = cartTable.getSelectedRow();
        if (row == -1) {
            Utils.showError("Please select an item in the cart.");
            return;
        }
        cart.remove(row);
        refreshCart();
    }

    private void clearCart() {
        if (cart.isEmpty()) {
            return;
        }
        if (Utils.confirm("Remove everything from the cart?")) {
            cart.clear();
            refreshCart();
        }
    }

    // Gets the total of the cart (quantity x price for every item)
    private double getCartTotal() {
        double total = 0;
        for (CartItem item : cart) {
            total = total + item.getSubtotal();
        }
        return Math.round(total * 100) / 100.0;
    }

    // Redraws the cart table and the total
    private void refreshCart() {
        cartModel.setRowCount(0);
        for (CartItem item : cart) {
            Object[] row = new Object[4];
            row[0] = item.name;
            row[1] = Utils.formatMoney(item.price);
            row[2] = item.quantity;
            row[3] = Utils.formatMoney(item.getSubtotal());
            cartModel.addRow(row);
        }
        totalLabel.setText("TOTAL: " + Utils.formatMoney(getCartTotal()));
    }

    // CHECKOUT
   

    // Saves the sale in the database using a transaction, then shows the bill
    private void checkout() {
        // The cart must not be empty
        if (cart.isEmpty()) {
            Utils.showError("The cart is empty. Please add medicines first.");
            return;
        }

        double total = getCartTotal();
        if (!Utils.confirm("Complete this sale for " + Utils.formatMoney(total) + "?")) {
            return;
        }

        Connection connection = null;
        try {
            connection = DB.getConnection();

            // Start the transaction: everything is saved together or nothing is saved
            connection.setAutoCommit(false);

            // Create the sale first so we can use the generated sale ID
            PreparedStatement salePs = connection.prepareStatement(
                    "INSERT INTO sales (total_amount, user_id) VALUES (?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            salePs.setDouble(1, total);
            salePs.setInt(2, userId);
            salePs.executeUpdate();

            ResultSet keys = salePs.getGeneratedKeys();
            if (!keys.next()) {
                throw new SQLException("Could not get the new sale ID.");
            }
            int saleId = keys.getInt(1);

            // One statement to save a bill line, one to reduce the stock
            PreparedStatement itemPs = connection.prepareStatement(
                    "INSERT INTO sale_items (sale_id, medicine_id, quantity_sold, price_at_sale) VALUES (?, ?, ?, ?)");
            PreparedStatement stockPs = connection.prepareStatement(
                    "UPDATE medicines SET quantity_in_stock = quantity_in_stock - ? "
                    + "WHERE medicine_id = ? AND quantity_in_stock >= ?");

            for (CartItem item : cart) {
                // Save the line item
                itemPs.setInt(1, saleId);
                itemPs.setInt(2, item.medicineId);
                itemPs.setInt(3, item.quantity);
                itemPs.setDouble(4, item.price);
                itemPs.executeUpdate();

                // Reduce the stock after a successful sale
                // (the "quantity_in_stock >= ?" part makes sure it never goes below zero)
                stockPs.setInt(1, item.quantity);
                stockPs.setInt(2, item.medicineId);
                stockPs.setInt(3, item.quantity);
                int rowsChanged = stockPs.executeUpdate();
                if (rowsChanged == 0) {
                    throw new SQLException("Not enough stock available for " + item.name + ".");
                }
            }

            // Get the sale date that the database saved, for the bill
            PreparedStatement datePs = connection.prepareStatement("SELECT sale_date FROM sales WHERE sale_id = ?");
            datePs.setInt(1, saleId);
            ResultSet dateRs = datePs.executeQuery();
            dateRs.next();
            Timestamp saleDate = dateRs.getTimestamp("sale_date");

            // Everything worked, so save the changes
            connection.commit();

            // Build the bill text before the cart is cleared
            String billText = makeBill(saleId, saleDate, total);

            cart.clear();
            refreshCart();
            searchMedicines();          // show the new stock quantities

            Utils.showInfo("Sale completed successfully.");
            showBill(billText, saleId);

        } catch (SQLException e) {
            e.printStackTrace();
            // Something went wrong, so undo everything that was done in this sale
            try {
                if (connection != null) {
                    connection.rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            Utils.showError("The sale could not be completed. Nothing was saved.\n" + e.getMessage());
            searchMedicines();
        } finally {
            try {
                if (connection != null) {
                    connection.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // BILL

    // A line of the same character (used for the lines on the bill)
    private String makeLine(char c) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < 47; i++) {
            line.append(c);
        }
        return line.toString();
    }

    // Builds the text of the bill from the items in the cart
    private String makeBill(int saleId, Timestamp saleDate, double total) {
        StringBuilder bill = new StringBuilder();

        bill.append(makeLine('=')).append("\n");
        bill.append("             HEALTHFIRST PHARMACY\n");
        bill.append(makeLine('=')).append("\n");
        bill.append("Sale ID : ").append(saleId).append("\n");
        bill.append("Date    : ").append(Utils.formatDateTime(saleDate)).append("\n");
        bill.append("Cashier : ").append(cashierName).append("\n");
        bill.append(makeLine('-')).append("\n");
        bill.append(String.format("%-20s %3s %10s %11s\n", "Medicine", "Qty", "Price", "Subtotal"));
        bill.append(makeLine('-')).append("\n");

        for (CartItem item : cart) {
            // Long names are cut so the columns stay in line
            String name = item.name;
            if (name.length() > 20) {
                name = name.substring(0, 20);
            }
            bill.append(String.format("%-20s %3d %10s %11s\n", name, item.quantity,
                    Utils.formatMoney(item.price), Utils.formatMoney(item.getSubtotal())));
        }

        bill.append(makeLine('-')).append("\n");
        bill.append(String.format("%-20s %26s\n", "TOTAL", Utils.formatMoney(total)));
        bill.append(makeLine('=')).append("\n");
        bill.append("   Thank you for shopping with HealthFirst.\n");
        return bill.toString();
    }

    // Shows the bill in its own window with Print, Save and Close buttons
    private void showBill(String billText, int saleId) {
        JDialog dialog = new JDialog(this, "Bill - Sale " + saleId, true);
        dialog.setSize(520, 560);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JTextArea billArea = new JTextArea(billText);
        billArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        billArea.setEditable(false);
        billArea.setMargin(new Insets(15, 15, 15, 15));
        billArea.setBackground(Color.WHITE);

        JButton printButton = new JButton("Print");
        JButton saveButton = new JButton("Save");
        JButton closeButton = new JButton("Close");
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.add(printButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(closeButton);

        dialog.add(new JScrollPane(billArea), BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        // Print uses the normal Java print dialog
        printButton.addActionListener(e -> {
            try {
                billArea.print();
            } catch (PrinterException ex) {
                ex.printStackTrace();
                Utils.showError("Could not print the bill.\n" + ex.getMessage());
            }
        });
        saveButton.addActionListener(e -> saveBill(billText, saleId, dialog));
        closeButton.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    // Saves the bill as a .txt file
    private void saveBill(String billText, int saleId, JDialog dialog) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Bill");
        chooser.setSelectedFile(new File("bill_" + saleId + ".txt"));

        if (chooser.showSaveDialog(dialog) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".txt")) {
            file = new File(file.getAbsolutePath() + ".txt");
        }
        if (file.exists() && !Utils.confirm("That file already exists. Replace it?")) {
            return;
        }

        try (FileWriter writer = new FileWriter(file)) {
            writer.write(billText.replace("\n", System.lineSeparator()));
            Utils.showInfo("Bill saved to:\n" + file.getAbsolutePath());
        } catch (IOException e) {
            e.printStackTrace();
            Utils.showError("Could not save the bill.\n" + e.getMessage());
        }
    }
}
