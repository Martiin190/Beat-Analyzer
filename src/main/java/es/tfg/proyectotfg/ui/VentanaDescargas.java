package es.tfg.proyectotfg.ui;

import es.tfg.proyectotfg.service.DescargaService;
import java.nio.file.*;
import java.util.Comparator;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;

public final class VentanaDescargas extends JFrame {
    private final DescargaService servicio = new DescargaService();
    private boolean ocupado;

    public VentanaDescargas() {
        initComponents();
        url.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent event) { actualizarBoton(); }
            public void removeUpdate(DocumentEvent event) { actualizarBoton(); }
            public void changedUpdate(DocumentEvent event) { actualizarBoton(); }
        });
        setLocationRelativeTo(null);
    }

    /** Interfaz editable desde Design. NetBeans administra este bloque y el .form. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        titulo = new javax.swing.JLabel();
        lblEnlace = new javax.swing.JLabel();
        url = new javax.swing.JTextField();
        lblFormato = new javax.swing.JLabel();
        formato = new javax.swing.JComboBox<>();
        descargar = new javax.swing.JButton();
        progreso = new javax.swing.JProgressBar();
        estado = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle("Proyecto Tfg");
        setMinimumSize(new java.awt.Dimension(540, 260));
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent evt) {
                formWindowClosing(evt);
            }
        });

        titulo.setFont(new java.awt.Font("Segoe UI", 1, 18));
        titulo.setText("Descarga de YouTube");
        lblEnlace.setText("Enlace:");
        url.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                urlActionPerformed(evt);
            }
        });
        lblFormato.setText("Formato:");
        formato.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Selecciona un formato", "MP3", "WAV", "MP4" }));
        formato.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                formatoActionPerformed(evt);
            }
        });
        descargar.setText("Descargar");
        descargar.setEnabled(false);
        descargar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                descargarActionPerformed(evt);
            }
        });
        estado.setText("Pega un enlace y selecciona un formato.");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(titulo)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblEnlace, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(url, javax.swing.GroupLayout.DEFAULT_SIZE, 465, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblFormato, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(formato, 0, 333, Short.MAX_VALUE)
                        .addGap(18, 18, 18)
                        .addComponent(descargar, javax.swing.GroupLayout.PREFERRED_SIZE, 114, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(progreso, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(estado, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(titulo)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblEnlace)
                    .addComponent(url, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFormato)
                    .addComponent(formato, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(descargar, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(progreso, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(estado)
                .addGap(18, 18, 18))
        );
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void urlActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_urlActionPerformed
        iniciarDescarga();
    }//GEN-LAST:event_urlActionPerformed

    private void formatoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_formatoActionPerformed
        actualizarBoton();
    }//GEN-LAST:event_formatoActionPerformed

    private void descargarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_descargarActionPerformed
        iniciarDescarga();
    }//GEN-LAST:event_descargarActionPerformed

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        if (ocupado && JOptionPane.showConfirmDialog(this,
                "Hay una descarga en curso. ¿Quieres cerrar la aplicación?", "Proyecto Tfg",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        servicio.close();
        dispose();
    }//GEN-LAST:event_formWindowClosing

    private void actualizarBoton() {
        descargar.setEnabled(!ocupado && formato.getSelectedIndex() > 0 && !url.getText().isBlank());
    }

    private void cambiarOcupado(boolean valor) {
        ocupado = valor; url.setEnabled(!valor); formato.setEnabled(!valor);
        progreso.setIndeterminate(valor); actualizarBoton();
    }

    private void iniciarDescarga() {
        if (ocupado || !descargar.isEnabled()) return;
        String enlace = url.getText().trim();
        try { DescargaService.validarEnlace(enlace); }
        catch (Exception error) { mostrarError(error); return; }
        String tipo = formato.getSelectedItem().toString();
        cambiarOcupado(true); estado.setText("Descargando y preparando el archivo...");
        new SwingWorker<Path, Void>() {
            private Path temporal;
            @Override protected Path doInBackground() throws Exception {
                temporal = Files.createTempDirectory("proyecto-tfg-");
                return servicio.descargar(enlace, tipo, temporal);
            }
            @Override protected void done() {
                try { guardar(get(), temporal, tipo); }
                catch (InterruptedException error) { Thread.currentThread().interrupt(); finalizarError(error, temporal); }
                catch (ExecutionException error) { finalizarError(error.getCause(), temporal); }
            }
        }.execute();
    }

    private void guardar(Path origen, Path temporal, String tipo) {
        if (!isDisplayable()) { limpiar(temporal); return; }
        progreso.setIndeterminate(false); estado.setText("Elige dónde guardar el archivo.");
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar archivo"); selector.setAcceptAllFileFilterUsed(false);
        selector.setSelectedFile(origen.getFileName().toFile());
        String extension = tipo.toLowerCase(Locale.ROOT);
        selector.setFileFilter(new FileNameExtensionFilter(tipo, extension));
        Path destino;
        while (true) {
            if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                limpiar(temporal); cambiarOcupado(false); estado.setText("Guardado cancelado."); return;
            }
            destino = selector.getSelectedFile().toPath().toAbsolutePath().normalize();
            if (!destino.getFileName().toString().toLowerCase(Locale.ROOT).endsWith("." + extension)) {
                destino = destino.resolveSibling(destino.getFileName() + "." + extension);
            }
            if (Files.isDirectory(destino)) { mostrarError(new Exception("Selecciona un nombre de archivo.")); continue; }
            if (Files.exists(destino) && JOptionPane.showConfirmDialog(this, "El archivo ya existe. ¿Quieres reemplazarlo?",
                    "Guardar archivo", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) continue;
            break;
        }
        Path finalDestino = destino;
        progreso.setIndeterminate(true); estado.setText("Guardando archivo...");
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                Path staging = Files.createTempFile(finalDestino.getParent(), ".proyecto-tfg-", ".tmp");
                try {
                    Files.copy(origen, staging, StandardCopyOption.REPLACE_EXISTING);
                    try { Files.move(staging, finalDestino, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); }
                    catch (AtomicMoveNotSupportedException ignored) { Files.move(staging, finalDestino, StandardCopyOption.REPLACE_EXISTING); }
                } finally { Files.deleteIfExists(staging); }
                limpiar(temporal); return null;
            }
            @Override protected void done() {
                try {
                    get(); cambiarOcupado(false); estado.setText("Archivo guardado correctamente.");
                    if (isDisplayable()) JOptionPane.showMessageDialog(VentanaDescargas.this,
                            "Archivo guardado en:\n" + finalDestino, "Descarga terminada", JOptionPane.INFORMATION_MESSAGE);
                } catch (InterruptedException error) { Thread.currentThread().interrupt(); finalizarError(error, temporal); }
                catch (ExecutionException error) {
                    if (isDisplayable()) { mostrarError(error.getCause()); guardar(origen, temporal, tipo); }
                    else limpiar(temporal);
                }
            }
        }.execute();
    }

    private void finalizarError(Throwable error, Path temporal) {
        limpiar(temporal); cambiarOcupado(false); estado.setText("No se ha podido completar la descarga.");
        if (isDisplayable()) mostrarError(error);
    }

    private void mostrarError(Throwable error) {
        error.printStackTrace();
        JTextArea detalle = new JTextArea(error.getMessage() == null ? error.toString() : error.getMessage(), 6, 55);
        detalle.setEditable(false); detalle.setLineWrap(true); detalle.setWrapStyleWord(true);
        JOptionPane.showMessageDialog(this, new JScrollPane(detalle), "Error", JOptionPane.ERROR_MESSAGE);
    }

    private static void limpiar(Path carpeta) {
        if (carpeta == null || !Files.exists(carpeta)) return;
        try (var archivos = Files.walk(carpeta)) {
            for (Path archivo : archivos.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(archivo);
        } catch (Exception error) { error.printStackTrace(); }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton descargar;
    private javax.swing.JLabel estado;
    private javax.swing.JComboBox<String> formato;
    private javax.swing.JLabel lblEnlace;
    private javax.swing.JLabel lblFormato;
    private javax.swing.JProgressBar progreso;
    private javax.swing.JLabel titulo;
    private javax.swing.JTextField url;
    // End of variables declaration//GEN-END:variables
}
