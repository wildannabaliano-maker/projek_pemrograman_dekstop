package sipeka.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import sipeka.dao.DashboardDao;
import sipeka.model.UserSession;
import sipeka.util.UiTheme;

/** Database-backed role dashboard with readable summary cards. */
final class DashboardPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final UserSession session;
    private final JPanel cards = new JPanel(new GridLayout(0, 3, 16, 16));
    private final JLabel status = new JLabel("Ringkasan diambil dari database.");

    DashboardPanel(UserSession session) {
        this.session = session;
        setLayout(new BorderLayout(0, 18));
        setBackground(UiTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(26, 28, 26, 28));

        JPanel heading = new JPanel(new BorderLayout(12, 6));
        heading.setOpaque(false);
        JPanel headingText = new JPanel(new BorderLayout(0, 5));
        headingText.setOpaque(false);
        JLabel title = new JLabel("Dashboard");
        title.setFont(UiTheme.font(25, true));
        title.setForeground(UiTheme.TEXT);
        JLabel subtitle = new JLabel("Ringkasan SIPEKA berdasarkan data tersimpan.");
        subtitle.setFont(UiTheme.font(12, false));
        subtitle.setForeground(UiTheme.MUTED);
        headingText.add(title, BorderLayout.NORTH);
        headingText.add(subtitle, BorderLayout.CENTER);
        JButton refresh = UiTheme.button("Muat ulang", false);
        refresh.addActionListener(event -> loadData());
        heading.add(headingText, BorderLayout.WEST);
        heading.add(refresh, BorderLayout.EAST);

        cards.setOpaque(false);
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        cards.setAlignmentX(LEFT_ALIGNMENT);
        body.add(cards);
        body.add(Box.createVerticalStrut(18));
        JPanel note = new JPanel(new BorderLayout());
        note.setBackground(Color.WHITE);
        note.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        JLabel noteTitle = new JLabel("Informasi");
        noteTitle.setFont(UiTheme.font(13, true));
        noteTitle.setForeground(UiTheme.TEXT);
        status.setFont(UiTheme.font(12, false));
        status.setForeground(UiTheme.MUTED);
        JPanel noteText = new JPanel(new BorderLayout(0, 6));
        noteText.setOpaque(false);
        noteText.add(noteTitle, BorderLayout.NORTH);
        noteText.add(status, BorderLayout.CENTER);
        note.add(noteText, BorderLayout.CENTER);
        note.setAlignmentX(LEFT_ALIGNMENT);
        note.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));
        body.add(note);
        body.add(Box.createVerticalGlue());

        JScrollPane scroll = new JScrollPane(body, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(UiTheme.BACKGROUND);
        scroll.setOpaque(false);
        add(heading, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        loadData();
    }

    private void loadData() {
        try {
            DashboardDao dao = new DashboardDao();
            Map<String, Object> values;
            cards.removeAll();
            if (session.isAdmin()) {
                values = dao.adminSummary();
                addCard("Total warga", values.get("warga"), "Akun warga terdaftar", new Color(42, 130, 184));
                addCard("Akun aktif", values.get("pengguna"), "Seluruh peran", new Color(67, 145, 112));
                addCard("Draf", values.get("draft"), "Belum dikirim", new Color(120, 130, 145));
                addCard("Menunggu", values.get("menunggu"), "Antrean pemeriksaan", new Color(205, 145, 44));
                addCard("Valid", values.get("valid"), "Lolos pemeriksaan", new Color(55, 145, 105));
                addCard("Ditolak", values.get("ditolak"), "Perlu tindak lanjut", new Color(190, 82, 82));
                addCard("Foto ulang", values.get("foto_ulang"), "Menunggu perbaikan foto", new Color(139, 101, 181));
                addCard("Terkunci", values.get("terkunci"), "Masuk daftar final", new Color(53, 91, 137));
                status.setText("Ringkasan administrator berhasil dimuat dari database.");
            } else if (session.isDesa()) {
                values = dao.villageSummary();
                addCard("Menunggu", values.get("menunggu"), "Antrean validasi", new Color(205, 145, 44));
                addCard("Valid", values.get("valid"), "Lolos pemeriksaan", new Color(55, 145, 105));
                addCard("Ditolak", values.get("ditolak"), "Pengajuan ditolak", new Color(190, 82, 82));
                addCard("Foto ulang", values.get("foto_ulang"), "Perlu perbaikan foto", new Color(139, 101, 181));
                status.setText("Ringkasan Pemerintahan Desa berhasil dimuat dari database.");
            } else {
                values = dao.residentSummary(session.getId());
                addCard("Status pengajuan", displayStatus(values.get("status")), "Status terakhir milik akun ini", new Color(42, 130, 184));
                addCard("Skor sementara", display(values.get("skor")), "Bukan keputusan penerima", new Color(67, 145, 112));
                addCard("Anggota keluarga", values.get("anggota"), "Data anggota tersimpan", new Color(205, 145, 44));
                addCard("Foto rumah", values.get("foto"), "Foto yang sudah diunggah", new Color(139, 101, 181));
                status.setText("Data yang ditampilkan hanya terkait akun Warga yang sedang masuk.");
            }
            cards.revalidate();
            cards.repaint();
        } catch (Exception ex) {
            cards.removeAll();
            JLabel error = new JLabel("Dashboard gagal dimuat: " + ex.getMessage(), SwingConstants.LEFT);
            error.setForeground(new Color(165, 52, 52));
            error.setFont(UiTheme.font(13, true));
            error.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(226, 170, 170)), BorderFactory.createEmptyBorder(18, 18, 18, 18)));
            error.setBackground(new Color(255, 244, 244));
            error.setOpaque(true);
            error.setPreferredSize(new Dimension(600, 72));
            cards.add(error);
            status.setText("Periksa koneksi database dan struktur tabel SIPEKA.");
            cards.revalidate();
            cards.repaint();
        }
    }

    private void addCard(String title, Object value, String detail, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 9));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, accent),
                BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UiTheme.BORDER), BorderFactory.createEmptyBorder(15, 15, 15, 15))));
        JLabel label = new JLabel(title);
        label.setFont(UiTheme.font(13, true));
        label.setForeground(UiTheme.MUTED);
        JLabel number = new JLabel(display(value));
        number.setFont(new Font("Segoe UI", Font.BOLD, 28));
        number.setForeground(UiTheme.TEXT);
        JLabel caption = new JLabel(detail);
        caption.setFont(UiTheme.font(11, false));
        caption.setForeground(UiTheme.MUTED);
        JPanel content = new JPanel(new BorderLayout(0, 7));
        content.setOpaque(false);
        content.add(label, BorderLayout.NORTH);
        content.add(number, BorderLayout.CENTER);
        content.add(caption, BorderLayout.SOUTH);
        card.add(content, BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(210, 112));
        cards.add(card);
    }

    private String display(Object value) {
        return value == null ? "0" : String.valueOf(value);
    }

    private String displayStatus(Object value) {
        String statusValue = value == null ? "" : String.valueOf(value);
        return switch (statusValue) {
            case "draft" -> "Draf";
            case "menunggu" -> "Menunggu";
            case "foto_ulang" -> "Foto ulang";
            case "ditolak" -> "Ditolak";
            case "valid" -> "Valid";
            case "terkunci" -> "Terkunci";
            default -> statusValue.isBlank() ? "Belum mengajukan" : statusValue;
        };
    }
}
