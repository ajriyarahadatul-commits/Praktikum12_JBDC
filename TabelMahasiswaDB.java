package jdbc;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class TabelMahasiswaDB {
    private static final String URL = "jdbc:mysql://localhost:3306/praktikum_pbo";
    private static final String USER = "root";
    // Samakan passwordnya seperti sebelumnya ya!
    private static final String PASS = "JIYAsukaMATCHA18_";

    private static DefaultTableModel muatData() {
        String[] kolom = {"NIM", "Nama", "Jurusan", "IPK"};
        DefaultTableModel model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        String sql = "SELECT nim, nama, jurusan, ipk FROM mahasiswa ORDER BY nim";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("nim"),
                    rs.getString("nama"),
                    rs.getString("jurusan"),
                    rs.getDouble("ipk")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Gagal memuat data: " + e.getMessage(),
                "Error DB", JOptionPane.ERROR_MESSAGE);
        }
        return model;
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Data Mahasiswa dari Database");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(650, 380);
        frame.setLocationRelativeTo(null);

        DefaultTableModel model = muatData();
        JTable tabel = new JTable(model);
        tabel.setRowHeight(24);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel panelAtas = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton btnRefresh = new JButton("Refresh");
        JButton btnTambah = new JButton("Tambah...");
        JButton btnEdit = new JButton("Edit...");
        JButton btnHapus = new JButton("Hapus Terpilih");

        panelAtas.add(btnRefresh);
        panelAtas.add(btnTambah);
        panelAtas.add(btnEdit);
        panelAtas.add(btnHapus);

        frame.add(panelAtas, BorderLayout.NORTH);
        frame.add(new JScrollPane(tabel), BorderLayout.CENTER);

        JLabel lblStatus = new JLabel();
        lblStatus.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        updateStatus(lblStatus, model);
        frame.add(lblStatus, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> {
            DefaultTableModel baru = muatData();
            model.setRowCount(0);
            for (int i = 0; i < baru.getRowCount(); i++) {
                model.addRow(new Object[]{
                    baru.getValueAt(i, 0), baru.getValueAt(i, 1),
                    baru.getValueAt(i, 2), baru.getValueAt(i, 3)
                });
            }
            updateStatus(lblStatus, model);
        });

        btnTambah.addActionListener(e -> {
            JTextField tfNim = new JTextField();
            JTextField tfNama = new JTextField();
            JTextField tfJur = new JTextField();
            JTextField tfIpk = new JTextField();

            JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));
            form.add(new JLabel("NIM:")); form.add(tfNim);
            form.add(new JLabel("Nama:")); form.add(tfNama);
            form.add(new JLabel("Jurusan:")); form.add(tfJur);
            form.add(new JLabel("IPK:")); form.add(tfIpk);

            int hasil = JOptionPane.showConfirmDialog(frame, form,
                "Tambah Mahasiswa", JOptionPane.OK_CANCEL_OPTION);
            if (hasil != JOptionPane.OK_OPTION) return;

            try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
                 PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO mahasiswa (nim, nama, jurusan, ipk) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, tfNim.getText().trim());
                ps.setString(2, tfNama.getText().trim());
                ps.setString(3, tfJur.getText().trim());
                ps.setDouble(4, Double.parseDouble(tfIpk.getText().trim()));
                ps.executeUpdate();

                btnRefresh.doClick();
            } catch (SQLException | NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame,
                    "Gagal tambah: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnEdit.addActionListener(e -> {
            int baris = tabel.getSelectedRow();
            if (baris == -1) {
                JOptionPane.showMessageDialog(frame, "Pilih baris yang ingin diedit terlebih dahulu.");
                return;
            }

            String nimLama = model.getValueAt(baris, 0).toString();
            String namaLama = model.getValueAt(baris, 1).toString();
            String jurLama = model.getValueAt(baris, 2).toString();
            String ipkLama = model.getValueAt(baris, 3).toString();

            JTextField tfNim = new JTextField(nimLama);
            tfNim.setEditable(false);
            JTextField tfNama = new JTextField(namaLama);
            JTextField tfJur = new JTextField(jurLama);
            JTextField tfIpk = new JTextField(ipkLama);

            JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));
            form.add(new JLabel("NIM:")); form.add(tfNim);
            form.add(new JLabel("Nama:")); form.add(tfNama);
            form.add(new JLabel("Jurusan:")); form.add(tfJur);
            form.add(new JLabel("IPK:")); form.add(tfIpk);

            int hasil = JOptionPane.showConfirmDialog(frame, form,
                "Edit Data Mahasiswa", JOptionPane.OK_CANCEL_OPTION);
            if (hasil != JOptionPane.OK_OPTION) return;

            String sql = "UPDATE mahasiswa SET nama = ?, jurusan = ?, ipk = ? WHERE nim = ?";
            try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, tfNama.getText().trim());
                ps.setString(2, tfJur.getText().trim());
                ps.setDouble(3, Double.parseDouble(tfIpk.getText().trim()));
                ps.setString(4, nimLama);

                int barisTerupdate = ps.executeUpdate();
                if (barisTerupdate > 0) {
                    btnRefresh.doClick();
                    JOptionPane.showMessageDialog(frame, "Data berhasil diperbarui.");
                }
            } catch (SQLException | NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame,
                    "Gagal update: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnHapus.addActionListener(e -> {
            int baris = tabel.getSelectedRow();
            if (baris == -1) {
                JOptionPane.showMessageDialog(frame, "Pilih baris dulu.");
                return;
            }
            String nim = model.getValueAt(baris, 0).toString();
            int konf = JOptionPane.showConfirmDialog(frame,
                "Hapus mahasiswa NIM " + nim + "?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (konf != JOptionPane.YES_OPTION) return;

            try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
                 PreparedStatement ps = conn.prepareStatement(
                     "DELETE FROM mahasiswa WHERE nim = ?")) {
                ps.setString(1, nim);
                int hasil = ps.executeUpdate();
                if (hasil > 0) {
                    model.removeRow(baris);
                    updateStatus(lblStatus, model);
                    JOptionPane.showMessageDialog(frame, "Data terhapus.");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(frame,
                    "Gagal hapus: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        frame.setVisible(true);
    }

    private static void updateStatus(JLabel lbl, DefaultTableModel model) {
        lbl.setText(model.getRowCount() + " mahasiswa terdaftar");
    }
}