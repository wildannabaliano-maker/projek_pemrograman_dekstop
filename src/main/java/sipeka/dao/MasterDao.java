package sipeka.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import sipeka.model.OpsiItem;

public final class MasterDao extends JdbcDao {
    public List<OpsiItem> options(String group) throws SQLException {
        List<Map<String, Object>> data = rows("SELECT id_opsi AS id,kelompok,label,nilai FROM opsi_kriteria WHERE kelompok=? AND aktif=1 ORDER BY nilai DESC LIMIT 1000", group);
        return data.stream().map(row -> new OpsiItem(number(row.get("id")), String.valueOf(row.get("kelompok")), String.valueOf(row.get("label")), number(row.get("nilai")))).toList();
    }

    public List<Map<String, Object>> criteria() throws SQLException {
        return rows("SELECT id_kriteria AS id,kode,nama,bobot FROM kriteria ORDER BY id_kriteria");
    }

    public List<Map<String, Object>> optionsAll() throws SQLException {
        return rows("SELECT o.id_opsi AS id,k.nama AS kriteria,o.kelompok,o.label,o.nilai FROM opsi_kriteria o JOIN kriteria k ON k.id_kriteria=o.id_kriteria ORDER BY o.id_opsi LIMIT 1000");
    }

    public void updateWeight(int id, int bobot) throws SQLException {
        try (Connection connection = sipeka.database.Database.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement("UPDATE kriteria SET bobot=? WHERE id_kriteria=?")) {
                statement.setInt(1, bobot);
                statement.setInt(2, id);
                statement.executeUpdate();
            }
            try (PreparedStatement statement = connection.prepareStatement("SELECT COALESCE(SUM(bobot),0) FROM kriteria WHERE aktif=1")) {
                try (java.sql.ResultSet result = statement.executeQuery()) {
                    if (!result.next() || result.getInt(1) != 100) throw new SQLException("Total bobot lima kriteria harus tepat 100.");
                }
            }
            connection.commit();
        } catch (SQLException ex) {
            throw ex;
        }
    }

    public void updateOption(int id, int nilai) throws SQLException {
        if (nilai < 0 || nilai > 100) throw new SQLException("Nilai opsi harus 0 sampai 100.");
        update("UPDATE opsi_kriteria SET nilai=? WHERE id_opsi=?", nilai, id);
    }

    private int number(Object value) {
        return value instanceof Number number ? number.intValue() : Integer.parseInt(String.valueOf(value));
    }
}
