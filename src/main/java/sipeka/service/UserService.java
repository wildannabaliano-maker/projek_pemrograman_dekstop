package sipeka.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import sipeka.dao.UserDao;
import sipeka.model.UserSession;
import sipeka.util.PasswordUtil;
import sipeka.util.ValidationUtil;

public final class UserService {
    private final UserDao dao = new UserDao();

    public List<Map<String, Object>> list(UserSession session, String keyword) throws SQLException {
        AccessService.requireAdmin(session);
        return dao.list(keyword);
    }

    public List<Map<String, Object>> residents(UserSession session, String keyword) throws SQLException {
        AccessService.requireAdmin(session);
        return dao.wargaList(keyword);
    }

    public void create(UserSession session, String nama, String username, String password, String role) throws SQLException {
        AccessService.requireAdmin(session);
        if (nama == null || nama.trim().length() < 3) throw new SQLException("Nama minimal 3 karakter.");
        if (!ValidationUtil.isUsernameValid(username)) throw new SQLException("Username harus 4–32 karakter.");
        if (!ValidationUtil.isPasswordValid(password)) throw new SQLException("Kata sandi minimal 8 karakter.");
        if (!List.of("admin", "pemerintah desa", "warga").contains(role)) throw new SQLException("Peran tidak valid.");
        dao.create(nama.trim(), username.trim(), PasswordUtil.hash(password), role);
        log(session, "TAMBAH_AKUN", username);
    }

    public void update(UserSession session, int id, String nama, String username, String role) throws SQLException {
        AccessService.requireAdmin(session);
        if (id == session.getId() && !"admin".equals(role)) throw new SQLException("Peran akun Admin yang sedang digunakan tidak dapat diubah.");
        if (nama == null || nama.trim().length() < 3) throw new SQLException("Nama minimal 3 karakter.");
        if (!ValidationUtil.isUsernameValid(username)) throw new SQLException("Username harus 4–32 karakter.");
        dao.updateUser(id, nama.trim(), username.trim(), role);
        log(session, "UBAH_AKUN", String.valueOf(id));
    }

    public void resetPassword(UserSession session, int id, String password) throws SQLException {
        AccessService.requireAdmin(session);
        if (!ValidationUtil.isPasswordValid(password)) throw new SQLException("Kata sandi minimal 8 karakter.");
        dao.updatePassword(id, PasswordUtil.hash(password));
        log(session, "RESET_PASSWORD", String.valueOf(id));
    }

    /** Semua peran dapat mengganti kata sandi akunnya sendiri; hanya hash BCrypt yang disimpan dan tidak pernah ditampilkan. */
    public void changeOwnPassword(UserSession session, char[] oldPassword, char[] newPassword, char[] confirmPassword) throws SQLException {
        if (session == null) throw new SQLException("Sesi tidak valid. Silakan login kembali.");
        try {
            if (oldPassword == null || oldPassword.length == 0) throw new SQLException("Kata sandi lama wajib diisi.");
            String newText = new String(newPassword == null ? new char[0] : newPassword);
            if (!ValidationUtil.isPasswordValid(newText)) throw new SQLException("Kata sandi baru minimal 8 karakter.");
            if (!newText.equals(new String(confirmPassword == null ? new char[0] : confirmPassword))) throw new SQLException("Konfirmasi kata sandi baru tidak sama.");
            Map<String, Object> user = dao.findByUsername(session.getUsername());
            if (user.isEmpty() || !PasswordUtil.verify(new String(oldPassword), String.valueOf(user.get("hash")))) throw new SQLException("Kata sandi lama salah.");
            if (PasswordUtil.verify(newText, String.valueOf(user.get("hash")))) throw new SQLException("Kata sandi baru tidak boleh sama dengan kata sandi lama.");
            dao.updatePassword(session.getId(), PasswordUtil.hash(newText));
            log(session, "GANTI_PASSWORD", String.valueOf(session.getId()));
        } finally {
            if (oldPassword != null) java.util.Arrays.fill(oldPassword, '\0');
            if (newPassword != null) java.util.Arrays.fill(newPassword, '\0');
            if (confirmPassword != null) java.util.Arrays.fill(confirmPassword, '\0');
        }
    }

    public void deactivate(UserSession session, int id) throws SQLException {
        AccessService.requireAdmin(session);
        if (id == session.getId()) throw new SQLException("Akun yang sedang digunakan tidak dapat dinonaktifkan.");
        dao.deactivate(id);
        log(session, "NONAKTIFKAN_AKUN", String.valueOf(id));
    }

    private void log(UserSession session, String action, String target) throws SQLException {
        try (java.sql.Connection connection = sipeka.database.Database.getConnection(); java.sql.PreparedStatement statement = connection.prepareStatement("INSERT INTO log_aktivitas(id_pengguna,peran,aksi,target,id_target,alamat_ip) VALUES(?,?,?,'pengguna',?,'127.0.0.1')")) {
            statement.setInt(1,session.getId()); statement.setString(2,session.getPeran()); statement.setString(3,action); statement.setString(4,target); statement.executeUpdate();
        }
    }
}
