package sipeka.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import sipeka.model.UserSession;
import sipeka.util.UiTheme;

public final class DashboardFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private final UserSession session;
    private final JPanel content = new JPanel(new CardLayout());
    private final CardLayout cardLayout = (CardLayout) content.getLayout();
    private final Timer inactivityTimer;
    private JButton activeMenu;

    public DashboardFrame(UserSession session) {
        this.session = session;
        setTitle("SIPEKA - " + session.getPeran());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1360, 850);
        setMinimumSize(new Dimension(1080, 700));
        setLocationRelativeTo(null);
        buildUi();
        inactivityTimer = new Timer(60_000, event -> checkSession());
        inactivityTimer.start();
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BACKGROUND);
        JPanel sidebar = new JPanel(new BorderLayout(0, 20));
        sidebar.setBackground(UiTheme.BLUE);
        sidebar.setBorder(BorderFactory.createEmptyBorder(28, 17, 22, 17));
        sidebar.setPreferredSize(new Dimension(230, 800));
        JPanel identity = new JPanel(new BorderLayout(0, 7)); identity.setOpaque(false);
        JLabel brand = new JLabel("SIPEKA."); brand.setForeground(Color.WHITE); brand.setFont(new Font("Segoe UI", Font.BOLD, 27));
        JLabel subtitle = new JLabel("Sistem bantuan sosial"); subtitle.setForeground(new Color(232, 244, 251)); subtitle.setFont(UiTheme.font(11, false));
        identity.add(brand, BorderLayout.NORTH); identity.add(subtitle, BorderLayout.CENTER);
        JPanel menus = new JPanel(); menus.setOpaque(false); menus.setLayout(new javax.swing.BoxLayout(menus, javax.swing.BoxLayout.Y_AXIS));
        addMenu(menus, "Dashboard");
        if (session.isAdmin()) {
            addMenu(menus, "Data Pengguna"); addMenu(menus, "Data Warga"); addMenu(menus, "Data per KK"); addMenu(menus, "Data Pengajuan");
            addMenu(menus, "Kriteria & Bobot"); addMenu(menus, "Daftar Valid & Kunci"); addMenu(menus, "Laporan"); addMenu(menus, "Log Aktivitas");
        } else if (session.isDesa()) {
            addMenu(menus, "Antrean Validasi"); addMenu(menus, "Data Penerima"); addMenu(menus, "Data per KK"); addMenu(menus, "Kriteria (Lihat)"); addMenu(menus, "Laporan");
        } else {
            addMenu(menus, "Data Keluarga"); addMenu(menus, "Anggota Keluarga"); addMenu(menus, "Foto Rumah"); addMenu(menus, "Skor & Status");
        }
        JPanel footer = new JPanel(new BorderLayout(0, 8)); footer.setOpaque(false);
        JLabel version = new JLabel("SIPEKA © 2026"); version.setForeground(Color.WHITE); version.setFont(UiTheme.font(11, true));
        JLabel user = new JLabel(session.getNama() + "  •  " + session.getPeran()); user.setForeground(new Color(235, 246, 252)); user.setFont(UiTheme.font(10, false));
        JButton logout = UiTheme.button("Keluar", false);
        logout.setBackground(Color.WHITE); logout.setForeground(UiTheme.BLUE_DARK);
        logout.addActionListener(event -> logout());
        JButton changePassword = UiTheme.button("Ganti Kata Sandi", false);
        changePassword.setBackground(Color.WHITE); changePassword.setForeground(UiTheme.BLUE_DARK);
        changePassword.addActionListener(event -> changePassword());
        JPanel buttons = new JPanel(new java.awt.GridLayout(0, 1, 0, 6)); buttons.setOpaque(false);
        buttons.add(changePassword); buttons.add(logout);
        footer.add(version, BorderLayout.NORTH); footer.add(user, BorderLayout.CENTER); footer.add(buttons, BorderLayout.SOUTH);
        sidebar.add(identity, BorderLayout.NORTH); sidebar.add(menus, BorderLayout.CENTER); sidebar.add(footer, BorderLayout.SOUTH);

        JPanel top = new JPanel(new BorderLayout()); top.setBackground(UiTheme.BACKGROUND); top.setBorder(BorderFactory.createEmptyBorder(18, 26, 0, 28));
        JLabel welcome = new JLabel("Selamat datang, " + session.getNama()); welcome.setFont(UiTheme.font(13, true)); welcome.setForeground(UiTheme.TEXT);
        JLabel role = new JLabel(session.getPeran().toUpperCase()); role.setFont(UiTheme.font(11, true)); role.setForeground(UiTheme.BLUE_DARK);
        JPanel userInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)); userInfo.setOpaque(false); userInfo.add(role);
        top.add(welcome, BorderLayout.WEST); top.add(userInfo, BorderLayout.EAST);
        content.setBackground(UiTheme.BACKGROUND);
        JPanel start = PageFactory.create("Dashboard", session);
        content.add(start, "Dashboard");
        root.add(sidebar, BorderLayout.WEST);
        JPanel main = new JPanel(new BorderLayout()); main.setBackground(UiTheme.BACKGROUND); main.add(top, BorderLayout.NORTH); main.add(content, BorderLayout.CENTER);
        root.add(main, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void addMenu(JPanel menus, String label) {
        JButton button = UiTheme.navigationButton("▦   " + label);
        if ("Dashboard".equals(label)) {
            activeMenu = button;
            UiTheme.markNavigationButton(button, true);
        }
        button.addActionListener(event -> {
            showPage(label);
            if (activeMenu != null) UiTheme.markNavigationButton(activeMenu, false);
            activeMenu = button;
            UiTheme.markNavigationButton(activeMenu, true);
        });
        menus.add(button);
        menus.add(javax.swing.Box.createVerticalStrut(7));
    }

    private void showPage(String page) {
        content.removeAll();
        content.add(PageFactory.create(page, session), page);
        cardLayout.show(content, page);
        content.revalidate();
        content.repaint();
        session.touch();
    }

    private void checkSession() {
        if (session.expired()) {
            inactivityTimer.stop();
            JOptionPane.showMessageDialog(this, "Sesi berakhir setelah 30 menit tanpa aktivitas. Silakan masuk kembali.");
            logout();
        }
    }

    private void logout() {
        if (inactivityTimer != null) inactivityTimer.stop();
        dispose();
        new LoginFrame().setVisible(true);
    }

    private void changePassword() {
        javax.swing.JPasswordField oldField = new javax.swing.JPasswordField();
        javax.swing.JPasswordField newField = new javax.swing.JPasswordField();
        javax.swing.JPasswordField confirmField = new javax.swing.JPasswordField();
        JPanel form = new JPanel(new java.awt.GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Kata sandi lama")); form.add(oldField);
        form.add(new JLabel("Kata sandi baru (min. 8 karakter)")); form.add(newField);
        form.add(new JLabel("Ulangi kata sandi baru")); form.add(confirmField);
        if (JOptionPane.showConfirmDialog(this, form, "Ganti kata sandi", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            new sipeka.service.UserService().changeOwnPassword(session, oldField.getPassword(), newField.getPassword(), confirmField.getPassword());
            JOptionPane.showMessageDialog(this, "Kata sandi berhasil diganti. Gunakan kata sandi baru saat login berikutnya.");
        } catch (java.sql.SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal mengganti kata sandi", JOptionPane.ERROR_MESSAGE);
        }
    }
}
