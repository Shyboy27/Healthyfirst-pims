
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

// The queries for the four admin reports.
public class ReportService {

    // If no From date was typed, use a very early date so every sale is included
    private static Date fixFrom(Date from) {
        if (from == null) {
            return Date.valueOf("2000-01-01");
        }
        return from;
    }

    // If no To date was typed, use a very late date so every sale is included
    private static Date fixTo(Date to) {
        if (to == null) {
            return Date.valueOf("2999-12-31");
        }
        return to;
    }

    // REPORT 1 (Sales report)
    // Lists each sale with the cashier who made it and the total amount.
    public static DefaultTableModel getSalesReport(Date from, Date to) {
        DefaultTableModel model = Utils.createModel(new String[] {
                "Sale ID", "Sale Date", "Cashier", "Total Amount" });

        String sql = "SELECT s.sale_id, s.sale_date, u.full_name, s.total_amount "
                + "FROM sales s JOIN users u ON s.user_id = u.user_id "
                + "WHERE DATE(s.sale_date) BETWEEN ? AND ? "
                + "ORDER BY s.sale_date DESC";

        try (Connection connection = DB.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setDate(1, fixFrom(from));
            ps.setDate(2, fixTo(to));
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Object[] row = new Object[4];
                row[0] = rs.getInt("sale_id");
                row[1] = Utils.formatDateTime(rs.getTimestamp("sale_date"));
                row[2] = rs.getString("full_name");
                row[3] = Utils.formatMoney(rs.getDouble("total_amount"));
                model.addRow(row);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            Utils.showError("Could not load the sales report.\n" + e.getMessage());
        }
        return model;
    }

    // Summary line- number of sales and the total amount
    public static String getSalesSummary(Date from, Date to) {
        String sql = "SELECT COUNT(*), COALESCE(SUM(total_amount), 0) FROM sales "
                + "WHERE DATE(sale_date) BETWEEN ? AND ?";

        try (Connection connection = DB.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setDate(1, fixFrom(from));
            ps.setDate(2, fixTo(to));
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return "Number of sales: " + rs.getInt(1)
                        + "     |     Total sales amount: " + Utils.formatMoney(rs.getDouble(2));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            Utils.showError("Could not load the sales summary.\n" + e.getMessage());
        }
        return " ";
    }

    // REPORT 2 (Item-wise report)
    // Adds up sale_items for each medicine: units sold and revenue (best sellers first).
    public static DefaultTableModel getItemWiseReport(Date from, Date to) {
        DefaultTableModel model = Utils.createModel(new String[] {
                "Medicine", "Quantity Sold", "Revenue" });

        String sql = "SELECT m.name, SUM(si.quantity_sold) AS total_quantity, "
                + "SUM(si.quantity_sold * si.price_at_sale) AS revenue "
                + "FROM sale_items si "
                + "JOIN sales s ON si.sale_id = s.sale_id "
                + "JOIN medicines m ON si.medicine_id = m.medicine_id "
                + "WHERE DATE(s.sale_date) BETWEEN ? AND ? "
                + "GROUP BY m.medicine_id, m.name "
                + "ORDER BY total_quantity DESC, revenue DESC";

        try (Connection connection = DB.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setDate(1, fixFrom(from));
            ps.setDate(2, fixTo(to));
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Object[] row = new Object[3];
                row[0] = rs.getString("name");
                row[1] = rs.getInt("total_quantity");
                row[2] = Utils.formatMoney(rs.getDouble("revenue"));
                model.addRow(row);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            Utils.showError("Could not load the item-wise report.\n" + e.getMessage());
        }
        return model;
    }

    // REPORT 3 (Low stock report)
    // Medicines where the stock is at or below the reorder level.
    public static DefaultTableModel getLowStockReport() {
        DefaultTableModel model = Utils.createModel(new String[] {
                "Medicine", "Company", "Current Stock", "Reorder Level", "Supplier" });

        String sql = "SELECT m.name, m.company, m.quantity_in_stock, m.reorder_level, s.name AS supplier_name "
                + "FROM medicines m LEFT JOIN suppliers s ON m.supplier_id = s.supplier_id "
                + "WHERE m.quantity_in_stock <= m.reorder_level "
                + "ORDER BY m.quantity_in_stock, m.name";

        try (Connection connection = DB.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Object[] row = new Object[5];
                row[0] = rs.getString("name");
                row[1] = rs.getString("company");
                row[2] = rs.getInt("quantity_in_stock");
                row[3] = rs.getInt("reorder_level");
                row[4] = rs.getString("supplier_name");
                model.addRow(row);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            Utils.showError("Could not load the low stock report.\n" + e.getMessage());
        }
        return model;
    }

    // REPORT 4 (Expiry report)
    // Two lists: medicines expiring within the next month, and medicines that already expired.

    // Has'nt expired yet, but expires today or within the next month
    public static DefaultTableModel getExpiringSoonReport() {
        String sql = "SELECT m.name, m.company, m.expiry_date, m.quantity_in_stock, s.name AS supplier_name "
                + "FROM medicines m LEFT JOIN suppliers s ON m.supplier_id = s.supplier_id "
                + "WHERE m.expiry_date >= CURDATE() AND m.expiry_date <= DATE_ADD(CURDATE(), INTERVAL 1 MONTH) "
                + "ORDER BY m.expiry_date";
        return getExpiryList(sql);
    }

    // Expiry date is before today
    public static DefaultTableModel getExpiredReport() {
        String sql = "SELECT m.name, m.company, m.expiry_date, m.quantity_in_stock, s.name AS supplier_name "
                + "FROM medicines m LEFT JOIN suppliers s ON m.supplier_id = s.supplier_id "
                + "WHERE m.expiry_date < CURDATE() "
                + "ORDER BY m.expiry_date";
        return getExpiryList(sql);
    }

    // Both expiry queries return the same columns 
    private static DefaultTableModel getExpiryList(String sql) {
        DefaultTableModel model = Utils.createModel(new String[] {
                "Medicine", "Company", "Expiry Date", "Quantity", "Supplier" });

        try (Connection connection = DB.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Object[] row = new Object[5];
                row[0] = rs.getString("name");
                row[1] = rs.getString("company");
                row[2] = rs.getDate("expiry_date");
                row[3] = rs.getInt("quantity_in_stock");
                row[4] = rs.getString("supplier_name");
                model.addRow(row);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            Utils.showError("Could not load the expiry report.\n" + e.getMessage());
        }
        return model;
    }
}
