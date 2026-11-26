import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MainApp extends JFrame {
    private JTextField txtKode, txtNama, txtStok, txtHarga;
    private JButton btnSimpan, btnUpdate, btnHapus, btnRefresh;
    private JLabel lblStatus;
    private JTable tabelProduk;
    private DefaultTableModel tableModel;
    private ProdukDAO produkDAO;

    public MainApp() {
        produkDAO = new ProdukDAO();

        setTitle("Sistem Inventaris Produk (Thread & JDBC DAO)");
        setSize(680, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel panelForm = new JPanel(new GridLayout(4, 2, 8, 8));
        panelForm.setBorder(BorderFactory.createTitledBorder("Form Input Produk"));

        txtKode = new JTextField();
        txtNama = new JTextField();
        txtStok = new JTextField();
        txtHarga = new JTextField();

        panelForm.add(new JLabel("Kode Produk:"));
        panelForm.add(txtKode);
        panelForm.add(new JLabel("Nama Produk:"));
        panelForm.add(txtNama);
        panelForm.add(new JLabel("Stok:"));
        panelForm.add(txtStok);
        panelForm.add(new JLabel("Harga (Rp):"));
        panelForm.add(txtHarga);

        JPanel panelKontrol = new JPanel(new BorderLayout(5, 5));
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));

        btnSimpan = new JButton("Simpan");
        btnUpdate = new JButton("Update Stok");
        btnHapus = new JButton("Hapus");
        btnRefresh = new JButton("Refresh Data");

        panelTombol.add(btnSimpan);
        panelTombol.add(btnUpdate);
        panelTombol.add(btnHapus);
        panelTombol.add(btnRefresh);

        lblStatus = new JLabel("Status: Ready", SwingConstants.CENTER);
        lblStatus.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblStatus.setForeground(new Color(0, 102, 51));

        panelKontrol.add(panelTombol, BorderLayout.NORTH);
        panelKontrol.add(lblStatus, BorderLayout.SOUTH);

        JPanel panelAtas = new JPanel(new BorderLayout(5, 5));
        panelAtas.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        panelAtas.add(panelForm, BorderLayout.CENTER);
        panelAtas.add(panelKontrol, BorderLayout.SOUTH);

        String[] kolom = {"ID", "Kode", "Nama Produk", "Stok", "Harga"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelProduk = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tabelProduk);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        add(panelAtas, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> prosesSimpan());
        btnUpdate.addActionListener(e -> prosesUpdate());
        btnHapus.addActionListener(e -> prosesHapus());
        btnRefresh.addActionListener(e -> muatDataKeTabel());

        muatDataKeTabel();
    }

    private void setKontrolAktif(boolean aktif, String teksStatus, Color warna) {
        btnSimpan.setEnabled(aktif);
        btnUpdate.setEnabled(aktif);
        btnHapus.setEnabled(aktif);
        btnRefresh.setEnabled(aktif);
        lblStatus.setText(teksStatus);
        lblStatus.setForeground(warna);
    }

    private void prosesSimpan() {
        String kode = txtKode.getText().trim();
        String nama = txtNama.getText().trim();
        String stokStr = txtStok.getText().trim();
        String hargaStr = txtHarga.getText().trim();

        if (kode.isEmpty() || nama.isEmpty() || stokStr.isEmpty() || hargaStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua kolom wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int stok, harga;
        try {
            stok = Integer.parseInt(stokStr);
            harga = Integer.parseInt(hargaStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Stok dan Harga harus berupa angka!", "Error Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        setKontrolAktif(false, "Status: Saving...", Color.BLUE);

        new Thread(() -> {
            try {

                Thread.sleep(1000);

                Produk produkBaru = new Produk(kode, nama, stok, harga);
                produkDAO.insertProduk(produkBaru);

                SwingUtilities.invokeLater(() -> {
                    txtKode.setText("");
                    txtNama.setText("");
                    txtStok.setText("");
                    txtHarga.setText("");
                    setKontrolAktif(true, "Status: Data berhasil disimpan!", new Color(0, 102, 51));
                    muatDataKeTabel();
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setKontrolAktif(true, "Status: Gagal menyimpan data!", Color.RED);
                    JOptionPane.showMessageDialog(this, "Error Database: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }

    private void prosesUpdate() {
        int barisTerpilih = tabelProduk.getSelectedRow();
        if (barisTerpilih == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris produk di tabel terlebih dahulu!", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(barisTerpilih, 0);
        String inputStok = JOptionPane.showInputDialog(this, "Masukkan jumlah stok baru:");
        if (inputStok == null || inputStok.trim().isEmpty()) return;

        int stokBaru;
        try {
            stokBaru = Integer.parseInt(inputStok.trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Stok harus berupa angka!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        setKontrolAktif(false, "Status: Updating...", Color.BLUE);

        new Thread(() -> {
            try {
                Thread.sleep(700);
                produkDAO.updateStok(id, stokBaru);

                SwingUtilities.invokeLater(() -> {
                    setKontrolAktif(true, "Status: Stok berhasil diperbarui!", new Color(0, 102, 51));
                    muatDataKeTabel();
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setKontrolAktif(true, "Status: Gagal update stok!", Color.RED);
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }

    private void prosesHapus() {
        int barisTerpilih = tabelProduk.getSelectedRow();
        if (barisTerpilih == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris produk yang ingin dihapus!", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(barisTerpilih, 0);
        int konfirmasi = JOptionPane.showConfirmDialog(this, "Hapus produk ID " + id + "?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        setKontrolAktif(false, "Status: Deleting...", Color.BLUE);

        new Thread(() -> {
            try {
                Thread.sleep(700);
                produkDAO.deleteProduk(id);

                SwingUtilities.invokeLater(() -> {
                    setKontrolAktif(true, "Status: Data berhasil dihapus!", new Color(0, 102, 51));
                    muatDataKeTabel();
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setKontrolAktif(true, "Status: Gagal menghapus data!", Color.RED);
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }

    private void muatDataKeTabel() {
        setKontrolAktif(false, "Status: Loading data...", Color.BLUE);

        new Thread(() -> {
            try {
                List<Produk> list = produkDAO.getAllProduk();

                SwingUtilities.invokeLater(() -> {
                    tableModel.setRowCount(0);
                    for (Produk p : list) {
                        Object[] row = {p.getId(), p.getKodeProduk(), p.getNamaProduk(), p.getStok(), p.getHarga()};
                        tableModel.addRow(row);
                    }
                    setKontrolAktif(true, "Status: Ready (" + list.size() + " data dimuat)", new Color(0, 102, 51));
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setKontrolAktif(true, "Status: Gagal memuat database!", Color.RED);
                    JOptionPane.showMessageDialog(this, "Pastikan MySQL XAMPP aktif! Error: " + ex.getMessage(), "Koneksi Gagal", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainApp().setVisible(true);
        });
    }
}