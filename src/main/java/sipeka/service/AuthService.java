package sipeka.service;

import java.sql.SQLException;
import java.util.Map;
import sipeka.dao.UserDao;
import sipeka.database.Database;
import sipeka.model.UserSession;
import sipeka.util.PasswordUtil;

public final class AuthService {
    private final UserDao userDao = new UserDao();
    private final sipeka.dao.AuthDao authDao = new sipeka.dao.AuthDao();

    public void bootstrapAccounts() throws SQLException {
        userDao.bootstrapAccount("Administrator RT", "admin", PasswordUtil.hash("Admin123!"), "admin");
        userDao.bootstrapAccount("Petugas Desa", "desa", PasswordUtil.hash("Desa123!"), "pemerintah desa");
    }

    public UserSession login(String username, String password) throws SQLException {
        String safeUsername = username == null ? "" : username.trim();
        if (isBlocked(safeUsername)) throw new SQLException("Login diblokir sementara selama 15 menit karena terlalu banyak percobaan gagal.");
        Map<String, Object> user = userDao.findByUsername(safeUsername);
        boolean active = number(user.get("aktif")) == 1;
        boolean valid = !user.isEmpty() && active && PasswordUtil.verify(password, String.valueOf(user.get("hash")));
        if (!valid) {
            recordFailure(safeUsername);
            throw new SQLException("Username atau kata sandi salah, atau akun tidak aktif.");
        }
        int id = number(user.get("id"));
        userDao.updateLastLogin(id);
        clearFailures(safeUsername);
        writeLog(id, String.valueOf(user.get("peran")), "LOGIN", "pengguna", String.valueOf(id));
        return new UserSession(id, String.valueOf(user.get("nama")), String.valueOf(user.get("username")), String.valueOf(user.get("peran")));
    }

    public void registerResident(String nama, String nik, String username, String password) throws SQLException {
        if (nama == null || nama.trim().length() < 3) throw new SQLException("Nama lengkap minimal 3 karakter.");
        if (!sipeka.util.ValidationUtil.isNikValid(nik)) throw new SQLException("NIK harus terdiri dari 16 digit angka.");
        if (!sipeka.util.ValidationUtil.isUsernameValid(username)) throw new SQLException("Username harus 4–32 karakter dan hanya berisi huruf, angka, titik, garis bawah, atau tanda hubung.");
        if (!sipeka.util.ValidationUtil.isPasswordValid(password)) throw new SQLException("Kata sandi minimal 8 karakter.");
        try (java.sql.Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                userDao.createResident(connection, nama.trim(), username.trim(), PasswordUtil.hash(password), nik);
                connection.commit();
            } catch (Exception ex) {
                connection.rollback();
                throw ex instanceof SQLException sql ? sql : new SQLException(ex.getMessage(), ex);
            }
        }
    }

    private boolean isBlocked(String username) throws SQLException {
        return authDao.isBlocked(username);
    }

    private void recordFailure(String username) throws SQLException {
        int count = authDao.recentFailureCount(username);
        try (java.sql.Connection connection = Database.getConnection(); java.sql.PreparedStatement statement = connection.prepareStatement("INSERT INTO percobaan_masuk(username,alamat_ip,diblokir_sampai) VALUES(?,'127.0.0.1',IF(? >= 4,NOW()+INTERVAL 15 MINUTE,NULL))")) {
            statement.setString(1, username); statement.setInt(2, count); statement.executeUpdate();
        }
    }

    private void clearFailures(String username) throws SQLException {
        try (java.sql.Connection connection = Database.getConnection(); java.sql.PreparedStatement statement = connection.prepareStatement("DELETE FROM percobaan_masuk WHERE username=? AND alamat_ip='127.0.0.1'")) {
            statement.setString(1, username); statement.executeUpdate();
        }
    }

    private void writeLog(int userId, String role, String action, String target, String targetId) throws SQLException {
        try (java.sql.Connection connection = Database.getConnection(); java.sql.PreparedStatement statement = connection.prepareStatement("INSERT INTO log_aktivitas(id_pengguna,peran,aksi,target,id_target,alamat_ip) VALUES(?,?,?,?,?,'127.0.0.1')")) {
            statement.setInt(1,userId); statement.setString(2,role); statement.setString(3,action); statement.setString(4,target); statement.setString(5,targetId); statement.executeUpdate();
        }
    }

    /** Normalize JDBC boolean/TINYINT values returned differently by MySQL drivers. */
    private int number(Object value) {
        if (value == null) return 0;
        if (value instanceof Boolean flag) return flag ? 1 : 0;
        if (value instanceof Number number) return number.intValue();
        String text = String.valueOf(value).trim();
        if ("true".equalsIgnoreCase(text) || "yes".equalsIgnoreCase(text)) return 1;
        if ("false".equalsIgnoreCase(text) || "no".equalsIgnoreCase(text) || text.isEmpty()) return 0;
        return Integer.parseInt(text);
    }
}
