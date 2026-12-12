package sipeka.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import javax.sql.rowset.CachedRowSet;
import javax.sql.rowset.RowSetProvider;

public final class Database {
    private static final Properties CONFIG = loadConfig();

    private Database() { }

    private static Properties loadConfig() {
        Properties properties = new Properties();
        Path file = Path.of("config", "db.properties");
        if (Files.exists(file)) {
            try (InputStream input = Files.newInputStream(file)) {
                properties.load(input);
            } catch (IOException ex) {
                throw new IllegalStateException("Gagal membaca config/db.properties: " + ex.getMessage(), ex);
            }
        }
        return properties;
    }

    public static Connection getConnection() throws SQLException {
        String url = CONFIG.getProperty("db.url", "jdbc:mysql://localhost:3306/sipeka_bansos?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true");
        String user = CONFIG.getProperty("db.username", "root");
        String password = CONFIG.getProperty("db.password", "");
        return DriverManager.getConnection(url, user, password);
    }

    private static void bind(PreparedStatement statement, Object[] values) throws SQLException {
        if (values.length > 0) statement.setObject(1, values[0]);
        if (values.length > 1) statement.setObject(2, values[1]);
        if (values.length > 2) statement.setObject(3, values[2]);
        if (values.length > 3) statement.setObject(4, values[3]);
        if (values.length > 4) statement.setObject(5, values[4]);
        if (values.length > 5) statement.setObject(6, values[5]);
        if (values.length > 6) statement.setObject(7, values[6]);
        if (values.length > 7) statement.setObject(8, values[7]);
        if (values.length > 8) statement.setObject(9, values[8]);
        if (values.length > 9) statement.setObject(10, values[9]);
        if (values.length > 10) statement.setObject(11, values[10]);
        if (values.length > 11) statement.setObject(12, values[11]);
        if (values.length > 12) statement.setObject(13, values[12]);
        if (values.length > 13) statement.setObject(14, values[13]);
        if (values.length > 14) statement.setObject(15, values[14]);
        if (values.length > 15) statement.setObject(16, values[15]);
        if (values.length > 16) statement.setObject(17, values[16]);
        if (values.length > 17) statement.setObject(18, values[17]);
        if (values.length > 18) statement.setObject(19, values[18]);
        if (values.length > 19) statement.setObject(20, values[19]);
    }

    public static CachedRowSet query(String sql, Object... values) throws SQLException {
        try (Connection connection = getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, values);
            try (ResultSet result = statement.executeQuery()) {
                CachedRowSet cached = RowSetProvider.newFactory().createCachedRowSet();
                cached.populate(result);
                return cached;
            }
        }
    }

    public static int update(String sql, Object... values) throws SQLException {
        try (Connection connection = getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, values);
            return statement.executeUpdate();
        }
    }

    public static Object value(String sql, String column, Object... values) throws SQLException {
        try (Connection connection = getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, values);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getObject(column) : null;
            }
        }
    }

    public static int intValue(String sql, String column, Object... values) throws SQLException {
        Object result = value(sql, column, values);
        return result == null ? 0 : ((Number) result).intValue();
    }

    public static double doubleValue(String sql, String column, Object... values) throws SQLException {
        Object result = value(sql, column, values);
        return result == null ? 0.0 : ((Number) result).doubleValue();
    }

    public static void bindOn(PreparedStatement statement, Object... values) throws SQLException {
        bind(statement, values);
    }
}
