package org.example.model;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import org.basex.core.BaseXException;
import org.example.dao.LibroDAO;
import org.example.gui.UIUtils;

public class BusquedaPanel extends JPanel {

    private final LibroDAO libroDAO = new LibroDAO();
    private JComboBox<String> comboCriteria;
    private JTextField txtBusqueda;
    private DefaultTableModel tableModel;

    private static final String[] COLS = {"ID","ISBN","Titulo","Autor","Anio","Genero","Disponible"};
    private static final String[] CRITERIOS = {"ID","Titulo","Autor","Anio","Genero","Disponible (True/False)"};

    public BusquedaPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIUtils.COLOR_BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        initUI();
    }

    private void initUI() {
        JPanel searchCard = UIUtils.card("Criterios de busqueda");
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        form.setBackground(Color.WHITE);

        form.add(new JLabel("Buscar por:"));
        comboCriteria = UIUtils.styledCombo(CRITERIOS);
        comboCriteria.setPreferredSize(new Dimension(180, 30));
        form.add(comboCriteria);

        form.add(new JLabel("Valor:"));
        txtBusqueda = UIUtils.styledField();
        txtBusqueda.setPreferredSize(new Dimension(220, 30));
        form.add(txtBusqueda);

        JButton btnBuscar = UIUtils.primaryButton("Buscar");
        btnBuscar.addActionListener(e -> buscar());
        form.add(btnBuscar);

        JButton btnLimpiar = UIUtils.primaryButton("Limpiar");
        btnLimpiar.setBackground(new Color(127, 140, 141));
        btnLimpiar.addActionListener(e -> { txtBusqueda.setText(""); tableModel.setRowCount(0); });
        form.add(btnLimpiar);

        txtBusqueda.addActionListener(e -> buscar());
        searchCard.add(form, BorderLayout.CENTER);

        JPanel resultCard = UIUtils.card("Resultados");
        JTable tabla = UIUtils.styledTable(COLS);
        tableModel = (DefaultTableModel) tabla.getModel();
        resultCard.add(new JScrollPane(tabla), BorderLayout.CENTER);

        add(searchCard, BorderLayout.NORTH);
        add(resultCard, BorderLayout.CENTER);
    }

    private void buscar() {
        String criterio = (String) comboCriteria.getSelectedItem();
        String valor = txtBusqueda.getText().trim();
        if (valor.isEmpty()) { UIUtils.showError(this, "Introduce un valor para buscar."); return; }
        try {
            List<Libro> res;
            assert criterio != null;
            res = switch (criterio) {
                case "ID"                      -> libroDAO.buscarPorId(valor);
                case "Titulo"                  -> libroDAO.buscarPorTitulo(valor);
                case "Autor"                   -> libroDAO.buscarPorAutor(valor);
                case "Anio"                    -> libroDAO.buscarPorAnio(valor);
                case "Genero"                  -> libroDAO.buscarPorGenero(valor);
                case "Disponible (True/False)" -> libroDAO.buscarPorDisponibilidad("True".equalsIgnoreCase(valor));
                default                        -> libroDAO.getAllLibros();
            };
            tableModel.setRowCount(0);
            for (Libro l : res)
                tableModel.addRow(new Object[]{l.getId(),l.getIsbn(),l.getTitulo(),l.getAutor(),l.getAnio(),l.getGenero(),l.getDisponible()});
        } catch (BaseXException ex) {
            UIUtils.showError(this, "Error: " + ex.getMessage());
        }
    }
}
