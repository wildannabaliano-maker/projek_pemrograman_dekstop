package sipeka.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public final class PengajuanDao extends JdbcDao {
    public List<Map<String, Object>> all(String keyword, String status) throws SQLException {
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String filterStatus = status == null || status.isBlank() || "Semua".equals(status) ? "%" : status;
        return rows("SELECT p.id_pengajuan AS id,u.nama_lengkap AS nama,w.nik,p.alamat,p.rt,p.rw,p.status,p.skor_total AS skor,p.skor_beku,DATE_FORMAT(p.waktu_dibuat,'%d-%m-%Y') AS dibuat FROM pengajuan p JOIN warga w ON w.id_warga=p.id_warga JOIN pengguna u ON u.id_pengguna=w.id_pengguna WHERE (u.nama_lengkap LIKE ? OR w.nik LIKE ? OR p.alamat LIKE ?) AND p.status LIKE ? ORDER BY p.skor_total DESC,p.waktu_dibuat DESC LIMIT 1000", like, like, like, filterStatus);
    }

    /** Daftar yang sudah lolos validasi desa atau sudah dibekukan Admin. */
    public List<Map<String, Object>> finalList(String keyword) throws SQLException {
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        return rows("SELECT p.id_pengajuan AS id,u.nama_lengkap AS nama,w.nik,p.alamat,p.rt,p.rw,"
                + "p.status,p.skor_total AS skor,p.skor_beku,"
                + "DATE_FORMAT(COALESCE(p.waktu_kunci,p.waktu_validasi,p.waktu_kirim,p.waktu_dibuat),'%d-%m-%Y %H:%i') AS tanggal "
                + "FROM pengajuan p JOIN warga w ON w.id_warga=p.id_warga "
                + "JOIN pengguna u ON u.id_pengguna=w.id_pengguna "
                + "WHERE p.status IN ('valid','terkunci') AND "
                + "(u.nama_lengkap LIKE ? OR w.nik LIKE ? OR p.alamat LIKE ?) "
                + "ORDER BY p.status ASC,COALESCE(p.skor_beku,p.skor_total) DESC,p.waktu_validasi DESC LIMIT 1000",
                like, like, like);
    }

    public List<Map<String, Object>> queue(String keyword) throws SQLException {
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        return rows("SELECT p.id_pengajuan AS id,u.nama_lengkap AS nama,w.nik,p.alamat,p.rt,p.rw,p.status,p.skor_total AS skor,(SELECT COUNT(*) FROM foto_rumah f WHERE f.id_pengajuan=p.id_pengajuan) AS foto FROM pengajuan p JOIN warga w ON w.id_warga=p.id_warga JOIN pengguna u ON u.id_pengguna=w.id_pengguna WHERE p.status IN ('menunggu','foto_ulang') AND (u.nama_lengkap LIKE ? OR w.nik LIKE ?) ORDER BY p.waktu_kirim ASC LIMIT 1000", like, like);
    }

    public Map<String, Object> detail(int id) throws SQLException {
        return one("SELECT p.id_pengajuan AS id,u.nama_lengkap AS nama,w.nik,p.alamat,p.rt,p.rw,p.kontak,p.status,p.skor_total AS skor,p.catatan_petugas AS catatan FROM pengajuan p JOIN warga w ON w.id_warga=p.id_warga JOIN pengguna u ON u.id_pengguna=w.id_pengguna WHERE p.id_pengajuan=?", id);
    }

    /** Seluruh isian warga untuk satu pengajuan (dipakai petugas desa/admin untuk melihat input warga). */
    public Map<String, Object> fullDetail(int id) throws SQLException {
        return one("SELECT p.id_pengajuan AS id,u.nama_lengkap AS nama,w.nik,w.no_kk,p.alamat,p.rt,p.rw,p.kontak,"
                + "p.jumlah_tanggungan AS tanggungan,o1.label AS penghasilan,o2.label AS pekerjaan,o3.label AS lantai,"
                + "o4.label AS dinding,o5.label AS atap,o6.label AS sanitasi,p.catatan_warga,p.catatan_petugas,"
                + "p.status,p.skor_total AS skor,p.skor_beku,"
                + "DATE_FORMAT(p.waktu_kirim,'%d-%m-%Y %H:%i') AS kirim "
                + "FROM pengajuan p JOIN warga w ON w.id_warga=p.id_warga JOIN pengguna u ON u.id_pengguna=w.id_pengguna "
                + "JOIN opsi_kriteria o1 ON o1.id_opsi=p.id_penghasilan JOIN opsi_kriteria o2 ON o2.id_opsi=p.id_pekerjaan "
                + "JOIN opsi_kriteria o3 ON o3.id_opsi=p.id_lantai JOIN opsi_kriteria o4 ON o4.id_opsi=p.id_dinding "
                + "JOIN opsi_kriteria o5 ON o5.id_opsi=p.id_atap JOIN opsi_kriteria o6 ON o6.id_opsi=p.id_sanitasi "
                + "WHERE p.id_pengajuan=?", id);
    }

    public List<Map<String, Object>> specialConditions(int id) throws SQLException {
        return rows("SELECT o.label FROM kondisi_khusus_pengajuan k JOIN opsi_kriteria o ON o.id_opsi=k.id_opsi WHERE k.id_pengajuan=?", id);
    }

    public List<Map<String, Object>> familyMembers(int id) throws SQLException {
        return rows("SELECT nama,hubungan,usia,keterangan FROM anggota_keluarga WHERE id_pengajuan=? ORDER BY id_anggota", id);
    }

    public List<Map<String, Object>> housePhotos(int id) throws SQLException {
        return rows("SELECT kategori,nama_asli AS nama,path_file AS path FROM foto_rumah WHERE id_pengajuan=? ORDER BY FIELD(kategori,'depan','ruang_utama','dapur','atap')", id);
    }

    public String residentKk(int userId) throws SQLException {
        Map<String, Object> r = one("SELECT no_kk FROM warga WHERE id_pengguna=?", userId);
        return r == null || r.get("no_kk") == null ? "" : String.valueOf(r.get("no_kk"));
    }

    public void saveKk(int userId, String kk) throws SQLException {
        update("UPDATE warga SET no_kk=? WHERE id_pengguna=?", kk, userId);
    }

    public String residentFamilyStatus(int userId) throws SQLException {
        Map<String, Object> r = one("SELECT status_keluarga FROM warga WHERE id_pengguna=?", userId);
        return r == null || r.get("status_keluarga") == null ? "" : String.valueOf(r.get("status_keluarga"));
    }

    public void saveFamilyStatus(int userId, String status) throws SQLException {
        update("UPDATE warga SET status_keluarga=? WHERE id_pengguna=?", status, userId);
    }

    private static final String PEOPLE_SQL =
            "SELECT COALESCE(w.no_kk,'(belum diisi)') AS kk,w.nik AS nik,u.nama_lengkap AS nama,COALESCE(w.status_keluarga,'-') AS hubungan,"
            + "'Pemohon (akun)' AS sumber,0 AS urut,p.id_pengajuan AS id,COALESCE(p.status,'belum mengajukan') AS status,p.skor_total AS skor "
            + "FROM warga w JOIN pengguna u ON u.id_pengguna=w.id_pengguna LEFT JOIN pengajuan p ON p.id_warga=w.id_warga "
            + "UNION ALL "
            + "SELECT COALESCE(w.no_kk,'(belum diisi)'),a.nik,a.nama,a.hubungan,'Anggota',1,p.id_pengajuan,p.status,p.skor_total "
            + "FROM anggota_keluarga a JOIN pengajuan p ON p.id_pengajuan=a.id_pengajuan JOIN warga w ON w.id_warga=p.id_warga";

    /** Semua orang (pemohon + anggota) dikelompokkan per nomor KK, lengkap dengan status dalam keluarga. */
    public List<Map<String, Object>> kkGroups(String keyword) throws SQLException {
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        List<Map<String, Object>> list = rows("SELECT * FROM (" + PEOPLE_SQL + ") t WHERE kk LIKE ? OR nik LIKE ? OR nama LIKE ? "
                + "ORDER BY kk='(belum diisi)',kk,urut,nama LIMIT 2000", like, like, like);
        Map<String, Integer> count = new java.util.HashMap<>();
        list.forEach(r -> count.merge(String.valueOf(r.get("kk")), 1, Integer::sum));
        list.forEach(r -> r.put("jumlah", count.get(String.valueOf(r.get("kk")))));
        return list;
    }

    /** Semua orang yang tercatat pada nomor KK yang sama. */
    public List<Map<String, Object>> sameKk(String kk) throws SQLException {
        if (kk == null || kk.isBlank()) return List.of();
        return rows("SELECT * FROM (" + PEOPLE_SQL + ") t WHERE kk=? ORDER BY urut,nama", kk);
    }

    public int residentSubmissionId(int userId) throws SQLException {
        Map<String, Object> result = one("SELECT COALESCE((SELECT p.id_pengajuan FROM pengajuan p JOIN warga w ON w.id_warga=p.id_warga WHERE w.id_pengguna=? LIMIT 1),0) AS id", userId);
        return number(result.get("id"));
    }

    public void saveSubmission(int userId, String alamat, String rt, String rw, String kontak, int tanggungan,
                               int income, int work, int floor, int wall, int roof, int sanitation,
                               int specialScore, List<Integer> specialOptions, double score, boolean submit) throws SQLException {
        try (Connection connection = sipeka.database.Database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int wargaId = scalarInt(connection, "SELECT id_warga FROM warga WHERE id_pengguna=?", userId);
                if (submit) {
                    int photoCount = scalarIntOrZero(connection, "SELECT COUNT(*) FROM foto_rumah f JOIN pengajuan p ON p.id_pengajuan=f.id_pengajuan WHERE p.id_warga=?", wargaId);
                    if (photoCount < 4) throw new SQLException("Lengkapi empat foto rumah sebelum mengirim pengajuan.");
                }
                int submissionId = scalarIntOrZero(connection, "SELECT id_pengajuan FROM pengajuan WHERE id_warga=?", wargaId);
                if (submissionId == 0) {
                    submissionId = insertAndGetId(connection,
                            "INSERT INTO pengajuan(id_warga,alamat,rt,rw,kontak,jumlah_tanggungan,id_penghasilan,id_pekerjaan,id_lantai,id_dinding,id_atap,id_sanitasi,skor_total,status,waktu_kirim) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                            wargaId, alamat, rt, rw, kontak, tanggungan, income, work, floor, wall, roof, sanitation, score, submit ? "menunggu" : "draft", submit ? java.sql.Timestamp.valueOf(java.time.LocalDateTime.now()) : null);
                } else {
                    try (PreparedStatement statement = connection.prepareStatement("UPDATE pengajuan SET alamat=?,rt=?,rw=?,kontak=?,jumlah_tanggungan=?,id_penghasilan=?,id_pekerjaan=?,id_lantai=?,id_dinding=?,id_atap=?,id_sanitasi=?,skor_total=?,status=?,waktu_kirim=IF(?=1,NOW(),waktu_kirim) WHERE id_pengajuan=? AND status IN ('draft','foto_ulang')")) {
                        statement.setString(1, alamat); statement.setString(2, rt); statement.setString(3, rw); statement.setString(4, kontak);
                        statement.setInt(5, tanggungan); statement.setInt(6, income); statement.setInt(7, work); statement.setInt(8, floor);
                        statement.setInt(9, wall); statement.setInt(10, roof); statement.setInt(11, sanitation); statement.setDouble(12, score);
                        statement.setString(13, submit ? "menunggu" : "draft"); statement.setInt(14, submit ? 1 : 0); statement.setInt(15, submissionId);
                        if (statement.executeUpdate() == 0) throw new SQLException("Pengajuan sudah diproses dan tidak dapat diubah dari menu Warga.");
                    }
                }
                try (PreparedStatement statement = connection.prepareStatement("DELETE FROM kondisi_khusus_pengajuan WHERE id_pengajuan=?")) {
                    statement.setInt(1, submissionId); statement.executeUpdate();
                }
                insertSpecial(connection, submissionId, specialOptions, 0);
                insertHistory(connection, submissionId, userId, submit ? "menunggu" : "draft", submit ? "kirim_pengajuan" : "simpan_draf");
                insertLog(connection, userId, submit ? "KIRIM_PENGAJUAN" : "SIMPAN_DRAF", "pengajuan", String.valueOf(submissionId));
                connection.commit();
            } catch (Exception ex) {
                connection.rollback();
                if (ex instanceof SQLException sqlException) throw sqlException;
                throw new SQLException(ex.getMessage(), ex);
            }
        }
    }

    private void insertSpecial(Connection connection, int submissionId, List<Integer> ids, int index) throws SQLException {
        if (index < ids.size()) {
            try (PreparedStatement statement = connection.prepareStatement("INSERT INTO kondisi_khusus_pengajuan(id_pengajuan,id_opsi) VALUES(?,?)")) {
                statement.setInt(1, submissionId);
                statement.setInt(2, ids.get(index));
                statement.executeUpdate();
            }
            insertSpecial(connection, submissionId, ids, index + 1);
        }
    }

    private int scalarInt(Connection connection, String sql, int parameter) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, parameter);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) throw new SQLException("Data Warga tidak ditemukan.");
                return result.getInt(1);
            }
        }
    }

    private int scalarIntOrZero(Connection connection, String sql, int parameter) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, parameter);
            try (ResultSet result = statement.executeQuery()) { return result.next() ? result.getInt(1) : 0; }
        }
    }

    private void insertHistory(Connection connection, int id, int user, String status, String action) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("INSERT INTO riwayat_pengajuan(id_pengajuan,id_pengguna,status_baru,aksi) VALUES(?,?,?,?)")) {
            statement.setInt(1,id); statement.setInt(2,user); statement.setString(3,status); statement.setString(4,action); statement.executeUpdate();
        }
    }

    private void insertLog(Connection connection, int user, String action, String target, String id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("INSERT INTO log_aktivitas(id_pengguna,peran,aksi,target,id_target,alamat_ip) VALUES(?,(SELECT peran FROM pengguna WHERE id_pengguna=?),?,?,?,'127.0.0.1')")) {
            statement.setInt(1,user); statement.setInt(2,user); statement.setString(3,action); statement.setString(4,target); statement.setString(5,id); statement.executeUpdate();
        }
    }

    public void validate(int submissionId, int validatorId, String decision, String note) throws SQLException {
        if (("ditolak".equals(decision) || "foto_ulang".equals(decision)) && (note == null || note.trim().length() < 5)) throw new SQLException("Alasan penolakan/catatan foto ulang minimal 5 karakter.");
        try (Connection connection = sipeka.database.Database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                if ("valid".equals(decision)) {
                    int photoCount = scalarInt(connection, "SELECT COUNT(*) FROM foto_rumah WHERE id_pengajuan=?", submissionId);
                    if (photoCount < 4) throw new SQLException("Pengajuan belum dapat dinyatakan valid. Empat foto rumah wajib tersedia.");
                }
                String oldStatus = scalarText(connection, "SELECT status FROM pengajuan WHERE id_pengajuan=?", submissionId);
                try (PreparedStatement statement = connection.prepareStatement("UPDATE pengajuan SET status=?,catatan_petugas=?,id_validator=?,waktu_validasi=NOW() WHERE id_pengajuan=? AND status IN ('menunggu','foto_ulang')")) {
                    statement.setString(1, decision); statement.setString(2, note); statement.setInt(3, validatorId); statement.setInt(4, submissionId);
                    if (statement.executeUpdate() == 0) throw new SQLException("Status pengajuan tidak dapat diperbarui.");
                }
                insertHistory(connection, submissionId, validatorId, decision, "validasi_" + decision);
                insertLog(connection, validatorId, "VALIDASI_" + decision.toUpperCase(), "pengajuan", String.valueOf(submissionId));
                connection.commit();
            } catch (Exception ex) {
                connection.rollback();
                if (ex instanceof SQLException sqlException) throw sqlException;
                throw new SQLException(ex.getMessage(), ex);
            }
        }
    }

    public void lockValidList(int adminId) throws SQLException {
        try (Connection connection = sipeka.database.Database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int historyCount;
                try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO riwayat_pengajuan(id_pengajuan,id_pengguna,status_lama,status_baru,aksi) "
                        + "SELECT id_pengajuan,?,'valid','terkunci','kunci_daftar' FROM pengajuan WHERE status='valid'")) {
                    statement.setInt(1, adminId);
                    historyCount = statement.executeUpdate();
                }
                if (historyCount == 0) {
                    throw new SQLException("Tidak ada pengajuan berstatus valid yang dapat dikunci.");
                }
                int changed;
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE pengajuan SET skor_beku=skor_total,status='terkunci',waktu_kunci=NOW() WHERE status='valid'")) {
                    changed = statement.executeUpdate();
                }
                if (changed != historyCount) {
                    throw new SQLException("Jumlah pengajuan yang dikunci tidak sesuai. Perubahan dibatalkan.");
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO log_aktivitas(id_pengguna,peran,aksi,target,rincian,alamat_ip) "
                        + "VALUES(?,'admin','KUNCI_DAFTAR','pengajuan',?,'127.0.0.1')")) {
                    statement.setInt(1, adminId);
                    statement.setString(2, changed + " pengajuan valid dikunci");
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (Exception ex) {
                connection.rollback();
                if (ex instanceof SQLException sqlException) throw sqlException;
                throw new SQLException(ex.getMessage(), ex);
            }
        }
    }

    private String scalarText(Connection connection, String sql, int parameter) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, parameter);
            try (ResultSet result = statement.executeQuery()) { return result.next() ? result.getString(1) : ""; }
        }
    }

    private int number(Object value) {
        return value instanceof Number number ? number.intValue() : Integer.parseInt(String.valueOf(value == null ? "0" : value));
    }
}
