package sipeka.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public final class PhotoDao extends JdbcDao {
    public List<Map<String, Object>> listForUser(int userId) throws SQLException {
        return rows("SELECT f.id_foto AS id,f.kategori,f.nama_asli AS nama,f.path_file AS path,f.ukuran_byte AS ukuran FROM foto_rumah f JOIN pengajuan p ON p.id_pengajuan=f.id_pengajuan JOIN warga w ON w.id_warga=p.id_warga WHERE w.id_pengguna=? ORDER BY f.id_foto LIMIT 1000", userId);
    }

    public void save(int userId, String kategori, String originalName, String storedName, String path, String mime, long size) throws SQLException {
        int submissionId = new PengajuanDao().residentSubmissionId(userId);
        if (submissionId == 0) throw new SQLException("Simpan data keluarga sebagai draf terlebih dahulu.");
        update("INSERT INTO foto_rumah(id_pengajuan,kategori,nama_asli,nama_file,path_file,mime_type,ukuran_byte) VALUES(?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE nama_asli=VALUES(nama_asli),nama_file=VALUES(nama_file),path_file=VALUES(path_file),mime_type=VALUES(mime_type),ukuran_byte=VALUES(ukuran_byte)", submissionId, kategori, originalName, storedName, path, mime, size);
    }

    public void delete(int userId, int photoId) throws SQLException {
        update("DELETE f FROM foto_rumah f JOIN pengajuan p ON p.id_pengajuan=f.id_pengajuan JOIN warga w ON w.id_warga=p.id_warga WHERE f.id_foto=? AND w.id_pengguna=? AND p.status IN ('draft','foto_ulang')", photoId, userId);
    }
}
