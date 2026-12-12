package sipeka.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public final class CsvUtil {
    private CsvUtil() { }
    public static void write(Path path, String[] headers, List<Map<String, Object>> rows, String[] keys) throws IOException {
        String header = java.util.Arrays.stream(headers).map(CsvUtil::quote).collect(java.util.stream.Collectors.joining(","));
        String body = rows.stream().map(row -> java.util.Arrays.stream(keys).map(key -> quote(row.get(key))).collect(java.util.stream.Collectors.joining(",")))
                .collect(java.util.stream.Collectors.joining(System.lineSeparator()));
        Files.writeString(path, header + System.lineSeparator() + body, StandardCharsets.UTF_8);
    }
    private static String quote(Object value) {
        String raw = value == null ? "" : String.valueOf(value);
        return "\"" + raw.replace("\"", "\"\"") + "\"";
    }
}
