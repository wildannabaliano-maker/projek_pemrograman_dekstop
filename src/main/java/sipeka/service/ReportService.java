package sipeka.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import sipeka.dao.LogDao;
import sipeka.dao.PengajuanDao;
import sipeka.model.UserSession;

public final class ReportService {
    public List<Map<String, Object>> submissions(UserSession session, String keyword) throws SQLException {
        if (!session.isAdmin() && !session.isDesa()) throw new SQLException("Akses laporan ditolak.");
        return new PengajuanDao().all(keyword, "Semua");
    }
    public List<Map<String, Object>> logs(UserSession session) throws SQLException {
        return logs(session, "");
    }

    public List<Map<String, Object>> logs(UserSession session, String keyword) throws SQLException {
        AccessService.requireAdmin(session);
        return new LogDao().recent(keyword);
    }
}
