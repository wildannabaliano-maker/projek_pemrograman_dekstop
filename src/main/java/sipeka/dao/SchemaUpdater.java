package sipeka.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Migrasi ringan otomatis: menambah kolom baru jika belum ada, tanpa menghapus data lama. */
public final class SchemaUpdater {
    private SchemaUpdater() { }

    public static void run() throws SQLException {
        try (Connection c = sipeka.database.Database.getConnection()) {
            ensure(c, "warga", "status_keluarga", "VARCHAR(30) NULL");
            ensure(c, "anggota_keluarga", "nik", "CHAR(16) NULL");
        }
    }

    private static void ensure(Connection c, String table, String column, String ddl) throws SQLException {
        try (PreparedStatement q = c.prepareStatement("SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=? AND COLUMN_NAME=?")) {
            q.setString(1, table); q.setString(2, column);
            try (ResultSet r = q.executeQuery()) { if (r.next() && r.getInt(1) > 0) return; }
        }
        try (PreparedStatement a = c.prepareStatement("ALTER TABLE " + table + " ADD COLUMN " + column + " " + ddl)) { a.executeUpdate(); }
    }
}
