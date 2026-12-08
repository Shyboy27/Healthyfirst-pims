

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

// Login screen. Checks the username/password and opens the dashboard for the correct user's role.
public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {
        setTitle("HealthFirst Pharmacy - Login");
        setSize(440, 380);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Green banner 
        JPanel banner = new JPanel(new GridLayout(2, 1));
        banner.setBackground(Utils.HEADER_COLOR);
        banner.setBorder(BorderFactory.createEmptyBorder(18, 10, 18, 10));
        JLabel titleLabel = new JLabel("HealthFirst Pharmacy", SwingConstants.CENTER);
        titleLabel.setFont(new Font(Utils.FONT_NAME, Font.BOLD, 26));
        titleLabel.setForeground(Color.WHITE);
        JLabel subtitleLabel = new JLabel("Pharmacy Inventory Management System", SwingConstants.CENTER);
        subtitleLabel.setForeground(Color.WHITE);
        banner.add(titleLabel);
        banner.add(subtitleLabel);
        add(banner, BorderLayout.NORTH);

        // Login form 
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        usernameField = new JTextField(15);
        passwordField = new JPasswordField(15);

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        form.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        form.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        form.add(passwordField, gbc);

        JButton loginButton = new JButton("Login");
        JButton exitButton = new JButton("Exit");
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonPanel.add(loginButton);
        buttonPanel.add(exitButton);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 8, 8, 8);
        form.add(buttonPanel, gbc);

        add(form, BorderLayout.CENTER);

        // Button actions
        loginButton.addActionListener(e -> login());
        exitButton.addActionListener(e -> System.exit(0));

        // Enter also logs in when the user presses Enter in the password field
        getRootPane().setDefaultButton(loginButton);
    }

    // Validates the login details against the users table
    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        // Check that the username and password were entered
        if (username.isEmpty()) {
            Utils.showError("Please enter a username.");
            usernameField.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            Utils.showError("Please enter a password.");
            passwordField.requestFocus();
            return;
        }

        // The password in the database is a SHA-256 hash, so hash what was typed before comparing it to the database.
        String sql = "SELECT user_id, role, full_name FROM users WHERE username = ? AND password = ?";

        try (Connection connection = DB.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, Utils.hashPassword(password));
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int userId = rs.getInt("user_id");
                String role = rs.getString("role");
                String fullName = rs.getString("full_name");

                // The role comes from the database and determines which screen opens
                if (role.equals("Admin")) {
                    new AdminDashboard(userId, fullName).setVisible(true);
                } else {
                    new CashierDashboard(userId, fullName).setVisible(true);
                }
                dispose();
            } else {
                Utils.showError("Invalid username or password.");
                passwordField.setText("");
                passwordField.requestFocus();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            Utils.showError("Could not connect to the database.\n"
                    + "Check that MySQL is running and the settings in DB.java are correct.\n\n"
                    + e.getMessage());
        }
    }
}
