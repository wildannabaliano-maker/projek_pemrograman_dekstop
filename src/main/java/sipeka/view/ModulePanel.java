package sipeka.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import sipeka.dao.DashboardDao;
import sipeka.dao.MasterDao;
import sipeka.dao.PengajuanDao;
import sipeka.dao.UserDao;
import sipeka.model.UserSession;
import sipeka.service.ReportService;
import sipeka.service.UserService;
import sipeka.util.CsvUtil;
import sipeka.util.UiTheme;

/** Halaman modul database. Setiap menu memanggil DAO/Service yang sesuai, bukan placeholder. */
final class ModulePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final String page;
    private final UserSession session;
    private final DefaultTableModel model = new DefaultTableModel() {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField search = new JTextField(20);
    private final JComboBox<String> statusFilter = new JComboBox<>();
    private final JLabel message = new JLabel("Siap memuat data.");
    private List<Map<String, Object>> currentRows = List.of();
    private String[] currentKeys = new String[0];
    private String[] currentHeaders = new String[0];

    ModulePanel(String page, UserSession session) {
        this.page = page;
        this.session = session;
        setLayout(new BorderLayout(0, 14));
        setBackground(UiTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 22, 28));
        buildHeader();
        buildTable();
        message.setFont(UiTheme.font(11, false));
        message.setForeground(UiTheme.MUTED);
        add(message, BorderLayout.SOUTH);
        loadData();
    }

    private void buildHeader() {
        JLabel title = new JLabel(page);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(UiTheme.TEXT);
        JPanel header = new JPanel(new BorderLayout(16, 8));
        header.setOpaque(false);
        header.add(title, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        search.setPreferredSize(new Dimension(220, 36));
        UiTheme.styleField(search);
        search.addActionListener(event -> loadData());
        actions.add(search);
        JButton find = UiTheme.button("Cari", false);
        find.addActionListener(event -> loadData());
        actions.add(find);

        if ("Data Pengajuan".equals(page) || "Laporan".equals(page)) {
            statusFilter.setModel(new DefaultComboBoxModel<>(new String[]{"Semua", "draft", "menunggu", "foto_ulang", "ditolak", "valid", "terkunci"}));
            statusFilter.setFont(UiTheme.font(12, false));
            statusFilter.setPreferredSize(new Dimension(135, 36));
            statusFilter.addActionListener(event -> loadData());
            actions.add(statusFilter);
        }
        JButton refresh = UiTheme.button("Muat Ulang", false);
        refresh.addActionListener(event -> loadData());
        actions.add(refresh);

        if (hasDetail()) {
            JButton detail = UiTheme.button("Lihat Detail & Foto", true);
            detail.addActionListener(event -> openDetail());
            actions.add(detail);
            table.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseClicked(java.awt.event.MouseEvent e) { if (e.getClickCount() == 2) openDetail(); }
            });
        }
        if ("Daftar Valid & Kunci".equals(page)) {
            JButton lock = UiTheme.button("Kunci Daftar Valid", true);
            lock.addActionListener(event -> lockValidList());
            actions.add(lock);
        }
        if ("Laporan".equals(page) || "Log Aktivitas".equals(page)) {
            JButton export = UiTheme.button("Ekspor CSV", true);
            export.addActionListener(event -> exportCsv());
            actions.add(export);
        }
        if ("Data Pengguna".equals(page)) {
            JButton add = UiTheme.button("Tambah Akun", true);
            add.addActionListener(event -> addUser());
            actions.add(add);
        }
        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
    }

    private void buildTable() {
        table.setRowHeight(34);
        table.setFont(UiTheme.font(12, false));
        table.setForeground(UiTheme.TEXT);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(new Color(218, 237, 248));
        table.setSelectionForeground(UiTheme.TEXT);
        table.setGridColor(UiTheme.BORDER);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(UiTheme.font(12, true));
        table.getTableHeader().setBackground(new Color(232, 241, 247));
        table.getTableHeader().setForeground(UiTheme.TEXT);
        table.getTableHeader().setReorderingAllowed(false);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
        add(scroll, BorderLayout.CENTER);
    }

    /** Halaman berisi baris pengajuan: petugas desa/admin dapat membuka isian warga + foto rumah. */
    private boolean hasDetail() {
        boolean pageOk = java.util.Set.of("Data Penerima", "Antrean Validasi", "Data Pengajuan", "Daftar Valid & Kunci", "Laporan", "Data per KK").contains(page);
        return pageOk && (session.isDesa() || session.isAdmin());
    }

    private void openDetail() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Pilih satu baris data terlebih dahulu.", "Lihat Detail", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            int idColumn = java.util.Arrays.asList(currentKeys).indexOf("id");
            Object id = model.getValueAt(table.convertRowIndexToModel(viewRow), idColumn);
            if (!String.valueOf(id).matches("\\d+")) {
                JOptionPane.showMessageDialog(this, "Warga ini belum membuat pengajuan, belum ada detail untuk dibuka.", "Lihat Detail", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            new SubmissionDetailDialog(this, Integer.parseInt(String.valueOf(id)), session, this::loadData).setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal membuka detail: " + ex.getMessage(), "Lihat Detail", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadData() {
        try {
            String keyword = search.getText().trim();
            String selectedStatus = statusFilter.getSelectedItem() == null ? "Semua" : String.valueOf(statusFilter.getSelectedItem());
            switch (page) {
                case "Data Pengguna" -> showRows(new UserDao().list(keyword),
                        new String[]{"ID", "Nama", "Username", "Peran", "Aktif", "NIK"},
                        new String[]{"id", "nama", "username", "peran", "aktif", "nik"});
                case "Data Warga" -> showRows(new UserDao().wargaList(keyword),
                        new String[]{"ID Warga", "ID Akun", "Nama", "Username", "NIK", "Aktif"},
                        new String[]{"id", "id_pengguna", "nama", "username", "nik", "aktif"});
                case "Data per KK" -> showRows(new PengajuanDao().kkGroups(keyword),
                        new String[]{"Nomor KK", "Jumlah Orang", "NIK", "Nama", "Status dalam Keluarga", "Sumber", "ID Pengajuan", "Status", "Skor"},
                        new String[]{"kk", "jumlah", "nik", "nama", "hubungan", "sumber", "id", "status", "skor"});
                case "Kriteria & Bobot", "Kriteria (Lihat)" -> showRows(new MasterDao().criteria(),
                        new String[]{"ID", "Kode", "Nama Kriteria", "Bobot (%)"},
                        new String[]{"id", "kode", "nama", "bobot"});
                case "Data Pengajuan" -> showPengajuan(new PengajuanDao().all(keyword, selectedStatus));
                case "Antrean Validasi" -> showRows(new PengajuanDao().queue(keyword),
                        new String[]{"ID Pengajuan", "Nama", "NIK", "Alamat", "RT", "RW", "Status", "Skor", "Jumlah Foto"},
                        new String[]{"id", "nama", "nik", "alamat", "rt", "rw", "status", "skor", "foto"});
                case "Daftar Valid & Kunci", "Data Penerima" -> showFinalRows(new PengajuanDao().finalList(keyword));
                case "Log Aktivitas" -> showLogs(new ReportService().logs(session, keyword));
                case "Laporan" -> showReport(new ReportService().submissions(session, keyword), selectedStatus);
                default -> showRows(List.of(), new String[]{"Informasi"}, new String[]{"informasi"});
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void showPengajuan(List<Map<String, Object>> rows) {
        showRows(rows,
                new String[]{"ID", "Nama Warga", "NIK", "Alamat", "RT", "RW", "Status", "Skor", "Skor Beku", "Dibuat"},
                new String[]{"id", "nama", "nik", "alamat", "rt", "rw", "status", "skor", "skor_beku", "dibuat"});
    }

    private void showFinalRows(List<Map<String, Object>> rows) {
        showRows(rows,
                new String[]{"ID", "Nama Warga", "NIK", "Alamat", "RT", "RW", "Status", "Skor", "Skor Beku", "Tanggal"},
                new String[]{"id", "nama", "nik", "alamat", "rt", "rw", "status", "skor", "skor_beku", "tanggal"});
    }

    private void showLogs(List<Map<String, Object>> rows) {
        showRows(rows,
                new String[]{"ID Log", "Nama Pengguna", "Peran", "Aksi", "Target", "ID Target", "Rincian", "Alamat IP", "Waktu"},
                new String[]{"id", "nama", "peran", "aksi", "target", "id_target", "rincian", "alamat_ip", "waktu"});
    }

    private void showReport(List<Map<String, Object>> rows, String status) {
        List<Map<String, Object>> filtered = "Semua".equals(status) ? rows
                : rows.stream().filter(row -> status.equals(String.valueOf(row.get("status")))).toList();
        showRows(filtered,
                new String[]{"ID", "Nama Warga", "NIK", "Alamat", "RT", "RW", "Status", "Skor", "Skor Beku", "Dibuat"},
                new String[]{"id", "nama", "nik", "alamat", "rt", "rw", "status", "skor", "skor_beku", "dibuat"});
    }

    private void showRows(List<Map<String, Object>> rows, String[] headers, String[] keys) {
        message.setForeground(UiTheme.MUTED);
        currentRows = rows;
        currentHeaders = headers;
        currentKeys = keys;
        model.setRowCount(0);
        model.setColumnIdentifiers(headers);
        rows.stream().map(row -> toValues(row, keys)).forEach(model::addRow);
        message.setText(rows.isEmpty() ? "Tidak ada data untuk ditampilkan. Data akan muncul setelah tersimpan di database." : rows.size() + " baris data berhasil dimuat dari database.");
    }

    private Object[] toValues(Map<String, Object> row, String[] keys) {
        Object[] values = new Object[keys.length];
        java.util.stream.IntStream.range(0, keys.length).forEach(index -> {
            Object value = row.get(keys[index]);
            if ("nik".equals(keys[index]) && value != null) value = maskNik(String.valueOf(value));
            values[index] = value == null ? "-" : value;
        });
        return values;
    }

    private String maskNik(String nik) {
        return nik.length() == 16 ? nik.substring(0, 4) + "********" + nik.substring(12) : nik;
    }

    private void showError(Exception ex) {
        currentRows = List.of();
        currentKeys = new String[0];
        currentHeaders = new String[0];
        model.setRowCount(0);
        model.setColumnIdentifiers(new String[]{"Informasi"});
        model.addRow(new Object[]{"Gagal memuat " + page + ". " + ex.getMessage()});
        message.setForeground(new Color(165, 52, 52));
        message.setText("Periksa koneksi database dan kecocokan struktur tabel. Klik Muat Ulang setelah perbaikan.");
    }

    private void lockValidList() {
        if (!session.isAdmin()) {
            JOptionPane.showMessageDialog(this, "Hanya Admin RT yang dapat mengunci daftar.", "Akses ditolak", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Kunci seluruh pengajuan berstatus valid? Skor akan disimpan sebagai skor beku dan status berubah menjadi terkunci.",
                "Konfirmasi penguncian", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            new PengajuanDao().lockValidList(session.getId());
            JOptionPane.showMessageDialog(this, "Daftar valid berhasil dikunci.");
            loadData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Penguncian gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportCsv() {
        if (currentRows.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tidak ada data untuk diekspor.", "Ekspor CSV", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan laporan SIPEKA");
        chooser.setSelectedFile(new java.io.File("laporan-sipeka-" + page.toLowerCase().replace(' ', '-') + ".csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        Path path = chooser.getSelectedFile().toPath();
        if (!path.getFileName().toString().toLowerCase().endsWith(".csv")) path = path.resolveSibling(path.getFileName() + ".csv");
        try {
            CsvUtil.write(path, currentHeaders, currentRows, currentKeys);
            JOptionPane.showMessageDialog(this, "CSV berhasil disimpan di:\n" + path, "Ekspor berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengekspor CSV: " + ex.getMessage(), "Ekspor gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addUser() {
        if (!session.isAdmin()) return;
        JTextField name = new JTextField();
        JTextField username = new JTextField();
        javax.swing.JPasswordField password = new javax.swing.JPasswordField();
        javax.swing.JComboBox<String> role = new javax.swing.JComboBox<>(new String[]{"warga", "pemerintah desa", "admin"});
        JPanel form = new JPanel(new java.awt.GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Nama lengkap")); form.add(name);
        form.add(new JLabel("Username")); form.add(username);
        form.add(new JLabel("Kata sandi")); form.add(password);
        form.add(new JLabel("Peran")); form.add(role);
        if (JOptionPane.showConfirmDialog(this, form, "Tambah akun", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                new UserService().create(session, name.getText(), username.getText(), new String(password.getPassword()), String.valueOf(role.getSelectedItem()));
                JOptionPane.showMessageDialog(this, "Akun berhasil ditambahkan.");
                loadData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal menambah akun", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
