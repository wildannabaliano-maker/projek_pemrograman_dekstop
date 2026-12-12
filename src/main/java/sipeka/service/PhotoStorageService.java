package sipeka.service;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import javax.imageio.ImageIO;

public final class PhotoStorageService {
    public Path store(Path source) throws IOException {
        if (!Files.isRegularFile(source)) throw new IOException("Berkas foto tidak ditemukan.");
        if (Files.size(source) > 3L * 1024L * 1024L) throw new IOException("Ukuran foto maksimal 3 MB.");
        BufferedImage original = ImageIO.read(source.toFile());
        if (original == null) throw new IOException("File yang dipilih bukan gambar yang dapat dibaca.");
        String extension = extension(source.getFileName().toString());
        if (!extension.matches("jpg|jpeg|png|webp")) throw new IOException("Format foto yang diterima adalah JPG, PNG, atau WEBP.");
        Path directory = Path.of(System.getProperty("user.home"), ".sipeka", "foto-rumah");
        Files.createDirectories(directory);
        Path destination = directory.resolve(UUID.randomUUID() + ".jpg");
        BufferedImage resized = resize(original, 1280, 1600);
        ImageIO.write(resized, "jpg", destination.toFile());
        return destination;
    }

    private BufferedImage resize(BufferedImage source, int maxWidth, int maxHeight) {
        double factor = Math.min(1.0, Math.min((double) maxWidth / source.getWidth(), (double) maxHeight / source.getHeight()));
        int width = Math.max(1, (int) Math.round(source.getWidth() * factor));
        int height = Math.max(1, (int) Math.round(source.getHeight() * factor));
        Image scaled = source.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = output.createGraphics();
        graphics.drawImage(scaled, 0, 0, null);
        graphics.dispose();
        return output;
    }

    private String extension(String name) {
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1).toLowerCase();
    }
}
