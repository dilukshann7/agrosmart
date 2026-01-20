package Interfaces;

import java.sql.*;
import javax.swing.table.DefaultTableModel;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;

public class Harvests extends javax.swing.JPanel {
    
    private Map<String, Integer> cultivationIdMap = new HashMap<>();
    private Map<String, Double> cultivationUnitPriceMap = new HashMap<>();
    private Map<String, String> cultivationExpDateMap = new HashMap<>();
    private double currentUnitPrice = 0.0;

    public Harvests() {
        initComponents();
        styleTable();
        initializeQualityGrades();
        loadCultivationsCombo();
        loadHarvestsTable();
        setupListeners();
    }
    
    private void styleTable() {
        RecentHarvestTransactionTable.setRowHeight(28);
        RecentHarvestTransactionTable.setFont(new java.awt.Font("Geist", 0, 14));
        RecentHarvestTransactionTable.getTableHeader().setFont(new java.awt.Font("Geist", 1, 14));
        RecentHarvestTransactionTable.getTableHeader().setBackground(new java.awt.Color(88, 129, 87));
        RecentHarvestTransactionTable.getTableHeader().setForeground(new java.awt.Color(255, 255, 255));
        RecentHarvestTransactionTable.setBackground(new java.awt.Color(255, 255, 255));
        RecentHarvestTransactionTable.setSelectionBackground(new java.awt.Color(163, 177, 138));
        RecentHarvestTransactionTable.setSelectionForeground(new java.awt.Color(0, 0, 0));
        RecentHarvestTransactionTable.setShowGrid(true);
        RecentHarvestTransactionTable.setGridColor(new java.awt.Color(218, 215, 205));

        javax.swing.table.DefaultTableCellRenderer renderer = new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    if (row % 2 == 0) {
                        c.setBackground(new java.awt.Color(255, 255, 255));
                    } else {
                        c.setBackground(new java.awt.Color(245, 245, 240));
                    }
                }
                return c;
            }
        };
        
        for (int i = 0; i < RecentHarvestTransactionTable.getColumnCount(); i++) {
            RecentHarvestTransactionTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }
    
    private void initializeQualityGrades() {
        QualitySelect.removeAllItems();
        QualitySelect.addItem("A");
        QualitySelect.addItem("B");
        QualitySelect.addItem("C");
    }
    
    private void setupListeners() {
        SelectCultivation.addActionListener(evt -> onCultivationSelected());
        
        Quantity.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                calculateTotalPayment();
            }
        });
        
        QualitySelect.addActionListener(evt -> calculateTotalPayment());
    }
    
    private void loadCultivationsCombo() {
        SelectCultivation.removeAllItems();
        cultivationIdMap.clear();
        cultivationUnitPriceMap.clear();
        cultivationExpDateMap.clear();
        SelectCultivation.addItem("Select Cultivation");
        
        String query = """
            SELECT c.cultivation_id, f.full_name as farmer_name, cr.crop_name, 
                   cr.standard_unit_price, c.expected_harvest_date, c.status
            FROM cultivations c
            JOIN farmers f ON c.farmer_id = f.farmer_id
            JOIN crops cr ON c.crop_id = cr.crop_id
            WHERE c.status IN ('PLANTED', 'GROWING', 'READY_TO_HARVEST')
            ORDER BY c.expected_harvest_date
        """;
        
        try (Connection conn = Database.Connection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            
            while (rs.next()) {
                int cultivationId = rs.getInt("cultivation_id");
                String farmerName = rs.getString("farmer_name");
                String cropName = rs.getString("crop_name");
                double unitPrice = rs.getDouble("standard_unit_price");
                java.sql.Date expDate = rs.getDate("expected_harvest_date");
                
                String displayName = farmerName + " - " + cropName;
                String expDateStr = expDate != null ? dateFormat.format(expDate) : "N/A";
                
                SelectCultivation.addItem(displayName);
                cultivationIdMap.put(displayName, cultivationId);
                cultivationUnitPriceMap.put(displayName, unitPrice);
                cultivationExpDateMap.put(displayName, expDateStr);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void onCultivationSelected() {
        String selected = (String) SelectCultivation.getSelectedItem();
        
        if (selected != null && !selected.equals("Select Cultivation")) {
            Double unitPrice = cultivationUnitPriceMap.get(selected);
            String expDate = cultivationExpDateMap.get(selected);
            
            if (unitPrice != null) {
                currentUnitPrice = unitPrice;
                UnitPrice.setText(String.format("%.2f", unitPrice));
            }
            if (expDate != null) {
                ExpectedHarvestDate.setText(expDate);
            }
            calculateTotalPayment();
        } else {
            UnitPrice.setText("");
            ExpectedHarvestDate.setText("");
            TotalPayment.setText("");
            currentUnitPrice = 0.0;
        }
    }
    
    private void calculateTotalPayment() {
        String quantityStr = Quantity.getText().trim();
        String grade = (String) QualitySelect.getSelectedItem();
        
        if (quantityStr.isEmpty() || currentUnitPrice <= 0) {
            TotalPayment.setText("");
            return;
        }
        
        try {
            double quantity = Double.parseDouble(quantityStr);
            
            // Apply grade multiplier (A=100%, B=85%, C=70%)
            double gradeMultiplier = 1.0;
            if ("B".equals(grade)) {
                gradeMultiplier = 0.85;
            } else if ("C".equals(grade)) {
                gradeMultiplier = 0.70;
            }
            
            double total = quantity * currentUnitPrice * gradeMultiplier;
            TotalPayment.setText(String.format("%.2f", total));
            
        } catch (NumberFormatException e) {
            TotalPayment.setText("");
        }
    }
    
    private void loadHarvestsTable() {
        DefaultTableModel model = (DefaultTableModel) RecentHarvestTransactionTable.getModel();
        model.setRowCount(0);
        
        String query = """
            SELECT h.harvest_id, h.harvest_date, f.full_name as farmer_name, 
                   cr.crop_name, h.quantity_kg, h.quality_grade, h.total_payment
            FROM harvests h
            JOIN cultivations c ON h.cultivation_id = c.cultivation_id
            JOIN farmers f ON c.farmer_id = f.farmer_id
            JOIN crops cr ON c.crop_id = cr.crop_id
            ORDER BY h.harvest_date DESC
            LIMIT 50
        """;
        
        try (Connection conn = Database.Connection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            
            while (rs.next()) {
                java.sql.Date harvestDate = rs.getDate("harvest_date");
                String farmerName = rs.getString("farmer_name");
                String cropName = rs.getString("crop_name");
                double quantity = rs.getDouble("quantity_kg");
                String grade = rs.getString("quality_grade");
                double payment = rs.getDouble("total_payment");
                
                String dateStr = harvestDate != null ? dateFormat.format(harvestDate) : "N/A";
                
                model.addRow(new Object[]{
                    dateStr,
                    farmerName,
                    cropName,
                    String.format("%.2f", quantity),
                    grade,
                    String.format("%.2f", payment)
                });
            }
            
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Error loading harvests: " + e.getMessage(),
                "Database Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void clearFields() {
        SelectCultivation.setSelectedIndex(0);
        ExpectedHarvestDate.setText("");
        UnitPrice.setText("");
        HarvestDate.setDate(null);
        Quantity.setText("");
        QualitySelect.setSelectedIndex(0);
        TotalPayment.setText("");
        currentUnitPrice = 0.0;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        jLabel14 = new javax.swing.JLabel();
        SelectCultivation = new javax.swing.JComboBox<>();
        jLabel10 = new javax.swing.JLabel();
        ExpectedHarvestDate = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        UnitPrice = new javax.swing.JTextField();
        jPanel4 = new javax.swing.JPanel();
        jSeparator2 = new javax.swing.JSeparator();
        jLabel8 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        HarvestDate = new com.toedter.calendar.JDateChooser();
        jLabel13 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        TotalPayment = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        AddTransaction = new javax.swing.JButton();
        ClearBtn = new javax.swing.JButton();
        Quantity = new javax.swing.JTextField();
        QualitySelect = new javax.swing.JComboBox<>();
        jPanel5 = new javax.swing.JPanel();
        jSeparator3 = new javax.swing.JSeparator();
        jLabel9 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        RecentHarvestTransactionTable = new javax.swing.JTable();

        jPanel1.setBackground(new java.awt.Color(218, 215, 205));

        jPanel2.setBackground(new java.awt.Color(52, 78, 65));

        jLabel7.setBackground(new java.awt.Color(255, 255, 255));
        jLabel7.setFont(new java.awt.Font("Geist ExtraBold", 1, 24)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Cultivation Selection");

        jSeparator1.setForeground(new java.awt.Color(255, 255, 255));

        jLabel14.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(255, 255, 255));
        jLabel14.setText("Select Cultivation");

        SelectCultivation.setEditable(true);
        SelectCultivation.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N

        jLabel10.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setText("Exp. Harvest Date");

        ExpectedHarvestDate.setEditable(false);
        ExpectedHarvestDate.setBackground(new java.awt.Color(255, 255, 255));
        ExpectedHarvestDate.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        ExpectedHarvestDate.setForeground(new java.awt.Color(0, 0, 0));
        ExpectedHarvestDate.setBorder(null);
        ExpectedHarvestDate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ExpectedHarvestDateActionPerformed(evt);
            }
        });

        jLabel11.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 255, 255));
        jLabel11.setText("Unit Price (LKR)");

        UnitPrice.setEditable(false);
        UnitPrice.setBackground(new java.awt.Color(255, 255, 255));
        UnitPrice.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        UnitPrice.setForeground(new java.awt.Color(0, 0, 0));
        UnitPrice.setBorder(null);
        UnitPrice.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                UnitPriceActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jSeparator1))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 302, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(26, 26, 26)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel10)
                            .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 195, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(UnitPrice)
                            .addComponent(ExpectedHarvestDate))
                        .addGap(27, 27, 27)))
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addComponent(jLabel14, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addComponent(SelectCultivation, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(33, 33, 33))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(SelectCultivation, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10, javax.swing.GroupLayout.DEFAULT_SIZE, 38, Short.MAX_VALUE)
                    .addComponent(ExpectedHarvestDate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11, javax.swing.GroupLayout.DEFAULT_SIZE, 38, Short.MAX_VALUE)
                    .addComponent(UnitPrice, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16))
        );

        jPanel4.setBackground(new java.awt.Color(52, 78, 65));

        jSeparator2.setForeground(new java.awt.Color(255, 255, 255));

        jLabel8.setBackground(new java.awt.Color(255, 255, 255));
        jLabel8.setFont(new java.awt.Font("Geist ExtraBold", 1, 24)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("Harvest Data Entry");

        jLabel12.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(255, 255, 255));
        jLabel12.setText("Harvest Date");

        HarvestDate.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N

        jLabel13.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(255, 255, 255));
        jLabel13.setText("Quantity (kg)");

        jLabel15.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(255, 255, 255));
        jLabel15.setText("Quality (Grade)");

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

        jLabel16.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(255, 255, 255));
        jLabel16.setText("Total Payment (LKR)");

        AddTransaction.setBackground(new java.awt.Color(88, 129, 87));
        AddTransaction.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        AddTransaction.setForeground(new java.awt.Color(255, 255, 255));
        AddTransaction.setText("Add Transaction");
        AddTransaction.setBorder(null);
        AddTransaction.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        AddTransaction.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                AddTransactionActionPerformed(evt);
            }
        });

        ClearBtn.setBackground(new java.awt.Color(58, 90, 64));
        ClearBtn.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        ClearBtn.setForeground(new java.awt.Color(255, 255, 255));
        ClearBtn.setText("Clear");
        ClearBtn.setBorder(null);
        ClearBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        ClearBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ClearBtnActionPerformed(evt);
            }
        });

        Quantity.setBackground(new java.awt.Color(255, 255, 255));
        Quantity.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        Quantity.setForeground(new java.awt.Color(0, 0, 0));
        Quantity.setBorder(null);

        QualitySelect.setEditable(true);
        QualitySelect.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        QualitySelect.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "A", "B", "C", "D" }));

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jSeparator2, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                                .addComponent(ClearBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 209, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(AddTransaction, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel12, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel13, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel15, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(Quantity, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(HarvestDate, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 178, Short.MAX_VALUE)
                            .addComponent(QualitySelect, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(28, 28, 28))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addGap(14, 14, 14)
                                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 302, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addGap(19, 19, 19)
                                .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 195, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(TotalPayment, javax.swing.GroupLayout.PREFERRED_SIZE, 192, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(HarvestDate, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Quantity, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(QualitySelect, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel16, javax.swing.GroupLayout.DEFAULT_SIZE, 44, Short.MAX_VALUE)
                    .addComponent(TotalPayment, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addComponent(ClearBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(AddTransaction, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );

        jPanel5.setBackground(new java.awt.Color(88, 129, 87));

        jSeparator3.setForeground(new java.awt.Color(255, 255, 255));

        jLabel9.setBackground(new java.awt.Color(255, 255, 255));
        jLabel9.setFont(new java.awt.Font("Geist ExtraBold", 1, 24)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText("Recent Harvest Transactions");

        RecentHarvestTransactionTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Date", "Farmer", "Crop", "Quantity", "Grade", "Payment"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(RecentHarvestTransactionTable);
        if (RecentHarvestTransactionTable.getColumnModel().getColumnCount() > 0) {
            RecentHarvestTransactionTable.getColumnModel().getColumn(0).setResizable(false);
            RecentHarvestTransactionTable.getColumnModel().getColumn(1).setResizable(false);
            RecentHarvestTransactionTable.getColumnModel().getColumn(2).setResizable(false);
            RecentHarvestTransactionTable.getColumnModel().getColumn(3).setResizable(false);
            RecentHarvestTransactionTable.getColumnModel().getColumn(4).setResizable(false);
            RecentHarvestTransactionTable.getColumnModel().getColumn(5).setResizable(false);
        }

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jSeparator3)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 662, Short.MAX_VALUE)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(11, 11, 11)
                        .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 392, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    private void ExpectedHarvestDateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ExpectedHarvestDateActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_ExpectedHarvestDateActionPerformed

    private void UnitPriceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UnitPriceActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_UnitPriceActionPerformed

    private void TotalPaymentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TotalPaymentActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_TotalPaymentActionPerformed

    private void AddTransactionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AddTransactionActionPerformed
        String selectedCultivation = (String) SelectCultivation.getSelectedItem();
        java.util.Date harvestDateUtil = HarvestDate.getDate();
        String quantityStr = Quantity.getText().trim();
        String grade = (String) QualitySelect.getSelectedItem();
        String totalPaymentStr = TotalPayment.getText().trim();
        
        if (selectedCultivation == null || selectedCultivation.equals("Select Cultivation")) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Please select a cultivation!",
                "Validation Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (harvestDateUtil == null) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Please select a harvest date!",
                "Validation Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (quantityStr.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Please enter quantity!",
                "Validation Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        double quantity;
        try {
            quantity = Double.parseDouble(quantityStr);
            if (quantity <= 0) {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Quantity must be greater than 0!",
                    "Validation Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Quantity must be a valid number!",
                "Validation Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        double totalPayment = 0.0;
        try {
            if (!totalPaymentStr.isEmpty()) {
                totalPayment = Double.parseDouble(totalPaymentStr);
            }
        } catch (NumberFormatException e) {
            totalPayment = 0.0;
        }
        
        Integer cultivationId = cultivationIdMap.get(selectedCultivation);
        java.sql.Date harvestDate = new java.sql.Date(harvestDateUtil.getTime());
        
        try (Connection conn = Database.Connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO harvests (cultivation_id, harvest_date, quantity_kg, quality_grade, total_payment) VALUES (?, ?, ?, ?, ?)")) {
            
            pstmt.setInt(1, cultivationId);
            pstmt.setDate(2, harvestDate);
            pstmt.setDouble(3, quantity);
            pstmt.setString(4, grade);
            pstmt.setDouble(5, totalPayment);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                try (PreparedStatement updateStmt = conn.prepareStatement(
                        "UPDATE cultivations SET status = 'HARVESTED' WHERE cultivation_id = ?")) {
                    updateStmt.setInt(1, cultivationId);
                    updateStmt.executeUpdate();
                }
                
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Harvest transaction added successfully!\nTotal Payment: LKR " + String.format("%.2f", totalPayment),
                    "Success",
                    javax.swing.JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                loadCultivationsCombo();
                loadHarvestsTable();
            } else {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Failed to add harvest transaction!",
                    "Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Database error: " + e.getMessage(),
                "Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }//GEN-LAST:event_AddTransactionActionPerformed

    private void ClearBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ClearBtnActionPerformed
        clearFields();
    }//GEN-LAST:event_ClearBtnActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton AddTransaction;
    private javax.swing.JButton ClearBtn;
    private javax.swing.JTextField ExpectedHarvestDate;
    private com.toedter.calendar.JDateChooser HarvestDate;
    private javax.swing.JComboBox<String> QualitySelect;
    private javax.swing.JTextField Quantity;
    private javax.swing.JTable RecentHarvestTransactionTable;
    private javax.swing.JComboBox<String> SelectCultivation;
    private javax.swing.JTextField TotalPayment;
    private javax.swing.JTextField UnitPrice;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JSeparator jSeparator3;
    // End of variables declaration//GEN-END:variables
}
