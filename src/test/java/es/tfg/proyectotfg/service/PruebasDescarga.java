package es.tfg.proyectotfg.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Comprobaciones ejecutables sin bibliotecas de pruebas adicionales. */
public final class PruebasDescarga {
    public static void main(String[] args) throws Exception {
        String enlace = "https://youtu.be/3huvi2jx1Pg";
        Path salida = Rutas.proyecto().resolve("pruebas/salidas");
        for (String valido : List.of(enlace, "https://www.youtube.com/watch?v=3huvi2jx1Pg", "https://music.youtube.com/watch?v=3huvi2jx1Pg")) {
            DescargaService.validarEnlace(valido);
        }
        System.out.println("OK: enlaces de YouTube validados.");
        for (String invalido : List.of("", "https://example.com", "file:///C:/Windows", "https://youtube.com.example.org/video")) {
            try { DescargaService.validarEnlace(invalido); throw new AssertionError("Se aceptó un enlace no válido"); }
            catch (IOException expected) { }
        }
        System.out.println("OK: enlaces no válidos rechazados.");
        for (String formato : List.of("MP3", "WAV", "MP4")) {
            List<String> comando = DescargaService.comando(enlace, formato, salida);
            if (formato.equals("MP4")) {
                check(comando.contains("--merge-output-format") && !comando.contains("-x"), "Configuración MP4 incorrecta");
            } else {
                check(comando.contains("-x") && comando.contains(formato.toLowerCase()), "Configuración de audio incorrecta");
            }
            check(comando.get(comando.size() - 2).equals("--"), "Falta el separador del enlace");
        }
        System.out.println("OK: MP3, WAV y MP4 configurados con FFmpeg y Node locales.");
        try { DescargaService.comando(enlace, "EXE", salida); throw new AssertionError("Se aceptó un formato no válido"); }
        catch (IOException expected) { }
        System.out.println("OK: formatos no válidos rechazados.");
        if (args.length > 0 && args[0].equals("--descargar")) {
            for (String formato : List.of("MP3", "WAV", "MP4")) {
                try (DescargaService servicio = new DescargaService()) {
                    Path archivo = servicio.descargar(enlace, formato, salida.resolve(formato.toLowerCase()));
                    check(Files.size(archivo) > 0, "Descarga vacía");
                    System.out.println("OK: " + formato + " descargado (" + Files.size(archivo) + " bytes).");
                    System.out.println("Archivo: " + archivo);
                }
            }
        }
        System.out.println("PRUEBAS COMPLETADAS CORRECTAMENTE.");
    }

    private static void check(boolean value, String message) { if (!value) throw new AssertionError(message); }
}
