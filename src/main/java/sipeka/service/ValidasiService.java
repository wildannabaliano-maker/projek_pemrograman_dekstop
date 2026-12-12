package sipeka.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import sipeka.model.Pengguna;
import sipeka.util.Database;
import sipeka.util.SessionManager;

public final class ValidasiService {
    private ValidasiService() { }

    private static Object value(Connection connection, String sql, String column, Object... values) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            Database.bindOn(statement, values);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getObject(column) : null;
            }
        }
    }

    private static int update(Connection connection, String sql, Object... values) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            Database.bindOn(statement, values);
            return statement.executeUpdate();
        }
    }

    public static void decide(int applicationId, String decision, String note, String correctionText) throws Exception {
        Pengguna actor = SessionManager.current();
        if (actor == null || !actor.peran().equals("pemerintah desa")) throw new SecurityException("Hanya Pemerintahan Desa yang dapat melakukan validasi.");
        if (!decision.equals("valid") && !decision.equals("ditolak") && !decision.equals("foto_ulang")) throw new IllegalArgumentException("Keputusan tidak dikenal.");
        if (!decision.equals("valid") && (note == null || note.trim().length() < 5)) throw new IllegalArgumentException("Alasan/catatan minimal 5 karakter.");
        Integer correction = null;
        if (correctionText != null && !correctionText.isBlank()) {
            correction = Integer.valueOf(correctionText.trim());
            if (correction < 0 || correction > 100) throw new IllegalArgumentException("Nilai koreksi harus 0–100.");
        }
        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Object currentStatus = value(connection, "SELECT status AS hasil FROM pengajuan WHERE id_pengajuan=? FOR UPDATE", "hasil", applicationId);
                if (!"menunggu".equals(String.valueOf(currentStatus))) throw new IllegalStateException("Pengajuan tidak berada dalam antrean menunggu.");
                if (decision.equals("valid")) {
                    int photoCount = ((Number) value(connection, "SELECT COUNT(*) AS hasil FROM foto_rumah WHERE id_pengajuan=?", "hasil", applicationId)).intValue();
                    if (photoCount < 4) throw new IllegalArgumentException("Pengajuan belum memiliki empat foto rumah wajib.");
                }
                double income = number(value(connection, "SELECT o.nilai AS hasil FROM pengajuan p JOIN opsi_kriteria o ON o.id_opsi=p.id_penghasilan WHERE p.id_pengajuan=?", "hasil", applicationId));
                double dependant = dependantScore(((Number) value(connection, "SELECT jumlah_tanggungan AS hasil FROM pengajuan WHERE id_pengajuan=?", "hasil", applicationId)).intValue());
                double house = correction == null ? houseScore(connection, applicationId) : correction;
                double job = number(value(connection, "SELECT o.nilai AS hasil FROM pengajuan p JOIN opsi_kriteria o ON o.id_opsi=p.id_pekerjaan WHERE p.id_pengajuan=?", "hasil", applicationId));
                double special = number(value(connection,
                        "SELECT LEAST(100,COALESCE(SUM(o.nilai),0)) AS hasil FROM kondisi_khusus_pengajuan k JOIN opsi_kriteria o ON o.id_opsi=k.id_opsi WHERE k.id_pengajuan=?", "hasil", applicationId));
                double score = income * weight(connection, "penghasilan") / 100.0
                        + dependant * weight(connection, "tanggungan") / 100.0
                        + house * weight(connection, "rumah") / 100.0
                        + job * weight(connection, "pekerjaan") / 100.0
                        + special * weight(connection, "khusus") / 100.0;
                update(connection, "UPDATE pengajuan SET status=?,id_validator=?,waktu_validasi=NOW(),catatan_petugas=?,nilai_konfirmasi_rumah=?,skor_total=? WHERE id_pengajuan=?",
                        decision, actor.idPengguna(), note, correction, score, applicationId);
                update(connection, "INSERT INTO riwayat_pengajuan(id_pengajuan,id_pengguna,status_lama,status_baru,aksi,catatan) VALUES(?,?, 'menunggu',?,?,?)",
                        applicationId, actor.idPengguna(), decision, "VALIDASI", note);
                AuditService.log(connection, actor.idPengguna(), actor.peran(), "VALIDASI_" + decision.toUpperCase(), "pengajuan", String.valueOf(applicationId), note);
                connection.commit();
            } catch (Exception ex) {
                connection.rollback();
                throw ex;
            }
        }
    }

    private static double houseScore(Connection connection, int id) throws SQLException {
        double floor = number(value(connection, "SELECT o.nilai AS hasil FROM pengajuan p JOIN opsi_kriteria o ON o.id_opsi=p.id_lantai WHERE p.id_pengajuan=?", "hasil", id));
        double wall = number(value(connection, "SELECT o.nilai AS hasil FROM pengajuan p JOIN opsi_kriteria o ON o.id_opsi=p.id_dinding WHERE p.id_pengajuan=?", "hasil", id));
        double roof = number(value(connection, "SELECT o.nilai AS hasil FROM pengajuan p JOIN opsi_kriteria o ON o.id_opsi=p.id_atap WHERE p.id_pengajuan=?", "hasil", id));
        double sanitation = number(value(connection, "SELECT o.nilai AS hasil FROM pengajuan p JOIN opsi_kriteria o ON o.id_opsi=p.id_sanitasi WHERE p.id_pengajuan=?", "hasil", id));
        Object confirmed = value(connection, "SELECT nilai_konfirmasi_rumah AS hasil FROM pengajuan WHERE id_pengajuan=?", "hasil", id);
        return confirmed == null ? (floor + wall + roof + sanitation) / 4.0 : number(confirmed);
    }

    private static double weight(Connection connection, String code) throws SQLException {
        return number(value(connection, "SELECT bobot AS hasil FROM kriteria WHERE kode=?", "hasil", code));
    }

    private static double number(Object value) { return value == null ? 0 : ((Number) value).doubleValue(); }
    private static double dependantScore(int count) {
        if (count == 0) return 10;
        if (count == 1) return 30;
        if (count == 2) return 50;
        if (count == 3) return 65;
        if (count == 4) return 80;
        return 95;
    }

    public static void lockValidList() throws Exception {
        Pengguna actor = SessionManager.current();
        if (actor == null || !actor.peran().equals("admin")) throw new SecurityException("Hanya Admin RT yang dapat mengunci daftar.");
        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int count = ((Number) value(connection, "SELECT COUNT(*) AS hasil FROM pengajuan WHERE status='valid'", "hasil")).intValue();
                if (count == 0) throw new IllegalStateException("Belum ada pengajuan dengan status valid.");
                update(connection,
                        "INSERT INTO riwayat_pengajuan(id_pengajuan,id_pengguna,status_lama,status_baru,aksi,catatan) " +
                        "SELECT id_pengajuan,?,'valid','terkunci','KUNCI_DAFTAR','Skor dibekukan saat penguncian' FROM pengajuan WHERE status='valid'",
                        actor.idPengguna());
                update(connection, "UPDATE pengajuan SET skor_beku=skor_total,status='terkunci',waktu_kunci=NOW() WHERE status='valid'");
                AuditService.log(connection, actor.idPengguna(), actor.peran(), "KUNCI_DAFTAR", "pengajuan", "SEMUA_VALID", "Mengunci " + count + " pengajuan valid");
                connection.commit();
            } catch (Exception ex) {
                connection.rollback();
                throw ex;
            }
        }
    }
}
