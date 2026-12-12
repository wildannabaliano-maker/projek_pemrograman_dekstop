package sipeka.service;

import java.sql.SQLException;
import java.util.List;
import sipeka.dao.MasterDao;
import sipeka.model.OpsiItem;

public final class ScoringService {
    private final MasterDao masterDao = new MasterDao();

    public double calculate(OpsiItem income, int dependents, OpsiItem job, OpsiItem floor, OpsiItem wall,
                            OpsiItem roof, OpsiItem sanitation, List<OpsiItem> special) throws SQLException {
        int dependentScore = dependentValue(dependents);
        int specialScore = Math.min(100, special.stream().mapToInt(OpsiItem::getNilai).sum());
        double homeScore = (floor.getNilai() + wall.getNilai() + roof.getNilai() + sanitation.getNilai()) / 4.0;
        List<java.util.Map<String, Object>> criteria = masterDao.criteria();
        int wIncome = weight(criteria, "penghasilan");
        int wDependent = weight(criteria, "tanggungan");
        int wHome = weight(criteria, "rumah");
        int wJob = weight(criteria, "pekerjaan");
        int wSpecial = weight(criteria, "khusus");
        double total = income.getNilai() * wIncome + dependentScore * wDependent + homeScore * wHome + job.getNilai() * wJob + specialScore * wSpecial;
        return Math.round(total) / 100.0;
    }

    private int dependentValue(int count) {
        if (count <= 0) return 10;
        if (count == 1) return 30;
        if (count == 2) return 50;
        if (count == 3) return 65;
        if (count == 4) return 80;
        return 95;
    }

    private int weight(List<java.util.Map<String, Object>> criteria, String code) throws SQLException {
        java.util.Map<String, Object> found = criteria.stream().filter(row -> code.equals(String.valueOf(row.get("kode")))).findFirst().orElse(null);
        if (found == null) throw new SQLException("Bobot kriteria " + code + " tidak ditemukan.");
        return found.get("bobot") instanceof Number number ? number.intValue() : Integer.parseInt(String.valueOf(found.get("bobot")));
    }
}
