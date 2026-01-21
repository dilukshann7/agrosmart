package Interfaces;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class Buyer extends javax.swing.JFrame {
    
    private int userId;
    private List<Integer> availableHarvestIds = new ArrayList<>();
    private List<Integer> cartHarvestIds = new ArrayList<>();
    private List<Double> cartUnitPrices = new ArrayList<>();
    
    public Buyer(int userId) {
        this.userId = userId;
        initComponents();
        styleTable();
        loadAvailableProducts();
        setupListeners();
    }
    
    private void setupListeners() {
        LogOutButton.addActionListener(evt -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                new LoginForm().setVisible(true);
                this.dispose();
            }
        });
    }
    
    private void styleTable() {
        ProductsAvailableToBuyTable.setRowHeight(28);
        ProductsAvailableToBuyTable.setFont(new java.awt.Font("Geist", 0, 14));
        ProductsAvailableToBuyTable.getTableHeader().setFont(new java.awt.Font("Geist", 1, 14));
        ProductsAvailableToBuyTable.getTableHeader().setBackground(new java.awt.Color(88, 129, 87));
        ProductsAvailableToBuyTable.getTableHeader().setForeground(new java.awt.Color(255, 255, 255));
        ProductsAvailableToBuyTable.setBackground(new java.awt.Color(255, 255, 255));
        ProductsAvailableToBuyTable.setSelectionBackground(new java.awt.Color(163, 177, 138));
        ProductsAvailableToBuyTable.setSelectionForeground(new java.awt.Color(0, 0, 0));
        ProductsAvailableToBuyTable.setShowGrid(true);
        ProductsAvailableToBuyTable.setGridColor(new java.awt.Color(218, 215, 205));
        
        CartTable.setRowHeight(28);
        CartTable.setFont(new java.awt.Font("Geist", 0, 14));
        CartTable.getTableHeader().setFont(new java.awt.Font("Geist", 1, 14));
        CartTable.getTableHeader().setBackground(new java.awt.Color(88, 129, 87));
        CartTable.getTableHeader().setForeground(new java.awt.Color(255, 255, 255));
        CartTable.setBackground(new java.awt.Color(255, 255, 255));
        CartTable.setSelectionBackground(new java.awt.Color(163, 177, 138));
        CartTable.setSelectionForeground(new java.awt.Color(0, 0, 0));
        CartTable.setShowGrid(true);
        CartTable.setGridColor(new java.awt.Color(218, 215, 205));
        
        CartTable.getModel().addTableModelListener(e -> {
            if (e.getType() == javax.swing.event.TableModelEvent.UPDATE && e.getColumn() == 3) {
                return;
            }
            javax.swing.SwingUtilities.invokeLater(() -> updateCartTotal());
        });
    }
    
    private void loadAvailableProducts() {
        DefaultTableModel model = (DefaultTableModel) ProductsAvailableToBuyTable.getModel();
        model.setRowCount(0);
        availableHarvestIds.clear();
        
        String query = """
            SELECT 
                h.harvest_id,
                c.crop_name,
                h.quality_grade,
                (h.quantity_kg - IFNULL((SELECT SUM(sold_quantity_kg) FROM order_items WHERE harvest_id = h.harvest_id), 0)) as remaining_stock,
                c.standard_unit_price
            FROM harvests h
            JOIN cultivations cul ON h.cultivation_id = cul.cultivation_id
            JOIN crops c ON cul.crop_id = c.crop_id
            HAVING remaining_stock > 0
        """;
        
        try (Connection conn = Database.Connection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                int harvestId = rs.getInt("harvest_id");
                String cropName = rs.getString("crop_name");
                String grade = rs.getString("quality_grade");
                double stock = rs.getDouble("remaining_stock");
                double price = rs.getDouble("standard_unit_price");
                
                availableHarvestIds.add(harvestId);
                model.addRow(new Object[]{cropName, grade, String.format("%.2f", stock), String.format("%.2f", price)});
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading products: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateCartTotal() {
        DefaultTableModel model = (DefaultTableModel) CartTable.getModel();
        double total = 0;
        
        for (int i = 0; i < model.getRowCount(); i++) {
            try {
                Object qtyObj = model.getValueAt(i, 2);
                double qty = Double.parseDouble(qtyObj.toString());
                
                double unitPrice = cartUnitPrices.get(i);
                double lineTotal = qty * unitPrice;
                
                model.setValueAt(String.format("%.2f", lineTotal), i, 3);
                
                total += lineTotal;
            } catch (NumberFormatException e) {
                
            }
        }
        TotalPayment.setText(String.format("%.2f", total));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        LogOutButton = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jSeparator2 = new javax.swing.JSeparator();
        jLabel8 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        CartTable = new javax.swing.JTable();
        jLabel16 = new javax.swing.JLabel();
        TotalPayment = new javax.swing.JTextField();
        jPanel4 = new javax.swing.JPanel();
        jSeparator1 = new javax.swing.JSeparator();
        jLabel7 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        ProductsAvailableToBuyTable = new javax.swing.JTable();
        jPanel5 = new javax.swing.JPanel();
        ClearCart = new javax.swing.JButton();
        AddToCart = new javax.swing.JButton();
        CompletePurchase = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(58, 90, 64));

        jLabel1.setFont(new java.awt.Font("Geist Black", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("AgroSmart Buyer Portal");

        LogOutButton.setBackground(new java.awt.Color(163, 177, 138));
        LogOutButton.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        LogOutButton.setForeground(new java.awt.Color(0, 0, 0));
        LogOutButton.setText("Logout");
        LogOutButton.setBorder(null);

        jPanel2.setBackground(new java.awt.Color(218, 215, 205));

        jPanel3.setBackground(new java.awt.Color(88, 129, 87));

        jSeparator2.setForeground(new java.awt.Color(0, 0, 0));

        jLabel8.setBackground(new java.awt.Color(0, 0, 0));
        jLabel8.setFont(new java.awt.Font("Geist ExtraBold", 1, 24)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(0, 0, 0));
        jLabel8.setText("Cart & Checkout");

        CartTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Crop", "Grade", "Quantity (Kg)", "Total Price (LKR)"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, true, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(CartTable);
        if (CartTable.getColumnModel().getColumnCount() > 0) {
            CartTable.getColumnModel().getColumn(0).setResizable(false);
            CartTable.getColumnModel().getColumn(1).setResizable(false);
            CartTable.getColumnModel().getColumn(2).setResizable(false);
            CartTable.getColumnModel().getColumn(3).setResizable(false);
        }

        jLabel16.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(0, 0, 0));
        jLabel16.setText("Total Payment (LKR)");

        TotalPayment.setEditable(false);
        TotalPayment.setBackground(new java.awt.Color(255, 255, 255));
        TotalPayment.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        TotalPayment.setForeground(new java.awt.Color(0, 0, 0));
        TotalPayment.setBorder(null);
        TotalPayment.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                TotalPaymentActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(8, 8, 8)
                        .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 302, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(133, 133, 133))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                            .addComponent(jSeparator2))
                        .addContainerGap())))
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 195, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(TotalPayment, javax.swing.GroupLayout.PREFERRED_SIZE, 192, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 460, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel16, javax.swing.GroupLayout.DEFAULT_SIZE, 44, Short.MAX_VALUE)
                    .addComponent(TotalPayment, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        jPanel4.setBackground(new java.awt.Color(88, 129, 87));

        jSeparator1.setForeground(new java.awt.Color(0, 0, 0));

        jLabel7.setBackground(new java.awt.Color(0, 0, 0));
        jLabel7.setFont(new java.awt.Font("Geist ExtraBold", 1, 24)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(0, 0, 0));
        jLabel7.setText("Products Available to Buy");

        ProductsAvailableToBuyTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Crop Name", "Grade", "Stock (Kg)", "Unit Price (LKR)"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(ProductsAvailableToBuyTable);
        if (ProductsAvailableToBuyTable.getColumnModel().getColumnCount() > 0) {
            ProductsAvailableToBuyTable.getColumnModel().getColumn(0).setResizable(false);
            ProductsAvailableToBuyTable.getColumnModel().getColumn(1).setResizable(false);
            ProductsAvailableToBuyTable.getColumnModel().getColumn(2).setResizable(false);
            ProductsAvailableToBuyTable.getColumnModel().getColumn(3).setResizable(false);
        }

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 345, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jSeparator1)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 681, Short.MAX_VALUE))))
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1)
                .addContainerGap())
        );

        jPanel5.setBackground(new java.awt.Color(163, 177, 138));

        ClearCart.setBackground(new java.awt.Color(218, 215, 205));
        ClearCart.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        ClearCart.setForeground(new java.awt.Color(204, 0, 0));
        ClearCart.setText("Clear Cart");
        ClearCart.setBorder(null);
        ClearCart.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        ClearCart.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ClearCartActionPerformed(evt);
            }
        });

        AddToCart.setBackground(new java.awt.Color(88, 129, 87));
        AddToCart.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        AddToCart.setForeground(new java.awt.Color(0, 0, 0));
        AddToCart.setText("Add to Cart");
        AddToCart.setBorder(null);
        AddToCart.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        AddToCart.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                AddToCartActionPerformed(evt);
            }
        });

        CompletePurchase.setBackground(new java.awt.Color(88, 129, 87));
        CompletePurchase.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        CompletePurchase.setForeground(new java.awt.Color(0, 0, 0));
        CompletePurchase.setText("Complete Purchase");
        CompletePurchase.setBorder(null);
        CompletePurchase.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        CompletePurchase.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                CompletePurchaseActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(AddToCart, javax.swing.GroupLayout.PREFERRED_SIZE, 420, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(ClearCart, javax.swing.GroupLayout.PREFERRED_SIZE, 288, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(CompletePurchase, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(AddToCart, javax.swing.GroupLayout.DEFAULT_SIZE, 47, Short.MAX_VALUE)
                    .addComponent(CompletePurchase, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(ClearCart, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 345, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(LogOutButton, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(LogOutButton, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.TRAILING))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void ClearCartActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ClearCartActionPerformed
        DefaultTableModel model = (DefaultTableModel) CartTable.getModel();
        model.setRowCount(0);
        cartHarvestIds.clear();
        cartUnitPrices.clear();
        TotalPayment.setText("");
    }//GEN-LAST:event_ClearCartActionPerformed

    private void AddToCartActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AddToCartActionPerformed
        int selectedRow = ProductsAvailableToBuyTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product to add to cart.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        DefaultTableModel availModel = (DefaultTableModel) ProductsAvailableToBuyTable.getModel();
        DefaultTableModel cartModel = (DefaultTableModel) CartTable.getModel();
        
        int harvestId = availableHarvestIds.get(selectedRow);
        
        if (cartHarvestIds.contains(harvestId)) {
            JOptionPane.showMessageDialog(this, "Item is already in your cart.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        String cropName = availModel.getValueAt(selectedRow, 0).toString();
        String grade = availModel.getValueAt(selectedRow, 1).toString();
        double stock = Double.parseDouble(availModel.getValueAt(selectedRow, 2).toString());
        double price = Double.parseDouble(availModel.getValueAt(selectedRow, 3).toString());
        
        String input = JOptionPane.showInputDialog(this, "Enter Quantity (Kg): (Max " + stock + ")");
        if (input == null || input.isEmpty()) return;
        
        try {
            double qty = Double.parseDouble(input);
            if (qty <= 0) {
                 JOptionPane.showMessageDialog(this, "Quantity must be positive.", "Error", JOptionPane.ERROR_MESSAGE);
                 return;
            }
            if (qty > stock) {
                JOptionPane.showMessageDialog(this, "Quantity cannot exceed available stock.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            cartHarvestIds.add(harvestId);
            cartUnitPrices.add(price);
            cartModel.addRow(new Object[]{cropName, grade, qty, String.format("%.2f", qty * price)});
            updateCartTotal();
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid quantity format.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_AddToCartActionPerformed

    private void CompletePurchaseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CompletePurchaseActionPerformed
        DefaultTableModel cartModel = (DefaultTableModel) CartTable.getModel();
        if (cartModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Cart is empty.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        double totalAmount = 0;
        try {
            String totalText = TotalPayment.getText();
            if (!totalText.isEmpty()) totalAmount = Double.parseDouble(totalText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid total amount.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try (Connection conn = Database.Connection.getConnection()) {
            conn.setAutoCommit(false);
            
            try {
                String orderSql = "INSERT INTO orders (buyer_user_id, total_amount, payment_status) VALUES (?, ?, 'PAID')";
                int orderId = -1;
                
                try (PreparedStatement pstmt = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                    pstmt.setInt(1, userId);
                    pstmt.setDouble(2, totalAmount);
                    pstmt.executeUpdate();
                    
                    try (ResultSet rs = pstmt.getGeneratedKeys()) {
                        if (rs.next()) orderId = rs.getInt(1);
                    }
                }
                
                if (orderId == -1) throw new SQLException("Failed to create order.");
                
                String itemSql = "INSERT INTO order_items (order_id, harvest_id, sold_quantity_kg, unit_price_at_sale, subtotal) VALUES (?, ?, ?, ?, ?)";
                
                try (PreparedStatement pstmt = conn.prepareStatement(itemSql)) {
                    for (int i = 0; i < cartModel.getRowCount(); i++) {
                        int harvestId = cartHarvestIds.get(i);
                        double qty = Double.parseDouble(cartModel.getValueAt(i, 2).toString());
                        double unitPrice = cartUnitPrices.get(i);
                        double subtotal = qty * unitPrice;
                        
                        pstmt.setInt(1, orderId);
                        pstmt.setInt(2, harvestId);
                        pstmt.setDouble(3, qty);
                        pstmt.setDouble(4, unitPrice);
                        pstmt.setDouble(5, subtotal);
                        pstmt.addBatch();
                       
                    }
                    pstmt.executeBatch();
                }
                
                conn.commit();
                JOptionPane.showMessageDialog(this, "Purchase successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                ClearCartActionPerformed(evt);
                loadAvailableProducts(); 
                
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Purchase failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_CompletePurchaseActionPerformed

    private void TotalPaymentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TotalPaymentActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_TotalPaymentActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton AddToCart;
    private javax.swing.JTable CartTable;
    private javax.swing.JButton ClearCart;
    private javax.swing.JButton CompletePurchase;
    private javax.swing.JButton LogOutButton;
    private javax.swing.JTable ProductsAvailableToBuyTable;
    private javax.swing.JTextField TotalPayment;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    // End of variables declaration//GEN-END:variables
}
