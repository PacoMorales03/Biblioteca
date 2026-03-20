package org.example.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import org.basex.core.BaseXException;
import org.example.dao.LibroDAO;
import org.example.model.Libro;
import org.example.service.LogService;

public class EditarLibroPanel extends JPanel {

    private final LibroDAO libroDAO = new LibroDAO();
    private JTable tabla;
    private DefaultTableModel tableModel;
    private JTextField txtId, txtIsbn, txtTitulo, txtAutor, txtAnio, txtGenero;
    private JComboBox<String> comboDisponible;

    private static final String[] COLS = {"ID","Titulo","Autor","Anio","Genero","Disponible"};

    public EditarLibroPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIUtils.COLOR_BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        initUI();
    }

    private void initUI() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(420);
        split.setResizeWeight(0.45);

        // Tabla izquierda
        JPanel tablaCard = UIUtils.card("Seleccionar libro");
        tabla = UIUtils.styledTable(COLS);
        tableModel = (DefaultTableModel) tabla.getModel();
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) rellenarFormulario();
        });

        JPanel tablaTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        tablaTop.setBackground(Color.WHITE);
        JButton btnRefrescar = UIUtils.primaryButton("Actualizar lista");
        btnRefrescar.addActionListener(e -> cargarTabla());
        tablaTop.add(btnRefrescar);

        tablaCard.add(tablaTop, BorderLayout.NORTH);
        tablaCard.add(new JScrollPane(tabla), BorderLayout.CENTER);

        // Formulario derecho
        JPanel formCard = UIUtils.card("Editar libro");
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(7, 8, 7, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;

        gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 2;
        formCard.add(UIUtils.sectionLabel("Editar libro seleccionado"), gc);
        gc.gridwidth = 1;

        txtId    = UIUtils.styledField(); txtId.setEditable(false);
        txtIsbn  = UIUtils.styledField();
        txtTitulo = UIUtils.styledField();
        txtAutor  = UIUtils.styledField();
        txtAnio   = UIUtils.styledField();
        txtGenero = UIUtils.styledField();
        comboDisponible = UIUtils.styledCombo("True", "False");

        Object[][] fields = {
            {"ID:", txtId}, {"ISBN:", txtIsbn}, {"Titulo:", txtTitulo},
            {"Autor:", txtAutor}, {"Anio:", txtAnio}, {"Genero:", txtGenero},
            {"Disponible:", comboDisponible}
        };

        for (int i = 0; i < fields.length; i++) {
            gc.gridx = 0; gc.gridy = i + 1; gc.weightx = 0.3;
            JLabel lbl = new JLabel((String) fields[i][0]);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            formCard.add(lbl, gc);
            gc.gridx = 1; gc.weightx = 0.7;
            formCard.add((Component) fields[i][1], gc);
        }

        gc.gridx = 0; gc.gridy = fields.length + 1; gc.gridwidth = 2;
        gc.fill = GridBagConstraints.NONE; gc.anchor = GridBagConstraints.CENTER;
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 5));
        btnRow.setOpaque(false);

        JButton btnGuardar = UIUtils.successButton("Guardar cambios");
        btnGuardar.addActionListener(e -> guardar());
        btnRow.add(btnGuardar);

        JButton btnDeselec = UIUtils.primaryButton("Deseleccionar");
        btnDeselec.setBackground(new Color(127, 140, 141));
        btnDeselec.addActionListener(e -> limpiar());
        btnRow.add(btnDeselec);

        formCard.add(btnRow, gc);

        split.setLeftComponent(tablaCard);
        split.setRightComponent(formCard);
        add(split, BorderLayout.CENTER);

        cargarTabla();
    }

    private void cargarTabla() {
        try {
            List<Libro> libros = libroDAO.getAllLibros();
            tableModel.setRowCount(0);
            for (Libro l : libros)
                tableModel.addRow(new Object[]{l.getId(),l.getTitulo(),l.getAutor(),
                    l.getAnio(),l.getGenero(),l.getDisponible()});
        } catch (BaseXException ex) { UIUtils.showError(this, "Error: " + ex.getMessage()); }
    }

    private void rellenarFormulario() {
        int row = tabla.getSelectedRow();
        if (row < 0) return;
        try {
            String id = tableModel.getValueAt(row, 0).toString();
            List<Libro> lista = libroDAO.buscarPorId(id);
            if (lista.isEmpty()) return;
            Libro l = lista.get(0);
            txtId.setText(l.getId());
            txtIsbn.setText(l.getIsbn());
            txtTitulo.setText(l.getTitulo());
            txtAutor.setText(l.getAutor());
            txtAnio.setText(l.getAnio());
            txtGenero.setText(l.getGenero());
            comboDisponible.setSelectedItem(l.getDisponible());
        } catch (BaseXException ex) { UIUtils.showError(this, "Error: " + ex.getMessage()); }
    }

    private void guardar() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) { UIUtils.showError(this, "Selecciona un libro primero."); return; }
        String titulo = txtTitulo.getText().trim();
        String autor  = txtAutor.getText().trim();
        if (titulo.isEmpty() || autor.isEmpty()) {
            UIUtils.showError(this, "Titulo y Autor son obligatorios."); return;
        }
        try {
            Libro l = new Libro(id, txtIsbn.getText().trim(), titulo, autor,
                txtAnio.getText().trim(), txtGenero.getText().trim(),
                (String) comboDisponible.getSelectedItem());
            libroDAO.actualizarLibro(l);
            LogService.getInstance().log("edicion_libro",
                "Editado libro ID=" + id + " Titulo='" + titulo + "'", "sistema");
            UIUtils.showInfo(this, "Libro actualizado.");
            cargarTabla();
        } catch (BaseXException ex) { UIUtils.showError(this, "Error: " + ex.getMessage()); }
    }

    private void limpiar() {
        tabla.clearSelection();
        txtId.setText(""); txtIsbn.setText(""); txtTitulo.setText("");
        txtAutor.setText(""); txtAnio.setText(""); txtGenero.setText("");
        comboDisponible.setSelectedIndex(0);
    }
}
