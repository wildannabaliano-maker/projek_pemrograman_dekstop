package sipeka.config;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class AppConfig {
    private static final Properties PROPERTIES = loadProperties();

    private AppConfig() { }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        Path local = Path.of("config", "db.properties");
        Path user = Path.of(System.getProperty("user.home"), ".sipeka", "db.properties");
        try {
            if (Files.exists(local)) {
                try (InputStream input = Files.newInputStream(local)) {
                    properties.load(input);
                }
            } else if (Files.exists(user)) {
                try (InputStream input = Files.newInputStream(user)) {
                    properties.load(input);
                }
            } else {
                try (InputStream input = AppConfig.class.getResourceAsStream("/db.properties")) {
                    if (input != null) properties.load(input);
                }
            }
        } catch (Exception ex) {
            throw new IllegalStateException("Konfigurasi database tidak dapat dibaca: " + ex.getMessage(), ex);
        }
        properties.putIfAbsent("db.url", "jdbc:mysql://localhost:3306/sipeka_bansos?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true");
        properties.putIfAbsent("db.username", "root");
        properties.putIfAbsent("db.password", "");
        return properties;
    }

    public static String get(String key) {
        return PROPERTIES.getProperty(key, "");
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = PROPERTIES.getProperty(key);
        return value == null ? defaultValue : Boolean.parseBoolean(value.trim());
    }
}
