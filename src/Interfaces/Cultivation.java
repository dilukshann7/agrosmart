package Interfaces;

import java.sql.*;
import javax.swing.table.DefaultTableModel;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.Calendar;

public class Cultivation extends javax.swing.JPanel {
    
    private int selectedCultivationId = -1;
    private Map<String, Integer> farmerIdMap = new HashMap<>();
    private Map<String, Integer> fieldIdMap = new HashMap<>();
    private Map<String, Integer> seasonIdMap = new HashMap<>();
    private Map<String, Integer> cropIdMap = new HashMap<>();
    private Map<String, Integer> cropDaysMap = new HashMap<>();

    public Cultivation() {
        initComponents();
        styleTable();
        initializeStatusCombo();
        loadFarmersCombo();
        loadFieldsCombo();
        loadSeasonsCombo();
        loadCropsCombo();
        loadCultivationsTable();
        setupListeners();
    }
    
    private void styleTable() {
        ActiveCultivationsTable.setRowHeight(28);
        ActiveCultivationsTable.setFont(new java.awt.Font("Geist", 0, 14));
        ActiveCultivationsTable.getTableHeader().setFont(new java.awt.Font("Geist", 1, 14));
        ActiveCultivationsTable.getTableHeader().setBackground(new java.awt.Color(88, 129, 87));
        ActiveCultivationsTable.getTableHeader().setForeground(new java.awt.Color(255, 255, 255));
        ActiveCultivationsTable.setBackground(new java.awt.Color(255, 255, 255));
        ActiveCultivationsTable.setSelectionBackground(new java.awt.Color(163, 177, 138));
        ActiveCultivationsTable.setSelectionForeground(new java.awt.Color(0, 0, 0));
        ActiveCultivationsTable.setShowGrid(true);
        ActiveCultivationsTable.setGridColor(new java.awt.Color(218, 215, 205));
       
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
        
        for (int i = 0; i < ActiveCultivationsTable.getColumnCount(); i++) {
            ActiveCultivationsTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }
    
    private void initializeStatusCombo() {
        CultivationStatus.removeAllItems();
        CultivationStatus.addItem("PLANTED");
        CultivationStatus.addItem("GROWING");
        CultivationStatus.addItem("READY_TO_HARVEST");
        CultivationStatus.addItem("HARVESTED");
    }
    
    private void setupListeners() {
        ActiveCultivationsTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int selectedRow = ActiveCultivationsTable.getSelectedRow();
                if (selectedRow >= 0) {
                    DefaultTableModel model = (DefaultTableModel) ActiveCultivationsTable.getModel();
                    if (model.getColumnCount() > 7) {
                        selectedCultivationId = (int) model.getValueAt(selectedRow, 6);
                        String status = (String) model.getValueAt(selectedRow, 7);
                        
                        if (status != null) {
                            CultivationStatus.setSelectedItem(status);
                        }
                    }
                }
            }
        });
        
        SelectCrop.addActionListener(evt -> calculateExpectedHarvestDate());
        PlantingDate.addPropertyChangeListener("date", evt -> calculateExpectedHarvestDate());
    }
    
    private void loadFarmersCombo() {
        SelectFarmer.removeAllItems();
        farmerIdMap.clear();
        SelectFarmer.addItem("Select Farmer");
        
        String query = "SELECT farmer_id, full_name FROM farmers ORDER BY full_name";
        
        try (Connection conn = Database.Connection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                int farmerId = rs.getInt("farmer_id");
                String fullName = rs.getString("full_name");
                SelectFarmer.addItem(fullName);
                farmerIdMap.put(fullName, farmerId);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadFieldsCombo() {
        SelectField.removeAllItems();
        fieldIdMap.clear();
        SelectField.addItem("Select Field");
        
        String query = "SELECT field_id, location_area FROM fields ORDER BY location_area";
        
        try (Connection conn = Database.Connection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                int fieldId = rs.getInt("field_id");
                String locationArea = rs.getString("location_area");
                SelectField.addItem(locationArea);
                fieldIdMap.put(locationArea, fieldId);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadSeasonsCombo() {
        SelectSeason.removeAllItems();
        seasonIdMap.clear();
        SelectSeason.addItem("Select Season");
        
        String query = "SELECT season_id, name FROM seasons WHERE is_active = TRUE ORDER BY name";
        
        try (Connection conn = Database.Connection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                int seasonId = rs.getInt("season_id");
                String name = rs.getString("name");
                SelectSeason.addItem(name);
                seasonIdMap.put(name, seasonId);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadCropsCombo() {
        SelectCrop.removeAllItems();
        cropIdMap.clear();
        cropDaysMap.clear();
        SelectCrop.addItem("Select Crop");
        
        String query = "SELECT crop_id, crop_name, days_to_harvest FROM crops ORDER BY crop_name";
        
        try (Connection conn = Database.Connection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                int cropId = rs.getInt("crop_id");
                String cropName = rs.getString("crop_name");
                int daysToHarvest = rs.getInt("days_to_harvest");
                SelectCrop.addItem(cropName);
                cropIdMap.put(cropName, cropId);
                cropDaysMap.put(cropName, daysToHarvest);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void calculateExpectedHarvestDate() {
        String selectedCrop = (String) SelectCrop.getSelectedItem();
        java.util.Date plantDate = PlantingDate.getDate();
        
        if (selectedCrop != null && !selectedCrop.equals("Select Crop") && plantDate != null) {
            Integer daysToHarvest = cropDaysMap.get(selectedCrop);
            if (daysToHarvest != null && daysToHarvest > 0) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(plantDate);
                cal.add(Calendar.DAY_OF_MONTH, daysToHarvest);
                
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                ExpectedHarvestDate.setText(dateFormat.format(cal.getTime()));
            } else {
                ExpectedHarvestDate.setText("");
            }
        } else {
            ExpectedHarvestDate.setText("");
        }
    }
    
    private void loadCultivationsTable() {
        DefaultTableModel model = (DefaultTableModel) ActiveCultivationsTable.getModel();
        model.setRowCount(0);
        
        if (model.getColumnCount() == 6) {
            model.addColumn("ID");
            model.addColumn("Status");
        }
        
        String query = """
            SELECT c.cultivation_id, f.full_name as farmer_name, fi.location_area, 
                   s.name as season_name, cr.crop_name, c.planted_date, c.expected_harvest_date, c.status
            FROM cultivations c
            JOIN fields fi ON c.field_id = fi.field_id
            JOIN farmers f ON c.farmer_id = f.farmer_id
            JOIN seasons s ON c.season_id = s.season_id
            JOIN crops cr ON c.crop_id = cr.crop_id
            ORDER BY c.planted_date DESC
        """;
        
        try (Connection conn = Database.Connection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            
            while (rs.next()) {
                int cultivationId = rs.getInt("cultivation_id");
                String farmerName = rs.getString("farmer_name");
                String fieldLocation = rs.getString("location_area");
                String seasonName = rs.getString("season_name");
                String cropName = rs.getString("crop_name");
                java.sql.Date plantedDate = rs.getDate("planted_date");
                java.sql.Date expectedHarvestDate = rs.getDate("expected_harvest_date");
                String status = rs.getString("status");
                
                String plantedDateStr = plantedDate != null ? dateFormat.format(plantedDate) : "N/A";
                String expectedHarvestDateStr = expectedHarvestDate != null ? dateFormat.format(expectedHarvestDate) : "N/A";
                
                model.addRow(new Object[]{
                    farmerName != null ? farmerName : "Unassigned",
                    fieldLocation,
                    seasonName,
                    cropName,
                    plantedDateStr,
                    expectedHarvestDateStr,
                    cultivationId,
                    status
                });
            }
            
            if (ActiveCultivationsTable.getColumnCount() > 6) {
                ActiveCultivationsTable.getColumnModel().getColumn(6).setMinWidth(0);
                ActiveCultivationsTable.getColumnModel().getColumn(6).setMaxWidth(0);
                ActiveCultivationsTable.getColumnModel().getColumn(6).setWidth(0);
            }
            if (ActiveCultivationsTable.getColumnCount() > 7) {
                ActiveCultivationsTable.getColumnModel().getColumn(7).setMinWidth(0);
                ActiveCultivationsTable.getColumnModel().getColumn(7).setMaxWidth(0);
                ActiveCultivationsTable.getColumnModel().getColumn(7).setWidth(0);
            }
            
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Error loading cultivations: " + e.getMessage(),
                "Database Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void clearFields() {
        SelectFarmer.setSelectedIndex(0);
        SelectField.setSelectedIndex(0);
        SelectSeason.setSelectedIndex(0);
        SelectCrop.setSelectedIndex(0);
        PlantingDate.setDate(null);
        ExpectedHarvestDate.setText("");
        selectedCultivationId = -1;
        ActiveCultivationsTable.clearSelection();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        jLabel3 = new javax.swing.JLabel();
        SelectFarmer = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        SelectField = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        SelectSeason = new javax.swing.JComboBox<>();
        SelectCrop = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        PlantingDate = new com.toedter.calendar.JDateChooser();
        jLabel9 = new javax.swing.JLabel();
        ExpectedHarvestDate = new javax.swing.JTextField();
        AddCultivation = new javax.swing.JButton();
        ClearCultivation = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        jScrollPane1 = new javax.swing.JScrollPane();
        ActiveCultivationsTable = new javax.swing.JTable();
        jLabel11 = new javax.swing.JLabel();
        CultivationStatus = new javax.swing.JComboBox<>();
        DeleteCultivation = new javax.swing.JButton();
        UpdateCultivation = new javax.swing.JButton();

        jPanel1.setBackground(new java.awt.Color(218, 215, 205));

        jPanel2.setBackground(new java.awt.Color(163, 177, 138));

        jLabel7.setBackground(new java.awt.Color(0, 0, 0));
        jLabel7.setFont(new java.awt.Font("Geist ExtraBold", 1, 24)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(0, 0, 0));
        jLabel7.setText("Cultivation Entry");

        jSeparator1.setForeground(new java.awt.Color(0, 0, 0));

        jLabel3.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 0, 0));
        jLabel3.setText("Select Farmer");

        SelectFarmer.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N

        jLabel4.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 0, 0));
        jLabel4.setText("Select Field");

        SelectField.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N

        jLabel5.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(0, 0, 0));
        jLabel5.setText("Select Season");

        SelectSeason.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N

        SelectCrop.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N

        jLabel6.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 0, 0));
        jLabel6.setText("Select Crop");

        jLabel8.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(0, 0, 0));
        jLabel8.setText("Planting Date");

        PlantingDate.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N

        jLabel9.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(0, 0, 0));
        jLabel9.setText("Expected Harvest Date");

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

        AddCultivation.setBackground(new java.awt.Color(88, 129, 87));
        AddCultivation.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        AddCultivation.setForeground(new java.awt.Color(0, 0, 0));
        AddCultivation.setText("Add Cultivation");
        AddCultivation.setBorder(null);
        AddCultivation.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        AddCultivation.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                AddCultivationActionPerformed(evt);
            }
        });

        ClearCultivation.setBackground(new java.awt.Color(218, 215, 205));
        ClearCultivation.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        ClearCultivation.setForeground(new java.awt.Color(255, 0, 0));
        ClearCultivation.setText("Clear");
        ClearCultivation.setBorder(null);
        ClearCultivation.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        ClearCultivation.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ClearCultivationActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jSeparator1)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(8, 8, 8)
                                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 302, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE))))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(56, 56, 56)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addGroup(jPanel2Layout.createSequentialGroup()
                                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(SelectSeason, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel2Layout.createSequentialGroup()
                                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(26, 26, 26)
                                    .addComponent(SelectField, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel2Layout.createSequentialGroup()
                                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(26, 26, 26)
                                    .addComponent(SelectFarmer, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(26, 26, 26)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(SelectCrop, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(PlantingDate, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                        .addGap(0, 61, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 225, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(ExpectedHarvestDate)
                .addGap(24, 24, 24))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(AddCultivation, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(ClearCultivation, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(SelectFarmer, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(SelectField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(SelectSeason, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(SelectCrop, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(PlantingDate, javax.swing.GroupLayout.DEFAULT_SIZE, 38, Short.MAX_VALUE))
                .addGap(57, 57, 57)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(ExpectedHarvestDate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(45, 45, 45)
                .addComponent(AddCultivation, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(ClearCultivation, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jPanel3.setBackground(new java.awt.Color(88, 129, 87));

        jLabel10.setBackground(new java.awt.Color(0, 0, 0));
        jLabel10.setFont(new java.awt.Font("Geist ExtraBold", 1, 24)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(0, 0, 0));
        jLabel10.setText("Active Cultivations");

        jSeparator2.setForeground(new java.awt.Color(0, 0, 0));

        ActiveCultivationsTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Farmer", "Field", "Season", "Crop", "Planted Date", "Exp. Harvest Date"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Object.class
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
        jScrollPane1.setViewportView(ActiveCultivationsTable);
        if (ActiveCultivationsTable.getColumnModel().getColumnCount() > 0) {
            ActiveCultivationsTable.getColumnModel().getColumn(0).setResizable(false);
            ActiveCultivationsTable.getColumnModel().getColumn(1).setResizable(false);
            ActiveCultivationsTable.getColumnModel().getColumn(2).setResizable(false);
            ActiveCultivationsTable.getColumnModel().getColumn(3).setResizable(false);
            ActiveCultivationsTable.getColumnModel().getColumn(4).setResizable(false);
            ActiveCultivationsTable.getColumnModel().getColumn(5).setResizable(false);
        }

        jLabel11.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(0, 0, 0));
        jLabel11.setText("Status");

        CultivationStatus.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        CultivationStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Planned", "Planted", "Growing", "Harvested", "Completed", "Abandoned" }));

        DeleteCultivation.setBackground(new java.awt.Color(218, 215, 205));
        DeleteCultivation.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        DeleteCultivation.setForeground(new java.awt.Color(255, 0, 0));
        DeleteCultivation.setText("Delete Cultivation");
        DeleteCultivation.setBorder(null);
        DeleteCultivation.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        DeleteCultivation.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                DeleteCultivationActionPerformed(evt);
            }
        });

        UpdateCultivation.setBackground(new java.awt.Color(58, 90, 64));
        UpdateCultivation.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        UpdateCultivation.setForeground(new java.awt.Color(0, 0, 0));
        UpdateCultivation.setText("Update Cultivation");
        UpdateCultivation.setBorder(null);
        UpdateCultivation.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        UpdateCultivation.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                UpdateCultivationActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(14, 14, 14)
                                .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 302, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(191, 191, 191)
                                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(CultivationStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 157, Short.MAX_VALUE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jSeparator2, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jScrollPane1)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(DeleteCultivation, javax.swing.GroupLayout.PREFERRED_SIZE, 304, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(UpdateCultivation, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel10)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 328, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(CultivationStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(UpdateCultivation, javax.swing.GroupLayout.DEFAULT_SIZE, 47, Short.MAX_VALUE)
                    .addComponent(DeleteCultivation, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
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

    private void AddCultivationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AddCultivationActionPerformed
        String selectedFarmer = (String) SelectFarmer.getSelectedItem();
        String selectedField = (String) SelectField.getSelectedItem();
        String selectedSeason = (String) SelectSeason.getSelectedItem();
        String selectedCrop = (String) SelectCrop.getSelectedItem();
        java.util.Date plantDateUtil = PlantingDate.getDate();
        
        if (selectedFarmer == null || selectedFarmer.equals("Select Farmer")) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Please select a farmer!",
                "Validation Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (selectedField == null || selectedField.equals("Select Field")) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Please select a field!",
                "Validation Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (selectedSeason == null || selectedSeason.equals("Select Season")) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Please select a season!",
                "Validation Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (selectedCrop == null || selectedCrop.equals("Select Crop")) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Please select a crop!",
                "Validation Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (plantDateUtil == null) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Please select a planting date!",
                "Validation Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        Integer farmerId = farmerIdMap.get(selectedFarmer);
        Integer fieldId = fieldIdMap.get(selectedField);
        Integer seasonId = seasonIdMap.get(selectedSeason);
        Integer cropId = cropIdMap.get(selectedCrop);
        Integer daysToHarvest = cropDaysMap.get(selectedCrop);
        
        java.sql.Date plantedDate = new java.sql.Date(plantDateUtil.getTime());
        
        java.sql.Date expectedHarvestDate = null;
        if (daysToHarvest != null && daysToHarvest > 0) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(plantDateUtil);
            cal.add(Calendar.DAY_OF_MONTH, daysToHarvest);
            expectedHarvestDate = new java.sql.Date(cal.getTimeInMillis());
        }
        
        try (Connection conn = Database.Connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO cultivations (farmer_id, field_id, crop_id, season_id, planted_date, expected_harvest_date, status) VALUES (?, ?, ?, ?, ?, ?, 'PLANTED')")) {
            
            pstmt.setInt(1, farmerId);
            pstmt.setInt(2, fieldId);
            pstmt.setInt(3, cropId);
            pstmt.setInt(4, seasonId);
            pstmt.setDate(5, plantedDate);
            pstmt.setDate(6, expectedHarvestDate);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Cultivation added successfully!",
                    "Success",
                    javax.swing.JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                loadCultivationsTable();
            } else {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Failed to add cultivation!",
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
    }//GEN-LAST:event_AddCultivationActionPerformed

    private void ClearCultivationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ClearCultivationActionPerformed
        clearFields();
    }//GEN-LAST:event_ClearCultivationActionPerformed

    private void DeleteCultivationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DeleteCultivationActionPerformed
        if (selectedCultivationId == -1) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Please select a cultivation to delete!",
                "No Selection",
                javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = javax.swing.JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this cultivation?",
            "Confirm Delete",
            javax.swing.JOptionPane.YES_NO_OPTION,
            javax.swing.JOptionPane.WARNING_MESSAGE);
        
        if (confirm != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }
        
        String deleteQuery = "DELETE FROM cultivations WHERE cultivation_id = ?";
        
        try (Connection conn = Database.Connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(deleteQuery)) {
            
            pstmt.setInt(1, selectedCultivationId);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Cultivation deleted successfully!",
                    "Success",
                    javax.swing.JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                loadCultivationsTable();
            } else {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Failed to delete cultivation!",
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
    }//GEN-LAST:event_DeleteCultivationActionPerformed

    private void UpdateCultivationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UpdateCultivationActionPerformed
        if (selectedCultivationId == -1) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Please select a cultivation to update!",
                "No Selection",
                javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String selectedStatus = (String) CultivationStatus.getSelectedItem();
        
        if (selectedStatus == null || selectedStatus.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Please select a status!",
                "Validation Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String updateQuery = "UPDATE cultivations SET status = ? WHERE cultivation_id = ?";
        
        try (Connection conn = Database.Connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(updateQuery)) {
            
            pstmt.setString(1, selectedStatus);
            pstmt.setInt(2, selectedCultivationId);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Cultivation status updated successfully!",
                    "Success",
                    javax.swing.JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                loadCultivationsTable();
            } else {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Failed to update cultivation!",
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
    }//GEN-LAST:event_UpdateCultivationActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTable ActiveCultivationsTable;
    private javax.swing.JButton AddCultivation;
    private javax.swing.JButton ClearCultivation;
    private javax.swing.JComboBox<String> CultivationStatus;
    private javax.swing.JButton DeleteCultivation;
    private javax.swing.JTextField ExpectedHarvestDate;
    private com.toedter.calendar.JDateChooser PlantingDate;
    private javax.swing.JComboBox<String> SelectCrop;
    private javax.swing.JComboBox<String> SelectFarmer;
    private javax.swing.JComboBox<String> SelectField;
    private javax.swing.JComboBox<String> SelectSeason;
    private javax.swing.JButton UpdateCultivation;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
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
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    // End of variables declaration//GEN-END:variables
}
