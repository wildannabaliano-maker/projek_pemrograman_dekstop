package sipeka.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import sipeka.model.UserSession;
import sipeka.service.AuthService;
import sipeka.util.UiTheme;

public final class LoginFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private final JTextField username = new JTextField(24);
    private final JPasswordField password = new JPasswordField(24);
    private final AuthService authService = new AuthService();

    public LoginFrame() {
        setTitle("SIPEKA - Masuk");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 620);
        setMinimumSize(new Dimension(850, 550));
        setLocationRelativeTo(null);
        buildUi();
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);
        JPanel brand = new JPanel(new GridBagLayout());
        brand.setBackground(UiTheme.BLUE);
        JLabel logo = new JLabel("SIPEKA.");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 38));
        JLabel tagline = new JLabel("Sistem Penentuan Kelayakan Bantuan Sosial");
        tagline.setForeground(new Color(235, 246, 252));
        tagline.setFont(UiTheme.font(13, false));
        JPanel brandText = new JPanel(new BorderLayout(0, 10));
        brandText.setOpaque(false);
        brandText.add(logo, BorderLayout.NORTH);
        brandText.add(tagline, BorderLayout.CENTER);
        brand.add(brandText);
        brand.setPreferredSize(new Dimension(420, 600));

        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(new Color(249, 250, 251));
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UiTheme.BORDER), BorderFactory.createEmptyBorder(34, 42, 34, 42)));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; c.anchor = GridBagConstraints.WEST; c.insets = new Insets(6, 0, 7, 0);
        JLabel title = new JLabel("Masuk"); title.setFont(UiTheme.font(27, true)); title.setForeground(UiTheme.TEXT); form.add(title, c);
        c.gridy++; JLabel description = new JLabel("Silakan masuk untuk melanjutkan"); description.setFont(UiTheme.font(12, false)); description.setForeground(UiTheme.MUTED); form.add(description, c);
        c.gridy++; c.gridwidth = 1; c.insets = new Insets(20, 0, 6, 0); form.add(new JLabel("Username"), c);
        c.gridy++; c.gridwidth = 2; c.insets = new Insets(0, 0, 6, 0); UiTheme.styleField(username); username.setPreferredSize(new Dimension(330, 40)); form.add(username, c);
        c.gridy++; c.gridwidth = 1; c.insets = new Insets(12, 0, 6, 0); form.add(new JLabel("Kata sandi"), c);
        c.gridy++; c.gridwidth = 2; c.insets = new Insets(0, 0, 12, 0); UiTheme.styleField(password); password.setPreferredSize(new Dimension(330, 40)); form.add(password, c);
        c.gridy++; c.insets = new Insets(12, 0, 8, 0); JButton login = UiTheme.button("Masuk", true); login.setPreferredSize(new Dimension(330, 42)); form.add(login, c);
        c.gridy++; c.insets = new Insets(10, 0, 0, 0); JButton register = UiTheme.button("Daftar akun Warga", false); form.add(register, c);
        c.gridy++; JLabel note = new JLabel("Akun awal: admin / Admin123!   •   desa / Desa123!"); note.setFont(UiTheme.font(10, false)); note.setForeground(UiTheme.MUTED); form.add(note, c);
        login.addActionListener(event -> doLogin());
        password.addActionListener(event -> doLogin());
        register.addActionListener(event -> new RegisterDialog(this, authService).setVisible(true));
        right.add(form);
        root.add(brand, BorderLayout.WEST);
        root.add(right, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void doLogin() {
        try {
            UserSession session = authService.login(username.getText(), new String(password.getPassword()));
            dispose();
            new DashboardFrame(session).setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Login gagal", JOptionPane.WARNING_MESSAGE);
            password.setText("");
        }
    }
}
