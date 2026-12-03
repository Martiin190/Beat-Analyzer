package es.tfg.proyectotfg.service;

import java.nio.file.Files;
import java.nio.file.Path;

public final class Rutas {
    private Rutas() { }

    public static Path proyecto() {
        String configured = System.getProperty("proyectotfg.home");
        if (configured != null && !configured.isBlank()) return Path.of(configured).toAbsolutePath().normalize();
        Path current = Path.of("").toAbsolutePath().normalize();
        if (Files.isDirectory(current.resolve("tools"))) return current;
        try {
            Path location = Path.of(Rutas.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            Path directory = Files.isDirectory(location) ? location : location.getParent();
            for (int i = 0; directory != null && i < 4; i++, directory = directory.getParent()) {
                if (Files.isDirectory(directory.resolve("tools"))) return directory;
            }
        } catch (Exception ignored) { }
        return current;
    }
}
