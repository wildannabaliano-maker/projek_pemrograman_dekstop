package sipeka.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import sipeka.dao.MasterDao;
import sipeka.dao.PengajuanDao;
import sipeka.model.OpsiItem;
import sipeka.model.UserSession;
import sipeka.service.FamilyService;
import sipeka.service.PhotoService;
import sipeka.service.SubmissionService;
import sipeka.util.UiTheme;

/** Halaman khusus warga: Data Keluarga (formulir), Anggota Keluarga, Foto Rumah, Skor & Status. */
final class ResidentPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String[][] CATEGORIES = {{"depan", "Tampak depan"}, {"ruang_utama", "Ruang utama"}, {"dapur", "Dapur"}, {"atap", "Atap"}};
    private final String page;
    private final UserSession session;
    private final JLabel message = new JLabel(" ");
    private final PengajuanDao pengajuanDao = new PengajuanDao();

    ResidentPanel(String page, UserSession session) {
        this.page = page;
        this.session = session;
        setLayout(new BorderLayout(0, 12));
        setBackground(UiTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 22, 28));
        JLabel title = new JLabel(page);
        title.setFont(UiTheme.font(24, true));
        title.setForeground(UiTheme.TEXT);
        add(title, BorderLayout.NORTH);
        message.setFont(UiTheme.font(11, false));
        add(message, BorderLayout.SOUTH);
        try {
            switch (page) {
                case "Data Keluarga" -> add(new JScrollPane(buildForm()), BorderLayout.CENTER);
                case "Anggota Keluarga" -> add(buildFamily(), BorderLayout.CENTER);
                case "Foto Rumah" -> add(buildPhotos(), BorderLayout.CENTER);
                default -> add(buildStatus(), BorderLayout.CENTER);
            }
        } catch (Exception ex) {
            info("Gagal memuat halaman: " + ex.getMessage(), true);
        }
    }

    private void info(String text, boolean error) {
        message.setForeground(error ? new java.awt.Color(165, 52, 52) : UiTheme.MUTED);
        message.setText(text);
    }

    private String status() throws Exception {
        int id = pengajuanDao.residentSubmissionId(session.getId());
        if (id == 0) return "belum_ada";
        return String.valueOf(pengajuanDao.fullDetail(id).get("status"));
    }

    private boolean editable() throws Exception {
        String s = status();
        return "belum_ada".equals(s) || "draft".equals(s) || "foto_ulang".equals(s);
    }

    // ---------- Data Keluarga ----------
    private JPanel buildForm() throws Exception {
        MasterDao master = new MasterDao();
        int id = pengajuanDao.residentSubmissionId(session.getId());
        Map<String, Object> old = id == 0 ? Map.of() : pengajuanDao.fullDetail(id);
        List<String> oldSpecial = new ArrayList<>();
        if (id != 0) pengajuanDao.specialConditions(id).forEach(r -> oldSpecial.add(String.valueOf(r.get("label"))));

        JTextField kk = new JTextField(pengajuanDao.residentKk(session.getId()));
        JComboBox<String> myStatus = new JComboBox<>(new String[]{"Kepala Keluarga", "Suami", "Istri", "Anak", "Menantu", "Cucu", "Ayah", "Ibu", "Mertua", "Saudara", "Famili lain"});
        myStatus.setSelectedItem(pengajuanDao.residentFamilyStatus(session.getId()).isEmpty() ? "Kepala Keluarga" : pengajuanDao.residentFamilyStatus(session.getId()));
        JTextField address = new JTextField(text(old.get("alamat")));
        JTextField rt = new JTextField(text(old.get("rt")));
        JTextField rw = new JTextField(text(old.get("rw")));
        JTextField phone = new JTextField(text(old.get("kontak")));
        JSpinner dependents = new JSpinner(new SpinnerNumberModel(old.get("tanggungan") instanceof Number n ? n.intValue() : 0, 0, 20, 1));
        Map<String, JComboBox<OpsiItem>> combos = new LinkedHashMap<>();
        String[][] groups = {{"penghasilan", "Penghasilan rumah tangga"}, {"pekerjaan", "Pekerjaan kepala keluarga"}, {"lantai", "Kondisi lantai"},
            {"dinding", "Kondisi dinding"}, {"atap", "Kondisi atap"}, {"sanitasi", "Sanitasi / kamar mandi"}};
        for (String[] g : groups) {
            JComboBox<OpsiItem> box = new JComboBox<>(master.options(g[0]).toArray(new OpsiItem[0]));
            for (int i = 0; i < box.getItemCount(); i++) if (box.getItemAt(i).getLabel().equals(old.get(g[0]))) box.setSelectedIndex(i);
            combos.put(g[0], box);
        }
        List<JCheckBox> specials = new ArrayList<>();
        List<OpsiItem> specialOptions = master.options("kondisi_khusus");

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UiTheme.BACKGROUND);
        int[] row = {0};
        addRow(form, row, "Nomor KK (16 digit)", kk);
        addRow(form, row, "Status Anda dalam keluarga", myStatus);
        addRow(form, row, "Alamat lengkap", address);
        addRow(form, row, "RT", rt);
        addRow(form, row, "RW", rw);
        addRow(form, row, "Nomor kontak", phone);
        addRow(form, row, "Jumlah tanggungan", dependents);
        for (String[] g : groups) addRow(form, row, g[1], combos.get(g[0]));
        JPanel checks = new JPanel(new java.awt.GridLayout(0, 1));
        checks.setOpaque(false);
        for (OpsiItem o : specialOptions) {
            JCheckBox c = new JCheckBox(o.getLabel(), oldSpecial.contains(o.getLabel()));
            c.setOpaque(false);
            specials.add(c);
            checks.add(c);
        }
        addRow(form, row, "Kondisi khusus", checks);

        boolean canEdit = editable();
        JButton draft = UiTheme.button("Simpan Draf", false);
        JButton send = UiTheme.button("Kirim Pengajuan", true);
        java.util.function.Consumer<Boolean> save = submit -> {
            try {
                new SubmissionService().saveKk(session, kk.getText());
                new SubmissionService().saveFamilyStatus(session, String.valueOf(myStatus.getSelectedItem()));
                List<OpsiItem> chosen = new ArrayList<>();
                for (int i = 0; i < specials.size(); i++) if (specials.get(i).isSelected()) chosen.add(specialOptions.get(i));
                new SubmissionService().saveResident(session, address.getText(), rt.getText(), rw.getText(), phone.getText(),
                        (Integer) dependents.getValue(), (OpsiItem) combos.get("penghasilan").getSelectedItem(), (OpsiItem) combos.get("pekerjaan").getSelectedItem(),
                        (OpsiItem) combos.get("lantai").getSelectedItem(), (OpsiItem) combos.get("dinding").getSelectedItem(),
                        (OpsiItem) combos.get("atap").getSelectedItem(), (OpsiItem) combos.get("sanitasi").getSelectedItem(), chosen, submit);
                JOptionPane.showMessageDialog(this, submit ? "Pengajuan berhasil dikirim untuk validasi." : "Draf berhasil disimpan. Lanjutkan mengisi Anggota Keluarga dan Foto Rumah.");
                info(submit ? "Pengajuan dikirim." : "Draf tersimpan.", false);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal menyimpan", JOptionPane.ERROR_MESSAGE);
            }
        };
        draft.addActionListener(e -> save.accept(false));
        send.addActionListener(e -> save.accept(true));
        draft.setEnabled(canEdit);
        send.setEnabled(canEdit);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(draft);
        buttons.add(send);
        addRow(form, row, "", buttons);
        info(canEdit ? "Isi data lalu Simpan Draf. Pengajuan baru dapat dikirim setelah 4 foto rumah diunggah." : "Pengajuan sudah diproses (" + status() + ") dan tidak dapat diubah.", false);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(UiTheme.BACKGROUND);
        wrap.add(form, BorderLayout.NORTH);
        return wrap;
    }

    private String text(Object o) { return o == null ? "" : String.valueOf(o); }

    private void addRow(JPanel p, int[] row, String label, JComponent field) {
        GridBagConstraints a = new GridBagConstraints();
        a.gridx = 0; a.gridy = row[0]; a.anchor = GridBagConstraints.NORTHWEST; a.insets = new Insets(5, 0, 5, 14);
        JLabel l = new JLabel(label);
        l.setFont(UiTheme.font(12, true));
        l.setPreferredSize(new Dimension(190, 28));
        p.add(l, a);
        GridBagConstraints b = new GridBagConstraints();
        b.gridx = 1; b.gridy = row[0]++; b.weightx = 1; b.fill = GridBagConstraints.HORIZONTAL; b.insets = new Insets(5, 0, 5, 0);
        if (field instanceof JTextField t) t.setPreferredSize(new Dimension(300, 32));
        p.add(field, b);
    }

    // ---------- Anggota Keluarga ----------
    private JPanel buildFamily() throws Exception {
        FamilyService service = new FamilyService();
        DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Nama", "NIK", "Status dalam Keluarga", "Usia", "Keterangan"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JTextField name = new JTextField(12), nikField = new JTextField(14), note = new JTextField(12);
        JComboBox<String> relation = new JComboBox<>(new String[]{"Kepala Keluarga", "Suami", "Istri", "Anak", "Menantu", "Cucu", "Ayah", "Ibu", "Mertua", "Saudara", "Famili lain"});
        JSpinner age = new JSpinner(new SpinnerNumberModel(0, 0, 120, 1));
        int[] editing = {0};
        Runnable reload = () -> {
            try {
                model.setRowCount(0);
                List<Map<String, Object>> rows = service.list(session, "");
                rows.forEach(r -> model.addRow(new Object[]{r.get("id"), r.get("nama"), r.get("nik") == null ? "-" : r.get("nik"), r.get("hubungan"), r.get("usia"), r.get("keterangan") == null ? "-" : r.get("keterangan")}));
                info(rows.size() + " anggota keluarga.", false);
            } catch (Exception ex) { info(ex.getMessage(), true); }
        };
        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) return;
            editing[0] = Integer.parseInt(String.valueOf(model.getValueAt(r, 0)));
            name.setText(String.valueOf(model.getValueAt(r, 1)));
            String nk = String.valueOf(model.getValueAt(r, 2));
            nikField.setText("-".equals(nk) ? "" : nk);
            relation.setSelectedItem(String.valueOf(model.getValueAt(r, 3)));
            age.setValue(Integer.parseInt(String.valueOf(model.getValueAt(r, 4))));
            String k = String.valueOf(model.getValueAt(r, 5));
            note.setText("-".equals(k) ? "" : k);
        });
        JButton save = UiTheme.button("Simpan", true), clear = UiTheme.button("Baru", false), delete = UiTheme.button("Hapus", false);
        save.addActionListener(e -> {
            try {
                service.save(session, editing[0], name.getText(), nikField.getText(), String.valueOf(relation.getSelectedItem()), (Integer) age.getValue(), note.getText().isBlank() ? null : note.getText());
                editing[0] = 0; name.setText(""); nikField.setText(""); relation.setSelectedIndex(0); note.setText(""); age.setValue(0);
                reload.run();
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal menyimpan", JOptionPane.ERROR_MESSAGE); }
        });
        clear.addActionListener(e -> { table.clearSelection(); editing[0] = 0; name.setText(""); nikField.setText(""); relation.setSelectedIndex(0); note.setText(""); age.setValue(0); });
        delete.addActionListener(e -> {
            if (editing[0] == 0) { JOptionPane.showMessageDialog(this, "Pilih anggota yang akan dihapus."); return; }
            try { service.delete(session, editing[0]); editing[0] = 0; reload.run(); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal menghapus", JOptionPane.ERROR_MESSAGE); }
        });
        JPanel input = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        input.setOpaque(false);
        input.add(new JLabel("Nama")); input.add(name);
        input.add(new JLabel("NIK (opsional)")); input.add(nikField);
        input.add(new JLabel("Status dalam keluarga")); input.add(relation);
        input.add(new JLabel("Usia")); input.add(age);
        input.add(new JLabel("Keterangan")); input.add(note);
        input.add(save); input.add(clear); input.add(delete);
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        panel.add(input, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        reload.run();
        return panel;
    }

    // ---------- Foto Rumah ----------
    private JPanel buildPhotos() throws Exception {
        PhotoService service = new PhotoService();
        Map<String, Map<String, Object>> byCategory = new LinkedHashMap<>();
        service.list(session).forEach(r -> byCategory.put(String.valueOf(r.get("kategori")), r));
        JPanel grid = new JPanel(new java.awt.GridLayout(1, 4, 12, 0));
        grid.setOpaque(false);
        boolean canEdit = editable();
        for (String[] c : CATEGORIES) {
            JPanel card = new JPanel(new BorderLayout(0, 8));
            card.setBackground(java.awt.Color.WHITE);
            card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UiTheme.BORDER), BorderFactory.createEmptyBorder(10, 10, 10, 10)));
            JLabel title = new JLabel(c[1], SwingConstants.CENTER);
            title.setFont(UiTheme.font(13, true));
            JLabel image = new JLabel("Belum ada foto", SwingConstants.CENTER);
            image.setPreferredSize(new Dimension(200, 190));
            Map<String, Object> existing = byCategory.get(c[0]);
            if (existing != null) {
                try {
                    BufferedImage img = ImageIO.read(new File(String.valueOf(existing.get("path"))));
                    if (img != null) { image.setText(null); image.setIcon(new ImageIcon(img.getScaledInstance(200, 190, Image.SCALE_SMOOTH))); }
                    else image.setText("Foto tidak dapat dibuka");
                } catch (Exception ex) { image.setText("Foto tidak dapat dibuka"); }
            }
            JButton upload = UiTheme.button(existing == null ? "Unggah" : "Ganti", true);
            JButton remove = UiTheme.button("Hapus", false);
            upload.setEnabled(canEdit);
            remove.setEnabled(canEdit && existing != null);
            upload.addActionListener(e -> {
                JFileChooser chooser = new JFileChooser();
                chooser.setFileFilter(new FileNameExtensionFilter("Gambar (JPG, PNG, WEBP)", "jpg", "jpeg", "png", "webp"));
                if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
                try {
                    service.upload(session, c[0], Path.of(chooser.getSelectedFile().getAbsolutePath()));
                    refresh();
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Unggah gagal", JOptionPane.ERROR_MESSAGE); }
            });
            remove.addActionListener(e -> {
                try {
                    service.delete(session, ((Number) existing.get("id")).intValue(), String.valueOf(existing.get("path")));
                    refresh();
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Hapus gagal", JOptionPane.ERROR_MESSAGE); }
            });
            JPanel btn = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
            btn.setOpaque(false);
            btn.add(upload); btn.add(remove);
            card.add(title, BorderLayout.NORTH);
            card.add(image, BorderLayout.CENTER);
            card.add(btn, BorderLayout.SOUTH);
            grid.add(card);
        }
        info(byCategory.size() + " dari 4 foto terunggah. Simpan Draf di Data Keluarga dahulu sebelum mengunggah. Format JPG/PNG/WEBP, maksimal 3 MB.", false);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(grid, BorderLayout.NORTH);
        return wrap;
    }

    /** Muat ulang halaman ini di dalam kontainernya. */
    private void refresh() {
        java.awt.Container parent = getParent();
        if (parent == null) return;
        parent.removeAll();
        parent.add(new ResidentPanel(page, session), page);
        if (parent.getLayout() instanceof java.awt.CardLayout cards) cards.show(parent, page);
        parent.revalidate();
        parent.repaint();
    }

    // ---------- Skor & Status ----------
    private JPanel buildStatus() throws Exception {
        int id = pengajuanDao.residentSubmissionId(session.getId());
        JPanel box = new JPanel(new GridBagLayout());
        box.setBackground(java.awt.Color.WHITE);
        box.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UiTheme.BORDER), BorderFactory.createEmptyBorder(18, 20, 18, 20)));
        int[] row = {0};
        if (id == 0) {
            addRow(box, row, "Status", new JLabel("Belum ada pengajuan. Isi menu Data Keluarga terlebih dahulu."));
        } else {
            Map<String, Object> d = pengajuanDao.fullDetail(id);
            int photos = new PhotoService().list(session).size();
            int members = new FamilyService().list(session, "").size();
            String kkNo = pengajuanDao.residentKk(session.getId());
            addRow(box, row, "Nomor KK", new JLabel(kkNo.isEmpty() ? "Belum diisi" : kkNo));
            StringBuilder same = new StringBuilder("<html>");
            pengajuanDao.sameKk(kkNo).forEach(m -> same.append(text(m.get("nama"))).append(" (").append(text(m.get("hubungan"))).append(") - ").append(m.get("nik") == null ? "-" : text(m.get("nik"))).append("<br>"));
            addRow(box, row, "Anggota dalam KK ini", new JLabel(same.toString()));
            addRow(box, row, "Status pengajuan", new JLabel(text(d.get("status"))));
            addRow(box, row, "Skor sementara", new JLabel(text(d.get("skor")) + "  (bukan keputusan penerima)"));
            if (d.get("skor_beku") != null) addRow(box, row, "Skor beku", new JLabel(text(d.get("skor_beku"))));
            addRow(box, row, "Foto rumah", new JLabel(photos + " / 4"));
            addRow(box, row, "Anggota keluarga", new JLabel(members + " orang"));
            addRow(box, row, "Dikirim", new JLabel(d.get("kirim") == null ? "Belum dikirim" : text(d.get("kirim"))));
            addRow(box, row, "Catatan petugas", new JLabel("<html><body style='width:420px'>" + (d.get("catatan_petugas") == null ? "-" : text(d.get("catatan_petugas")).replace("<", "&lt;")) + "</body></html>"));
        }
        info("Status diperbarui otomatis oleh petugas desa saat validasi.", false);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(box, BorderLayout.NORTH);
        return wrap;
    }
}
