package sipeka.dao;

import java.sql.SQLException;
import java.util.Map;

public final class AuthDao extends JdbcDao {
    public boolean isBlocked(String username) throws SQLException {
        Map<String, Object> row = one("SELECT COUNT(*) AS blocked FROM percobaan_masuk WHERE username=? AND alamat_ip='127.0.0.1' AND diblokir_sampai>NOW()", username);
        return number(row.get("blocked")) > 0;
    }

    public int recentFailureCount(String username) throws SQLException {
        Map<String, Object> row = one("SELECT COUNT(*) AS total FROM percobaan_masuk WHERE username=? AND alamat_ip='127.0.0.1' AND waktu_gagal>NOW()-INTERVAL 15 MINUTE", username);
        return number(row.get("total"));
    }

    private int number(Object value) { return value instanceof Number number ? number.intValue() : Integer.parseInt(String.valueOf(value == null ? "0" : value)); }
}
