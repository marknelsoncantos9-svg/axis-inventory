import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class Dashboard extends JFrame {
    
    JLabel lblTotalProducts, lblTotalQty, lblTotalValue;
    Connection conn;
    
    // Modern color palette
    Color primaryBlue = new Color(33, 150, 243);
    Color successGreen = new Color(76, 175, 80);
    Color warningOrange = new Color(255, 152, 0);
    Color lightGray = new Color(248, 249, 250);
    Color cardBorder = new Color(230, 230, 230);
    Color textDark = new Color(33, 33, 33);
    Color textGray = new Color(117, 117, 117);
    
    public Dashboard() {
        setTitle("AXIS - Dashboard");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));
        
        conn = DBConnection.connect();
        
        // Check and create sales table if it doesn't exist
        createSalesTableIfNotExists();
        
        // Main panel with BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(lightGray);
        
        // Header
        mainPanel.add(createHeader(), BorderLayout.NORTH);
        
        // Content panel
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(lightGray);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        // Stats cards
        contentPanel.add(createStatsPanel(), BorderLayout.NORTH);
        
        // Quick actions
        contentPanel.add(createQuickActionsPanel(), BorderLayout.CENTER);
        
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        add(mainPanel);
        
        SwingUtilities.invokeLater(() -> loadDashboardData());
    }
    
    private void createSalesTableIfNotExists() {
        try {
            Statement stmt = conn.createStatement();
            
            // Check if sales table exists
            ResultSet rs = stmt.executeQuery("SHOW TABLES LIKE 'sales'");
            if (!rs.next()) {
                // Create sales table
                String createTableSQL = """
                    CREATE TABLE sales (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        product_id INT NOT NULL,
                        quantity_sold INT NOT NULL,
                        total_amount DECIMAL(10, 2) NOT NULL,
                        sale_date DATETIME NOT NULL,
                        FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
                    )
                    """;
                stmt.execute(createTableSQL);
                System.out.println("Sales table created successfully!");
            }
        } catch (SQLException e) {
            System.out.println("Note: Could not create sales table. Sales reports will show creation instructions.");
        }
    }
    
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, cardBorder),
            BorderFactory.createEmptyBorder(20, 30, 20, 30)
        ));
        
        // Logo and title
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titlePanel.setOpaque(false);
        
        JLabel iconLabel = new JLabel("🏪");
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 28));
        titlePanel.add(iconLabel);
        
        JLabel titleLabel = new JLabel("AXIS");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(primaryBlue);
        titlePanel.add(titleLabel);
        
        header.add(titlePanel, BorderLayout.WEST);
        
        // User info and logout
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        userPanel.setOpaque(false);
        
        JLabel userLabel = new JLabel("👤 Admin");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userLabel.setForeground(textGray);
        userPanel.add(userLabel);
        
        JButton logoutBtn = createStyledButton("LOGOUT", new Color(220, 220, 220), textGray);
        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to logout?", 
                "Logout", 
                JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new LoginForm().setVisible(true);
            }
        });
        userPanel.add(logoutBtn);
        
        header.add(userPanel, BorderLayout.EAST);
        
        return header;
    }
    
    private JPanel createStatsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        statsPanel.setOpaque(false);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
        
        // Create enhanced stat cards with better labels
        JPanel productCard = createEnhancedStatCard("📦", "Total Products", "0", 
            "Total number of unique products in inventory", new Color(33, 150, 243));
        JPanel stockCard = createEnhancedStatCard("📊", "Total Stock", "0", 
            "Total quantity of all products combined", new Color(76, 175, 80));
        JPanel valueCard = createEnhancedStatCard("💰", "Inventory Value", "₱ 0", 
            "Total monetary value of all inventory", new Color(255, 152, 0));
        
        statsPanel.add(productCard);
        statsPanel.add(stockCard);
        statsPanel.add(valueCard);
        
        // Store labels for later updates
        lblTotalProducts = findValueLabel(productCard);
        lblTotalQty = findValueLabel(stockCard);
        lblTotalValue = findValueLabel(valueCard);
        
        return statsPanel;
    }
    
    private JPanel createEnhancedStatCard(String icon, String title, String value, String description, Color accentColor) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(cardBorder, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Add hover effect
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(accentColor, 2),
                    BorderFactory.createEmptyBorder(19, 19, 19, 19)
                ));
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(cardBorder, 1),
                    BorderFactory.createEmptyBorder(20, 20, 20, 20)
                ));
            }
        });
        
        // Icon
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 40));
        card.add(iconLabel, BorderLayout.WEST);
        
        // Text panel with improved layout
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        textPanel.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));
        
        // Title label (bold and larger)
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(textDark);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Value label (very large and bold)
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(accentColor);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        valueLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        
        // Description label (small, gray)
        JLabel descLabel = new JLabel(description);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        descLabel.setForeground(textGray);
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        textPanel.add(titleLabel);
        textPanel.add(valueLabel);
        textPanel.add(descLabel);
        
        card.add(textPanel, BorderLayout.CENTER);
        
        // Store the value label in a client property for later retrieval
        card.putClientProperty("valueLabel", valueLabel);
        
        return card;
    }
    
    private JLabel findValueLabel(JPanel card) {
        // Recursively find the JLabel that holds the value
        for (Component comp : card.getComponents()) {
            if (comp instanceof JPanel panel) {
                for (Component innerComp : panel.getComponents()) {
                    if (innerComp instanceof JLabel label) {
                        Font font = label.getFont();
                        if (font.getSize() == 32) { // Value label has font size 32
                            return label;
                        }
                    }
                }
            }
        }
        return null;
    }
    
    private JPanel createQuickActionsPanel() {
        JPanel actionsPanel = new JPanel();
        actionsPanel.setLayout(new BoxLayout(actionsPanel, BoxLayout.Y_AXIS));
        actionsPanel.setOpaque(false);
        
        // Section title
        JLabel sectionTitle = new JLabel("Quick Actions");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sectionTitle.setForeground(textDark);
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionsPanel.add(sectionTitle);
        
        actionsPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Action buttons grid
        JPanel buttonsGrid = new JPanel(new GridLayout(2, 2, 20, 20));
        buttonsGrid.setOpaque(false);
        
        JButton manageBtn = createActionButton("📦 Manage Products", 
            "Add, edit, and manage your inventory", primaryBlue);
        JButton sellBtn = createActionButton("💸 Sell Items", 
            "Record sales and update stock", successGreen);
        JButton reportBtn = createActionButton("📊 Reports", 
            "View inventory reports and analytics", warningOrange);
        
        manageBtn.addActionListener(e -> {
            new ProductForm(this).setVisible(true);
            this.setVisible(false);
        });
        
        sellBtn.addActionListener(e -> showSellDialog());
        reportBtn.addActionListener(e -> showReportDialog());
        
        buttonsGrid.add(manageBtn);
        buttonsGrid.add(sellBtn);
        buttonsGrid.add(reportBtn);
        
        actionsPanel.add(buttonsGrid);
        
        return actionsPanel;
    }
    
    private void showSellDialog() {
        // Create a dialog for selling items
        JDialog sellDialog = new JDialog(this, "Sell Items", true);
        sellDialog.setSize(500, 450);
        sellDialog.setLocationRelativeTo(this);
        sellDialog.setLayout(new BorderLayout());
        
        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(primaryBlue);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        JLabel headerLabel = new JLabel("💸 Process Sale");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        headerLabel.setForeground(Color.WHITE);
        headerPanel.add(headerLabel);
        sellDialog.add(headerPanel, BorderLayout.NORTH);
        
        // Content panel
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        contentPanel.setBackground(Color.WHITE);
        
        // Product selection
        JPanel selectionPanel = new JPanel(new GridBagLayout());
        selectionPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // Product combo box
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.3;
        JLabel productLabel = new JLabel("Select Product:");
        productLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        selectionPanel.add(productLabel, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        JComboBox<String> productCombo = new JComboBox<>();
        productCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        selectionPanel.add(productCombo, gbc);
        
        // Current stock label
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.3;
        JLabel stockLabel = new JLabel("Current Stock:");
        stockLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        selectionPanel.add(stockLabel, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        JLabel currentStockValue = new JLabel("0");
        currentStockValue.setFont(new Font("Segoe UI", Font.BOLD, 14));
        currentStockValue.setForeground(primaryBlue);
        selectionPanel.add(currentStockValue, gbc);
        
        // Quantity field
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.3;
        JLabel qtyLabel = new JLabel("Quantity to Sell:");
        qtyLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        selectionPanel.add(qtyLabel, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        JTextField qtyField = new JTextField();
        qtyField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        qtyField.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(cardBorder, 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        selectionPanel.add(qtyField, gbc);
        
        // Total price label
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0.3;
        JLabel totalLabel = new JLabel("Total Amount:");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        selectionPanel.add(totalLabel, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        JLabel totalAmountValue = new JLabel("₱ 0.00");
        totalAmountValue.setFont(new Font("Segoe UI", Font.BOLD, 18));
        totalAmountValue.setForeground(successGreen);
        selectionPanel.add(totalAmountValue, gbc);
        
        contentPanel.add(selectionPanel, BorderLayout.CENTER);
        
        // Load products into combo box
        java.util.Map<String, ProductInfo> productMap = new java.util.HashMap<>();
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT id, product_name, quantity, price FROM products WHERE quantity > 0");
            while (rs.next()) {
                String name = rs.getString("product_name");
                productCombo.addItem(name);
                productMap.put(name, new ProductInfo(rs.getInt("id"), rs.getInt("quantity"), rs.getDouble("price")));
            }
        } catch (SQLException ex) {
            System.err.println("Error loading products: " + ex.getMessage());
        }
        
        // Update stock and price when product is selected
        productCombo.addActionListener(e -> {
            String selected = (String) productCombo.getSelectedItem();
            if (selected != null) {
                ProductInfo info = productMap.get(selected);
                if (info != null) {
                    currentStockValue.setText(String.valueOf(info.quantity));
                    currentStockValue.setForeground(info.quantity < 10 ? Color.RED : primaryBlue);
                    
                    // Calculate total when quantity changes
                    try {
                        int qty = Integer.parseInt(qtyField.getText().trim());
                        if (qty > 0 && qty <= info.quantity) {
                            double total = qty * info.price;
                            totalAmountValue.setText(String.format("₱ %.2f", total));
                        } else {
                            totalAmountValue.setText("₱ 0.00");
                        }
                    } catch (NumberFormatException ex) {
                        totalAmountValue.setText("₱ 0.00");
                    }
                }
            }
        });
        
        // Calculate total when quantity changes
        qtyField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                String selected = (String) productCombo.getSelectedItem();
                if (selected != null) {
                    ProductInfo info = productMap.get(selected);
                    if (info != null) {
                        try {
                            int qty = Integer.parseInt(qtyField.getText().trim());
                            if (qty > 0 && qty <= info.quantity) {
                                double total = qty * info.price;
                                totalAmountValue.setText(String.format("₱ %.2f", total));
                            } else if (qty > info.quantity) {
                                totalAmountValue.setText("❌ Insufficient stock!");
                                totalAmountValue.setForeground(Color.RED);
                            } else {
                                totalAmountValue.setText("₱ 0.00");
                                totalAmountValue.setForeground(successGreen);
                            }
                        } catch (NumberFormatException ex) {
                            totalAmountValue.setText("₱ 0.00");
                            totalAmountValue.setForeground(successGreen);
                        }
                    }
                }
            }
        });
        
        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 20));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, cardBorder));
        
        JButton processBtn = new JButton("PROCESS SALE");
        processBtn.setBackground(successGreen);
        processBtn.setForeground(Color.WHITE);
        processBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        processBtn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        processBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JButton cancelBtn = new JButton("CANCEL");
        cancelBtn.setBackground(textGray);
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        cancelBtn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        processBtn.addActionListener(e -> {
            String selected = (String) productCombo.getSelectedItem();
            if (selected == null) {
                JOptionPane.showMessageDialog(sellDialog, "Please select a product!");
                return;
            }
            
            String qtyStr = qtyField.getText().trim();
            if (qtyStr.isEmpty()) {
                JOptionPane.showMessageDialog(sellDialog, "Please enter quantity!");
                return;
            }
            
            try {
                int qty = Integer.parseInt(qtyStr);
                ProductInfo info = productMap.get(selected);
                
                if (qty <= 0) {
                    JOptionPane.showMessageDialog(sellDialog, "Quantity must be greater than 0!");
                    return;
                }
                
                if (qty > info.quantity) {
                    JOptionPane.showMessageDialog(sellDialog, "Insufficient stock! Available: " + info.quantity);
                    return;
                }
                
                // Update database
                PreparedStatement pst = conn.prepareStatement(
                    "UPDATE products SET quantity = quantity - ? WHERE id = ?"
                );
                pst.setInt(1, qty);
                pst.setInt(2, info.id);
                pst.executeUpdate();
                
                // Record sale in sales table
                try {
                    PreparedStatement insertSale = conn.prepareStatement(
                        "INSERT INTO sales (product_id, quantity_sold, total_amount, sale_date) VALUES (?, ?, ?, NOW())"
                    );
                    insertSale.setInt(1, info.id);
                    insertSale.setInt(2, qty);
                    insertSale.setDouble(3, qty * info.price);
                    insertSale.executeUpdate();
                } catch (SQLException ex) {
                    // Show error but continue (stock was updated)
                    JOptionPane.showMessageDialog(sellDialog, 
                        "Stock updated but could not record sale in history.\nError: " + ex.getMessage(),
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
                }
                
                JOptionPane.showMessageDialog(sellDialog, 
                    """
                    Sale processed successfully!
                    
                    Product: %s
                    Quantity: %d
                    Total: ₱ %.2f""".formatted(selected, qty, qty * info.price),
                    "Sale Complete",
                    JOptionPane.INFORMATION_MESSAGE);
                
                sellDialog.dispose();
                loadDashboardData(); // Refresh dashboard
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(sellDialog, "Please enter a valid number!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(sellDialog, "Database error: " + ex.getMessage());
            }
        });
        
        cancelBtn.addActionListener(e -> sellDialog.dispose());
        
        buttonPanel.add(processBtn);
        buttonPanel.add(cancelBtn);
        
        sellDialog.add(contentPanel, BorderLayout.CENTER);
        sellDialog.add(buttonPanel, BorderLayout.SOUTH);
        sellDialog.setVisible(true);
    }
    
    private void showReportDialog() {
        // Create a report dialog
        JDialog reportDialog = new JDialog(this, "Inventory Reports", true);
        reportDialog.setSize(900, 600);
        reportDialog.setLocationRelativeTo(this);
        reportDialog.setLayout(new BorderLayout());
        
        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(primaryBlue);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        JLabel headerLabel = new JLabel("📊 Inventory Reports");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        headerLabel.setForeground(Color.WHITE);
        headerPanel.add(headerLabel);
        reportDialog.add(headerPanel, BorderLayout.NORTH);
        
        // Tabbed pane for different reports
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Report 1: Current Inventory
        tabbedPane.addTab("Current Inventory", createInventoryReportPanel());
        
        // Report 2: Low Stock Items
        tabbedPane.addTab("Low Stock Items", createLowStockReportPanel());
        
        // Report 3: Sales Report (with improved error handling)
        tabbedPane.addTab("Sales Summary", createSalesReportPanel());
        
        // Report 4: Inventory Value by Category
        tabbedPane.addTab("Value Analysis", createValueAnalysisPanel());
        
        reportDialog.add(tabbedPane, BorderLayout.CENTER);
        
        reportDialog.setVisible(true);
    }
    
    private JPanel createInventoryReportPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Table model
        String[] columns = {"ID", "Product Name", "Quantity", "Price", "Total Value"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new JTable(model);
        styleReportTable(table);
        
        // Load data
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT id, product_name, quantity, price FROM products ORDER BY product_name");
            
            int totalItems = 0;
            double totalValue = 0;
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("product_name");
                int qty = rs.getInt("quantity");
                double price = rs.getDouble("price");
                double total = qty * price;
                
                model.addRow(new Object[]{id, name, qty, String.format("₱ %.2f", price), String.format("₱ %.2f", total)});
                totalItems += qty;
                totalValue += total;
            }
            
            // Add summary row
            model.addRow(new Object[]{"---", "TOTAL", totalItems, "---", String.format("₱ %.2f", totalValue)});
            
        } catch (SQLException e) {
            model.addRow(new Object[]{"Error", "Failed to load data", "", "", ""});
        }
        
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createLowStockReportPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Warning message
        JLabel warningLabel = new JLabel("⚠️ Products with low stock (less than 10 units)");
        warningLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        warningLabel.setForeground(Color.RED);
        warningLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panel.add(warningLabel, BorderLayout.NORTH);
        
        // Table model
        String[] columns = {"ID", "Product Name", "Current Stock", "Price", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new JTable(model);
        styleReportTable(table);
        
        // Load low stock items
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                "SELECT id, product_name, quantity, price FROM products WHERE quantity < 10 ORDER BY quantity ASC"
            );
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("product_name");
                int qty = rs.getInt("quantity");
                double price = rs.getDouble("price");
                String status = qty == 0 ? "OUT OF STOCK" : (qty < 5 ? "CRITICAL" : "LOW");
                
                model.addRow(new Object[]{id, name, qty, String.format("₱ %.2f", price), status});
            }
            
            if (model.getRowCount() == 0) {
                model.addRow(new Object[]{"---", "No low stock items", "---", "---", "All stock levels are good"});
            }
            
        } catch (SQLException e) {
            model.addRow(new Object[]{"Error", "Failed to load data", "", "", ""});
        }
        
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createSalesReportPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Table model
        String[] columns = {"Sale ID", "Product", "Quantity", "Total Amount", "Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new JTable(model);
        styleReportTable(table);
        
        // Try to load sales data
        try {
            // First check if sales table exists
            DatabaseMetaData meta = conn.getMetaData();
            ResultSet tables = meta.getTables(null, null, "sales", null);
            
            if (tables.next()) {
                // Sales table exists, load data
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(
                    "SELECT s.id, p.product_name, s.quantity_sold, s.total_amount, s.sale_date " +
                    "FROM sales s JOIN products p ON s.product_id = p.id " +
                    "ORDER BY s.sale_date DESC LIMIT 100"
                );
                
                double totalSales = 0;
                int totalItemsSold = 0;
                
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("product_name");
                    int qty = rs.getInt("quantity_sold");
                    double amount = rs.getDouble("total_amount");
                    String date = rs.getString("sale_date");
                    
                    model.addRow(new Object[]{id, name, qty, String.format("₱ %.2f", amount), date});
                    totalSales += amount;
                    totalItemsSold += qty;
                }
                
                // Add summary
                if (model.getRowCount() > 0) {
                    model.addRow(new Object[]{"---", "TOTAL", totalItemsSold, String.format("₱ %.2f", totalSales), "---"});
                } else {
                    model.addRow(new Object[]{"---", "No sales records found", "---", "---", "Start selling to see records here!"});
                }
            } else {
                // Sales table doesn't exist, show creation instructions
                model.addRow(new Object[]{"---", "⚠️ Sales Table Not Found", "---", "---", "Run this SQL to create:"});
                model.addRow(new Object[]{"---", "CREATE TABLE sales (", "---", "---", "id INT PRIMARY KEY AUTO_INCREMENT,"});
                model.addRow(new Object[]{"---", "product_id INT NOT NULL,", "---", "---", "quantity_sold INT NOT NULL,"});
                model.addRow(new Object[]{"---", "total_amount DECIMAL(10,2),", "---", "---", "sale_date DATETIME,"});
                model.addRow(new Object[]{"---", "FOREIGN KEY (product_id)", "---", "---", "REFERENCES products(id)"});
                model.addRow(new Object[]{"---", ")", "---", "---", "---"});
            }
            
        } catch (SQLException e) {
            model.addRow(new Object[]{"---", "Error: " + e.getMessage(), "---", "---", "Please check database connection"});
        }
        
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createValueAnalysisPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Table model
        String[] columns = {"Product Name", "Quantity", "Unit Price", "Total Value", "Value %"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new JTable(model);
        styleReportTable(table);
        
        // Load data and calculate percentages
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT product_name, quantity, price FROM products");
            
            double grandTotal = 0;
            java.util.List<Object[]> products = new java.util.ArrayList<>();
            
            while (rs.next()) {
                String name = rs.getString("product_name");
                int qty = rs.getInt("quantity");
                double price = rs.getDouble("price");
                double total = qty * price;
                
                products.add(new Object[]{name, qty, price, total});
                grandTotal += total;
            }
            
            // Add rows with percentages
            for (Object[] product : products) {
                String name = (String) product[0];
                int qty = (int) product[1];
                double price = (double) product[2];
                double total = (double) product[3];
                double percentage = grandTotal > 0 ? (total / grandTotal) * 100 : 0;
                
                model.addRow(new Object[]{
                    name, 
                    qty, 
                    String.format("₱ %.2f", price), 
                    String.format("₱ %.2f", total), 
                    String.format("%.1f%%", percentage)
                });
            }
            
            // Add total row
            if (model.getRowCount() > 0) {
                model.addRow(new Object[]{"TOTAL", "", "", String.format("₱ %.2f", grandTotal), "100%"});
            }
            
        } catch (SQLException e) {
            model.addRow(new Object[]{"Error loading data", "", "", "", ""});
        }
        
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void styleReportTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(30);
        table.setSelectionBackground(new Color(227, 242, 253));
        table.setGridColor(cardBorder);
        
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(lightGray);
        header.setForeground(textDark);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, primaryBlue));
    }
    
    private JButton createActionButton(String title, String description, Color color) {
        JButton btn = new JButton();
        btn.setLayout(new BorderLayout());
        btn.setBackground(Color.WHITE);
        btn.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        textPanel.setOpaque(false);
        textPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(textDark);
        
        JLabel descLabel = new JLabel(description);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        descLabel.setForeground(textGray);
        
        textPanel.add(titleLabel);
        textPanel.add(descLabel);
        
        btn.add(textPanel, BorderLayout.CENTER);
        
        // Hover effect
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(250, 250, 250));
                btn.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(color, 1),
                    BorderFactory.createEmptyBorder(15, 20, 15, 20)
                ));
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(Color.WHITE);
                btn.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(new Color(230, 230, 230), 1),
                    BorderFactory.createEmptyBorder(15, 20, 15, 20)
                ));
            }
        });
        
        return btn;
    }
    
    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
    
    public void loadDashboardData() {
        try {
            Statement stmt = conn.createStatement();
            
            // TOTAL PRODUCTS
            ResultSet rs1 = stmt.executeQuery("SELECT COUNT(*) FROM products");
            if (rs1.next()) {
                lblTotalProducts.setText(rs1.getString(1));
            }
            
            // TOTAL QUANTITY
            ResultSet rs2 = stmt.executeQuery("SELECT SUM(quantity) FROM products");
            if (rs2.next()) {
                lblTotalQty.setText(rs2.getString(1) != null ? rs2.getString(1) : "0");
            }
            
            // TOTAL VALUE
            ResultSet rs3 = stmt.executeQuery("SELECT SUM(quantity * price) FROM products");
            if (rs3.next()) {
                lblTotalValue.setText("₱ " + (rs3.getString(1) != null ? rs3.getString(1) : "0"));
            }
            
        } catch (SQLException e) {
            System.out.println("Error loading dashboard: " + e.getMessage());
        }
    }
    
    // Helper class to store product information
    class ProductInfo {
        int id;
        int quantity;
        double price;
        
        ProductInfo(int id, int quantity, double price) {
            this.id = id;
            this.quantity = quantity;
            this.price = price;
        }
    }
}