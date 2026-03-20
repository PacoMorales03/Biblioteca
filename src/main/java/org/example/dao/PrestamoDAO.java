package org.example.dao;

import org.basex.core.BaseXException;
import org.basex.core.cmd.XQuery;
import org.example.db.DatabaseConnection;
import org.example.model.Prestamo;

import java.util.ArrayList;
import java.util.List;

public class PrestamoDAO {

    private final DatabaseConnection db;

    public PrestamoDAO() {
        this.db = DatabaseConnection.getInstance();
    }

    // ── CONSULTAS ──────────────────────────────────────────

    public List<Prestamo> getPrestamosDeLibro(String libroId) throws BaseXException {
        String q = "for $p in /biblioteca/libro[@id='" + esc(libroId) + "']/prestamos/prestamo " +
                   "return concat($p/@id,'|',$p/@usuario,'|',$p/@fecha,'|',$p/@dias)";
        return parsePrestamos(exec(q), libroId);
    }

    public List<Prestamo> getAllPrestamos() throws BaseXException {
        String q = "for $l in /biblioteca/libro " +
                   "for $p in $l/prestamos/prestamo " +
                   "return concat($l/@id,'~',$p/@id,'|',$p/@usuario,'|',$p/@fecha,'|',$p/@dias)";
        List<Prestamo> lista = new ArrayList<>();
        String raw = exec(q);
        if (raw == null || raw.isBlank()) return lista;
        for (String line : raw.split("\n")) {
            line = line.trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split("\\|", -1);
            if (parts.length >= 4) {
                String[] ids = parts[0].split("~");
                Prestamo p = new Prestamo(ids.length > 1 ? ids[1] : parts[0], parts[1], parts[2], parts[3]);
                p.setLibroId(ids[0]);
                lista.add(p);
            }
        }
        return lista;
    }

    // ── MODIFICACIONES ─────────────────────────────────────

    public void registrarPrestamo(String libroId, Prestamo p) throws BaseXException {
        String q = "insert node "
            + "<prestamo id=\"" + esc(p.getId()) + "\" usuario=\"" + esc(p.getUsuario())
            + "\" fecha=\"" + esc(p.getFecha()) + "\" dias=\"" + esc(p.getDias()) + "\"/>"
            + " into /biblioteca/libro[@id='" + esc(libroId) + "']/prestamos";
        exec(q);
    }

    public void eliminarPrestamo(String libroId, String prestamoId) throws BaseXException {
        exec("delete node /biblioteca/libro[@id='" + esc(libroId) +
             "']/prestamos/prestamo[@id='" + esc(prestamoId) + "']");
    }

    // ── ESTADÍSTICAS ───────────────────────────────────────

    public int getTotalPrestamos() throws BaseXException {
        String res = exec("count(/biblioteca/libro/prestamos/prestamo)").trim();
        return res.isEmpty() ? 0 : Integer.parseInt(res);
    }

    public String getRankingUsuarios() throws BaseXException {
        return exec(
            "for $u in distinct-values(/biblioteca/libro/prestamos/prestamo/@usuario) " +
            "let $c := count(/biblioteca/libro/prestamos/prestamo[@usuario=$u]) " +
            "order by $c descending " +
            "return concat($u, ': ', $c, ' prestamo(s)')");
    }

    /** ID global único: max de todos los IDs en toda la BD + 1 */
    public String getNextPrestamoId() throws BaseXException {
        String q = "let $all := /biblioteca/libro/prestamos/prestamo/@id " +
                   "return if (empty($all)) then '1' " +
                   "else string(max(for $i in $all return xs:integer($i)) + 1)";
        String res = exec(q).trim();
        return res.isEmpty() ? "1" : res;
    }

    // ── HELPERS ────────────────────────────────────────────

    private String exec(String query) throws BaseXException {
        return new XQuery(query).execute(db.getContext());
    }

    private String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("'", "&apos;");
    }

    private List<Prestamo> parsePrestamos(String raw, String libroId) {
        List<Prestamo> lista = new ArrayList<>();
        if (raw == null || raw.isBlank()) return lista;
        for (String line : raw.split("\n")) {
            line = line.trim();
            if (line.isEmpty()) continue;
            String[] p = line.split("\\|", -1);
            if (p.length >= 4) {
                Prestamo pr = new Prestamo(p[0], p[1], p[2], p[3]);
                pr.setLibroId(libroId);
                lista.add(pr);
            }
        }
        return lista;
    }
}
