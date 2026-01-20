package Interfaces;

import java.sql.*;
import javax.swing.table.DefaultTableModel;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;

public class CropHealth extends javax.swing.JPanel {
    
    private int selectedLogId = -1;
    private Map<String, Integer> cultivationIdMap = new HashMap<>();
    private Map<String, String> cultivationCropMap = new HashMap<>();
    private Map<String, String> cultivationFieldMap = new HashMap<>();

    public CropHealth() {
        initComponents();
        styleTable();
        loadCultivationsCombo();
        setupListeners();
    }
    
    private void styleTable() {
        CropHealthLogsTable.setRowHeight(28);
        CropHealthLogsTable.setFont(new java.awt.Font("Geist", 0, 14));
        CropHealthLogsTable.getTableHeader().setFont(new java.awt.Font("Geist", 1, 14));
        CropHealthLogsTable.getTableHeader().setBackground(new java.awt.Color(88, 129, 87));
        CropHealthLogsTable.getTableHeader().setForeground(new java.awt.Color(255, 255, 255));
        CropHealthLogsTable.setBackground(new java.awt.Color(255, 255, 255));
        CropHealthLogsTable.setSelectionBackground(new java.awt.Color(163, 177, 138));
        CropHealthLogsTable.setSelectionForeground(new java.awt.Color(0, 0, 0));
        CropHealthLogsTable.setShowGrid(true);
        CropHealthLogsTable.setGridColor(new java.awt.Color(218, 215, 205));
        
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

        for (int i = 0; i < CropHealthLogsTable.getColumnCount(); i++) {
            CropHealthLogsTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }
    
    private void setupListeners() {
        SelectCultivation.addActionListener(evt -> {
            String selected = (String) SelectCultivation.getSelectedItem();
            
            if (selected != null && !selected.equals("Select Cultivation")) {
                CropName.setText(cultivationCropMap.getOrDefault(selected, ""));
                FieldName.setText(cultivationFieldMap.getOrDefault(selected, ""));
                loadCropHealthLogsTable();
            } else {
                CropName.setText("");
                FieldName.setText("");
                clearTable();
            }
        });
        
        CropHealthLogsTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int selectedRow = CropHealthLogsTable.getSelectedRow();
                
                if (selectedRow >= 0) {
                    DefaultTableModel model = (DefaultTableModel) CropHealthLogsTable.getModel();
                    
                    if (model.getColumnCount() > 4) {
                        selectedLogId = (int) model.getValueAt(selectedRow, 4);
                        String severity = (String) model.getValueAt(selectedRow, 2);
                        String actionTaken = model.getValueAt(selectedRow, 3) != null ? 
                                           (String) model.getValueAt(selectedRow, 3) : "";
                        
                        SeverityLevelEdit.setSelectedItem(severity);
                        IssueDescriptionEdit.setText(actionTaken);
                    }
                }
            }
        });
    }
    
    private void loadCultivationsCombo() {
        SelectCultivation.removeAllItems();
        cultivationIdMap.clear();
        cultivationCropMap.clear();
        cultivationFieldMap.clear();
        SelectCultivation.addItem("Select Cultivation");
        
        String query = """
            SELECT c.cultivation_id, cr.crop_name, f.location_area, 
                   CONCAT(cr.crop_name, ' - ', f.location_area, ' (', s.name, ')') as display_name
            FROM cultivations c
            JOIN crops cr ON c.crop_id = cr.crop_id
            JOIN fields f ON c.field_id = f.field_id
            JOIN seasons s ON c.season_id = s.season_id
            WHERE c.status != 'HARVESTED'
            ORDER BY c.planted_date DESC
        """;
        
        try (Connection conn = Database.Connection.getConnection();
             Statement stmt = conn.createStatement();
                
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                int cultivationId = rs.getInt("cultivation_id");
                String cropName = rs.getString("crop_name");
                String fieldLocation = rs.getString("location_area");
                String displayName = rs.getString("display_name");
                
                SelectCultivation.addItem(displayName);
                cultivationIdMap.put(displayName, cultivationId);
                cultivationCropMap.put(displayName, cropName);
                cultivationFieldMap.put(displayName, fieldLocation);
            }
            
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Error loading cultivations: " + e.getMessage(),
                "Database Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            
            e.printStackTrace();
        }
    }
    
    private void loadCropHealthLogsTable() {
        DefaultTableModel model = (DefaultTableModel) CropHealthLogsTable.getModel();
        model.setRowCount(0);
        
        if (model.getColumnCount() == 4) {
            model.addColumn("ID");
        }
        
        String selectedCultivation = (String) SelectCultivation.getSelectedItem();
        if (selectedCultivation == null || selectedCultivation.equals("Select Cultivation")) {
            return;
        }
        
        Integer cultivationId = cultivationIdMap.get(selectedCultivation);
        if (cultivationId == null) {
            return;
        }
        
        String query = """
            SELECT log_id, log_date, issue_description, severity_level, action_taken
            FROM crop_health_logs
            WHERE cultivation_id = ?
            ORDER BY log_date DESC
        """;
        
        try (Connection conn = Database.Connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, cultivationId);
            ResultSet rs = pstmt.executeQuery();
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            
            while (rs.next()) {
                int logId = rs.getInt("log_id");
                
                java.sql.Date logDate = rs.getDate("log_date");
                
                String issueDescription = rs.getString("issue_description");
                String severityLevel = rs.getString("severity_level");
                String actionTaken = rs.getString("action_taken");
                
                String logDateStr = logDate != null ? dateFormat.format(logDate) : "N/A";
                
                model.addRow(new Object[]{
                    logDateStr,
                    issueDescription != null ? issueDescription : "",
                    severityLevel,
                    actionTaken != null ? actionTaken : "",
                    logId
                });
            }
            
            if (CropHealthLogsTable.getColumnCount() > 4) {
                CropHealthLogsTable.getColumnModel().getColumn(4).setMinWidth(0);
                CropHealthLogsTable.getColumnModel().getColumn(4).setMaxWidth(0);
                CropHealthLogsTable.getColumnModel().getColumn(4).setWidth(0);
            }
            
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Error loading health logs: " + e.getMessage(),
                "Database Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void clearTable() {
        DefaultTableModel model = (DefaultTableModel) CropHealthLogsTable.getModel();
        model.setRowCount(0);
    }
    
    private void clearFields() {
        SeverityLevel.setSelectedIndex(0);
        IssueDescription.setText("");
        SeverityLevelEdit.setSelectedIndex(0);
        IssueDescriptionEdit.setText("");
        selectedLogId = -1;
        CropHealthLogsTable.clearSelection();
    }
    
    private void clearAllFields() {
        SelectCultivation.setSelectedIndex(0);
        CropName.setText("");
        FieldName.setText("");
        clearFields();
        clearTable();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jSeparator1 = new javax.swing.JSeparator();
        jLabel7 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        SelectCultivation = new javax.swing.JComboBox<>();
        jPanel3 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        jLabel11 = new javax.swing.JLabel();
        CropName = new javax.swing.JTextField();
        FieldName = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jSeparator3 = new javax.swing.JSeparator();
        jLabel9 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        CropHealthLogsTable = new javax.swing.JTable();
        jLabel16 = new javax.swing.JLabel();
        SeverityLevelEdit = new javax.swing.JComboBox<>();
        jLabel17 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        IssueDescriptionEdit = new javax.swing.JTextArea();
        UpdateIssue = new javax.swing.JButton();
        jPanel5 = new javax.swing.JPanel();
        jSeparator4 = new javax.swing.JSeparator();
        jLabel10 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        SeverityLevel = new javax.swing.JComboBox<>();
        jScrollPane2 = new javax.swing.JScrollPane();
        IssueDescription = new javax.swing.JTextArea();
        Clear = new javax.swing.JButton();
        LogIssue = new javax.swing.JButton();

        jPanel1.setBackground(new java.awt.Color(218, 215, 205));

        jPanel2.setBackground(new java.awt.Color(163, 177, 138));

        jSeparator1.setForeground(new java.awt.Color(0, 0, 0));

        jLabel7.setBackground(new java.awt.Color(0, 0, 0));
        jLabel7.setFont(new java.awt.Font("Geist ExtraBold", 1, 24)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(0, 0, 0));
        jLabel7.setText("Cultivation Selection");

        jLabel14.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(0, 0, 0));
        jLabel14.setText("Select Cultivation");

        SelectCultivation.setEditable(true);
        SelectCultivation.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N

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
                                .addGap(9, 9, 9)
                                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 302, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE))))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addComponent(jLabel14, javax.swing.GroupLayout.DEFAULT_SIZE, 174, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(SelectCultivation, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(SelectCultivation, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel3.setBackground(new java.awt.Color(163, 177, 138));

        jLabel8.setBackground(new java.awt.Color(0, 0, 0));
        jLabel8.setFont(new java.awt.Font("Geist ExtraBold", 1, 24)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(0, 0, 0));
        jLabel8.setText("Cultivation Information");

        jSeparator2.setForeground(new java.awt.Color(0, 0, 0));

        jLabel11.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(0, 0, 0));
        jLabel11.setText("Crop");

        CropName.setEditable(false);
        CropName.setBackground(new java.awt.Color(255, 255, 255));
        CropName.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        CropName.setForeground(new java.awt.Color(0, 0, 0));
        CropName.setBorder(null);
        CropName.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                CropNameActionPerformed(evt);
            }
        });

        FieldName.setEditable(false);
        FieldName.setBackground(new java.awt.Color(255, 255, 255));
        FieldName.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        FieldName.setForeground(new java.awt.Color(0, 0, 0));
        FieldName.setBorder(null);
        FieldName.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                FieldNameActionPerformed(evt);
            }
        });

        jLabel12.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(0, 0, 0));
        jLabel12.setText("Field");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(CropName, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(FieldName, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(79, 79, 79))
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(8, 8, 8)
                        .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 332, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jSeparator2)
                        .addContainerGap())))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel12, javax.swing.GroupLayout.DEFAULT_SIZE, 38, Short.MAX_VALUE)
                        .addComponent(FieldName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(CropName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(25, 25, 25))
        );

        jPanel4.setBackground(new java.awt.Color(163, 177, 138));

        jSeparator3.setForeground(new java.awt.Color(0, 0, 0));

        jLabel9.setBackground(new java.awt.Color(0, 0, 0));
        jLabel9.setFont(new java.awt.Font("Geist ExtraBold", 1, 24)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(0, 0, 0));
        jLabel9.setText("Crop Health Logs");

        CropHealthLogsTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Date", "Issue", "Severity", "Action Taken"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, true
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(CropHealthLogsTable);
        if (CropHealthLogsTable.getColumnModel().getColumnCount() > 0) {
            CropHealthLogsTable.getColumnModel().getColumn(0).setResizable(false);
            CropHealthLogsTable.getColumnModel().getColumn(1).setResizable(false);
            CropHealthLogsTable.getColumnModel().getColumn(2).setResizable(false);
            CropHealthLogsTable.getColumnModel().getColumn(3).setResizable(false);
        }

        jLabel16.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(0, 0, 0));
        jLabel16.setText("Severity Level");

        SeverityLevelEdit.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        SeverityLevelEdit.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Low", "Medium", "High", "Critical" }));

        jLabel17.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(0, 0, 0));
        jLabel17.setText("Action Taken");

        IssueDescriptionEdit.setColumns(20);
        IssueDescriptionEdit.setFont(new java.awt.Font("Geist", 1, 14)); // NOI18N
        IssueDescriptionEdit.setLineWrap(true);
        IssueDescriptionEdit.setRows(5);
        jScrollPane3.setViewportView(IssueDescriptionEdit);

        UpdateIssue.setBackground(new java.awt.Color(58, 90, 64));
        UpdateIssue.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        UpdateIssue.setForeground(new java.awt.Color(255, 255, 255));
        UpdateIssue.setText("Update Issue");
        UpdateIssue.setBorder(null);
        UpdateIssue.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        UpdateIssue.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                UpdateIssueActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jSeparator3))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 302, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1)))
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 205, Short.MAX_VALUE))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addComponent(jScrollPane3)
                        .addGap(18, 18, 18)))
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(SeverityLevelEdit, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(UpdateIssue, javax.swing.GroupLayout.PREFERRED_SIZE, 261, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 173, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(0, 44, Short.MAX_VALUE)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(SeverityLevelEdit, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addComponent(UpdateIssue, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)))
                .addContainerGap())
        );

        jPanel5.setBackground(new java.awt.Color(163, 177, 138));

        jSeparator4.setForeground(new java.awt.Color(0, 0, 0));

        jLabel10.setBackground(new java.awt.Color(0, 0, 0));
        jLabel10.setFont(new java.awt.Font("Geist ExtraBold", 1, 24)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(0, 0, 0));
        jLabel10.setText("Log New Health Issue");

        jLabel13.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(0, 0, 0));
        jLabel13.setText("Severity Level");

        jLabel15.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(0, 0, 0));
        jLabel15.setText("Issue Description");

        SeverityLevel.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        SeverityLevel.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Low", "Medium", "High", "Critical" }));

        IssueDescription.setColumns(20);
        IssueDescription.setFont(new java.awt.Font("Geist", 1, 14)); // NOI18N
        IssueDescription.setLineWrap(true);
        IssueDescription.setRows(5);
        jScrollPane2.setViewportView(IssueDescription);

        Clear.setBackground(new java.awt.Color(58, 90, 64));
        Clear.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        Clear.setForeground(new java.awt.Color(255, 255, 255));
        Clear.setText("Clear");
        Clear.setBorder(null);
        Clear.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        Clear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ClearActionPerformed(evt);
            }
        });

        LogIssue.setBackground(new java.awt.Color(88, 129, 87));
        LogIssue.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        LogIssue.setForeground(new java.awt.Color(255, 255, 255));
        LogIssue.setText("Log Issue");
        LogIssue.setBorder(null);
        LogIssue.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        LogIssue.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                LogIssueActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addGap(14, 14, 14)
                                .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 302, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addGap(23, 23, 23)
                                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel5Layout.createSequentialGroup()
                                        .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(SeverityLevel, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addGap(14, 14, 14)
                                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 336, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 9, Short.MAX_VALUE))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(Clear, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jSeparator4)
                            .addComponent(LogIssue, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel10)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(SeverityLevel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(LogIssue, javax.swing.GroupLayout.DEFAULT_SIZE, 63, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Clear, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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

    private void CropNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CropNameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_CropNameActionPerformed

    private void FieldNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_FieldNameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_FieldNameActionPerformed

    private void ClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ClearActionPerformed
        clearFields();
    }//GEN-LAST:event_ClearActionPerformed

    private void LogIssueActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_LogIssueActionPerformed
        String selectedCultivation = (String) SelectCultivation.getSelectedItem();
        if (selectedCultivation == null || selectedCultivation.equals("Select Cultivation")) {
            javax.swing.JOptionPane.showMessageDialog(this, "Please select a cultivation first.", "Validation Error", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Integer cultivationId = cultivationIdMap.get(selectedCultivation);
        if (cultivationId == null) return;

        String severity = (String) SeverityLevel.getSelectedItem();
        String issue = IssueDescription.getText().trim();
        
        if (issue.isEmpty()) {
             javax.swing.JOptionPane.showMessageDialog(this, "Please describe the issue.", "Validation Error", javax.swing.JOptionPane.WARNING_MESSAGE);
             return;
        }

        try (Connection conn = Database.Connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO crop_health_logs (cultivation_id, log_date, issue_description, severity_level, action_taken) VALUES (?, CURDATE(), ?, ?, '')")) {
            
            pstmt.setInt(1, cultivationId);
            pstmt.setString(2, issue);
            pstmt.setString(3, severity);
            
            pstmt.executeUpdate();
            
            javax.swing.JOptionPane.showMessageDialog(this, "Health issue logged successfully.");
            loadCropHealthLogsTable();
            SeverityLevel.setSelectedIndex(0);
            IssueDescription.setText("");
            
        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(this, "Error logging issue: " + e.getMessage(), "Database Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_LogIssueActionPerformed

    private void UpdateIssueActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UpdateIssueActionPerformed
        if (selectedLogId == -1) {
            javax.swing.JOptionPane.showMessageDialog(this, "Please select a log entry from the table to update.", "Selection Error", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String severity = (String) SeverityLevelEdit.getSelectedItem();
        String action = IssueDescriptionEdit.getText().trim();
        
        try (Connection conn = Database.Connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "UPDATE crop_health_logs SET severity_level = ?, action_taken = ? WHERE log_id = ?")) {
            
            pstmt.setString(1, severity);
            pstmt.setString(2, action);
            pstmt.setInt(3, selectedLogId);
            
            int rows = pstmt.executeUpdate();
            
            if (rows > 0) {
                javax.swing.JOptionPane.showMessageDialog(this, "Issue updated successfully.");
                loadCropHealthLogsTable();
                SeverityLevelEdit.setSelectedIndex(0);
                IssueDescriptionEdit.setText("");
                selectedLogId = -1;
                CropHealthLogsTable.clearSelection();
            } else {
                 javax.swing.JOptionPane.showMessageDialog(this, "Error: Record not found.", "Database Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(this, "Error updating issue: " + e.getMessage(), "Database Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_UpdateIssueActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Clear;
    private javax.swing.JTable CropHealthLogsTable;
    private javax.swing.JTextField CropName;
    private javax.swing.JTextField FieldName;
    private javax.swing.JTextArea IssueDescription;
    private javax.swing.JTextArea IssueDescriptionEdit;
    private javax.swing.JButton LogIssue;
    private javax.swing.JComboBox<String> SelectCultivation;
    private javax.swing.JComboBox<String> SeverityLevel;
    private javax.swing.JComboBox<String> SeverityLevelEdit;
    private javax.swing.JButton UpdateIssue;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JSeparator jSeparator3;
    private javax.swing.JSeparator jSeparator4;
    // End of variables declaration//GEN-END:variables
}
