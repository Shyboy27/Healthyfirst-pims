

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Enumeration;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import javax.swing.table.DefaultTableModel;

// Small helper methods that are used by more than one screen.
public class Utils {

    // Colours and font used by all the screens so they look the same
    public static final Color HEADER_COLOR = new Color(0, 105, 92);
    public static final String FONT_NAME = "Segoe UI";

    // hashes a password using SHA-256. Returns the hash as a hex string.
    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 is not available", e);
        }
    }

    // validation 

    public static boolean isEmpty(String text) {
        return text == null || text.trim().isEmpty();
    }

    public static boolean isInt(String text) {
        try {
            Integer.parseInt(text.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isDecimal(String text) {
        try {
            new BigDecimal(text.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Turns a date string into a java.sql.Date. Returns null if the text is not a real date.
    public static Date parseDate(String text) {
        if (isEmpty(text)) {
            return null;
        }
        try {
            return Date.valueOf(LocalDate.parse(text.trim()));
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    //  formatting (normal int to currency)

    public static String formatMoney(double amount) {
        return String.format(Locale.US, "R %.2f", amount);
    }

    // formats a java.util.Date into a string like
    public static String formatDateTime(java.util.Date date) {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm").format(date);
    }

    //message dialogs 

    public static void showError(String message) {
        JOptionPane.showMessageDialog(null, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(String message) {
        JOptionPane.showMessageDialog(null, message, "HealthFirst Pharmacy", JOptionPane.INFORMATION_MESSAGE);
    }

    // Asks a Yes/No question. Returns true if the user clicked Yes.
    public static boolean confirm(String message) {
        int choice = JOptionPane.showConfirmDialog(null, message, "Please confirm", JOptionPane.YES_NO_OPTION);
        return choice == JOptionPane.YES_OPTION;
    }

    // Swing helpers 

    // keeps the same font for every Swing component
    public static void setDefaultFont() {
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            if (UIManager.get(key) instanceof FontUIResource) {
                UIManager.put(key, new FontUIResource(FONT_NAME, Font.PLAIN, 13));
            }
        }
    }

    public static DefaultTableModel createModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    // Common look for every JTable
    public static void styleTable(JTable table) {
        table.setRowHeight(24);
        table.setFillsViewportHeight(true);
        table.setGridColor(new Color(220, 220, 220));
        table.setSelectionBackground(new Color(178, 223, 219));
        table.setSelectionForeground(Color.BLACK);
        table.getTableHeader().setFont(new Font(FONT_NAME, Font.BOLD, 13));
        table.getTableHeader().setReorderingAllowed(false);
    }

    // Green header bar used by both dashboards (Admin and Cashier).
    public static JPanel createHeader(String title, String userText, JButton logoutButton) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(HEADER_COLOR);
        header.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font(FONT_NAME, Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);

        JLabel userLabel = new JLabel(userText);
        userLabel.setForeground(Color.WHITE);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightPanel.setOpaque(false);
        rightPanel.add(userLabel);
        rightPanel.add(logoutButton);

        header.add(titleLabel, BorderLayout.WEST);
        header.add(rightPanel, BorderLayout.EAST);
        return header;
    }
}
