package sipeka.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import sipeka.dao.DashboardDao;
import sipeka.dao.MasterDao;
import sipeka.dao.PengajuanDao;
import sipeka.model.OpsiItem;
import sipeka.model.UserSession;

public final class SubmissionService {
    private final PengajuanDao dao = new PengajuanDao();
    private final MasterDao masterDao = new MasterDao();

    public void saveResident(UserSession session, String address, String rt, String rw, String phone, int dependents,
                             OpsiItem income, OpsiItem job, OpsiItem floor, OpsiItem wall, OpsiItem roof,
                             OpsiItem sanitation, List<OpsiItem> special, boolean submit) throws SQLException {
        AccessService.requireResident(session);
        if (address == null || address.trim().isEmpty() || rt == null || rt.isBlank() || rw == null || rw.isBlank() || phone == null || phone.isBlank()) throw new SQLException("Alamat, RT, RW, dan kontak wajib diisi.");
        if (dependents < 0 || dependents > 20) throw new SQLException("Jumlah tanggungan harus 0–20.");
        if (income == null || job == null || floor == null || wall == null || roof == null || sanitation == null) throw new SQLException("Semua pilihan penilaian wajib dipilih.");
        int specialScore = Math.min(100, special.stream().mapToInt(OpsiItem::getNilai).sum());
        double score = new ScoringService().calculate(income, dependents, job, floor, wall, roof, sanitation, special);
        List<Integer> specialIds = special.stream().map(OpsiItem::getId).toList();
        dao.saveSubmission(session.getId(), address.trim(), rt.trim(), rw.trim(), phone.trim(), dependents,
                income.getId(), job.getId(), floor.getId(), wall.getId(), roof.getId(), sanitation.getId(), specialScore, specialIds, score, submit);
    }

    public void saveFamilyStatus(UserSession session, String status) throws SQLException {
        AccessService.requireResident(session);
        if (status == null || status.isBlank()) throw new SQLException("Pilih status Anda dalam keluarga.");
        dao.saveFamilyStatus(session.getId(), status);
    }

    public void saveKk(UserSession session, String kk) throws SQLException {
        AccessService.requireResident(session);
        if (kk == null || !kk.trim().matches("\\d{16}")) throw new SQLException("Nomor KK harus 16 digit angka.");
        dao.saveKk(session.getId(), kk.trim());
    }

    public List<Map<String, Object>> all(UserSession session, String keyword, String status) throws SQLException {
        if (!session.isAdmin() && !session.isDesa()) throw new SQLException("Akses ditolak.");
        return dao.all(keyword, status);
    }

    public List<Map<String, Object>> queue(UserSession session, String keyword) throws SQLException {
        AccessService.requireVillage(session);
        return dao.queue(keyword);
    }

    public void validate(UserSession session, int id, String decision, String note) throws SQLException {
        AccessService.requireVillage(session);
        dao.validate(id, session.getId(), decision, note);
    }

    public void lock(UserSession session) throws SQLException {
        AccessService.requireAdmin(session);
        dao.lockValidList(session.getId());
    }

    public List<Map<String, Object>> criteria(UserSession session) throws SQLException {
        if (!session.isAdmin() && !session.isDesa()) throw new SQLException("Akses ditolak.");
        return masterDao.criteria();
    }

    public List<Map<String, Object>> options(UserSession session) throws SQLException {
        AccessService.requireAdmin(session);
        return masterDao.optionsAll();
    }

    public void updateWeight(UserSession session, int id, int value) throws SQLException {
        AccessService.requireAdmin(session);
        if (value < 0 || value > 100) throw new SQLException("Bobot harus 0 sampai 100.");
        masterDao.updateWeight(id, value);
    }

    public void updateOption(UserSession session, int id, int value) throws SQLException {
        AccessService.requireAdmin(session);
        masterDao.updateOption(id, value);
    }

    public Map<String, Object> summary(UserSession session) throws SQLException {
        DashboardDao dao = new DashboardDao();
        if (session.isAdmin()) return dao.adminSummary();
        if (session.isDesa()) return dao.villageSummary();
        return dao.residentSummary(session.getId());
    }
}
