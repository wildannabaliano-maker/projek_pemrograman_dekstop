package sipeka.dao;

import java.sql.SQLException;
import java.util.Map;

public final class DashboardDao extends JdbcDao {
    public Map<String, Object> adminSummary() throws SQLException {
        return one("SELECT "
                + "(SELECT COUNT(*) FROM warga) AS warga,"
                + "(SELECT COUNT(*) FROM pengguna WHERE aktif=1) AS pengguna,"
                + "(SELECT COUNT(*) FROM pengajuan WHERE status='draft') AS draft,"
                + "(SELECT COUNT(*) FROM pengajuan WHERE status='menunggu') AS menunggu,"
                + "(SELECT COUNT(*) FROM pengajuan WHERE status='valid') AS valid,"
                + "(SELECT COUNT(*) FROM pengajuan WHERE status='ditolak') AS ditolak,"
                + "(SELECT COUNT(*) FROM pengajuan WHERE status='foto_ulang') AS foto_ulang,"
                + "(SELECT COUNT(*) FROM pengajuan WHERE status='terkunci') AS terkunci");
    }

    public Map<String, Object> residentSummary(int userId) throws SQLException {
        return one("SELECT "
                + "COALESCE((SELECT p.status FROM pengajuan p JOIN warga w ON w.id_warga=p.id_warga WHERE w.id_pengguna=? LIMIT 1),'Belum mengajukan') AS status,"
                + "COALESCE((SELECT p.skor_total FROM pengajuan p JOIN warga w ON w.id_warga=p.id_warga WHERE w.id_pengguna=? LIMIT 1),0) AS skor,"
                + "(SELECT COUNT(*) FROM anggota_keluarga a JOIN pengajuan p ON p.id_pengajuan=a.id_pengajuan JOIN warga w ON w.id_warga=p.id_warga WHERE w.id_pengguna=?) AS anggota,"
                + "(SELECT COUNT(*) FROM foto_rumah f JOIN pengajuan p ON p.id_pengajuan=f.id_pengajuan JOIN warga w ON w.id_warga=p.id_warga WHERE w.id_pengguna=?) AS foto",
                userId, userId, userId, userId);
    }

    public Map<String, Object> villageSummary() throws SQLException {
        return one("SELECT "
                + "(SELECT COUNT(*) FROM pengajuan WHERE status='menunggu') AS menunggu,"
                + "(SELECT COUNT(*) FROM pengajuan WHERE status='valid') AS valid,"
                + "(SELECT COUNT(*) FROM pengajuan WHERE status='ditolak') AS ditolak,"
                + "(SELECT COUNT(*) FROM pengajuan WHERE status='foto_ulang') AS foto_ulang");
    }
}
