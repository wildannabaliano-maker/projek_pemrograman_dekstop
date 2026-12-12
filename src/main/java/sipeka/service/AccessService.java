package sipeka.service;

import java.sql.SQLException;
import sipeka.model.UserSession;

public final class AccessService {
    private AccessService() { }
    public static void requireAdmin(UserSession session) throws SQLException {
        if (session == null || !session.isAdmin()) throw new SQLException("Akses ditolak. Menu ini hanya tersedia untuk Admin RT.");
    }
    public static void requireVillage(UserSession session) throws SQLException {
        if (session == null || !session.isDesa()) throw new SQLException("Akses ditolak. Menu ini hanya tersedia untuk Pemerintahan Desa.");
    }
    public static void requireResident(UserSession session) throws SQLException {
        if (session == null || !session.isWarga()) throw new SQLException("Akses ditolak. Menu ini hanya tersedia untuk Warga.");
    }
}
