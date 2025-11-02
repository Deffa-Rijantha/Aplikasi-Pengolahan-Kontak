package view;

import controller.KontakController;
import java.io.*;
import model.Kontak;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PengelolaanKontakFrame extends javax.swing.JFrame {
    private DefaultTableModel model;
    private KontakController controller;

    public PengelolaanKontakFrame() {
        initComponents();
        controller = new KontakController();
        model = new DefaultTableModel(new String[]{"No", "Nama", "Nomor Telepon", "Kategori"}, 0);
        TblKontak.setModel(model);
        loadContacts();
    }
    private void loadContacts() {
    try {
        model.setRowCount(0);
        List<Kontak> contacts = controller.getAllContacts();
        int rowNumber = 1;
        for (Kontak contact : contacts) {
            model.addRow(new Object[]{
                rowNumber++,
                contact.getNama(),
                contact.getNomorTelepon(),
                contact.getKategori()
            });
        }
    } catch (SQLException e) {
        showError(e.getMessage());
    }
    
}
    private void addContact() {       
    String nama = TxtNama.getText().trim();
    String nomorTelepon = TxtNomorTelepon.getText().trim();
    String kategori = (String) CbKategori.getSelectedItem();

    if (!validatePhoneNumber(nomorTelepon)) {
        return; // Validasi nomor telepon gagal
    }

    try {
        // Cek duplikasi nomor telepon
        if (controller.isDuplicatePhoneNumber(nomorTelepon, null)) {
            JOptionPane.showMessageDialog(this, 
                "Kontak dengan nomor telepon ini sudah ada.", 
                "Kesalahan", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Simpan ke database
        controller.addContact(nama, nomorTelepon, kategori);
        loadContacts(); // Refresh tabel
        JOptionPane.showMessageDialog(this, "Kontak berhasil ditambahkan!");
        clearInputFields(); // Bersihkan form input
    } catch (SQLException ex) {
        showError("Gagal menambahkan kontak: " + ex.getMessage());
    }
}

private boolean validatePhoneNumber(String phoneNumber) {
    if (phoneNumber == null || phoneNumber.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Nomor telepon tidak boleh kosong.");
        return false;
    }
    if (!phoneNumber.matches("\\d+")) { // Hanya angka
        JOptionPane.showMessageDialog(this, "Nomor telepon hanya boleh berisi angka.");
        return false;
    }
    if (phoneNumber.length() < 8 || phoneNumber.length() > 15) { // Panjang 8–15
        JOptionPane.showMessageDialog(this, "Nomor telepon harus 8–15 digit.");
        return false;
    }
    return true;
}

private void clearInputFields() {
    TxtNama.setText("");
    TxtNomorTelepon.setText("");
    CbKategori.setSelectedIndex(0);
}
private void editContact() {
    int selectedRow = TblKontak.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Pilih kontak yang ingin diperbarui.", 
            "Kesalahan", JOptionPane.WARNING_MESSAGE);
        return;
    }

    try {
        List<Kontak> contacts = controller.getAllContacts();
        Kontak contact = contacts.get(selectedRow); // ambil kontak dari list
        int id = contact.getId();

        String nama = TxtNama.getText().trim();
        String nomorTelepon = TxtNomorTelepon.getText().trim();
        String kategori = (String) CbKategori.getSelectedItem();

        if (!validatePhoneNumber(nomorTelepon)) {
            return;
        }

        if (controller.isDuplicatePhoneNumber(nomorTelepon, id)) {
            JOptionPane.showMessageDialog(this, "Nomor telepon ini sudah ada.",
                "Kesalahan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        controller.updateContact(id, nama, nomorTelepon, kategori);
        loadContacts();
        JOptionPane.showMessageDialog(this, "Kontak berhasil diperbarui!");
        clearInputFields();
    } catch (SQLException ex) {
        showError("Gagal memperbarui kontak: " + ex.getMessage());
    }
}
private void deleteContact() {
    int selectedRow = TblKontak.getSelectedRow();
    if (selectedRow != -1) {
        try {
            List<Kontak> contacts = controller.getAllContacts();
            Kontak contact = contacts.get(selectedRow);
            int id = contact.getId();
            controller.deleteContact(id);
            loadContacts();
            JOptionPane.showMessageDialog(this, "Kontak berhasil dihapus!");
            clearInputFields();
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }
}
private void searchContact() {
    String keyword = TxtPencarian.getText().trim();
    if (!keyword.isEmpty()) {
        try {
            List<Kontak> contacts = controller.searchContacts(keyword);
            model.setRowCount(0);
            int rowNumber = 1;
            for (Kontak contact : contacts) {
                model.addRow(new Object[]{
                    rowNumber++,
                    contact.getNama(),
                    contact.getNomorTelepon(),
                    contact.getKategori()
                });
            }
            if (contacts.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Tidak ada kontak ditemukan.");
            }
        } catch (SQLException ex) {
            showError(ex.getMessage());
        }
    } else {
        loadContacts();
    }
}

private void populateInputFields(int selectedRow) {
    // Ambil data dari JTable dan tampilkan di input form
    String nama = model.getValueAt(selectedRow, 1).toString();
    String nomorTelepon = model.getValueAt(selectedRow, 2).toString();
    String kategori = model.getValueAt(selectedRow, 3).toString();

    TxtNama.setText(nama);
    TxtNomorTelepon.setText(nomorTelepon);
    CbKategori.setSelectedItem(kategori);
}
private void exportToCSV() { 
    JFileChooser fileChooser = new JFileChooser(); 
    fileChooser.setDialogTitle("Simpan File CSV"); 
    int userSelection = fileChooser.showSaveDialog(this); 
    if (userSelection == JFileChooser.APPROVE_OPTION) { 
        File fileToSave = fileChooser.getSelectedFile(); 
        if (!fileToSave.getAbsolutePath().endsWith(".csv")) { 
            fileToSave = new File(fileToSave.getAbsolutePath() + ".csv"); 
        } 
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileToSave))) { 
            writer.write("ID,Nama,Nomor Telepon,Kategori\n"); 
            for (int i = 0; i < model.getRowCount(); i++) { 
                writer.write( 
                    model.getValueAt(i, 0) + "," + 
                    model.getValueAt(i, 1) + "," + 
                    model.getValueAt(i, 2) + "," + 
                    model.getValueAt(i, 3) + "\n" 
                ); 
            } 
            JOptionPane.showMessageDialog(this, "Data berhasil diekspor ke " + fileToSave.getAbsolutePath()); 
        } catch (IOException ex) { 
            showError("Gagal menulis file: " + ex.getMessage()); 
        } 
    } 
} 

private void importFromCSV() { 
    showCSVGuide(); 
    int confirm = JOptionPane.showConfirmDialog( 
        this, 
        "Apakah Anda yakin file CSV yang dipilih sudah sesuai dengan format?", 
        "Konfirmasi Impor CSV", 
        JOptionPane.YES_NO_OPTION 
    ); 
    if (confirm == JOptionPane.YES_OPTION) { 
        JFileChooser fileChooser = new JFileChooser(); 
        fileChooser.setDialogTitle("Pilih File CSV"); 
        int userSelection = fileChooser.showOpenDialog(this); 
        if (userSelection == JFileChooser.APPROVE_OPTION) { 
            File fileToOpen = fileChooser.getSelectedFile(); 
            try (BufferedReader reader = new BufferedReader(new FileReader(fileToOpen))) { 
                String line = reader.readLine(); 
                if (!validateCSVHeader(line)) { 
                    JOptionPane.showMessageDialog(this, "Format header CSV tidak valid. Pastikan header adalah: ID,Nama,Nomor Telepon,Kategori", "Kesalahan CSV", JOptionPane.ERROR_MESSAGE); 
                    return; 
                } 
                int rowCount = 0; 
                int errorCount = 0; 
                int duplicateCount = 0; 
                StringBuilder errorLog = new StringBuilder("Baris dengan kesalahan:\n"); 
                while ((line = reader.readLine()) != null) { 
                    rowCount++; 
                    String[] data = line.split(","); 
                    if (data.length != 4) { 
                        errorCount++; 
                        errorLog.append("Baris ").append(rowCount + 1).append(": Format kolom tidak sesuai.\n"); 
                        continue; 
                    } 
                    String nama = data[1].trim(); 
                    String nomorTelepon = data[2].trim(); 
                    String kategori = data[3].trim(); 
                    if (nama.isEmpty() || nomorTelepon.isEmpty()) { 
                        errorCount++; 
                        errorLog.append("Baris ").append(rowCount + 1).append(": Nama atau Nomor Telepon kosong.\n"); 
                        continue; 
                    } 
                    if (!validatePhoneNumber(nomorTelepon)) { 
                        errorCount++; 
                        errorLog.append("Baris ").append(rowCount + 1).append(": Nomor Telepon tidak valid.\n"); 
                        continue; 
                    } 
                    try { 
                        if (controller.isDuplicatePhoneNumber(nomorTelepon, null)) { 
                            duplicateCount++; 
                            errorLog.append("Baris ").append(rowCount + 1).append(": Kontak sudah ada.\n"); 
                            continue; 
                        } 
                    } catch (SQLException ex) { 
                        Logger.getLogger(PengelolaanKontakFrame.class.getName()).log(Level.SEVERE, null, ex); 
                    } 
                    try { 
                        controller.addContact(nama, nomorTelepon, kategori); 
                    } catch (SQLException ex) { 
                        errorCount++; 
                        errorLog.append("Baris ").append(rowCount + 1).append(": Gagal menyimpan ke database - ").append(ex.getMessage()).append("\n"); 
                    } 
                } 
                loadContacts(); 
                if (errorCount > 0 || duplicateCount > 0) { 
                    errorLog.append("\nTotal baris dengan kesalahan: ").append(errorCount).append("\n"); 
                    errorLog.append("Total baris duplikat: ").append(duplicateCount).append("\n"); 
                    JOptionPane.showMessageDialog(this, errorLog.toString(), "Kesalahan Impor", JOptionPane.WARNING_MESSAGE); 
                } else { 
                    JOptionPane.showMessageDialog(this, "Semua data berhasil diimpor."); 
                } 
            } catch (IOException ex) { 
                showError("Gagal membaca file: " + ex.getMessage()); 
            } 
        } 
    } 
} 

private void showCSVGuide() { 
    String guideMessage = "Format CSV untuk impor data:\n" + 
        "- Header wajib: ID, Nama, Nomor Telepon, Kategori\n" + 
        "- ID dapat kosong (akan diisi otomatis)\n" + 
        "- Nama dan Nomor Telepon wajib diisi\n" + 
        "- Contoh isi file CSV:\n" + 
        "  1, Andi, 08123456789, Teman\n" + 
        "  2, Budi Doremi, 08567890123, Keluarga\n\n" + 
        "Pastikan file CSV sesuai format sebelum melakukan impor."; 
    JOptionPane.showMessageDialog(this, guideMessage, "Panduan Format CSV", JOptionPane.INFORMATION_MESSAGE); 
} 

private boolean validateCSVHeader(String header) { 
    return header != null && header.trim().equalsIgnoreCase("ID,Nama,Nomor Telepon,Kategori"); 
} 



private void showError(String message) {
    JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
}



    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        LblJudul = new javax.swing.JLabel();
        LblNamaKontak = new javax.swing.JLabel();
        LblNomorTelepon = new javax.swing.JLabel();
        LblKategori = new javax.swing.JLabel();
        TxtNama = new javax.swing.JTextField();
        TxtNomorTelepon = new javax.swing.JTextField();
        CbKategori = new javax.swing.JComboBox<>();
        BtnTambah = new javax.swing.JButton();
        BtnEdit = new javax.swing.JButton();
        BtnHapus = new javax.swing.JButton();
        LblPencarian = new javax.swing.JLabel();
        TxtPencarian = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        TblKontak = new javax.swing.JTable();
        BtnImport = new javax.swing.JButton();
        BtnExport = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        LblJudul.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        LblJudul.setText("Aplikasi Pengelolaan Kontak");

        LblNamaKontak.setText("Nama Kontak");

        LblNomorTelepon.setText("Nomor Telepon");

        LblKategori.setText("Kategori");

        TxtNama.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                TxtNamaActionPerformed(evt);
            }
        });

        CbKategori.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Keluarga", "Teman", "Kantor", " " }));

        BtnTambah.setText("Tambah");
        BtnTambah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnTambahActionPerformed(evt);
            }
        });

        BtnEdit.setText("Edit");
        BtnEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnEditActionPerformed(evt);
            }
        });

        BtnHapus.setText("Hapus");
        BtnHapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnHapusActionPerformed(evt);
            }
        });

        LblPencarian.setText("Pencarian");

        TxtPencarian.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                TxtPencarianKeyTyped(evt);
            }
        });

        TblKontak.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        TblKontak.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                TblKontakMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(TblKontak);

        BtnImport.setText("Import");
        BtnImport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnImportActionPerformed(evt);
            }
        });

        BtnExport.setText("Export");
        BtnExport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnExportActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addComponent(LblNamaKontak)
                                    .addGap(18, 18, 18)
                                    .addComponent(TxtNama, javax.swing.GroupLayout.PREFERRED_SIZE, 295, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(LblNomorTelepon)
                                        .addComponent(LblKategori)
                                        .addComponent(LblPencarian))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                            .addComponent(BtnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGap(18, 18, 18)
                                            .addComponent(BtnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGap(18, 18, 18)
                                            .addComponent(BtnHapus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                        .addComponent(TxtNomorTelepon)
                                        .addComponent(CbKategori, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(TxtPencarian))))
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 406, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addComponent(LblJudul)
                                .addGap(78, 78, 78))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addComponent(BtnExport)
                                .addGap(18, 18, 18)
                                .addComponent(BtnImport)
                                .addContainerGap())))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(LblJudul)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(LblNamaKontak)
                    .addComponent(TxtNama, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(LblNomorTelepon)
                    .addComponent(TxtNomorTelepon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(LblKategori)
                    .addComponent(CbKategori, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(BtnTambah)
                    .addComponent(BtnEdit)
                    .addComponent(BtnHapus))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(LblPencarian)
                    .addComponent(TxtPencarian, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(BtnImport)
                    .addComponent(BtnExport))
                .addContainerGap(18, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void TxtNamaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TxtNamaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_TxtNamaActionPerformed

    private void BtnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnTambahActionPerformed
        // TODO add your handling code here:
        addContact();
    }//GEN-LAST:event_BtnTambahActionPerformed

    private void BtnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnEditActionPerformed
        // TODO add your handling code here:
        editContact();
    }//GEN-LAST:event_BtnEditActionPerformed

    private void TblKontakMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_TblKontakMouseClicked
        // TODO add your handling code here:
        int selectedRow = TblKontak.getSelectedRow();
        if (selectedRow != -1) {
        populateInputFields(selectedRow);
}
    }//GEN-LAST:event_TblKontakMouseClicked

    private void BtnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnHapusActionPerformed
        // TODO add your handling code here:
        deleteContact();
    }//GEN-LAST:event_BtnHapusActionPerformed

    private void TxtPencarianKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TxtPencarianKeyTyped
        // TODO add your handling code here:
        searchContact();
    }//GEN-LAST:event_TxtPencarianKeyTyped

    private void BtnExportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnExportActionPerformed
        // TODO add your handling code here:
        exportToCSV(); 
    }//GEN-LAST:event_BtnExportActionPerformed

    private void BtnImportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnImportActionPerformed
        // TODO add your handling code here:
        importFromCSV();
    }//GEN-LAST:event_BtnImportActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(PengelolaanKontakFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(PengelolaanKontakFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(PengelolaanKontakFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(PengelolaanKontakFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new PengelolaanKontakFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtnEdit;
    private javax.swing.JButton BtnExport;
    private javax.swing.JButton BtnHapus;
    private javax.swing.JButton BtnImport;
    private javax.swing.JButton BtnTambah;
    private javax.swing.JComboBox<String> CbKategori;
    private javax.swing.JLabel LblJudul;
    private javax.swing.JLabel LblKategori;
    private javax.swing.JLabel LblNamaKontak;
    private javax.swing.JLabel LblNomorTelepon;
    private javax.swing.JLabel LblPencarian;
    private javax.swing.JTable TblKontak;
    private javax.swing.JTextField TxtNama;
    private javax.swing.JTextField TxtNomorTelepon;
    private javax.swing.JTextField TxtPencarian;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
