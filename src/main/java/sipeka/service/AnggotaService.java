package sipeka.service;

import java.sql.SQLException;
import sipeka.model.Pengguna;
import sipeka.util.Database;
import sipeka.util.SessionManager;

public final class AnggotaService {
    private AnggotaService() { }

    private static int ownedDraftPengajuan() throws SQLException {
        Pengguna user = SessionManager.current();
        if (user == null || user.idWarga() == null) throw new IllegalStateException("Akun warga tidak ditemukan.");
        int id = Database.intValue("SELECT id_pengajuan AS hasil FROM pengajuan WHERE id_warga=?", "hasil", user.idWarga());
        if (id == 0) throw new IllegalStateException("Simpan data keluarga terlebih dahulu.");
        String status = String.valueOf(Database.value("SELECT status AS hasil FROM pengajuan WHERE id_pengajuan=?", "hasil", id));
        if (status.equals("valid") || status.equals("terkunci")) throw new IllegalStateException("Data pengajuan sudah terkunci dan tidak dapat diubah.");
        return id;
    }

    public static void add(String nama, String hubungan, int usia, String keterangan) throws SQLException {
        if (nama == null || nama.trim().length() < 2) throw new IllegalArgumentException("Nama anggota minimal 2 karakter.");
        if (usia < 0 || usia > 120) throw new IllegalArgumentException("Usia harus 0–120 tahun.");
        int count = Database.intValue("SELECT COUNT(*) AS total FROM anggota_keluarga WHERE id_pengajuan=?", "total", ownedDraftPengajuan());
        if (count >= 20) throw new IllegalArgumentException("Jumlah anggota keluarga telah mencapai batas 20 orang.");
        int id = ownedDraftPengajuan();
        Database.update("INSERT INTO anggota_keluarga(id_pengajuan,nama,hubungan,usia,keterangan) VALUES(?,?,?,?,?)",
                id, nama.trim(), hubungan, usia, keterangan);
        AuditService.log("TAMBAH_ANGGOTA", "anggota_keluarga", String.valueOf(id), "Menambahkan anggota keluarga");
    }

    public static void update(int memberId, String nama, String hubungan, int usia, String keterangan) throws SQLException {
        if (nama == null || nama.trim().length() < 2) throw new IllegalArgumentException("Nama anggota minimal 2 karakter.");
        if (usia < 0 || usia > 120) throw new IllegalArgumentException("Usia harus 0–120 tahun.");
        int applicationId = ownedDraftPengajuan();
        Database.update("UPDATE anggota_keluarga SET nama=?,hubungan=?,usia=?,keterangan=? WHERE id_anggota=? AND id_pengajuan=?",
                nama.trim(), hubungan, usia, keterangan, memberId, applicationId);
        AuditService.log("UBAH_ANGGOTA", "anggota_keluarga", String.valueOf(memberId), "Mengubah data anggota keluarga");
    }

    public static void delete(int memberId) throws SQLException {
        int applicationId = ownedDraftPengajuan();
        Database.update("DELETE FROM anggota_keluarga WHERE id_anggota=? AND id_pengajuan=?", memberId, applicationId);
        AuditService.log("HAPUS_ANGGOTA", "anggota_keluarga", String.valueOf(memberId), "Menghapus anggota keluarga");
    }
}
