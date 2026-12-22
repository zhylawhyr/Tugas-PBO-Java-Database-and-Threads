import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ExpenseApp extends JFrame {
    private final ExpenseDAO dao = new ExpenseDAO();

    private final JTextField txtNama = new JTextField();
    private final JTextField txtNominal = new JTextField();
    private final JTextField txtTanggal = new JTextField(LocalDate.now().toString());

    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnHapusSemua = new JButton("Hapus Semua");

    private final JLabel lblTotal = new JLabel("Total: Rp 0");
    private final JLabel lblStatus = new JLabel(" ");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Nama Item", "Nominal (Rp)", "Tanggal"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    // Pekerjaan database yang akan dijalankan di thread terpisah
    private interface TugasDatabase {
        void jalankan() throws Exception;
    }

    public ExpenseApp() {
        super("Mini Expense Tracker");
        setSize(650, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(3, 2, 5, 5));
        form.add(new JLabel("Nama Item"));
        form.add(txtNama);
        form.add(new JLabel("Nominal (Rp)"));
        form.add(txtNominal);
        form.add(new JLabel("Tanggal (YYYY-MM-DD)"));
        form.add(txtTanggal);

        JPanel tombol = new JPanel();
        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnHapusSemua);

        JPanel atas = new JPanel(new BorderLayout(5, 5));
        atas.add(form, BorderLayout.CENTER);
        atas.add(tombol, BorderLayout.SOUTH);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(lblStatus, BorderLayout.WEST);
        bawah.add(lblTotal, BorderLayout.EAST);

        JPanel utama = new JPanel(new BorderLayout(10, 10));
        utama.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        utama.add(atas, BorderLayout.NORTH);
        utama.add(new JScrollPane(tabel), BorderLayout.CENTER);
        utama.add(bawah, BorderLayout.SOUTH);
        add(utama);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> isiFormDariTabel());

        btnTambah.addActionListener(e -> tambah());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnHapusSemua.addActionListener(e -> hapusSemua());

        prosesDatabase("Memuat data...", "Data dimuat", null);
    }

    // POLA UTAMA: disable tombol -> thread database -> invokeLater -> update GUI
    private void prosesDatabase(String pesanProses, String pesanSukses, TugasDatabase tugas) {
        setTombolAktif(false);
        lblStatus.setText(pesanProses);

        Thread thread = new Thread(() -> {
            try {
                Thread.sleep(5000); // jeda simulasi agar status terlihat, boleh dihapus
                if (tugas != null) {
                    tugas.jalankan();
                }
                List<Expense> data = dao.ambilSemua();

                SwingUtilities.invokeLater(() -> {
                    tampilkanData(data);
                    if (tugas != null) {
                        kosongkanForm();
                    }
                    lblStatus.setText(pesanSukses);
                    setTombolAktif(true);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Gagal");
                    setTombolAktif(true);
                    JOptionPane.showMessageDialog(this, ex.getMessage(),
                            "Error Database", JOptionPane.ERROR_MESSAGE);
                });
            }
        });
        thread.start();
    }

    private void tambah() {
        Expense data = bacaForm(0);
        if (data != null) {
            prosesDatabase("Saving...", "Data tersimpan", () -> dao.tambah(data));
        }
    }

    private void ubah() {
        int id = idTerpilih();
        if (id == -1) return;
        Expense data = bacaForm(id);
        if (data != null) {
            prosesDatabase("Updating...", "Data diubah", () -> dao.ubah(data));
        }
    }

    private void hapus() {
        int id = idTerpilih();
        if (id == -1) return;
        if (konfirmasi("Hapus data yang dipilih?")) {
            prosesDatabase("Deleting...", "Data dihapus", () -> dao.hapus(id));
        }
    }

    private void hapusSemua() {
        if (konfirmasi("Yakin hapus SEMUA data?")) {
            prosesDatabase("Deleting...", "Semua data dihapus", () -> dao.hapusSemua());
        }
    }

    // Validasi input. Mengembalikan null jika input salah
    private Expense bacaForm(int id) {
        try {
            String nama = txtNama.getText().trim();
            long nominal = Long.parseLong(txtNominal.getText().trim());
            LocalDate tanggal = LocalDate.parse(txtTanggal.getText().trim());
            if (nama.isEmpty() || nama.length() > 100 || nominal <= 0) {
                peringatan("Nama wajib diisi (maks. 100 huruf) dan nominal harus lebih dari 0.");
                return null;
            }
            return new Expense(id, nama, nominal, tanggal);
        } catch (NumberFormatException ex) {
            peringatan("Nominal harus angka tanpa titik, contoh: 15000");
        } catch (DateTimeParseException ex) {
            peringatan("Format tanggal harus YYYY-MM-DD, contoh: 2026-12-22");
        }
        return null;
    }

    private int idTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris == -1) {
            peringatan("Pilih dulu data di tabel.");
            return -1;
        }
        return (int) model.getValueAt(baris, 0);
    }

    private void isiFormDariTabel() {
        int baris = tabel.getSelectedRow();
        if (baris == -1) return;
        txtNama.setText(model.getValueAt(baris, 1).toString());
        txtNominal.setText(model.getValueAt(baris, 2).toString());
        txtTanggal.setText(model.getValueAt(baris, 3).toString());
    }

    private void tampilkanData(List<Expense> data) {
        model.setRowCount(0);
        long total = 0;
        for (Expense e : data) {
            model.addRow(new Object[]{e.getId(), e.getNamaItem(), e.getNominal(), e.getTanggal()});
            total += e.getNominal();
        }
        lblTotal.setText("Total: Rp " + String.format(java.util.Locale.forLanguageTag("id-ID"), "%,d", total));
    }

    private void kosongkanForm() {
        txtNama.setText("");
        txtNominal.setText("");
        txtTanggal.setText(LocalDate.now().toString());
        tabel.clearSelection();
    }

    private void setTombolAktif(boolean aktif) {
        btnTambah.setEnabled(aktif);
        btnUbah.setEnabled(aktif);
        btnHapus.setEnabled(aktif);
        btnHapusSemua.setEnabled(aktif);
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    private boolean konfirmasi(String pesan) {
        return JOptionPane.showConfirmDialog(this, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ExpenseApp().setVisible(true));
    }
}

// Mewakili satu baris data pada tabel expenses
class Expense {
    private final int id;
    private final String namaItem;
    private final long nominal;
    private final LocalDate tanggal;

    public Expense(int id, String namaItem, long nominal, LocalDate tanggal) {
        this.id = id;
        this.namaItem = namaItem;
        this.nominal = nominal;
        this.tanggal = tanggal;
    }

    public int getId() { return id; }
    public String getNamaItem() { return namaItem; }
    public long getNominal() { return nominal; }
    public LocalDate getTanggal() { return tanggal; }
}

// DAO: semua perintah SQL dikumpulkan di kelas ini
class ExpenseDAO {

    // CREATE (memakai transaction)
    public void tambah(Expense e) throws SQLException {
        String sql = "INSERT INTO expenses (nama_item, nominal, tanggal) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, e.getNamaItem());
                ps.setLong(2, e.getNominal());
                ps.setDate(3, Date.valueOf(e.getTanggal()));
                ps.executeUpdate();
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    // READ (memakai ResultSet)
    public List<Expense> ambilSemua() throws SQLException {
        List<Expense> daftar = new ArrayList<>();
        String sql = "SELECT id, nama_item, nominal, tanggal FROM expenses ORDER BY tanggal ASC, id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                LocalDate tanggal = rs.getDate("tanggal").toLocalDate();
                daftar.add(new Expense(rs.getInt("id"), rs.getString("nama_item"),
                        rs.getLong("nominal"), tanggal));
            }
        }
        return daftar;
    }

    // UPDATE
    public void ubah(Expense e) throws SQLException {
        String sql = "UPDATE expenses SET nama_item = ?, nominal = ?, tanggal = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getNamaItem());
            ps.setLong(2, e.getNominal());
            ps.setDate(3, Date.valueOf(e.getTanggal()));
            ps.setInt(4, e.getId());
            ps.executeUpdate();
        }
    }

    // DELETE satu data
    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM expenses WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             java.sql.Statement st = conn.createStatement()) {
            ps.setInt(1, id);
            ps.executeUpdate();
            st.execute("ALTER TABLE expenses AUTO_INCREMENT = 1");
        }
    }

    // DELETE semua data (memakai transaction)
    public void hapusSemua() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM expenses")) {
                ps.executeUpdate();
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }

            // reset ID supaya mulai dari 1 lagi
            try (java.sql.Statement st = conn.createStatement()) {
                st.execute("ALTER TABLE expenses AUTO_INCREMENT = 1");
            }
        }
    }
}