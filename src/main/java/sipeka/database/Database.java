package sipeka.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import sipeka.config.AppConfig;

public final class Database {
    private Database() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(AppConfig.get("db.url"), AppConfig.get("db.username"), AppConfig.get("db.password"));
    }

    public static boolean testConnection() {
        try (Connection connection = getConnection()) {
            return connection.isValid(3);
        } catch (SQLException ex) {
            return false;
        }
    }
}
