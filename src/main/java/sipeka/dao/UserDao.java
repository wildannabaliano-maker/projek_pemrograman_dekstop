package sipeka.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public final class UserDao extends JdbcDao {
    public Map<String, Object> findByUsername(String username) throws SQLException {
        return one("SELECT id_pengguna AS id,nama_lengkap AS nama,username,password_hash AS hash,peran,aktif FROM pengguna WHERE username=? LIMIT 1", username);
    }

    public Map<String, Object> findById(int id) throws SQLException {
        return one("SELECT id_pengguna AS id,nama_lengkap AS nama,username,peran,aktif FROM pengguna WHERE id_pengguna=? LIMIT 1", id);
    }

    public List<Map<String, Object>> list(String keyword) throws SQLException {
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        return rows("SELECT u.id_pengguna AS id,u.nama_lengkap AS nama,u.username,u.peran,u.aktif,w.nik FROM pengguna u LEFT JOIN warga w ON w.id_pengguna=u.id_pengguna WHERE u.nama_lengkap LIKE ? OR u.username LIKE ? OR u.peran LIKE ? OR COALESCE(w.nik,'') LIKE ? ORDER BY u.nama_lengkap LIMIT 1000", like, like, like, like);
    }

    public List<Map<String, Object>> wargaList(String keyword) throws SQLException {
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        return rows("SELECT w.id_warga AS id,u.id_pengguna AS id_pengguna,u.nama_lengkap AS nama,u.username,w.nik,u.aktif FROM warga w JOIN pengguna u ON u.id_pengguna=w.id_pengguna WHERE u.nama_lengkap LIKE ? OR w.nik LIKE ? OR u.username LIKE ? ORDER BY u.nama_lengkap LIMIT 1000", like, like, like);
    }

    public void create(String nama, String username, String passwordHash, String peran) throws SQLException {
        update("INSERT INTO pengguna(nama_lengkap,username,password_hash,peran) VALUES(?,?,?,?)", nama, username, passwordHash, peran);
    }

    public void updateUser(int id, String nama, String username, String peran) throws SQLException {
        update("UPDATE pengguna SET nama_lengkap=?,username=?,peran=? WHERE id_pengguna=?", nama, username, peran, id);
    }

    public void updatePassword(int id, String hash) throws SQLException {
        update("UPDATE pengguna SET password_hash=? WHERE id_pengguna=?", hash, id);
    }

    public void deactivate(int id) throws SQLException {
        update("UPDATE pengguna SET aktif=0 WHERE id_pengguna=? AND peran<>'admin'", id);
    }

    public void updateLastLogin(int id) throws SQLException {
        update("UPDATE pengguna SET terakhir_login=NOW() WHERE id_pengguna=?", id);
    }

    public boolean existsUsername(String username) throws SQLException {
        Map<String, Object> row = one("SELECT COUNT(*) AS total FROM pengguna WHERE username=?", username);
        return number(row.get("total")) > 0;
    }

    public void createResident(Connection connection, String nama, String username, String passwordHash, String nik) throws SQLException {
        int id = insertAndGetId(connection, "INSERT INTO pengguna(nama_lengkap,username,password_hash,peran) VALUES(?,?,?,'warga')", nama, username, passwordHash);
        try (PreparedStatement statement = connection.prepareStatement("INSERT INTO warga(id_pengguna,nik) VALUES(?,?)")) {
            statement.setInt(1, id);
            statement.setString(2, nik);
            statement.executeUpdate();
        }
    }

    public void bootstrapAccount(String nama, String username, String passwordHash, String peran) throws SQLException {
        if (!existsUsername(username)) create(nama, username, passwordHash, peran);
    }

    public boolean existsNik(String nik) throws SQLException {
        Map<String, Object> row = one("SELECT COUNT(*) AS total FROM warga WHERE nik=?", nik);
        return number(row.get("total")) > 0;
    }

    public void bootstrapDemoResident(String nama, String username, String passwordHash, String nik) throws SQLException {
        if (existsUsername(username) || existsNik(nik)) return;
        try (Connection connection = sipeka.database.Database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                createResident(connection, nama, username, passwordHash, nik);
                connection.commit();
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            }
        }
    }

    protected int number(Object value) {
        return value instanceof Number number ? number.intValue() : Integer.parseInt(String.valueOf(value == null ? "0" : value));
    }
}
