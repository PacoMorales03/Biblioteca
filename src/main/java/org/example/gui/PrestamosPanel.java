package org.example.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import org.basex.core.BaseXException;
import org.example.dao.LibroDAO;
import org.example.dao.PrestamoDAO;
import org.example.model.Libro;
import org.example.model.Prestamo;
import org.example.service.LogService;

public class PrestamosPanel extends JPanel {

    private final LibroDAO libroDAO = new LibroDAO();
    private final PrestamoDAO prestamoDAO = new PrestamoDAO();

    private JComboBox<String> comboLibros;
    private JTable tabla;
    private DefaultTableModel tableModel;
    private JTextField txtUsuario, txtFecha, txtDias;
    private JLabel lblContador;

    private static final String[] COLS = {"ID Prestamo","Usuario","Fecha","Dias"};

    public PrestamosPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIUtils.COLOR_BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        initUI();
    }

    private void initUI() {
        // Selector de libro
        JPanel selectorCard = UIUtils.card("Seleccionar libro");
        JPanel selectorRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        selectorRow.setBackground(Color.WHITE);

        selectorRow.add(new JLabel("Libro:"));
        comboLibros = UIUtils.styledCombo();
        comboLibros.setPreferredSize(new Dimension(380, 30));
        selectorRow.add(comboLibros);

        JButton btnVer = UIUtils.primaryButton("Ver prestamos");
        btnVer.addActionListener(e -> cargarPrestamos());
        selectorRow.add(btnVer);

        JButton btnRecargar = UIUtils.primaryButton("Recargar libros");
        btnRecargar.setBackground(new Color(127, 140, 141));
        btnRecargar.addActionListener(e -> cargarComboLibros());
        selectorRow.add(btnRecargar);

        lblContador = new JLabel("");
        lblContador.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        selectorRow.add(lblContador);

        selectorCard.add(selectorRow, BorderLayout.CENTER);

        // Split: tabla | formulario
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(560);
        split.setResizeWeight(0.6);

        // Tabla de prestamos
        JPanel tablaCard = UIUtils.card("Prestamos del libro seleccionado");
        tabla = UIUtils.styledTable(COLS);
        tableModel = (DefaultTableModel) tabla.getModel();
        tablaCard.add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel tablaActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        tablaActions.setBackground(Color.WHITE);
        JButton btnEliminar = UIUtils.dangerButton("Eliminar seleccionado");
        btnEliminar.addActionListener(e -> eliminarPrestamo());
        tablaActions.add(btnEliminar);
        tablaCard.add(tablaActions, BorderLayout.SOUTH);

        // Formulario nuevo prestamo
        JPanel formCard = UIUtils.card("Registrar nuevo prestamo");
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(9, 9, 9, 9);
        gc.fill = GridBagConstraints.HORIZONTAL;

        gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 2;
        formCard.add(UIUtils.sectionLabel("Nuevo prestamo"), gc);
        gc.gridwidth = 1;

        txtUsuario = UIUtils.styledField();
        txtFecha   = UIUtils.styledField();
        txtFecha.setText(LocalDate.now().toString().replace("-", "/"));
        txtDias    = UIUtils.styledField();
        txtDias.setText("7");

        Object[][] fields = {
            {"Usuario:",            txtUsuario},
            {"Fecha (yyyy/MM/dd):", txtFecha},
            {"Dias:",               txtDias}
        };

        for (int i = 0; i < fields.length; i++) {
            gc.gridx = 0; gc.gridy = i + 1; gc.weightx = 0.4;
            JLabel lbl = new JLabel((String) fields[i][0]);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            formCard.add(lbl, gc);
            gc.gridx = 1; gc.weightx = 0.6;
            formCard.add((Component) fields[i][1], gc);
        }

        gc.gridx = 0; gc.gridy = fields.length + 1; gc.gridwidth = 2;
        gc.fill = GridBagConstraints.NONE; gc.anchor = GridBagConstraints.CENTER;
        JButton btnRegistrar = UIUtils.successButton("Registrar prestamo");
        btnRegistrar.addActionListener(e -> registrarPrestamo());
        formCard.add(btnRegistrar, gc);

        gc.gridy = fields.length + 2; gc.fill = GridBagConstraints.HORIZONTAL;
        JLabel nota = new JLabel("<html><i>El ID se asigna automaticamente.</i></html>");
        nota.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        nota.setForeground(Color.GRAY);
        formCard.add(nota, gc);

        split.setLeftComponent(tablaCard);
        split.setRightComponent(formCard);

        add(selectorCard, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);

        cargarComboLibros();
    }

    private void cargarComboLibros() {
        try {
            List<Libro> libros = libroDAO.getAllLibros();
            comboLibros.removeAllItems();
            for (Libro l : libros)
                comboLibros.addItem(l.getId() + " - " + l.getTitulo() + " (" + l.getAutor() + ")");
            tableModel.setRowCount(0);
            lblContador.setText("");
        } catch (BaseXException ex) {
            UIUtils.showError(this, "Error cargando libros: " + ex.getMessage());
        }
    }

    private String getSelectedLibroId() {
        String sel = (String) comboLibros.getSelectedItem();
        if (sel == null) return null;
        return sel.split(" - ")[0].trim();
    }

    private void cargarPrestamos() {
        String libroId = getSelectedLibroId();
        if (libroId == null) { UIUtils.showError(this, "Selecciona un libro."); return; }
        try {
            List<Prestamo> prestamos = prestamoDAO.getPrestamosDeLibro(libroId);
            tableModel.setRowCount(0);
            for (Prestamo p : prestamos)
                tableModel.addRow(new Object[]{p.getId(), p.getUsuario(), p.getFecha(), p.getDias()});
            lblContador.setText(" -> " + prestamos.size() + " prestamo(s)");
        } catch (BaseXException ex) {
            UIUtils.showError(this, "Error: " + ex.getMessage());
        }
    }

    private void registrarPrestamo() {
        String libroId = getSelectedLibroId();
        if (libroId == null) { UIUtils.showError(this, "Selecciona un libro."); return; }

        String usuario = txtUsuario.getText().trim();
        String fecha   = txtFecha.getText().trim();
        String dias    = txtDias.getText().trim();

        if (usuario.isEmpty() || fecha.isEmpty() || dias.isEmpty()) {
            UIUtils.showError(this, "Todos los campos son obligatorios."); return;
        }
        try { Integer.valueOf(dias); }
        catch (NumberFormatException ex) {
            UIUtils.showError(this, "Dias debe ser un numero entero."); return;
        }
        try {
            String nextId = prestamoDAO.getNextPrestamoId();
            Prestamo p = new Prestamo(nextId, usuario, fecha, dias);
            prestamoDAO.registrarPrestamo(libroId, p);
            LogService.getInstance().log("registro_prestamo",
                "Prestamo ID=" + nextId + " libro ID=" + libroId + " usuario=" + usuario, usuario);
            UIUtils.showInfo(this, "Prestamo registrado (ID: " + nextId + ")");
            txtUsuario.setText("");
            cargarPrestamos();
        } catch (BaseXException ex) {
            UIUtils.showError(this, "Error: " + ex.getMessage());
        }
    }

    private void eliminarPrestamo() {
        int row = tabla.getSelectedRow();
        if (row < 0) { UIUtils.showError(this, "Selecciona un prestamo."); return; }

        String libroId    = getSelectedLibroId();
        String prestamoId = tableModel.getValueAt(row, 0).toString();
        String usuario    = tableModel.getValueAt(row, 1).toString();

        int ok = JOptionPane.showConfirmDialog(this,
            "Eliminar prestamo #" + prestamoId + " de '" + usuario + "'?",
            "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            try {
                prestamoDAO.eliminarPrestamo(libroId, prestamoId);
                LogService.getInstance().log("eliminacion_prestamo",
                    "Eliminado prestamo ID=" + prestamoId + " libro ID=" + libroId + " usuario=" + usuario, usuario);
                UIUtils.showInfo(this, "Prestamo eliminado.");
                cargarPrestamos();
            } catch (BaseXException ex) {
                UIUtils.showError(this, "Error: " + ex.getMessage());
            }
        }
    }
}
