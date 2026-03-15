package collegeevent;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoginPage extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin, btnClear;

    public LoginPage() {
        setTitle("College Event Management System - Login");
        setSize(400, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Ensure users table exists before showing login form
        initializeUsersTable();

        // Panel setup
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBackground(new Color(230, 240, 250));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("Login Page", JLabel.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(lblTitle, gbc);

        // Username
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Username:"), gbc);

        gbc.gridx = 1;
        txtUsername = new JTextField(15);
        panel.add(txtUsername, gbc);

        // Password
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1;
        txtPassword = new JPasswordField(15);
        panel.add(txtPassword, gbc);

        // Buttons
        gbc.gridx = 0;
        gbc.gridy = 3;
        btnLogin = new JButton("Login");
        panel.add(btnLogin, gbc);

        gbc.gridx = 1;
        btnClear = new JButton("Clear");
        panel.add(btnClear, gbc);

        // Add panel to frame
        add(panel);

        // Button Actions
        btnLogin.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loginAction();
            }
        });

        btnClear.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                txtUsername.setText("");
                txtPassword.setText("");
            }
        });
    }

    /**
     * Ensure users table exists and insert a default admin user
     */
    private void initializeUsersTable() {
        try (Connection conn = DBConnection.getConnection()) {
            Statement stmt = conn.createStatement();

            // Create users table if not exists
            String createTable = "CREATE TABLE IF NOT EXISTS users (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "username VARCHAR(50) NOT NULL UNIQUE," +
                    "password VARCHAR(100) NOT NULL," +
                    "role VARCHAR(20) DEFAULT 'admin')";
            stmt.executeUpdate(createTable);

            // Insert default admin if table empty
            String insertAdmin = "INSERT INTO users (username, password, role) " +
                    "SELECT 'admin', 'admin123', 'admin' " +
                    "WHERE NOT EXISTS (SELECT 1 FROM users WHERE username='admin')";
            stmt.executeUpdate(insertAdmin);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Init Error: " + ex.getMessage());
        }
    }

    /**
     * Handle login validation
     */
    private void loginAction() {
        String username = txtUsername.getText().trim();
        String password = String.valueOf(txtPassword.getPassword()).trim();

        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT role FROM users WHERE username=? AND password=?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, username);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String role = rs.getString("role");
                JOptionPane.showMessageDialog(this, "Login Successful! Role: " + role,
                        "Success", JOptionPane.INFORMATION_MESSAGE);

                dispose(); // close login page

                // Open MainMenu (later you can customize per role)
                new MainMenu().setVisible(true);

            } else {
                JOptionPane.showMessageDialog(this,
                        "Invalid Username or Password", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginPage().setVisible(true);
        });
    }
}
