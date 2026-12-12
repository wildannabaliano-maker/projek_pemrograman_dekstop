package sipeka.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import sipeka.dao.PhotoDao;
import sipeka.model.UserSession;

public final class PhotoService {
    private final PhotoDao dao = new PhotoDao();
    public List<Map<String, Object>> list(UserSession session) throws SQLException {
        AccessService.requireResident(session);
        return dao.listForUser(session.getId());
    }
    public void upload(UserSession session, String category, Path source) throws IOException, SQLException {
        AccessService.requireResident(session);
        Path stored = new PhotoStorageService().store(source);
        try {
            String name = source.getFileName().toString();
            dao.save(session.getId(), category, name, stored.getFileName().toString(), stored.toString(), "image/jpeg", Files.size(stored));
        } catch (SQLException ex) {
            Files.deleteIfExists(stored);
            throw ex;
        }
    }
    public void delete(UserSession session, int id, String path) throws SQLException, IOException {
        AccessService.requireResident(session);
        dao.delete(session.getId(), id);
        if (path != null && !path.isBlank()) Files.deleteIfExists(Path.of(path));
    }
}
