package org.example.dao;

import org.basex.core.BaseXException;
import org.basex.core.cmd.XQuery;
import org.example.db.DatabaseConnection;
import org.example.model.Libro;

import java.util.ArrayList;
import java.util.List;

public class LibroDAO {

    private final DatabaseConnection db;

    public LibroDAO() {
        this.db = DatabaseConnection.getInstance();
    }

    // ── CONSULTAS ──────────────────────────────────────────

    public List<Libro> getAllLibros() throws BaseXException {
        return parseLibros(exec(libroQuery("true()")));
    }

    public List<Libro> buscarPorId(String id) throws BaseXException {
        return parseLibros(exec(libroQuery("@id='" + esc(id) + "'")));
    }

    public List<Libro> buscarPorTitulo(String titulo) throws BaseXException {
        return parseLibros(exec(libroQuery(
            "contains(lower-case(titulo/text()),lower-case('" + esc(titulo) + "'))")));
    }

    public List<Libro> buscarPorAutor(String autor) throws BaseXException {
        return parseLibros(exec(libroQuery(
            "contains(lower-case(autor/text()),lower-case('" + esc(autor) + "'))")));
    }

    public List<Libro> buscarPorAnio(String anio) throws BaseXException {
        return parseLibros(exec(libroQuery("anio/text()='" + esc(anio) + "'")));
    }

    public List<Libro> buscarPorGenero(String genero) throws BaseXException {
        return parseLibros(exec(libroQuery(
            "contains(lower-case(genero/text()),lower-case('" + esc(genero) + "'))")));
    }

    public List<Libro> buscarPorDisponibilidad(boolean disponible) throws BaseXException {
        String val = disponible ? "True" : "False";
        return parseLibros(exec(libroQuery("disponible/text()='" + val + "'")));
    }

    // ── MODIFICACIONES ─────────────────────────────────────

    public void insertarLibro(Libro l) throws BaseXException {
        if (existeId(l.getId())) {
            throw new BaseXException("Ya existe un libro con ID " + l.getId());
        }
        String q = "insert node "
            + "<libro id=\"" + esc(l.getId()) + "\" isbn=\"" + esc(l.getIsbn()) + "\">"
            + "<titulo>" + esc(l.getTitulo()) + "</titulo>"
            + "<autor>" + esc(l.getAutor()) + "</autor>"
            + "<anio>" + esc(l.getAnio()) + "</anio>"
            + "<genero>" + esc(l.getGenero()) + "</genero>"
            + "<disponible>" + esc(l.getDisponible()) + "</disponible>"
            + "<prestamos/>"
            + "</libro>"
            + " into /biblioteca";
        exec(q);
    }

    public void actualizarLibro(Libro l) throws BaseXException {
        String id = esc(l.getId());
        exec("replace value of node /biblioteca/libro[@id='" + id + "']/titulo with '" + esc(l.getTitulo()) + "'");
        exec("replace value of node /biblioteca/libro[@id='" + id + "']/autor with '" + esc(l.getAutor()) + "'");
        exec("replace value of node /biblioteca/libro[@id='" + id + "']/anio with '" + esc(l.getAnio()) + "'");
        exec("replace value of node /biblioteca/libro[@id='" + id + "']/genero with '" + esc(l.getGenero()) + "'");
        exec("replace value of node /biblioteca/libro[@id='" + id + "']/disponible with '" + esc(l.getDisponible()) + "'");
    }

    public void actualizarDisponibilidad(String id, String disponible) throws BaseXException {
        exec("replace value of node /biblioteca/libro[@id='" + esc(id) + "']/disponible with '" + esc(disponible) + "'");
    }

    public void eliminarLibro(String id) throws BaseXException {
        exec("delete node /biblioteca/libro[@id='" + esc(id) + "']");
    }

    // ── ESTADÍSTICAS ───────────────────────────────────────

    public int getTotalLibros() throws BaseXException {
        String res = exec("count(/biblioteca/libro)").trim();
        return res.isEmpty() ? 0 : Integer.parseInt(res);
    }

    public int getTotalDisponibles() throws BaseXException {
        String res = exec("count(/biblioteca/libro[disponible='True'])").trim();
        return res.isEmpty() ? 0 : Integer.parseInt(res);
    }

    public double getPorcentajeDisponibles() throws BaseXException {
        int total = getTotalLibros();
        if (total == 0) return 0;
        return (getTotalDisponibles() * 100.0) / total;
    }

    public String getLibrosMasPrestados() throws BaseXException {
        return exec(
            "for $l in /biblioteca/libro " +
            "let $c := count($l/prestamos/prestamo) " +
            "order by $c descending " +
            "return concat($l/titulo/text(), ': ', $c, ' prestamo(s)')");
    }

    public String getAutoresFrecuentes() throws BaseXException {
        return exec(
            "for $a in distinct-values(/biblioteca/libro/autor/text()) " +
            "let $c := count(/biblioteca/libro[autor/text()=$a]) " +
            "order by $c descending " +
            "return concat($a, ': ', $c, ' libro(s)')");
    }

    // ── HELPERS ────────────────────────────────────────────

    public boolean existeId(String id) throws BaseXException {
        return !"0".equals(exec("count(/biblioteca/libro[@id='" + esc(id) + "'])").trim());
    }

    private String libroQuery(String condition) {
        return "for $l in /biblioteca/libro[" + condition + "] " +
               "return concat($l/@id,'|',$l/@isbn,'|',$l/titulo/text(),'|'," +
               "$l/autor/text(),'|',$l/anio/text(),'|',$l/genero/text(),'|',$l/disponible/text())";
    }

    private String exec(String query) throws BaseXException {
        return new XQuery(query).execute(db.getContext());
    }

    private String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("'", "&apos;");
    }

    private List<Libro> parseLibros(String raw) {
        List<Libro> lista = new ArrayList<>();
        if (raw == null || raw.isBlank()) return lista;
        for (String line : raw.split("\n")) {
            line = line.trim();
            if (line.isEmpty()) continue;
            String[] p = line.split("\\|", -1);
            if (p.length >= 7) lista.add(new Libro(p[0], p[1], p[2], p[3], p[4], p[5], p[6]));
        }
        return lista;
    }
}
