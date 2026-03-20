package org.example.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import org.basex.core.BaseXException;
import org.example.dao.LibroDAO;
import org.example.model.Libro;
import org.example.service.LogService;

public class ListaLibrosPanel extends JPanel {

    private final LibroDAO libroDAO = new LibroDAO();
    private JTable tabla;
    private DefaultTableModel tableModel;
    private JLabel lblInfo;

    private static final String[] COLS = {"ID","ISBN","Titulo","Autor","Anio","Genero","Disponible"};

    public ListaLibrosPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIUtils.COLOR_BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        initUI();
    }

    private void initUI() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        top.setOpaque(false);

        JButton btnRefrescar = UIUtils.primaryButton("Actualizar");
        btnRefrescar.addActionListener(e -> cargarLibros());
        top.add(btnRefrescar);

        JButton btnEliminar = UIUtils.dangerButton("Eliminar seleccionado");
        btnEliminar.addActionListener(e -> eliminarSeleccionado());
        top.add(btnEliminar);

        JButton btnToggle = UIUtils.successButton("Cambiar disponibilidad");
        btnToggle.addActionListener(e -> cambiarDisponibilidad());
        top.add(btnToggle);

        lblInfo = new JLabel("");
        lblInfo.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        top.add(lblInfo);

        tabla = UIUtils.styledTable(COLS);
        tableModel = (DefaultTableModel) tabla.getModel();

        JPanel card = UIUtils.card("Todos los libros");
        card.add(new JScrollPane(tabla), BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(card, BorderLayout.CENTER);

        cargarLibros();
    }

    public void cargarLibros() {
        try {
            List<Libro> libros = libroDAO.getAllLibros();
            tableModel.setRowCount(0);
            for (Libro l : libros)
                tableModel.addRow(new Object[]{l.getId(),l.getIsbn(),l.getTitulo(),
                    l.getAutor(),l.getAnio(),l.getGenero(),l.getDisponible()});
            lblInfo.setText("Total: " + libros.size() + " libro(s)");
        } catch (BaseXException ex) {
            UIUtils.showError(this, "Error: " + ex.getMessage());
        }
    }

    private void eliminarSeleccionado() {
        int row = tabla.getSelectedRow();
        if (row < 0) { UIUtils.showError(this, "Selecciona un libro."); return; }
        String id = tableModel.getValueAt(row, 0).toString();
        String titulo = tableModel.getValueAt(row, 2).toString();
        int ok = JOptionPane.showConfirmDialog(this,
            "Eliminar libro '" + titulo + "' (ID: " + id + ")?",
            "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            try {
                libroDAO.eliminarLibro(id);
                LogService.getInstance().log("eliminacion_libro",
                    "Eliminado libro ID=" + id + " Titulo=" + titulo, "sistema");
                UIUtils.showInfo(this, "Libro eliminado.");
                cargarLibros();
            } catch (BaseXException ex) { UIUtils.showError(this, "Error: " + ex.getMessage()); }
        }
    }

    private void cambiarDisponibilidad() {
        int row = tabla.getSelectedRow();
        if (row < 0) { UIUtils.showError(this, "Selecciona un libro."); return; }
        String id = tableModel.getValueAt(row, 0).toString();
        String titulo = tableModel.getValueAt(row, 2).toString();
        String actual = tableModel.getValueAt(row, 6).toString();
        String nuevo = "True".equalsIgnoreCase(actual) ? "False" : "True";
        try {
            libroDAO.actualizarDisponibilidad(id, nuevo);
            LogService.getInstance().log("cambio_disponibilidad",
                "Libro ID=" + id + " '" + titulo + "' cambio de " + actual + " a " + nuevo, "sistema");
            UIUtils.showInfo(this, "Disponibilidad cambiada a: " + nuevo);
            cargarLibros();
        } catch (BaseXException ex) { UIUtils.showError(this, "Error: " + ex.getMessage()); }
    }
}
