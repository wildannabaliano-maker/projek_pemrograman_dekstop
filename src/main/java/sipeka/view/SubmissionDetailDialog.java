package sipeka.view;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.JTable;
import java.awt.Component;
import sipeka.dao.PengajuanDao;
import sipeka.util.UiTheme;

/** Dialog baca-saja: isian warga, anggota keluarga, dan empat foto rumah dari satu pengajuan. */
final class SubmissionDetailDialog extends JDialog {
    private static final long serialVersionUID = 1L;
    private int row;

    SubmissionDetailDialog(Component parent, int id, sipeka.model.UserSession session, Runnable onDone) throws Exception {
        super(javax.swing.SwingUtilities.getWindowAncestor(parent), "Detail Pengajuan #" + id, ModalityType.APPLICATION_MODAL);
        PengajuanDao dao = new PengajuanDao();
        Map<String, Object> d = dao.fullDetail(id);
        if (d == null || d.isEmpty()) throw new IllegalStateException("Data pengajuan tidak ditemukan.");

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(UiTheme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        section(content, "Data Warga & Rumah");
        field(content, "Nama", d.get("nama"));
        field(content, "NIK", d.get("nik"));
        field(content, "No. KK", d.get("no_kk"));
        field(content, "Alamat", d.get("alamat") + " (RT " + d.get("rt") + " / RW " + d.get("rw") + ")");
        field(content, "Kontak", d.get("kontak"));
        field(content, "Jumlah tanggungan", d.get("tanggungan"));
        field(content, "Penghasilan", d.get("penghasilan"));
        field(content, "Pekerjaan", d.get("pekerjaan"));
        field(content, "Lantai", d.get("lantai"));
        field(content, "Dinding", d.get("dinding"));
        field(content, "Atap", d.get("atap"));
        field(content, "Sanitasi", d.get("sanitasi"));
        StringBuilder khusus = new StringBuilder();
        for (Map<String, Object> k : dao.specialConditions(id)) khusus.append(khusus.length() == 0 ? "" : ", ").append(k.get("label"));
        field(content, "Kondisi khusus", khusus.length() == 0 ? "-" : khusus);
        field(content, "Catatan warga", d.get("catatan_warga"));
        field(content, "Status / skor", d.get("status") + " / " + d.get("skor") + (d.get("skor_beku") != null ? " (beku " + d.get("skor_beku") + ")" : ""));
        field(content, "Catatan petugas", d.get("catatan_petugas"));
        field(content, "Dikirim", d.get("kirim"));

        section(content, "Seluruh anggota dalam KK yang sama");
        List<Map<String, Object>> sameKk = dao.sameKk(String.valueOf(d.get("no_kk") == null ? "" : d.get("no_kk")));
        if (sameKk.isEmpty()) field(content, "", "Nomor KK belum diisi warga.");
        for (Map<String, Object> m : sameKk) field(content, String.valueOf(m.get("nama")), m.get("hubungan") + " | NIK " + (m.get("nik") == null ? "-" : m.get("nik")) + " | " + m.get("sumber"));

        section(content, "Anggota Keluarga");
        List<Map<String, Object>> members = dao.familyMembers(id);
        DefaultTableModel model = new DefaultTableModel(new String[]{"Nama", "Hubungan", "Usia", "Keterangan"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        members.forEach(m -> model.addRow(new Object[]{m.get("nama"), m.get("hubungan"), m.get("usia"), m.get("keterangan") == null ? "-" : m.get("keterangan")}));
        JTable table = new JTable(model);
        table.setRowHeight(26);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setPreferredSize(new Dimension(640, Math.min(150, 30 + 26 * Math.max(1, members.size()))));
        GridBagConstraints tc = constraints(row++);
        tc.gridwidth = 2;
        content.add(tableScroll, tc);

        section(content, "Foto Rumah (klik foto untuk memperbesar)");
        JPanel photos = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        photos.setOpaque(false);
        List<Map<String, Object>> list = dao.housePhotos(id);
        if (list.isEmpty()) photos.add(new JLabel("Warga belum mengunggah foto rumah."));
        for (Map<String, Object> f : list) photos.add(photoCard(String.valueOf(f.get("kategori")), String.valueOf(f.get("path"))));
        GridBagConstraints pc = constraints(row++);
        pc.gridwidth = 2;
        content.add(photos, pc);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        JButton close = UiTheme.button("Tutup", false);
        close.addActionListener(e -> dispose());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        String status = String.valueOf(d.get("status"));
        if (session != null && session.isDesa() && ("menunggu".equals(status) || "foto_ulang".equals(status))) {
            JButton valid = UiTheme.button("Validasi", true);
            JButton reject = UiTheme.button("Tolak", false);
            JButton redo = UiTheme.button("Minta Foto Ulang", false);
            valid.addActionListener(e -> decide(id, session, "valid", onDone));
            reject.addActionListener(e -> decide(id, session, "ditolak", onDone));
            redo.addActionListener(e -> decide(id, session, "foto_ulang", onDone));
            bottom.add(valid);
            bottom.add(reject);
            bottom.add(redo);
        }
        bottom.add(close);
        setLayout(new BorderLayout());
        add(scroll, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        setSize(740, 700);
        setLocationRelativeTo(parent);
    }

    private void decide(int id, sipeka.model.UserSession session, String decision, Runnable onDone) {
        String note = null;
        if (!"valid".equals(decision)) {
            note = javax.swing.JOptionPane.showInputDialog(this,
                    "ditolak".equals(decision) ? "Alasan penolakan (min. 5 karakter):" : "Catatan foto yang harus diulang (min. 5 karakter):",
                    "Catatan petugas", javax.swing.JOptionPane.QUESTION_MESSAGE);
            if (note == null) return;
        } else if (javax.swing.JOptionPane.showConfirmDialog(this, "Nyatakan pengajuan #" + id + " VALID?", "Konfirmasi validasi",
                javax.swing.JOptionPane.YES_NO_OPTION) != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }
        try {
            new sipeka.service.SubmissionService().validate(session, id, decision, note);
            javax.swing.JOptionPane.showMessageDialog(this, "Keputusan '" + decision + "' berhasil disimpan.");
            dispose();
            if (onDone != null) onDone.run();
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi gagal", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private GridBagConstraints constraints(int y) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = y; c.anchor = GridBagConstraints.NORTHWEST; c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1; c.insets = new Insets(3, 0, 3, 0);
        return c;
    }

    private void section(JPanel panel, String text) {
        JLabel l = new JLabel(text);
        l.setFont(UiTheme.font(14, true));
        l.setForeground(UiTheme.BLUE_DARK);
        GridBagConstraints c = constraints(row++);
        c.gridwidth = 2; c.insets = new Insets(14, 0, 4, 0);
        panel.add(l, c);
    }

    private void field(JPanel panel, String label, Object value) {
        JLabel k = new JLabel(label);
        k.setFont(UiTheme.font(12, true));
        k.setPreferredSize(new Dimension(150, 20));
        String text = value == null || String.valueOf(value).isBlank() ? "-" : String.valueOf(value);
        JLabel v = new JLabel("<html><body style='width:430px'>" + text.replace("&", "&amp;").replace("<", "&lt;") + "</body></html>");
        v.setFont(UiTheme.font(12, false));
        GridBagConstraints a = constraints(row);
        a.weightx = 0; a.fill = GridBagConstraints.NONE;
        panel.add(k, a);
        GridBagConstraints b = constraints(row++);
        b.gridx = 1;
        panel.add(v, b);
    }

    private JPanel photoCard(String category, String path) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setOpaque(false);
        JLabel image = new JLabel("Foto tidak dapat dibuka", SwingConstants.CENTER);
        image.setPreferredSize(new Dimension(150, 112));
        image.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
        try {
            BufferedImage img = ImageIO.read(new File(path));
            if (img != null) {
                image.setText(null);
                image.setIcon(new ImageIcon(img.getScaledInstance(150, 112, Image.SCALE_SMOOTH)));
                image.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                image.addMouseListener(new MouseAdapter() {
                    @Override public void mouseClicked(MouseEvent e) { showFull(category, img); }
                });
            }
        } catch (Exception ignored) { }
        card.add(image, BorderLayout.CENTER);
        card.add(new JLabel(category.replace('_', ' '), SwingConstants.CENTER), BorderLayout.SOUTH);
        return card;
    }

    private void showFull(String title, BufferedImage img) {
        double f = Math.min(1.0, Math.min(900.0 / img.getWidth(), 640.0 / img.getHeight()));
        Image scaled = img.getScaledInstance((int) (img.getWidth() * f), (int) (img.getHeight() * f), Image.SCALE_SMOOTH);
        JDialog dialog = new JDialog(this, "Foto " + title.replace('_', ' '), true);
        dialog.add(new JScrollPane(new JLabel(new ImageIcon(scaled))));
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
}
