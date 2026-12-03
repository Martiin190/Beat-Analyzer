package es.tfg.proyectotfg.service;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Descarga extraída de BeatAnalyzer, sin análisis, historial ni dependencias Java. */
public final class DescargaService implements AutoCloseable {
    private volatile Process proceso;
    private volatile boolean cerrado;

    public static URI validarEnlace(String url) throws IOException {
        if (url == null || url.isBlank()) throw new IOException("Introduce un enlace de YouTube.");
        try {
            URI enlace = URI.create(url.trim());
            String host = enlace.getHost();
            if (host == null || !("https".equalsIgnoreCase(enlace.getScheme()) || "http".equalsIgnoreCase(enlace.getScheme()))) {
                throw new IOException("El enlace debe comenzar por http:// o https://.");
            }
            host = host.toLowerCase(Locale.ROOT);
            if (!host.equals("youtube.com") && !host.equals("youtu.be") && !host.endsWith(".youtube.com")) {
                throw new IOException("El enlace debe ser de YouTube.");
            }
            return enlace;
        } catch (IllegalArgumentException error) { throw new IOException("El enlace no es válido.", error); }
    }

    static List<String> comando(String url, String formato, Path carpeta) throws IOException {
        URI enlace = validarEnlace(url);
        String extension = formato == null ? "" : formato.trim().toLowerCase(Locale.ROOT);
        if (!List.of("mp3", "wav", "mp4").contains(extension)) throw new IOException("Selecciona MP3, WAV o MP4.");
        Path tools = Rutas.proyecto().resolve("tools");
        Path ejecutable = tools.resolve("yt-dlp/yt-dlp.exe");
        Path ffmpeg = tools.resolve("ffmpeg/bin");
        Path node = tools.resolve("node/node.exe");
        for (Path file : List.of(ejecutable, ffmpeg.resolve("ffmpeg.exe"), ffmpeg.resolve("ffprobe.exe"), node)) {
            if (!Files.isRegularFile(file)) throw new IOException("Falta una herramienta: " + file);
        }
        List<String> args = new ArrayList<>(List.of(ejecutable.toString(), "--ignore-config", "--no-playlist",
                "--no-js-runtimes", "--js-runtimes", "node:" + node,
                "--ffmpeg-location", ffmpeg.toString(), "--encoding", "utf-8"));
        if (extension.equals("mp4")) {
            args.addAll(List.of("-f", "bv[ext=mp4]+ba[ext=m4a]/b[ext=mp4]", "--merge-output-format", "mp4"));
        } else {
            args.addAll(List.of("-f", "bestaudio/best", "-x", "--audio-format", extension, "--audio-quality", "0"));
        }
        // La ruta se recibe como texto. No hace falta Gson en este proyecto.
        args.addAll(List.of("--windows-filenames", "--no-progress", "--no-simulate",
                "--print", "after_move:%(filepath)s", "-P", carpeta.toAbsolutePath().normalize().toString(),
                "-o", "%(title).120B [%(id)s].%(ext)s", "--", enlace.toString()));
        return args;
    }

    public Path descargar(String url, String formato, Path carpeta) throws IOException, InterruptedException {
        if (cerrado) throw new IOException("La descarga se ha cancelado.");
        Path destino = carpeta.toAbsolutePath().normalize();
        List<String> args = comando(url, formato, destino);
        Files.createDirectories(destino);
        Path log = Files.createTempFile(destino, "yt-dlp-", ".log");
        Process started = new ProcessBuilder(args).redirectError(log.toFile()).start();
        proceso = started;
        if (cerrado) detener(started);
        try {
            String salida;
            try (var stream = started.getInputStream()) {
                salida = new String(stream.readAllBytes(), StandardCharsets.UTF_8).trim();
            }
            int codigo = started.waitFor();
            if (cerrado || Thread.currentThread().isInterrupted()) throw new InterruptedException("Descarga cancelada.");
            if (codigo != 0) {
                String detalle = Files.readString(log, StandardCharsets.UTF_8).trim();
                if (detalle.length() > 1800) detalle = detalle.substring(detalle.length() - 1800);
                throw new IOException("No se pudo descargar el archivo. Código: " + codigo + "\n" + detalle);
            }
            if (salida.isBlank()) throw new IOException("La descarga no ha devuelto un archivo.");
            Path archivo = Path.of(salida).toAbsolutePath().normalize();
            if (!archivo.startsWith(destino) || !Files.isRegularFile(archivo) || Files.size(archivo) == 0) {
                throw new IOException("No se encuentra el archivo descargado.");
            }
            if (!archivo.getFileName().toString().toLowerCase(Locale.ROOT).endsWith("." + formato.toLowerCase(Locale.ROOT))) {
                throw new IOException("El archivo no tiene el formato solicitado.");
            }
            return archivo;
        } finally {
            if (started.isAlive()) detener(started);
            proceso = null;
            Files.deleteIfExists(log);
        }
    }

    @Override public void close() {
        cerrado = true;
        Process actual = proceso;
        if (actual != null) detener(actual);
    }

    private static void detener(Process actual) {
        actual.descendants().forEach(child -> { if (child.isAlive()) child.destroyForcibly(); });
        if (actual.isAlive()) actual.destroyForcibly();
    }
}
