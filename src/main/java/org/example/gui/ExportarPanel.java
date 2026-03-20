package org.example.gui;

import org.example.service.ExportService;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;

public class ExportarPanel extends JPanel {

    private final ExportService exportService = new ExportService();
    private JTextArea txtLog;

    public ExportarPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIUtils.COLOR_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        initUI();
    }

    private void initUI() {
        JPanel opcionesCard = UIUtils.card("Opciones de exportacion");
        JPanel grid = new JPanel(new GridLayout(1, 2, 20, 0));
        grid.setBackground(Color.WHITE);
        grid.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        grid.add(crearOpcion(
            "Tabla HTML",
            "Exporta todos los libros con estadisticas\nen un archivo HTML con estilos.",
            "Exportar HTML", e -> exportarHTML()));

        grid.add(crearOpcion(
            "Informe PDF",
            "Genera un informe completo en HTML\noptimizado para imprimir como PDF.",
            "Exportar PDF", e -> exportarPDF()));

        opcionesCard.add(grid, BorderLayout.CENTER);

        JPanel logCard = UIUtils.card("Actividad");
        txtLog = new JTextArea(6, 50);
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtLog.setBackground(new Color(250, 250, 255));
        txtLog.setMargin(new Insets(5, 8, 5, 8));
        txtLog.setText("Los mensajes de exportacion apareceran aqui.\n");
        logCard.add(new JScrollPane(txtLog), BorderLayout.CENTER);

        add(opcionesCard, BorderLayout.CENTER);
        add(logCard,      BorderLayout.SOUTH);
    }

    private JPanel crearOpcion(String titulo, String descripcion, String btnText,
                                java.awt.event.ActionListener accion) {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(new Color(240, 248, 255));
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(150, 180, 220)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        JLabel lbTit = new JLabel(titulo);
        lbTit.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lbTit.setForeground(UIUtils.COLOR_PRIMARY);

        JTextArea lbDesc = new JTextArea(descripcion);
        lbDesc.setEditable(false);
        lbDesc.setOpaque(false);
        lbDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbDesc.setForeground(Color.DARK_GRAY);

        JButton btn = UIUtils.primaryButton(btnText);
        btn.addActionListener(accion);

        p.add(lbTit,  BorderLayout.NORTH);
        p.add(lbDesc, BorderLayout.CENTER);
        p.add(btn,    BorderLayout.SOUTH);
        return p;
    }

    private void exportarHTML() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Guardar como HTML");
        fc.setFileFilter(new FileNameExtensionFilter("Archivo HTML (*.html)", "html"));
        fc.setSelectedFile(new File("biblioteca_catalogo.html"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String path = asegurarExtension(fc.getSelectedFile().getAbsolutePath(), ".html");
            try {
                exportService.exportarHTML(path);
                log("OK  HTML exportado: " + path);
                UIUtils.showInfo(this, "HTML exportado:\n" + path);
            } catch (Exception ex) {
                log("ERR " + ex.getMessage());
                UIUtils.showError(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void exportarPDF() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Guardar informe (HTML para imprimir como PDF)");
        fc.setFileFilter(new FileNameExtensionFilter("Archivo HTML (*.html)", "html"));
        fc.setSelectedFile(new File("biblioteca_informe.html"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String path = asegurarExtension(fc.getSelectedFile().getAbsolutePath(), ".html");
            try {
                exportService.exportarPDF(path);
                log("OK  Informe exportado: " + path);
                UIUtils.showInfo(this,
                    "Informe guardado en:\n" + path +
                    "\n\nAbrelo en el navegador y usa Ctrl+P\npara guardarlo como PDF.");
            } catch (Exception ex) {
                log("ERR " + ex.getMessage());
                UIUtils.showError(this, "Error: " + ex.getMessage());
            }
        }
    }

    private String asegurarExtension(String path, String ext) {
        return path.endsWith(ext) ? path : path + ext;
    }

    private void log(String msg) {
        txtLog.append(msg + "\n");
        txtLog.setCaretPosition(txtLog.getDocument().getLength());
    }
}
