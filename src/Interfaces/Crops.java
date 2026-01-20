package Interfaces;

import java.sql.*;
import javax.swing.table.DefaultTableModel;
import java.text.SimpleDateFormat;

public class Crops extends javax.swing.JPanel {
    
    private int selectedCropId = -1;
    private int selectedSeasonId = -1;
    private int selectedFieldId = -1;

    public Crops() {
        initComponents();
        styleTables();
        loadCropsTable();
        loadSeasonsTable();
        loadFieldsTable();
        setupTableListeners();
    }
    
    private void styleTables() {
        styleTable(CropTable);
        styleTable(SeasonTable);
        styleTable(FieldTable);
    }
    
    private void styleTable(javax.swing.JTable table) {
        table.setRowHeight(28);      
        table.setFont(new java.awt.Font("Geist", 0, 14));
        table.getTableHeader().setFont(new java.awt.Font("Geist", 1, 14));
        table.getTableHeader().setBackground(new java.awt.Color(88, 129, 87));
        table.getTableHeader().setForeground(new java.awt.Color(255, 255, 255));
        table.setBackground(new java.awt.Color(255, 255, 255));
        table.setSelectionBackground(new java.awt.Color(163, 177, 138));
        table.setSelectionForeground(new java.awt.Color(0, 0, 0));
        table.setShowGrid(true);
        table.setGridColor(new java.awt.Color(218, 215, 205));

        javax.swing.table.DefaultTableCellRenderer renderer = new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                java.awt.Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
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

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }
    
    private void setupTableListeners() {
        CropTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int selectedRow = CropTable.getSelectedRow();
                if (selectedRow >= 0) {
                    DefaultTableModel model = (DefaultTableModel) CropTable.getModel();
                    selectedCropId = (int) model.getValueAt(selectedRow, 3);
                }
            }
        });
        
        SeasonTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int selectedRow = SeasonTable.getSelectedRow();
                if (selectedRow >= 0) {
                    DefaultTableModel model = (DefaultTableModel) SeasonTable.getModel();
                    selectedSeasonId = (int) model.getValueAt(selectedRow, 3);
                }
            }
        });
        
        FieldTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int selectedRow = FieldTable.getSelectedRow();
                if (selectedRow >= 0) {
                    DefaultTableModel model = (DefaultTableModel) FieldTable.getModel();
                    selectedFieldId = (int) model.getValueAt(selectedRow, 3);
                }
            }
        });
    }
    
    private void loadCropsTable() {
        DefaultTableModel model = (DefaultTableModel) CropTable.getModel();
        model.setRowCount(0);
        
        if (model.getColumnCount() == 3) {
            model.addColumn("ID");
        }
        
        String query = "SELECT crop_id, crop_name, standard_unit_price, days_to_harvest FROM crops ORDER BY crop_name";
        
        try (Connection conn = Database.Connection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                int cropId = rs.getInt("crop_id");
                String cropName = rs.getString("crop_name");
                double unitPrice = rs.getDouble("standard_unit_price");
                int daysToHarvest = rs.getInt("days_to_harvest");
                
                model.addRow(new Object[]{cropName, String.format("%.2f", unitPrice), daysToHarvest, cropId});
            }
            
            CropTable.getColumnModel().getColumn(3).setMinWidth(0);
            CropTable.getColumnModel().getColumn(3).setMaxWidth(0);
            CropTable.getColumnModel().getColumn(3).setWidth(0);
            
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Error loading crops data: " + e.getMessage(),
                "Database Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void loadSeasonsTable() {
        DefaultTableModel model = (DefaultTableModel) SeasonTable.getModel();
        model.setRowCount(0);
        
        if (model.getColumnCount() == 3) {
            model.addColumn("ID");
        }
        
        String query = "SELECT season_id, name, start_date, end_date FROM seasons ORDER BY start_date DESC";
        
        try (Connection conn = Database.Connection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            
            while (rs.next()) {
                int seasonId = rs.getInt("season_id");
                String name = rs.getString("name");
                java.sql.Date startDate = rs.getDate("start_date");
                java.sql.Date endDate = rs.getDate("end_date");
                
                String startDateStr = startDate != null ? dateFormat.format(startDate) : "N/A";
                String endDateStr = endDate != null ? dateFormat.format(endDate) : "N/A";
                
                model.addRow(new Object[]{name, startDateStr, endDateStr, seasonId});
            }
            
            SeasonTable.getColumnModel().getColumn(3).setMinWidth(0);
            SeasonTable.getColumnModel().getColumn(3).setMaxWidth(0);
            SeasonTable.getColumnModel().getColumn(3).setWidth(0);
            
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Error loading seasons data: " + e.getMessage(),
                "Database Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void clearCropFields() {
        CropName.setText("");
        UnitPrice.setText("");
        GrowthDays.setText("");
        selectedCropId = -1;
        CropTable.clearSelection();
    }
    
    private void clearSeasonFields() {
        SeasonName.setText("");
        StartDate.setDate(null);
        EndDate.setDate(null);
        selectedSeasonId = -1;
        SeasonTable.clearSelection();
    }
    
    private void loadFieldsTable() {
        DefaultTableModel model = (DefaultTableModel) FieldTable.getModel();
        model.setRowCount(0);
        
        if (model.getColumnCount() == 3) {
            model.addColumn("ID");
        }
        
        String query = "SELECT field_id, location_area, size_acres, soil_type FROM fields ORDER BY location_area";
        
        try (Connection conn = Database.Connection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                int fieldId = rs.getInt("field_id");
                String locationArea = rs.getString("location_area");
                double sizeAcres = rs.getDouble("size_acres");
                String soilType = rs.getString("soil_type");
                
                model.addRow(new Object[]{locationArea, String.format("%.2f", sizeAcres), soilType, fieldId});
            }
            
            FieldTable.getColumnModel().getColumn(3).setMinWidth(0);
            FieldTable.getColumnModel().getColumn(3).setMaxWidth(0);
            FieldTable.getColumnModel().getColumn(3).setWidth(0);
            
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Error loading fields data: " + e.getMessage(),
                "Database Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void clearFieldFields() {
        FieldLocation.setText("");
        Size.setText("");
        SoilType.setSelectedIndex(0);
        selectedFieldId = -1;
        FieldTable.clearSelection();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        jLabel6 = new javax.swing.JLabel();
        CropName = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        AddCrop = new javax.swing.JButton();
        UnitPrice = new javax.swing.JTextField();
        GrowthDays = new javax.swing.JTextField();
        jScrollPane2 = new javax.swing.JScrollPane();
        CropTable = new javax.swing.JTable();
        DeleteCrop = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        jLabel3 = new javax.swing.JLabel();
        SeasonName = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        EndDate = new com.toedter.calendar.JDateChooser();
        StartDate = new com.toedter.calendar.JDateChooser();
        AddSeason = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        SeasonTable = new javax.swing.JTable();
        DeleteSeason = new javax.swing.JButton();
        jPanel6 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        jSeparator3 = new javax.swing.JSeparator();
        jLabel12 = new javax.swing.JLabel();
        FieldLocation = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        AddField = new javax.swing.JButton();
        Size = new javax.swing.JTextField();
        SoilType = new javax.swing.JComboBox<>();
        jScrollPane3 = new javax.swing.JScrollPane();
        FieldTable = new javax.swing.JTable();
        DeleteField = new javax.swing.JButton();

        jPanel1.setBackground(new java.awt.Color(218, 215, 205));

        jPanel2.setBackground(new java.awt.Color(163, 177, 138));

        jPanel5.setBackground(new java.awt.Color(88, 129, 87));

        jLabel8.setBackground(new java.awt.Color(0, 0, 0));
        jLabel8.setFont(new java.awt.Font("Geist ExtraBold", 1, 24)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(0, 0, 0));
        jLabel8.setText("Crop Management");

        jSeparator2.setForeground(new java.awt.Color(0, 0, 0));

        jLabel6.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 0, 0));
        jLabel6.setText("Crop Name");

        CropName.setBackground(new java.awt.Color(255, 255, 255));
        CropName.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        CropName.setForeground(new java.awt.Color(0, 0, 0));
        CropName.setBorder(null);
        CropName.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                CropNameActionPerformed(evt);
            }
        });

        jLabel9.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(0, 0, 0));
        jLabel9.setText("Unit Price (LKR)");

        jLabel10.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(0, 0, 0));
        jLabel10.setText("Growth Days");

        AddCrop.setBackground(new java.awt.Color(163, 177, 138));
        AddCrop.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        AddCrop.setForeground(new java.awt.Color(0, 0, 0));
        AddCrop.setText("Add Crop");
        AddCrop.setBorder(null);
        AddCrop.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        AddCrop.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                AddCropActionPerformed(evt);
            }
        });

        UnitPrice.setBackground(new java.awt.Color(255, 255, 255));
        UnitPrice.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        UnitPrice.setForeground(new java.awt.Color(0, 0, 0));
        UnitPrice.setBorder(null);
        UnitPrice.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                UnitPriceActionPerformed(evt);
            }
        });

        GrowthDays.setBackground(new java.awt.Color(255, 255, 255));
        GrowthDays.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        GrowthDays.setForeground(new java.awt.Color(0, 0, 0));
        GrowthDays.setBorder(null);

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jSeparator2))
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 302, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(50, Short.MAX_VALUE))
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(11, 11, 11)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(GrowthDays))
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(CropName))
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addComponent(jLabel9)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(UnitPrice))))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(AddCrop, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(CropName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(UnitPrice, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(GrowthDays, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(AddCrop, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        CropTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Crop Name", "Unit Price", "Growth Days"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(CropTable);
        if (CropTable.getColumnModel().getColumnCount() > 0) {
            CropTable.getColumnModel().getColumn(0).setResizable(false);
            CropTable.getColumnModel().getColumn(1).setResizable(false);
            CropTable.getColumnModel().getColumn(2).setResizable(false);
        }

        DeleteCrop.setBackground(new java.awt.Color(218, 215, 205));
        DeleteCrop.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        DeleteCrop.setForeground(new java.awt.Color(255, 0, 0));
        DeleteCrop.setText("Delete Crop");
        DeleteCrop.setBorder(null);
        DeleteCrop.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        DeleteCrop.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                DeleteCropActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(DeleteCrop, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(DeleteCrop, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel3.setBackground(new java.awt.Color(163, 177, 138));

        jPanel4.setBackground(new java.awt.Color(88, 129, 87));

        jLabel7.setBackground(new java.awt.Color(0, 0, 0));
        jLabel7.setFont(new java.awt.Font("Geist ExtraBold", 1, 24)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(0, 0, 0));
        jLabel7.setText("Season Registration");

        jSeparator1.setForeground(new java.awt.Color(0, 0, 0));

        jLabel3.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 0, 0));
        jLabel3.setText("Season Name");

        SeasonName.setBackground(new java.awt.Color(255, 255, 255));
        SeasonName.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        SeasonName.setForeground(new java.awt.Color(0, 0, 0));
        SeasonName.setBorder(null);

        jLabel4.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 0, 0));
        jLabel4.setText("Start Date");

        jLabel5.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(0, 0, 0));
        jLabel5.setText("End Date");

        EndDate.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N

        StartDate.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N

        AddSeason.setBackground(new java.awt.Color(163, 177, 138));
        AddSeason.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        AddSeason.setForeground(new java.awt.Color(0, 0, 0));
        AddSeason.setText("Add Season");
        AddSeason.setBorder(null);
        AddSeason.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        AddSeason.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                AddSeasonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jSeparator1)
                    .addComponent(AddSeason, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel4Layout.createSequentialGroup()
                            .addGap(8, 8, 8)
                            .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 302, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel4Layout.createSequentialGroup()
                            .addGap(6, 6, 6)
                            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGap(18, 18, 18)
                            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(StartDate, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 179, Short.MAX_VALUE)
                                .addComponent(SeasonName, javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(EndDate, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))))
                .addContainerGap(9, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(SeasonName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(StartDate, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(EndDate, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addComponent(AddSeason, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        SeasonTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Season Name", "Start Date", "End Date"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                true, true, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(SeasonTable);
        if (SeasonTable.getColumnModel().getColumnCount() > 0) {
            SeasonTable.getColumnModel().getColumn(0).setResizable(false);
            SeasonTable.getColumnModel().getColumn(1).setResizable(false);
            SeasonTable.getColumnModel().getColumn(2).setResizable(false);
        }

        DeleteSeason.setBackground(new java.awt.Color(218, 215, 205));
        DeleteSeason.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        DeleteSeason.setForeground(new java.awt.Color(255, 0, 0));
        DeleteSeason.setText("Delete Season");
        DeleteSeason.setBorder(null);
        DeleteSeason.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        DeleteSeason.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                DeleteSeasonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(DeleteSeason, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(DeleteSeason, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jPanel6.setBackground(new java.awt.Color(163, 177, 138));

        jPanel7.setBackground(new java.awt.Color(88, 129, 87));

        jLabel11.setBackground(new java.awt.Color(0, 0, 0));
        jLabel11.setFont(new java.awt.Font("Geist ExtraBold", 1, 24)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(0, 0, 0));
        jLabel11.setText("Field Registration");

        jSeparator3.setForeground(new java.awt.Color(0, 0, 0));

        jLabel12.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(0, 0, 0));
        jLabel12.setText("Field Location");

        FieldLocation.setBackground(new java.awt.Color(255, 255, 255));
        FieldLocation.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        FieldLocation.setForeground(new java.awt.Color(0, 0, 0));
        FieldLocation.setBorder(null);

        jLabel13.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(0, 0, 0));
        jLabel13.setText("Size (Acre)");

        jLabel14.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(0, 0, 0));
        jLabel14.setText("Soil Type");

        AddField.setBackground(new java.awt.Color(163, 177, 138));
        AddField.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        AddField.setForeground(new java.awt.Color(0, 0, 0));
        AddField.setText("Add Field");
        AddField.setBorder(null);
        AddField.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        AddField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                AddFieldActionPerformed(evt);
            }
        });

        Size.setBackground(new java.awt.Color(255, 255, 255));
        Size.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        Size.setForeground(new java.awt.Color(0, 0, 0));
        Size.setBorder(null);

        SoilType.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        SoilType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Reddish Brown Earths", "Red-Yellow Podzolic Soils", "Red Latosols", "Low Humic Gley Soils", "Alluvial Soils", "Regosols", "Grumsols (Vertisols)", "Solodized Solonetz", "Solonchaks (Saline Soils)", "Brown Sands", "Immature Brown Loams", "Mountain Regosols", "Bog Soils", "Half-Bog Soils", "Lateritic Soils", "Rendzina Soils" }));

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 302, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel12, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel13, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(Size)
                    .addComponent(SoilType, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(FieldLocation)))
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jSeparator3, javax.swing.GroupLayout.PREFERRED_SIZE, 334, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addComponent(AddField, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(10, 10, 10))))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel11)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator3, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(FieldLocation, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Size, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(SoilType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(AddField, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        FieldTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Field Location", "Size (Acre)", "Soil Type"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane3.setViewportView(FieldTable);
        if (FieldTable.getColumnModel().getColumnCount() > 0) {
            FieldTable.getColumnModel().getColumn(0).setResizable(false);
            FieldTable.getColumnModel().getColumn(1).setResizable(false);
            FieldTable.getColumnModel().getColumn(2).setResizable(false);
        }

        DeleteField.setBackground(new java.awt.Color(218, 215, 205));
        DeleteField.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        DeleteField.setForeground(new java.awt.Color(255, 0, 0));
        DeleteField.setText("Delete Field");
        DeleteField.setBorder(null);
        DeleteField.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        DeleteField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                DeleteFieldActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(DeleteField, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel7, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(DeleteField, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    private void AddSeasonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AddSeasonActionPerformed
        String seasonName = SeasonName.getText().trim();
        java.util.Date startDateUtil = StartDate.getDate();
        java.util.Date endDateUtil = EndDate.getDate();
        
        if (seasonName.isEmpty() || startDateUtil == null || endDateUtil == null) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "All fields are required!",
                "Validation Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (endDateUtil.before(startDateUtil)) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "End date must be after start date!",
                "Validation Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        java.sql.Date startDate = new java.sql.Date(startDateUtil.getTime());
        java.sql.Date endDate = new java.sql.Date(endDateUtil.getTime());
        
        try (Connection conn = Database.Connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO seasons (name, start_date, end_date, is_active) VALUES (?, ?, ?, TRUE)")) {
            
            pstmt.setString(1, seasonName);
            pstmt.setDate(2, startDate);
            pstmt.setDate(3, endDate);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Season added successfully!",
                    "Success",
                    javax.swing.JOptionPane.INFORMATION_MESSAGE);
                clearSeasonFields();
                loadSeasonsTable();
            } else {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Failed to add season!",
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
    }//GEN-LAST:event_AddSeasonActionPerformed

    private void AddCropActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AddCropActionPerformed
        String cropName = CropName.getText().trim();
        String unitPriceStr = UnitPrice.getText().trim();
        String growthDaysStr = GrowthDays.getText().trim();
        
        if (cropName.isEmpty() || unitPriceStr.isEmpty() || growthDaysStr.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "All fields are required!",
                "Validation Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        double unitPrice;
        int growthDays;
        
        try {
            unitPrice = Double.parseDouble(unitPriceStr);
            if (unitPrice <= 0) {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Unit price must be greater than 0!",
                    "Validation Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Unit price must be a valid number!",
                "Validation Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            growthDays = Integer.parseInt(growthDaysStr);
            if (growthDays <= 0) {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Growth days must be greater than 0!",
                    "Validation Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Growth days must be a valid integer!",
                "Validation Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try (Connection conn = Database.Connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO crops (crop_name, standard_unit_price, days_to_harvest) VALUES (?, ?, ?)")) {
            
            pstmt.setString(1, cropName);
            pstmt.setDouble(2, unitPrice);
            pstmt.setInt(3, growthDays);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Crop added successfully!",
                    "Success",
                    javax.swing.JOptionPane.INFORMATION_MESSAGE);
                clearCropFields();
                loadCropsTable();
            } else {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Failed to add crop!",
                    "Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate entry")) {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Crop with this name already exists!",
                    "Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            } else {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Database error: " + e.getMessage(),
                    "Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            }
            e.printStackTrace();
        }
    }//GEN-LAST:event_AddCropActionPerformed

    private void DeleteSeasonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DeleteSeasonActionPerformed
        if (selectedSeasonId == -1) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Please select a season from the table first!",
                "No Selection",
                javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = javax.swing.JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this season?\nThis action cannot be undone.",
            "Confirm Deletion",
            javax.swing.JOptionPane.YES_NO_OPTION,
            javax.swing.JOptionPane.WARNING_MESSAGE);
        
        if (confirm != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }
        
        try (Connection conn = Database.Connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("DELETE FROM seasons WHERE season_id = ?")) {
            
            pstmt.setInt(1, selectedSeasonId);
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Season deleted successfully!",
                    "Success",
                    javax.swing.JOptionPane.INFORMATION_MESSAGE);
                clearSeasonFields();
                loadSeasonsTable();
            } else {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Failed to delete season!",
                    "Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (SQLException e) {
            if (e.getMessage().contains("foreign key constraint")) {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Cannot delete season! It is being used in cultivations.",
                    "Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            } else {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Database error: " + e.getMessage(),
                    "Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            }
            e.printStackTrace();
        }
    }//GEN-LAST:event_DeleteSeasonActionPerformed

    private void DeleteCropActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DeleteCropActionPerformed
        if (selectedCropId == -1) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Please select a crop from the table first!",
                "No Selection",
                javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = javax.swing.JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this crop?\nThis action cannot be undone.",
            "Confirm Deletion",
            javax.swing.JOptionPane.YES_NO_OPTION,
            javax.swing.JOptionPane.WARNING_MESSAGE);
        
        if (confirm != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }
        
        try (Connection conn = Database.Connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("DELETE FROM crops WHERE crop_id = ?")) {
            
            pstmt.setInt(1, selectedCropId);
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Crop deleted successfully!",
                    "Success",
                    javax.swing.JOptionPane.INFORMATION_MESSAGE);
                clearCropFields();
                loadCropsTable();
            } else {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Failed to delete crop!",
                    "Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (SQLException e) {
            if (e.getMessage().contains("foreign key constraint")) {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Cannot delete crop! It is being used in cultivations.",
                    "Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            } else {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Database error: " + e.getMessage(),
                    "Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            }
            e.printStackTrace();
        }
    }//GEN-LAST:event_DeleteCropActionPerformed

    private void UnitPriceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UnitPriceActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_UnitPriceActionPerformed

    private void AddFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AddFieldActionPerformed
        String location = FieldLocation.getText().trim();
        String sizeStr = Size.getText().trim();
        String soilTypeStr = (String) SoilType.getSelectedItem();
        
        if (location.isEmpty() || sizeStr.isEmpty() || soilTypeStr == null || soilTypeStr.equals("Select Soil Type")) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "All fields are required!",
                "Validation Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        double sizeAcres;
        try {
            sizeAcres = Double.parseDouble(sizeStr);
            if (sizeAcres <= 0) {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Size must be greater than 0!",
                    "Validation Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (sizeAcres > 999.99) {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Size must be less than 1000 acres!",
                    "Validation Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Size must be a valid number!",
                "Validation Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try (Connection conn = Database.Connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO fields (location_area, size_acres, soil_type) VALUES (?, ?, ?)")) {
            
            pstmt.setString(1, location);
            pstmt.setDouble(2, sizeAcres);
            pstmt.setString(3, soilTypeStr);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Field added successfully!",
                    "Success",
                    javax.swing.JOptionPane.INFORMATION_MESSAGE);
                clearFieldFields();
                loadFieldsTable();
            } else {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Failed to add field!",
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
    }//GEN-LAST:event_AddFieldActionPerformed

    private void DeleteFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DeleteFieldActionPerformed
        if (selectedFieldId == -1) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Please select a field from the table first!",
                "No Selection",
                javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = javax.swing.JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this field?\nThis action cannot be undone.",
            "Confirm Deletion",
            javax.swing.JOptionPane.YES_NO_OPTION,
            javax.swing.JOptionPane.WARNING_MESSAGE);
        
        if (confirm != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }
        
        try (Connection conn = Database.Connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("DELETE FROM fields WHERE field_id = ?")) {
            
            pstmt.setInt(1, selectedFieldId);
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Field deleted successfully!",
                    "Success",
                    javax.swing.JOptionPane.INFORMATION_MESSAGE);
                clearFieldFields();
                loadFieldsTable();
            } else {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Failed to delete field!",
                    "Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (SQLException e) {
            if (e.getMessage().contains("foreign key constraint")) {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Cannot delete field! It is being used in cultivations.",
                    "Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            } else {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Database error: " + e.getMessage(),
                    "Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            }
            e.printStackTrace();
        }
    }//GEN-LAST:event_DeleteFieldActionPerformed

    private void CropNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CropNameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_CropNameActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton AddCrop;
    private javax.swing.JButton AddField;
    private javax.swing.JButton AddSeason;
    private javax.swing.JTextField CropName;
    private javax.swing.JTable CropTable;
    private javax.swing.JButton DeleteCrop;
    private javax.swing.JButton DeleteField;
    private javax.swing.JButton DeleteSeason;
    private com.toedter.calendar.JDateChooser EndDate;
    private javax.swing.JTextField FieldLocation;
    private javax.swing.JTable FieldTable;
    private javax.swing.JTextField GrowthDays;
    private javax.swing.JTextField SeasonName;
    private javax.swing.JTable SeasonTable;
    private javax.swing.JTextField Size;
    private javax.swing.JComboBox<String> SoilType;
    private com.toedter.calendar.JDateChooser StartDate;
    private javax.swing.JTextField UnitPrice;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JSeparator jSeparator3;
    // End of variables declaration//GEN-END:variables
}
