package Interfaces;

import java.sql.*;
import javax.swing.table.DefaultTableModel;
import java.text.SimpleDateFormat;

public class FarmerRegistration extends javax.swing.JPanel {
    
    private int selectedFarmerId = -1;

    public FarmerRegistration() {
        initComponents();
        styleTable();
        loadFarmersTable();
        setupTableListener();
    }
    
    private void styleTable() {
        FarmersTable.setRowHeight(28);
        FarmersTable.setFont(new java.awt.Font("Geist", 0, 14));
        FarmersTable.getTableHeader().setFont(new java.awt.Font("Geist", 1, 14));
        FarmersTable.getTableHeader().setBackground(new java.awt.Color(88, 129, 87));
        FarmersTable.getTableHeader().setForeground(new java.awt.Color(255, 255, 255));
        FarmersTable.setBackground(new java.awt.Color(255, 255, 255));
        FarmersTable.setSelectionBackground(new java.awt.Color(163, 177, 138));
        FarmersTable.setSelectionForeground(new java.awt.Color(0, 0, 0));
        FarmersTable.setShowGrid(true);
        FarmersTable.setGridColor(new java.awt.Color(218, 215, 205));
        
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
        
        for (int i = 0; i < FarmersTable.getColumnCount(); i++) {
            FarmersTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }
    
    private void setupTableListener() {
        FarmersTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int selectedRow = FarmersTable.getSelectedRow();
                if (selectedRow >= 0) {
                    populateEditFields(selectedRow);
                }
            }
        });
    }
    
    private void populateEditFields(int row) {
        DefaultTableModel model = (DefaultTableModel) FarmersTable.getModel();
        
        String fullName = (String) model.getValueAt(row, 0);
        String contactNumber = (String) model.getValueAt(row, 1);
        String address = (String) model.getValueAt(row, 2);
        
        selectedFarmerId = (int) model.getValueAt(row, 4);
        
        EditContact.setText(contactNumber);
        AddressEdit.setText(address);
    }
    
    private void loadFarmersTable() {
        DefaultTableModel model = (DefaultTableModel) FarmersTable.getModel();
        model.setRowCount(0);
        
        String query = "SELECT farmer_id, full_name, contact_number, address, registered_date FROM farmers ORDER BY registered_date DESC";
        
        try (Connection conn = Database.Connection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            
            while (rs.next()) {
                int farmerId = rs.getInt("farmer_id");
                String fullName = rs.getString("full_name");
                String contactNumber = rs.getString("contact_number");
                String address = rs.getString("address");
                Timestamp registeredDate = rs.getTimestamp("registered_date");
                String formattedDate = registeredDate != null ? dateFormat.format(registeredDate) : "N/A";
                
                model.addRow(new Object[]{fullName, contactNumber, address, formattedDate, farmerId});
            }
            
            if (FarmersTable.getColumnCount() > 4) {
                FarmersTable.getColumnModel().getColumn(4).setMinWidth(0);
                FarmersTable.getColumnModel().getColumn(4).setMaxWidth(0);
                FarmersTable.getColumnModel().getColumn(4).setWidth(0);
            }
            
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Error loading farmers data: " + e.getMessage(),
                "Database Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jTextArea1 = new javax.swing.JTextArea();
        RegisterFarmerBtn = new javax.swing.JButton();
        ClearBtn = new javax.swing.JButton();
        jSeparator1 = new javax.swing.JSeparator();
        jPanel3 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        jScrollPane1 = new javax.swing.JScrollPane();
        FarmersTable = new javax.swing.JTable();
        jPanel5 = new javax.swing.JPanel();
        DeleteFarmer = new javax.swing.JButton();
        EditFarmer = new javax.swing.JButton();
        jLabel6 = new javax.swing.JLabel();
        EditContact = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        AddressEdit = new javax.swing.JTextArea();

        jPanel1.setBackground(new java.awt.Color(218, 215, 205));

        jPanel2.setBackground(new java.awt.Color(163, 177, 138));

        jPanel4.setBackground(new java.awt.Color(163, 177, 138));

        jLabel7.setBackground(new java.awt.Color(0, 0, 0));
        jLabel7.setFont(new java.awt.Font("Geist ExtraBold", 1, 24)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(0, 0, 0));
        jLabel7.setText("Farmer Registration");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel4Layout.createSequentialGroup()
                    .addGap(8, 8, 8)
                    .addComponent(jLabel7)
                    .addContainerGap(8, Short.MAX_VALUE)))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 46, Short.MAX_VALUE)
            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel4Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jLabel7)
                    .addContainerGap(7, Short.MAX_VALUE)))
        );

        jLabel3.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 0, 0));
        jLabel3.setText("Full Name");

        jTextField1.setBackground(new java.awt.Color(255, 255, 255));
        jTextField1.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jTextField1.setForeground(new java.awt.Color(0, 0, 0));
        jTextField1.setBorder(null);

        jLabel4.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 0, 0));
        jLabel4.setText("Contact No.");

        jTextField2.setBackground(new java.awt.Color(255, 255, 255));
        jTextField2.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jTextField2.setForeground(new java.awt.Color(0, 0, 0));
        jTextField2.setBorder(null);

        jLabel5.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(0, 0, 0));
        jLabel5.setText("Address");

        jTextArea1.setBackground(new java.awt.Color(255, 255, 255));
        jTextArea1.setColumns(20);
        jTextArea1.setFont(new java.awt.Font("Geist", 1, 14)); // NOI18N
        jTextArea1.setLineWrap(true);
        jTextArea1.setRows(5);

        RegisterFarmerBtn.setBackground(new java.awt.Color(52, 78, 65));
        RegisterFarmerBtn.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        RegisterFarmerBtn.setForeground(new java.awt.Color(255, 255, 255));
        RegisterFarmerBtn.setText("Register Farmer");
        RegisterFarmerBtn.setBorder(null);
        RegisterFarmerBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        RegisterFarmerBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                RegisterFarmerBtnActionPerformed(evt);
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

        jSeparator1.setForeground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(ClearBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(RegisterFarmerBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jSeparator1)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel2Layout.createSequentialGroup()
                                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel2Layout.createSequentialGroup()
                                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jTextArea1, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jTextField2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE))))
                                .addGap(0, 0, Short.MAX_VALUE)))))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextArea1, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 49, Short.MAX_VALUE)
                .addComponent(RegisterFarmerBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(ClearBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(44, 44, 44))
        );

        jPanel3.setBackground(new java.awt.Color(88, 129, 87));

        jLabel8.setBackground(new java.awt.Color(0, 0, 0));
        jLabel8.setFont(new java.awt.Font("Geist ExtraBold", 1, 24)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(0, 0, 0));
        jLabel8.setText("Available Farmers List");

        jSeparator2.setForeground(new java.awt.Color(0, 0, 0));

        FarmersTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Name", "Contact Number", "Address", "Registered Date"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(FarmersTable);
        if (FarmersTable.getColumnModel().getColumnCount() > 0) {
            FarmersTable.getColumnModel().getColumn(0).setResizable(false);
            FarmersTable.getColumnModel().getColumn(1).setResizable(false);
            FarmersTable.getColumnModel().getColumn(2).setResizable(false);
            FarmersTable.getColumnModel().getColumn(3).setResizable(false);
        }

        jPanel5.setBackground(new java.awt.Color(88, 129, 87));

        DeleteFarmer.setBackground(new java.awt.Color(218, 215, 205));
        DeleteFarmer.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        DeleteFarmer.setForeground(new java.awt.Color(255, 0, 0));
        DeleteFarmer.setText("Delete Farmer");
        DeleteFarmer.setBorder(null);
        DeleteFarmer.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        DeleteFarmer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                DeleteFarmerActionPerformed(evt);
            }
        });

        EditFarmer.setBackground(new java.awt.Color(163, 177, 138));
        EditFarmer.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        EditFarmer.setForeground(new java.awt.Color(0, 0, 0));
        EditFarmer.setText("Edit Farmer");
        EditFarmer.setBorder(null);
        EditFarmer.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        EditFarmer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                EditFarmerActionPerformed(evt);
            }
        });

        jLabel6.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 0, 0));
        jLabel6.setText("Contact No.");

        EditContact.setBackground(new java.awt.Color(255, 255, 255));
        EditContact.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        EditContact.setForeground(new java.awt.Color(0, 0, 0));
        EditContact.setBorder(null);

        jLabel9.setFont(new java.awt.Font("Geist", 1, 18)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(0, 0, 0));
        jLabel9.setText("Address");

        AddressEdit.setBackground(new java.awt.Color(255, 255, 255));
        AddressEdit.setColumns(20);
        AddressEdit.setFont(new java.awt.Font("Geist", 1, 14)); // NOI18N
        AddressEdit.setLineWrap(true);
        AddressEdit.setRows(5);

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(EditContact, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(DeleteFarmer, javax.swing.GroupLayout.PREFERRED_SIZE, 352, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(AddressEdit, javax.swing.GroupLayout.PREFERRED_SIZE, 261, Short.MAX_VALUE)
                        .addContainerGap())
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(EditFarmer, javax.swing.GroupLayout.DEFAULT_SIZE, 368, Short.MAX_VALUE))))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(EditContact, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(AddressEdit, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(EditFarmer, javax.swing.GroupLayout.DEFAULT_SIZE, 49, Short.MAX_VALUE)
                    .addComponent(DeleteFarmer, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jSeparator2)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(8, 8, 8)
                        .addComponent(jLabel8)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 304, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(12, Short.MAX_VALUE))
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

    private void RegisterFarmerBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_RegisterFarmerBtnActionPerformed
        String fullName = jTextField1.getText().trim();
        String contactNumber = jTextField2.getText().trim();
        String address = jTextArea1.getText().trim();

        if (fullName.isEmpty() || contactNumber.isEmpty() || address.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, 
                "All fields are required!", 
                "Validation Error", 
                javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!contactNumber.matches("\\d{10,15}")) {
            javax.swing.JOptionPane.showMessageDialog(this, 
                "Contact number must be 10-15 digits!", 
                "Validation Error", 
                javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = Database.Connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO farmers (full_name, contact_number, address) VALUES (?, ?, ?)")) {

            pstmt.setString(1, fullName);
            pstmt.setString(2, contactNumber);
            pstmt.setString(3, address);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                javax.swing.JOptionPane.showMessageDialog(this, 
                    "Farmer registered successfully!", 
                    "Success", 
                    javax.swing.JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                loadFarmersTable();
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, 
                    "Failed to register farmer!", 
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
    }//GEN-LAST:event_RegisterFarmerBtnActionPerformed

    private void ClearBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ClearBtnActionPerformed
        clearFields();
    }//GEN-LAST:event_ClearBtnActionPerformed

    private void DeleteFarmerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DeleteFarmerActionPerformed
        if (selectedFarmerId == -1) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Please select a farmer from the table first!",
                "No Selection",
                javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = javax.swing.JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this farmer?\nThis action cannot be undone.",
            "Confirm Deletion",
            javax.swing.JOptionPane.YES_NO_OPTION,
            javax.swing.JOptionPane.WARNING_MESSAGE);
        
        if (confirm != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }
        
        try (Connection conn = Database.Connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("DELETE FROM farmers WHERE farmer_id = ?")) {
            
            pstmt.setInt(1, selectedFarmerId);
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Farmer deleted successfully!",
                    "Success",
                    javax.swing.JOptionPane.INFORMATION_MESSAGE);
                
                clearFields();
                clearEditFields();
                selectedFarmerId = -1;
                loadFarmersTable();
            } else {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Failed to delete farmer!",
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
    }//GEN-LAST:event_DeleteFarmerActionPerformed

    private void EditFarmerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_EditFarmerActionPerformed
        if (selectedFarmerId == -1) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Please select a farmer from the table first!",
                "No Selection",
                javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String contactNumber = EditContact.getText().trim();
        String address = AddressEdit.getText().trim();
        
        if (contactNumber.isEmpty() || address.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Contact number and address are required!",
                "Validation Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!contactNumber.matches("\\d{10,15}")) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Contact number must be 10-15 digits!",
                "Validation Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try (Connection conn = Database.Connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "UPDATE farmers SET contact_number = ?, address = ? WHERE farmer_id = ?")) {
            
            pstmt.setString(1, contactNumber);
            pstmt.setString(2, address);
            pstmt.setInt(3, selectedFarmerId);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Farmer updated successfully!",
                    "Success",
                    javax.swing.JOptionPane.INFORMATION_MESSAGE);
                
                clearEditFields();
                selectedFarmerId = -1;
                loadFarmersTable();
            } else {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Failed to update farmer!",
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
    }//GEN-LAST:event_EditFarmerActionPerformed

    private void clearFields() {
        jTextField1.setText("");
        jTextField2.setText("");
        jTextArea1.setText("");
        jTextField1.requestFocus();
        selectedFarmerId = -1;
    }
    
    private void clearEditFields() {
        EditContact.setText("");
        AddressEdit.setText("");
        selectedFarmerId = -1;
        FarmersTable.clearSelection();
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextArea AddressEdit;
    private javax.swing.JButton ClearBtn;
    private javax.swing.JButton DeleteFarmer;
    private javax.swing.JTextField EditContact;
    private javax.swing.JButton EditFarmer;
    private javax.swing.JTable FarmersTable;
    private javax.swing.JButton RegisterFarmerBtn;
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
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JTextArea jTextArea1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    // End of variables declaration//GEN-END:variables
}
