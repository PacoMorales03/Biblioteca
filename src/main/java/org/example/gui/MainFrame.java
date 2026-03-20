package org.example.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import org.example.db.DatabaseConnection;
import org.example.model.BusquedaPanel;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Biblioteca - Sistema de Gestion");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1050, 720);
        setMinimumSize(new Dimension(850, 600));
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int ok = JOptionPane.showConfirmDialog(MainFrame.this,
                    "Cerrar la aplicacion?", "Salir", JOptionPane.YES_NO_OPTION);
                if (ok == JOptionPane.YES_OPTION) {
                    DatabaseConnection.getInstance().close();
                    System.exit(0);
                }
            }
        });

        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // Cabecera
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(44, 62, 80));
        header.setPreferredSize(new Dimension(0, 55));
        header.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        JLabel lbl = new JLabel("Sistema de Gestion de Biblioteca");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lbl.setForeground(Color.WHITE);
        header.add(lbl, BorderLayout.CENTER);

        // Pestanas
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabs.addTab("Buscar",        new BusquedaPanel());
        tabs.addTab("Listar",        new ListaLibrosPanel());
        tabs.addTab("Insertar",      new InsertarLibroPanel());
        tabs.addTab("Editar",        new EditarLibroPanel());
        tabs.addTab("Prestamos",     new PrestamosPanel());
        tabs.addTab("Estadisticas",  new EstadisticasPanel());
        tabs.addTab("Exportar",      new ExportarPanel());
        tabs.addTab("Log",           new LogPanel());

        // Barra de estado
        JPanel status = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 3));
        status.setBackground(new Color(236, 240, 241));
        status.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(189, 195, 199)));
        JLabel lblStatus = new JLabel("Conectado a BaseX");
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblStatus.setForeground(new Color(39, 174, 96));
        status.add(lblStatus);

        add(header, BorderLayout.NORTH);
        add(tabs,   BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
    }
}
