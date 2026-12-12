package sipeka.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public final class FamilyDao extends JdbcDao {
    public List<Map<String, Object>> listForUser(int userId, String keyword) throws SQLException {
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        return rows("SELECT a.id_anggota AS id,a.nama,a.nik,a.hubungan,a.usia,a.keterangan FROM anggota_keluarga a JOIN pengajuan p ON p.id_pengajuan=a.id_pengajuan JOIN warga w ON w.id_warga=p.id_warga WHERE w.id_pengguna=? AND (a.nama LIKE ? OR a.hubungan LIKE ?) ORDER BY a.id_anggota LIMIT 1000", userId, like, like);
    }

    public void save(int userId, int memberId, String nama, String nik, String hubungan, int usia, String keterangan) throws SQLException {
        int submissionId = new PengajuanDao().residentSubmissionId(userId);
        if (submissionId == 0) throw new SQLException("Simpan data keluarga terlebih dahulu.");
        if (memberId == 0 && numberOfMembers(userId) >= 20) throw new SQLException("Jumlah anggota keluarga maksimal 20 orang.");
        if (memberId == 0) update("INSERT INTO anggota_keluarga(id_pengajuan,nama,nik,hubungan,usia,keterangan) VALUES(?,?,?,?,?,?)", submissionId, nama, nik, hubungan, usia, keterangan);
        else update("UPDATE anggota_keluarga a JOIN pengajuan p ON p.id_pengajuan=a.id_pengajuan JOIN warga w ON w.id_warga=p.id_warga SET a.nama=?,a.nik=?,a.hubungan=?,a.usia=?,a.keterangan=? WHERE a.id_anggota=? AND w.id_pengguna=?", nama, nik, hubungan, usia, keterangan, memberId, userId);
    }

    public void delete(int userId, int memberId) throws SQLException {
        update("DELETE a FROM anggota_keluarga a JOIN pengajuan p ON p.id_pengajuan=a.id_pengajuan JOIN warga w ON w.id_warga=p.id_warga WHERE a.id_anggota=? AND w.id_pengguna=? AND p.status IN ('draft','foto_ulang')", memberId, userId);
    }

    public int numberOfMembers(int userId) throws SQLException {
        Map<String, Object> result = one("SELECT COUNT(*) AS total FROM anggota_keluarga a JOIN pengajuan p ON p.id_pengajuan=a.id_pengajuan JOIN warga w ON w.id_warga=p.id_warga WHERE w.id_pengguna=?", userId);
        return result.get("total") instanceof Number value ? value.intValue() : 0;
    }
}
