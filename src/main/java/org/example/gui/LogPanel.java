package org.example.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import org.example.service.LogService;

public class LogPanel extends JPanel {

    private JTextArea txtLog;

    public LogPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIUtils.COLOR_BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        initUI();
    }

    private void initUI() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        top.setOpaque(false);

        top.add(UIUtils.sectionLabel("Log de operaciones (log.xml)"));

        JButton btnRefrescar = UIUtils.primaryButton("Actualizar");
        btnRefrescar.addActionListener(e -> cargarLog());
        top.add(btnRefrescar);

        JButton btnLimpiar = UIUtils.dangerButton("Limpiar log");
        btnLimpiar.addActionListener(e -> limpiarLog());
        top.add(btnLimpiar);

        JPanel logCard = UIUtils.card("Contenido del log XML");
        txtLog = new JTextArea();
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtLog.setBackground(new Color(250, 255, 250));
        txtLog.setMargin(new Insets(8, 8, 8, 8));
        logCard.add(new JScrollPane(txtLog), BorderLayout.CENTER);

        add(top,     BorderLayout.NORTH);
        add(logCard, BorderLayout.CENTER);

        cargarLog();
    }

    private void cargarLog() {
        txtLog.setText(LogService.getInstance().readLog());
        txtLog.setCaretPosition(0);
    }

    private void limpiarLog() {
        int ok = JOptionPane.showConfirmDialog(this,
            "Limpiar el log? Esta accion no se puede deshacer.",
            "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            try {
                Files.writeString(Paths.get("log.xml"),
                    "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<log>\n</log>");
                cargarLog();
                UIUtils.showInfo(this, "Log limpiado.");
            } catch (IOException ex) {
                UIUtils.showError(this, "Error: " + ex.getMessage());
            }
        }
    }
}
