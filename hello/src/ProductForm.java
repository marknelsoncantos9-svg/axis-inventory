import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.*;

public class ProductForm extends JFrame {
    
    JTextField txtName, txtQty, txtPrice;
    JTable table;
    DefaultTableModel model;
    Connection conn;
    private final Dashboard dashboard;
    
    // Modern color palette
    Color primaryBlue = new Color(33, 150, 243);
    Color darkBlue = new Color(25, 118, 210);
    Color dangerRed = new Color(244, 67, 54);
    Color lightGray = new Color(248, 249, 250);
    Color borderColor = new Color(230, 230, 230);
    Color textDark = new Color(33, 33, 33);
    Color textGray = new Color(117, 117, 117);
    
    public ProductForm(Dashboard dashboard) {
        this.dashboard = dashboard;
        
        setTitle("ABC Company - Product Management");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1000, 600));
        
        conn = DBConnection.connect();
        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(lightGray);
        
        // Header
        mainPanel.add(createHeader(), BorderLayout.NORTH);
        
        // Content
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(lightGray);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 30, 30));
        
        // Form panel
        contentPanel.add(createFormPanel(), BorderLayout.NORTH);
        
        // Table panel
        contentPanel.add(createTablePanel(), BorderLayout.CENTER);
        
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        add(mainPanel);
        
        loadData();
    }
    
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, borderColor),
            BorderFactory.createEmptyBorder(15, 30, 15, 30)
        ));
        
        // Back button and title
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        leftPanel.setOpaque(false);
        
        JButton backBtn = createIconButton("←", "Back to Dashboard");
        backBtn.addActionListener(e -> {
            dashboard.setVisible(true);
            dispose();
        });
        leftPanel.add(backBtn);
        
        JLabel titleLabel = new JLabel("Product Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(primaryBlue);
        leftPanel.add(titleLabel);
        
        header.add(leftPanel, BorderLayout.WEST);
        
        return header;
    }
    
    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel();
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(borderColor, 1),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));
        formPanel.setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 10, 8, 10);
        
        // Product Name
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.2;
        JLabel nameLabel = new JLabel("Product Name *");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nameLabel.setForeground(textDark);
        formPanel.add(nameLabel, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.8;
        txtName = createStyledTextField();
        formPanel.add(txtName, gbc);
        
        // Quantity
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.2;
        JLabel qtyLabel = new JLabel("Quantity *");
        qtyLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        qtyLabel.setForeground(textDark);
        formPanel.add(qtyLabel, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.8;
        txtQty = createStyledTextField();
        formPanel.add(txtQty, gbc);
        
        // Price
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.2;
        JLabel priceLabel = new JLabel("Price (₱) *");
        priceLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        priceLabel.setForeground(textDark);
        formPanel.add(priceLabel, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.8;
        txtPrice = createStyledTextField();
        formPanel.add(txtPrice, gbc);
        
        // Buttons
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 10, 10, 10);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);
        
        JButton addBtn = createGradientButton("ADD PRODUCT", primaryBlue, darkBlue);
        JButton deleteBtn = createGradientButton("DELETE PRODUCT", dangerRed, new Color(211, 47, 47));
        JButton clearBtn = createOutlineButton("CLEAR", textGray);
        
        addBtn.addActionListener(e -> addProduct());
        deleteBtn.addActionListener(e -> deleteProduct());
        clearBtn.addActionListener(e -> clearFields());
        
        buttonPanel.add(addBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(clearBtn);
        
        formPanel.add(buttonPanel, gbc);
        
        return formPanel;
    }
    
    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(borderColor, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Table header
        JLabel tableTitle = new JLabel("Current Inventory");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tableTitle.setForeground(textDark);
        tablePanel.add(tableTitle, BorderLayout.NORTH);
        
        // Table
        model = new DefaultTableModel(new String[]{"ID", "Product Name", "Quantity", "Price (₱)", "Total Value"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        table = new JTable(model);
        styleTable(table);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(borderColor));
        scrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        // Table footer with info
        JLabel infoLabel = new JLabel("Click on any row to load product details");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        infoLabel.setForeground(textGray);
        infoLabel.setBorder(BorderFactory.createEmptyBorder(10, 5, 0, 0));
        tablePanel.add(infoLabel, BorderLayout.SOUTH);
        
        // Table click listener
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    txtName.setText(model.getValueAt(row, 1).toString());
                    txtQty.setText(model.getValueAt(row, 2).toString());
                    txtPrice.setText(model.getValueAt(row, 3).toString().replace("₱ ", ""));
                }
            }
        });
        
        return tablePanel;
    }
    
    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(borderColor, 1),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        return field;
    }
    
    private JButton createGradientButton(String text, Color color1, Color color2) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, color1, getWidth(), 0, color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        
        // Hover effect
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setForeground(new Color(255, 255, 200));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setForeground(Color.WHITE);
            }
        });
        
        return btn;
    }
    
    private JButton createOutlineButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(color);
        btn.setBackground(Color.WHITE);
        btn.setBorder(BorderFactory.createLineBorder(borderColor, 1));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(250, 250, 250));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(Color.WHITE);
            }
        });
        
        return btn;
    }
    
    private JButton createIconButton(String text, String tooltip) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btn.setForeground(primaryBlue);
        btn.setBackground(Color.WHITE);
        btn.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setToolTipText(tooltip);
        
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(240, 240, 240));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(Color.WHITE);
            }
        });
        
        return btn;
    }
    
    private void styleTable(JTable t) {
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        t.setRowHeight(35);
        t.setSelectionBackground(new Color(227, 242, 253));
        t.setSelectionForeground(textDark);
        t.setGridColor(borderColor);
        t.setShowGrid(true);
        
        // Table header styling
        JTableHeader header = t.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(lightGray);
        header.setForeground(textDark);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, primaryBlue));
        
        // Column widths
        t.getColumnModel().getColumn(0).setPreferredWidth(50);
        t.getColumnModel().getColumn(1).setPreferredWidth(300);
        t.getColumnModel().getColumn(2).setPreferredWidth(100);
        t.getColumnModel().getColumn(3).setPreferredWidth(100);
        t.getColumnModel().getColumn(4).setPreferredWidth(120);
    }
    
    private void addProduct() {
        String name = txtName.getText().trim();
        String qtyStr = txtQty.getText().trim();
        String priceStr = txtPrice.getText().trim();
        
        if (name.isEmpty() || qtyStr.isEmpty() || priceStr.isEmpty()) {
            ModernPopup.showWarning(this, "Validation Error", "Please fill in all fields!");
            return;
        }
        
        try {
            int qty = Integer.parseInt(qtyStr);
            double price = Double.parseDouble(priceStr);
            
            if (qty < 0) {
                ModernPopup.showWarning(this, "Validation Error", "Quantity cannot be negative!");
                return;
            }
            
            if (price < 0) {
                ModernPopup.showWarning(this, "Validation Error", "Price cannot be negative!");
                return;
            }
            
            PreparedStatement pst = conn.prepareStatement(
                "INSERT INTO products(product_name, quantity, price) VALUES(?,?,?)"
            );
            pst.setString(1, name);
            pst.setInt(2, qty);
            pst.setDouble(3, price);
            pst.executeUpdate();
            
            ModernPopup.showSuccess(this, "Success", "Product added successfully!");
            
            loadData();
            clearFields();
            
            // Refresh dashboard stats
            if (dashboard != null) {
                dashboard.loadDashboardData();
            }
            
        } catch (SQLException | NumberFormatException ex) {
            ModernPopup.showError(this, "Error", "Invalid input or database error!");
        }
    }
    
    private void deleteProduct() {
        int row = table.getSelectedRow();
        if (row == -1) {
            ModernPopup.showWarning(this, "No Selection", "Please select a product to delete!");
            return;
        }
        
        int id = Integer.parseInt(model.getValueAt(row, 0).toString());
        String productName = model.getValueAt(row, 1).toString();
        
        boolean confirm = ModernPopup.showConfirm(this, "Confirm Delete", "Are you sure you want to delete\n" + productName + "?");
        
        if (confirm) {
            try {
                PreparedStatement pst = conn.prepareStatement(
                    "DELETE FROM products WHERE id=?"
                );
                pst.setInt(1, id);
                pst.executeUpdate();
                
                ModernPopup.showSuccess(this, "Deleted", "Product deleted successfully!");
                
                loadData();
                clearFields();
                
                // Refresh dashboard stats
                if (dashboard != null) {
                    dashboard.loadDashboardData();
                }
                
            } catch (SQLException ex) {
                ModernPopup.showError(this, "Error", "Delete failed: " + ex.getMessage());
            }
        }
    }
    
    private void clearFields() {
        txtName.setText("");
        txtQty.setText("");
        txtPrice.setText("");
        table.clearSelection();
    }
    
    private void loadData() {
        try {
            model.setRowCount(0);
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM products ORDER BY id");
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("product_name");
                int qty = rs.getInt("quantity");
                double price = rs.getDouble("price");
                double total = qty * price;
                
                model.addRow(new Object[]{id, name, qty, String.format("₱ %.2f", price), String.format("₱ %.2f", total)});
            }
            
        } catch (SQLException e) {
            System.out.println("Error loading data: " + e.getMessage());
            ModernPopup.showError(this, "Database Error", "Error loading products from database!");
        }
    }
    
    // Custom scrollbar UI
    class ModernScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            this.thumbColor = primaryBlue;
            this.trackColor = lightGray;
        }
        
        @Override
        protected JButton createDecreaseButton(int orientation) {
            return createZeroButton();
        }
        
        @Override
        protected JButton createIncreaseButton(int orientation) {
            return createZeroButton();
        }
        
        private JButton createZeroButton() {
            JButton button = new JButton();
            button.setPreferredSize(new Dimension(0, 0));
            return button;
        }
    }
}