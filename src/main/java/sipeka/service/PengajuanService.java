package sipeka.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import sipeka.model.Pengguna;
import sipeka.util.Database;
import sipeka.util.SessionManager;

public final class PengajuanService {
    public record FormData(String alamat, String rt, String rw, String kontak, int tanggungan,
                           String penghasilan, String pekerjaan, String lantai, String dinding,
                           String atap, String sanitasi, String catatan,
                           boolean lansia, boolean disabilitas, boolean kronis, boolean yatim) { }
    private PengajuanService() { }

    private static long optionId(Connection connection, String group, String label) throws SQLException {
        Object value = value(connection, "SELECT id_opsi AS hasil FROM opsi_kriteria WHERE kelompok=? AND label=? AND aktif=1", "hasil", group, label);
        if (value == null) throw new SQLException("Pilihan penilaian tidak ditemukan: " + label);
        return ((Number) value).longValue();
    }

    private static double optionValue(Connection connection, long id) throws SQLException {
        Object value = value(connection, "SELECT nilai AS hasil FROM opsi_kriteria WHERE id_opsi=?", "hasil", id);
        return value == null ? 0 : ((Number) value).doubleValue();
    }

    private static double weight(Connection connection, String code) throws SQLException {
        Object value = value(connection, "SELECT bobot AS hasil FROM kriteria WHERE kode=?", "hasil", code);
        return value == null ? 0 : ((Number) value).doubleValue();
    }

    private static Object value(Connection connection, String sql, String column, Object... params) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            Database.bindOn(statement, params);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getObject(column) : null;
            }
        }
    }

    private static int update(Connection connection, String sql, Object... params) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            Database.bindOn(statement, params);
            return statement.executeUpdate();
        }
    }

    private static void addCondition(Connection connection, long pengajuanId, String label) throws SQLException {
        long id = optionId(connection, "kondisi_khusus", label);
        update(connection, "INSERT INTO kondisi_khusus_pengajuan(id_pengajuan,id_opsi) VALUES(?,?)", pengajuanId, id);
    }

    public static void save(FormData form, boolean send) throws Exception {
        Pengguna user = SessionManager.current();
        if (user == null || user.idWarga() == null) throw new IllegalStateException("Akun warga belum terhubung dengan data warga.");
        if (form.alamat() == null || form.alamat().isBlank()) throw new IllegalArgumentException("Alamat wajib diisi.");
        if (form.rt() == null || form.rt().isBlank() || form.rw() == null || form.rw().isBlank()) throw new IllegalArgumentException("RT dan RW wajib diisi.");
        if (form.kontak() == null || form.kontak().isBlank()) throw new IllegalArgumentException("Nomor kontak wajib diisi.");
        if (form.tanggungan() < 0 || form.tanggungan() > 20) throw new IllegalArgumentException("Jumlah tanggungan harus 0–20.");

        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                long income = optionId(connection, "penghasilan", form.penghasilan());
                long job = optionId(connection, "pekerjaan", form.pekerjaan());
                long floor = optionId(connection, "lantai", form.lantai());
                long wall = optionId(connection, "dinding", form.dinding());
                long roof = optionId(connection, "atap", form.atap());
                long sanitation = optionId(connection, "sanitasi", form.sanitasi());

                double incomeScore = optionValue(connection, income);
                double dependantScore = dependantScore(form.tanggungan());
                double houseScore = (optionValue(connection, floor) + optionValue(connection, wall) + optionValue(connection, roof) + optionValue(connection, sanitation)) / 4.0;
                double jobScore = optionValue(connection, job);
                double specialScore = (form.lansia() ? 40 : 0) + (form.disabilitas() ? 40 : 0) + (form.kronis() ? 30 : 0) + (form.yatim() ? 30 : 0);
                specialScore = Math.min(100, specialScore);
                double score = incomeScore * weight(connection, "penghasilan") / 100.0
                        + dependantScore * weight(connection, "tanggungan") / 100.0
                        + houseScore * weight(connection, "rumah") / 100.0
                        + jobScore * weight(connection, "pekerjaan") / 100.0
                        + specialScore * weight(connection, "khusus") / 100.0;

                Object existing = value(connection, "SELECT id_pengajuan AS hasil FROM pengajuan WHERE id_warga=?", "hasil", user.idWarga());
                long id;
                String oldStatus = null;
                if (existing != null) {
                    id = ((Number) existing).longValue();
                    Object status = value(connection, "SELECT status AS hasil FROM pengajuan WHERE id_pengajuan=?", "hasil", id);
                    oldStatus = String.valueOf(status);
                    if (oldStatus.equals("valid") || oldStatus.equals("terkunci")) throw new IllegalStateException("Pengajuan yang sudah valid/terkunci tidak dapat diedit.");
                    update(connection, "UPDATE pengajuan SET alamat=?,rt=?,rw=?,kontak=?,jumlah_tanggungan=?,id_penghasilan=?,id_pekerjaan=?,id_lantai=?,id_dinding=?,id_atap=?,id_sanitasi=?,catatan_warga=?,skor_total=? WHERE id_pengajuan=?",
                            form.alamat().trim(), form.rt().trim(), form.rw().trim(), form.kontak().trim(), form.tanggungan(), income, job, floor, wall, roof, sanitation, form.catatan(), score, id);
                } else {
                    try (PreparedStatement insert = connection.prepareStatement(
                            "INSERT INTO pengajuan(id_warga,alamat,rt,rw,kontak,jumlah_tanggungan,id_penghasilan,id_pekerjaan,id_lantai,id_dinding,id_atap,id_sanitasi,catatan_warga,skor_total,status) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,'draft')",
                            PreparedStatement.RETURN_GENERATED_KEYS)) {
                        insert.setInt(1, user.idWarga());
                        insert.setString(2, form.alamat().trim());
                        insert.setString(3, form.rt().trim());
                        insert.setString(4, form.rw().trim());
                        insert.setString(5, form.kontak().trim());
                        insert.setInt(6, form.tanggungan());
                        insert.setLong(7, income);
                        insert.setLong(8, job);
                        insert.setLong(9, floor);
                        insert.setLong(10, wall);
                        insert.setLong(11, roof);
                        insert.setLong(12, sanitation);
                        insert.setString(13, form.catatan());
                        insert.setDouble(14, score);
                        insert.executeUpdate();
                        try (ResultSet keys = insert.getGeneratedKeys()) {
                            if (!keys.next()) throw new SQLException("Pengajuan tidak berhasil dibuat.");
                            id = keys.getLong(1);
                        }
                    }
                }

                update(connection, "DELETE FROM kondisi_khusus_pengajuan WHERE id_pengajuan=?", id);
                if (form.lansia()) addCondition(connection, id, "Ada anggota lansia (60+)");
                if (form.disabilitas()) addCondition(connection, id, "Ada anggota penyandang disabilitas");
                if (form.kronis()) addCondition(connection, id, "Ada anggota sakit kronis");
                if (form.yatim()) addCondition(connection, id, "Ada anak yatim / piatu");

                String nextStatus = send ? "menunggu" : (oldStatus == null ? "draft" : oldStatus);
                if (send) {
                    int photos = ((Number) value(connection, "SELECT COUNT(*) AS hasil FROM foto_rumah WHERE id_pengajuan=?", "hasil", id)).intValue();
                    if (photos < 4) throw new IllegalArgumentException("Lengkapi empat foto rumah: depan, ruang utama, dapur, dan atap sebelum mengirim.");
                    update(connection, "UPDATE pengajuan SET status='menunggu',waktu_kirim=NOW(),catatan_petugas=NULL WHERE id_pengajuan=?", id);
                }
                if (oldStatus == null || send) {
                    update(connection, "INSERT INTO riwayat_pengajuan(id_pengajuan,id_pengguna,status_lama,status_baru,aksi,catatan) VALUES(?,?,?,?,?,?)",
                            id, user.idPengguna(), oldStatus, nextStatus, send ? "KIRIM_PENGAJUAN" : "SIMPAN_DRAF", send ? "Pengajuan dikirim untuk validasi" : "Draf awal dibuat");
                }
                AuditService.log(connection, user.idPengguna(), user.peran(), send ? "KIRIM_PENGAJUAN" : "SIMPAN_DRAF", "pengajuan", String.valueOf(id), "Skor tersimpan: " + String.format(java.util.Locale.US, "%.2f", score));
                connection.commit();
            } catch (Exception ex) {
                connection.rollback();
                throw ex;
            }
        }
    }

    private static double dependantScore(int count) {
        if (count == 0) return 10;
        if (count == 1) return 30;
        if (count == 2) return 50;
        if (count == 3) return 65;
        if (count == 4) return 80;
        return 95;
    }

    public static int currentPengajuanId() throws SQLException {
        Pengguna user = SessionManager.current();
        if (user == null || user.idWarga() == null) return 0;
        return Database.intValue("SELECT id_pengajuan AS hasil FROM pengajuan WHERE id_warga=?", "hasil", user.idWarga());
    }
}
