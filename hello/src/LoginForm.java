import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;

public class LoginForm extends JFrame {

    JTextField txtUser;
    JPasswordField txtPass;
    JButton btnLogin;
    
    // Modern color palette
    Color primaryBlue = new Color(33, 150, 243);
    Color darkBlue = new Color(25, 118, 210);
    Color textDark = new Color(33, 33, 33);
    Color textGray = new Color(117, 117, 117);

    public LoginForm() {
        setTitle("AXIS - Login");
        setSize(450, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main panel with gradient background
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, primaryBlue, 0, getHeight(), darkBlue);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new GridBagLayout());
        setContentPane(mainPanel);
        
        // Login card panel
        JPanel cardPanel = new JPanel();
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(40, 40, 40, 40)
        ));
        cardPanel.setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 8, 8, 8);
        
        // Logo/Icon placeholder
        JLabel iconLabel = new JLabel("🏪");
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 48));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 20, 0);
        cardPanel.add(iconLabel, gbc);
        
        // Title
        JLabel titleLabel = new JLabel("AXIS");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(primaryBlue);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 5, 0);
        cardPanel.add(titleLabel, gbc);
        
        // Subtitle
        JLabel subtitleLabel = new JLabel("Inventory Management System");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(textGray);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 30, 0);
        cardPanel.add(subtitleLabel, gbc);
        
        // Username field
        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        usernameLabel.setForeground(textDark);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 5, 0);
        cardPanel.add(usernameLabel, gbc);
        
        txtUser = new JTextField();
        txtUser.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUser.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 20, 0);
        cardPanel.add(txtUser, gbc);
        
        // Password field
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        passwordLabel.setForeground(textDark);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 5, 0);
        cardPanel.add(passwordLabel, gbc);
        
        txtPass = new JPasswordField();
        txtPass.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPass.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 30, 0);
        cardPanel.add(txtPass, gbc);
        
        // Login button
        btnLogin = new JButton("SIGN IN");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setBackground(primaryBlue);
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        btnLogin.setFocusPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effect
        btnLogin.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnLogin.setBackground(darkBlue);
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnLogin.setBackground(primaryBlue);
            }
        });
        
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 0, 0);
        cardPanel.add(btnLogin, gbc);
        
        // Demo credentials hint
        JLabel hintLabel = new JLabel("Demo: admin / admin");
        hintLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hintLabel.setForeground(textGray);
        gbc.gridy = 8;
        gbc.insets = new Insets(20, 0, 0, 0);
        cardPanel.add(hintLabel, gbc);
        
        mainPanel.add(cardPanel);
        
        btnLogin.addActionListener(e -> login());
        
        // Add Enter key listener
        txtPass.addActionListener(e -> login());
    }
    
    private void login() {
        String username = txtUser.getText().trim();
        String password = new String(txtPass.getPassword()).trim();
        
        if (username.isEmpty() || password.isEmpty()) {
            ModernPopup.showWarning(this, "Login Error", "Please enter username and password");
            return;
        }
        
        // For demo without database, you can use this:
        if (username.equals("admin") && password.equals("admin")) {
            ModernPopup.showSuccess(this, "Login Successful", "Welcome to Hardware Depot!");
            new Dashboard().setVisible(true);
            dispose();
            return;
        }
        
        // Database authentication (keep your existing DB code)
        try (Connection conn = DBConnection.connect()) {
            String sql = "SELECT * FROM users WHERE username=? AND password=?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, username);
            pst.setString(2, password);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                ModernPopup.showSuccess(this, "Login Successful", "Welcome to Hardware Depot!");
                new Dashboard().setVisible(true);
                dispose();
            } else {
                ModernPopup.showError(this, "Login Failed", "Invalid username or password");
            }
        } catch (Exception e) {
            ModernPopup.showError(this, "Error", "Database Error: " + e.getMessage());
        }
    }
}