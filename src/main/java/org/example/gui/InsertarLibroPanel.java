package org.example.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import org.basex.core.BaseXException;
import org.example.dao.LibroDAO;
import org.example.model.Libro;
import org.example.service.LogService;

public class InsertarLibroPanel extends JPanel {

    private final LibroDAO libroDAO = new LibroDAO();
    private JTextField txtId, txtIsbn, txtTitulo, txtAutor, txtAnio, txtGenero;
    private JComboBox<String> comboDisponible;

    public InsertarLibroPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIUtils.COLOR_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        initUI();
    }

    private void initUI() {
        JPanel card = UIUtils.card("Insertar nuevo libro");
        card.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;

        gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 2;
        card.add(UIUtils.sectionLabel("Datos del nuevo libro"), gc);
        gc.gridwidth = 1;

        txtId    = UIUtils.styledField();
        txtIsbn  = UIUtils.styledField();
        txtTitulo = UIUtils.styledField();
        txtAutor  = UIUtils.styledField();
        txtAnio   = UIUtils.styledField();
        txtGenero = UIUtils.styledField();
        comboDisponible = UIUtils.styledCombo("True", "False");

        Object[][] fields = {
            {"ID *:", txtId}, {"ISBN:", txtIsbn}, {"Titulo *:", txtTitulo},
            {"Autor *:", txtAutor}, {"Anio:", txtAnio}, {"Genero:", txtGenero},
            {"Disponible:", comboDisponible}
        };

        for (int i = 0; i < fields.length; i++) {
            gc.gridx = 0; gc.gridy = i + 1; gc.weightx = 0.25;
            JLabel lbl = new JLabel((String) fields[i][0]);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
            card.add(lbl, gc);
            gc.gridx = 1; gc.weightx = 0.75;
            card.add((Component) fields[i][1], gc);
        }

        gc.gridx = 0; gc.gridy = fields.length + 1; gc.gridwidth = 2;
        gc.fill = GridBagConstraints.NONE; gc.anchor = GridBagConstraints.CENTER;
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        btnRow.setOpaque(false);

        JButton btnGuardar = UIUtils.successButton("Guardar libro");
        btnGuardar.addActionListener(e -> insertar());
        btnRow.add(btnGuardar);

        JButton btnLimpiar = UIUtils.primaryButton("Limpiar");
        btnLimpiar.setBackground(new Color(127, 140, 141));
        btnLimpiar.addActionListener(e -> limpiar());
        btnRow.add(btnLimpiar);

        card.add(btnRow, gc);

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(UIUtils.COLOR_BG);
        GridBagConstraints wgc = new GridBagConstraints();
        wgc.fill = GridBagConstraints.BOTH; wgc.weightx = 1; wgc.weighty = 1;
        wrapper.add(card, wgc);
        add(wrapper, BorderLayout.CENTER);
    }

    private void insertar() {
        String id     = txtId.getText().trim();
        String titulo = txtTitulo.getText().trim();
        String autor  = txtAutor.getText().trim();
        if (id.isEmpty() || titulo.isEmpty() || autor.isEmpty()) {
            UIUtils.showError(this, "ID, Titulo y Autor son obligatorios."); return;
        }
        try {
            Libro l = new Libro(id, txtIsbn.getText().trim(), titulo, autor,
                txtAnio.getText().trim(), txtGenero.getText().trim(),
                (String) comboDisponible.getSelectedItem());
            libroDAO.insertarLibro(l);
            LogService.getInstance().log("insercion_libro",
                "Insertado libro ID=" + id + " Titulo='" + titulo + "'", "sistema");
            UIUtils.showInfo(this, "Libro insertado correctamente.");
            limpiar();
        } catch (BaseXException ex) { UIUtils.showError(this, "Error: " + ex.getMessage()); }
    }

    private void limpiar() {
        txtId.setText(""); txtIsbn.setText(""); txtTitulo.setText("");
        txtAutor.setText(""); txtAnio.setText(""); txtGenero.setText("");
        comboDisponible.setSelectedIndex(0);
    }
}
