package sipeka.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import sipeka.dao.FamilyDao;
import sipeka.model.UserSession;

public final class FamilyService {
    private final FamilyDao dao = new FamilyDao();
    public List<Map<String, Object>> list(UserSession session, String keyword) throws SQLException {
        AccessService.requireResident(session);
        return dao.listForUser(session.getId(), keyword);
    }
    public void save(UserSession session, int id, String name, String nik, String relation, int age, String note) throws SQLException {
        AccessService.requireResident(session);
        if (name == null || name.trim().length() < 2) throw new SQLException("Nama anggota keluarga wajib diisi.");
        if (relation == null || relation.isBlank()) throw new SQLException("Hubungan keluarga wajib diisi.");
        if (age < 0 || age > 120) throw new SQLException("Usia harus 0–120 tahun.");
        String cleanNik = nik == null || nik.isBlank() ? null : nik.trim();
        if (cleanNik != null && !cleanNik.matches("\\d{16}")) throw new SQLException("NIK anggota harus 16 digit angka (boleh dikosongkan untuk anak yang belum punya NIK).");
        dao.save(session.getId(), id, name.trim(), cleanNik, relation, age, note);
    }
    public void delete(UserSession session, int id) throws SQLException {
        AccessService.requireResident(session);
        dao.delete(session.getId(), id);
    }
}
