package sipeka.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import sipeka.model.Pengguna;
import sipeka.util.Database;
import sipeka.util.SessionManager;

public final class AuditService {
    private AuditService() { }

    public static void log(String aksi, String target, String idTarget, String rincian) throws SQLException {
        Pengguna user = SessionManager.current();
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT INTO log_aktivitas(id_pengguna,peran,aksi,target,id_target,rincian,alamat_ip) VALUES(?,?,?,?,?,?,?)")) {
            statement.setObject(1, user == null ? null : user.idPengguna());
            statement.setObject(2, user == null ? null : user.peran());
            statement.setString(3, aksi);
            statement.setString(4, target);
            statement.setString(5, idTarget);
            statement.setString(6, rincian);
            statement.setString(7, "127.0.0.1");
            statement.executeUpdate();
        }
    }

    public static void log(Connection connection, int idPengguna, String peran, String aksi,
                           String target, String idTarget, String rincian) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO log_aktivitas(id_pengguna,peran,aksi,target,id_target,rincian,alamat_ip) VALUES(?,?,?,?,?,?,?)")) {
            statement.setInt(1, idPengguna);
            statement.setString(2, peran);
            statement.setString(3, aksi);
            statement.setString(4, target);
            statement.setString(5, idTarget);
            statement.setString(6, rincian);
            statement.setString(7, "127.0.0.1");
            statement.executeUpdate();
        }
    }
}
