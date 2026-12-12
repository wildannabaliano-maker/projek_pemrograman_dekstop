package sipeka.view;

import javax.swing.JPanel;
import sipeka.model.UserSession;

public final class PageFactory {
    private PageFactory() { }

    public static JPanel create(String page, UserSession session) {
        if ("Dashboard".equals(page)) return new DashboardPanel(session);
        if (session != null && session.isWarga() && java.util.Set.of("Data Keluarga", "Anggota Keluarga", "Foto Rumah", "Skor & Status").contains(page)) return new ResidentPanel(page, session);
        return new ModulePanel(page, session);
    }
}
