package org.example.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import org.basex.core.BaseXException;
import org.example.dao.LibroDAO;
import org.example.dao.PrestamoDAO;

public class EstadisticasPanel extends JPanel {

    private final LibroDAO libroDAO = new LibroDAO();
    private final PrestamoDAO prestamoDAO = new PrestamoDAO();
    private JTextArea txtResultados;

    public EstadisticasPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIUtils.COLOR_BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        initUI();
    }

    private void initUI() {
        JPanel botonesCard = UIUtils.card("Generar estadisticas");
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        btnPanel.setBackground(Color.WHITE);

        JButton b1 = UIUtils.primaryButton("Total libros");
        b1.addActionListener(e -> mostrarTotalLibros());
        btnPanel.add(b1);

        JButton b2 = UIUtils.primaryButton("Total prestamos");
        b2.addActionListener(e -> mostrarTotalPrestamos());
        btnPanel.add(b2);

        JButton b3 = UIUtils.primaryButton("Mas prestados");
        b3.addActionListener(e -> mostrarMasPrestados());
        btnPanel.add(b3);

        JButton b4 = UIUtils.primaryButton("Autores frecuentes");
        b4.addActionListener(e -> mostrarAutores());
        btnPanel.add(b4);

        JButton b5 = UIUtils.primaryButton("% Disponibles");
        b5.addActionListener(e -> mostrarDisponibilidad());
        btnPanel.add(b5);

        JButton b6 = UIUtils.primaryButton("Ranking usuarios");
        b6.addActionListener(e -> mostrarRanking());
        btnPanel.add(b6);

        JButton b7 = UIUtils.successButton("Informe completo");
        b7.addActionListener(e -> mostrarInformeCompleto());
        btnPanel.add(b7);

        botonesCard.add(btnPanel, BorderLayout.CENTER);

        JPanel resultCard = UIUtils.card("Resultados");
        txtResultados = new JTextArea("Selecciona una estadistica para verla.");
        txtResultados.setEditable(false);
        txtResultados.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtResultados.setBackground(new Color(250, 250, 255));
        txtResultados.setMargin(new Insets(10, 10, 10, 10));
        resultCard.add(new JScrollPane(txtResultados), BorderLayout.CENTER);

        add(botonesCard, BorderLayout.NORTH);
        add(resultCard,  BorderLayout.CENTER);
    }

    private void mostrarTotalLibros() {
        try {
            int t = libroDAO.getTotalLibros();
            set("TOTAL DE LIBROS\n" + sep() + "\n\n  Total: " + t);
        } catch (BaseXException ex) { err(ex); }
    }

    private void mostrarTotalPrestamos() {
        try {
            int t = prestamoDAO.getTotalPrestamos();
            set("TOTAL DE PRESTAMOS\n" + sep() + "\n\n  Total: " + t);
        } catch (BaseXException ex) { err(ex); }
    }

    private void mostrarMasPrestados() {
        try {
            set("LIBROS MAS PRESTADOS\n" + sep() + "\n\n" + fmt(libroDAO.getLibrosMasPrestados()));
        } catch (BaseXException ex) { err(ex); }
    }

    private void mostrarAutores() {
        try {
            set("AUTORES MAS FRECUENTES\n" + sep() + "\n\n" + fmt(libroDAO.getAutoresFrecuentes()));
        } catch (BaseXException ex) { err(ex); }
    }

    private void mostrarDisponibilidad() {
        try {
            int total = libroDAO.getTotalLibros();
            double pct = libroDAO.getPorcentajeDisponibles();
            int disp = libroDAO.getTotalDisponibles();
            set("DISPONIBILIDAD\n" + sep() + "\n\n"
                + String.format("  Total:          %d%n", total)
                + String.format("  Disponibles:    %d%n", disp)
                + String.format("  No disponibles: %d%n", total - disp)
                + String.format("  Porcentaje:     %.1f%%%n", pct));
        } catch (BaseXException ex) { err(ex); }
    }

    private void mostrarRanking() {
        try {
            set("RANKING DE USUARIOS\n" + sep() + "\n\n" + fmt(prestamoDAO.getRankingUsuarios()));
        } catch (BaseXException ex) { err(ex); }
    }

    private void mostrarInformeCompleto() {
        try {
            int totalLibros = libroDAO.getTotalLibros();
            int disp        = libroDAO.getTotalDisponibles();
            double pct      = libroDAO.getPorcentajeDisponibles();
            int totalPrest  = prestamoDAO.getTotalPrestamos();

            StringBuilder sb = new StringBuilder();
            sb.append("INFORME COMPLETO DE LA BIBLIOTECA\n").append("=".repeat(55)).append("\n\n");
            sb.append("LIBROS\n").append("-".repeat(30)).append("\n");
            sb.append(String.format("  Total libros:          %d%n", totalLibros));
            sb.append(String.format("  Disponibles:           %d (%.1f%%)%n", disp, pct));
            sb.append(String.format("  No disponibles:        %d%n%n", totalLibros - disp));
            sb.append("PRESTAMOS\n").append("-".repeat(30)).append("\n");
            sb.append(String.format("  Total prestamos:       %d%n%n", totalPrest));
            sb.append("LIBROS MAS PRESTADOS\n").append("-".repeat(30)).append("\n");
            sb.append(fmt(libroDAO.getLibrosMasPrestados())).append("\n");
            sb.append("AUTORES FRECUENTES\n").append("-".repeat(30)).append("\n");
            sb.append(fmt(libroDAO.getAutoresFrecuentes())).append("\n");
            sb.append("RANKING DE USUARIOS\n").append("-".repeat(30)).append("\n");
            sb.append(fmt(prestamoDAO.getRankingUsuarios()));
            set(sb.toString());
        } catch (BaseXException ex) { err(ex); }
    }

    private String sep() { return "=".repeat(40); }

    private String fmt(String raw) {
        if (raw == null || raw.isBlank()) return "  (Sin datos)\n";
        StringBuilder sb = new StringBuilder();
        int i = 1;
        for (String line : raw.split("\n"))
            if (!line.isBlank()) sb.append(String.format("  %2d. %s%n", i++, line.trim()));
        return sb.toString();
    }

    private void set(String text) { txtResultados.setText(text); txtResultados.setCaretPosition(0); }
    private void err(Exception ex) { txtResultados.setText("Error: " + ex.getMessage()); }
}
