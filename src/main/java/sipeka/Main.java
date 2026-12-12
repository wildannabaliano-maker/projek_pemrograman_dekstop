package sipeka;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import sipeka.service.AuthService;
import sipeka.view.LoginFrame;

public final class Main {
    private Main() { }
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) { }
        SwingUtilities.invokeLater(() -> {
            try {
                sipeka.dao.SchemaUpdater.run();
                AuthService authService = new AuthService();
                authService.bootstrapAccounts();
                new sipeka.service.DemoDataSeeder().seedIfEnabled();
                new LoginFrame().setVisible(true);
            } catch (Exception ex) {
                javax.swing.JOptionPane.showMessageDialog(null,
                        "Koneksi atau struktur database SIPEKA belum siap. Periksa config/db.properties dan pastikan database tujuan memiliki tabel serta data master SIPEKA.\n\n" + ex.getMessage(),
                        "Koneksi database", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
