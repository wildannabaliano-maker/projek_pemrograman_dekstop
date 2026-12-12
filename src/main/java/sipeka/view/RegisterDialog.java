package sipeka.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import sipeka.service.AuthService;
import sipeka.util.UiTheme;

public final class RegisterDialog extends JDialog {
    private static final long serialVersionUID = 1L;
    private final JTextField name = new JTextField();
    private final JTextField nik = new JTextField();
    private final JTextField username = new JTextField();
    private final JPasswordField password = new JPasswordField();

    public RegisterDialog(JFrame owner, AuthService service) {
        super(owner, "Pendaftaran akun Warga", true);
        setSize(440, 420);
        setLocationRelativeTo(owner);
        JPanel fields = new JPanel(new GridLayout(8, 1, 6, 6));
        fields.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 12, 24));
        fields.add(new JLabel("Nama lengkap")); fields.add(name);
        fields.add(new JLabel("NIK (16 digit)")); fields.add(nik);
        fields.add(new JLabel("Username")); fields.add(username);
        fields.add(new JLabel("Kata sandi (minimal 8 karakter)")); fields.add(password);
        java.util.Arrays.stream(new JTextField[]{name, nik, username, password}).forEach(UiTheme::styleField);
        javax.swing.JButton save = UiTheme.button("Daftar", true);
        javax.swing.JButton cancel = UiTheme.button("Batal", false);
        JPanel buttons = new JPanel(); buttons.add(save); buttons.add(cancel);
        save.addActionListener(event -> {
            try { service.registerResident(name.getText(), nik.getText(), username.getText(), new String(password.getPassword()));
                JOptionPane.showMessageDialog(this, "Pendaftaran berhasil. Silakan masuk menggunakan akun Warga."); dispose();
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Pendaftaran gagal", JOptionPane.WARNING_MESSAGE); }
        });
        cancel.addActionListener(event -> dispose());
        add(fields, BorderLayout.CENTER); add(buttons, BorderLayout.SOUTH);
    }
}
