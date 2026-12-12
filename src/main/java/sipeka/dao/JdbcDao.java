package sipeka.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import sipeka.database.Database;

/** Base DAO that maps ordinary JDBC result sets to maps; no SQL JSON functions required. */
public abstract class JdbcDao {
    private static final int MAX_ROWS_PER_READ = 1000;

    protected List<Map<String, Object>> rows(String sql, Object... params) throws SQLException {
        try (Connection connection = Database.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params, 0);
            try (ResultSet result = statement.executeQuery()) {
                ResultSetMetaData metadata = result.getMetaData();
                List<Map<String, Object>> data = new ArrayList<>();
                readRows(result, metadata, data, MAX_ROWS_PER_READ);
                return data;
            }
        }
    }

    protected Map<String, Object> one(String sql, Object... params) throws SQLException {
        try (Connection connection = Database.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params, 0);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return new LinkedHashMap<>();
                Map<String, Object> row = new LinkedHashMap<>();
                readColumns(result, result.getMetaData(), row, 1);
                return row;
            }
        }
    }

    private void readRows(ResultSet result, ResultSetMetaData metadata, List<Map<String, Object>> data, int remaining) throws SQLException {
        if (remaining <= 0 || !result.next()) return;
        Map<String, Object> row = new LinkedHashMap<>();
        readColumns(result, metadata, row, 1);
        data.add(row);
        readRows(result, metadata, data, remaining - 1);
    }

    private void readColumns(ResultSet result, ResultSetMetaData metadata, Map<String, Object> row, int index) throws SQLException {
        if (index > metadata.getColumnCount()) return;
        String label = metadata.getColumnLabel(index);
        row.put(label == null || label.isBlank() ? metadata.getColumnName(index) : label, result.getObject(index));
        readColumns(result, metadata, row, index + 1);
    }

    protected int update(String sql, Object... params) throws SQLException {
        try (Connection connection = Database.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params, 0);
            return statement.executeUpdate();
        }
    }

    protected int insertAndGetId(Connection connection, String sql, Object... params) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            bind(statement, params, 0);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    protected void bind(PreparedStatement statement, Object[] params, int index) throws SQLException {
        if (index < params.length) {
            statement.setObject(index + 1, params[index]);
            bind(statement, params, index + 1);
        }
    }
}
