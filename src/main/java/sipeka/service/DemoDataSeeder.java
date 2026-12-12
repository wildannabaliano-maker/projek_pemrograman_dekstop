package sipeka.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import sipeka.config.AppConfig;
import sipeka.database.Database;
import sipeka.util.PasswordUtil;

/** Creates one clearly-labelled test resident when app.seed-demo-resident=true. */
public final class DemoDataSeeder {
    private static final String USERNAME = "warga.demo";
    private static final String NIK = "0000000000000001";

    public void seedIfEnabled() throws SQLException {
        if (!AppConfig.getBoolean("app.seed-demo-resident", false)) return;
        try (Connection connection = Database.getConnection()) {
            if (exists(connection, "SELECT COUNT(*) FROM pengguna WHERE username=?", USERNAME)
                    || exists(connection, "SELECT COUNT(*) FROM warga WHERE nik=?", NIK)) return;
            connection.setAutoCommit(false);
            try {
                int userId = insertUser(connection);
                int wargaId = insertWarga(connection, userId);
                int submissionId = insertDraftIfMasterOptionsExist(connection, wargaId);
                if (submissionId > 0) insertFamilyMember(connection, submissionId);
                connection.commit();
            } catch (Exception ex) {
                connection.rollback();
                if (ex instanceof SQLException sql) throw sql;
                throw new SQLException("Gagal menambahkan data uji warga: " + ex.getMessage(), ex);
            }
        }
    }

    private boolean exists(Connection connection, String sql, String value) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, value);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() && result.getInt(1) > 0;
            }
        }
    }

    private int insertUser(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO pengguna(nama_lengkap,username,password_hash,peran,aktif) VALUES(?,?,?,'warga',1)",
                PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, "Budi Santoso (DATA DUMMY)");
            statement.setString(2, USERNAME);
            statement.setString(3, PasswordUtil.hash("WargaDemo123!"));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("ID akun dummy tidak berhasil dibuat.");
                return keys.getInt(1);
            }
        }
    }

    private int insertWarga(Connection connection, int userId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO warga(id_pengguna,nik) VALUES(?,?)", PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, userId);
            statement.setString(2, NIK);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("ID warga dummy tidak berhasil dibuat.");
                return keys.getInt(1);
            }
        }
    }

    private int optionId(Connection connection, String group) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT id_opsi FROM opsi_kriteria WHERE kelompok=? AND aktif=1 ORDER BY id_opsi LIMIT 1")) {
            statement.setString(1, group);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt(1) : 0;
            }
        }
    }

    private int insertDraftIfMasterOptionsExist(Connection connection, int wargaId) throws SQLException {
        int income = optionId(connection, "penghasilan");
        int job = optionId(connection, "pekerjaan");
        int floor = optionId(connection, "lantai");
        int wall = optionId(connection, "dinding");
        int roof = optionId(connection, "atap");
        int sanitation = optionId(connection, "sanitasi");
        if (income == 0 || job == 0 || floor == 0 || wall == 0 || roof == 0 || sanitation == 0) return 0;
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO pengajuan(id_warga,alamat,rt,rw,kontak,jumlah_tanggungan,id_penghasilan,id_pekerjaan,id_lantai,id_dinding,id_atap,id_sanitasi,skor_total,catatan_warga,status) "
                + "VALUES(?,?,?,?,?,?,?,?,?,?,?,?,0,?,'draft')", PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, wargaId);
            statement.setString(2, "Jl. Contoh RT 01 RW 01 (DATA DUMMY)");
            statement.setString(3, "001");
            statement.setString(4, "001");
            statement.setString(5, "080000000001");
            statement.setInt(6, 1);
            statement.setInt(7, income);
            statement.setInt(8, job);
            statement.setInt(9, floor);
            statement.setInt(10, wall);
            statement.setInt(11, roof);
            statement.setInt(12, sanitation);
            statement.setString(13, "Data dummy untuk uji aplikasi; belum dikirim untuk validasi.");
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    private void insertFamilyMember(Connection connection, int submissionId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO anggota_keluarga(id_pengajuan,nama,hubungan,usia,keterangan) VALUES(?,?,?,?,?)")) {
            statement.setInt(1, submissionId);
            statement.setString(2, "Siti Rahmawati (DATA DUMMY)");
            statement.setString(3, "Istri");
            statement.setInt(4, 35);
            statement.setString(5, "Anggota keluarga contoh untuk pengujian.");
            statement.executeUpdate();
        }
    }
}
