package sipeka.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/** Query log aktivitas untuk halaman Admin dan ekspor laporan. */
public final class LogDao extends JdbcDao {
    public List<Map<String, Object>> recent() throws SQLException {
        return recent("");
    }

    public List<Map<String, Object>> recent(String keyword) throws SQLException {
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        return rows("SELECT l.id_log AS id,COALESCE(u.nama_lengkap,'-') AS nama,"
                + "COALESCE(l.peran,'-') AS peran,l.aksi,COALESCE(l.target,'-') AS target,"
                + "COALESCE(l.id_target,'') AS id_target,COALESCE(l.rincian,'') AS rincian,"
                + "COALESCE(l.alamat_ip,'-') AS alamat_ip,"
                + "DATE_FORMAT(l.waktu,'%d-%m-%Y %H:%i:%s') AS waktu "
                + "FROM log_aktivitas l LEFT JOIN pengguna u ON u.id_pengguna=l.id_pengguna "
                + "WHERE CAST(l.id_log AS CHAR) LIKE ? OR COALESCE(u.nama_lengkap,'') LIKE ? "
                + "OR COALESCE(l.peran,'') LIKE ? OR l.aksi LIKE ? OR COALESCE(l.target,'') LIKE ? "
                + "OR COALESCE(l.rincian,'') LIKE ? OR COALESCE(l.alamat_ip,'') LIKE ? "
                + "ORDER BY l.waktu DESC,l.id_log DESC LIMIT 1000",
                like, like, like, like, like, like, like);
    }
}
