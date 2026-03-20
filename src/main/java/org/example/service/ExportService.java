package org.example.service;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.example.dao.LibroDAO;
import org.example.dao.PrestamoDAO;
import org.example.model.Libro;

public class ExportService {

    private final LibroDAO libroDAO = new LibroDAO();
    private final PrestamoDAO prestamoDAO = new PrestamoDAO();

    public void exportarHTML(String ruta) throws Exception {
        List<Libro> libros = libroDAO.getAllLibros();
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html lang='es'><head><meta charset='UTF-8'>")
          .append("<title>Biblioteca</title><style>")
          .append("body{font-family:Arial,sans-serif;margin:30px;background:#f4f4f4}")
          .append("h1{color:#2c3e50}table{border-collapse:collapse;width:100%;background:#fff;box-shadow:0 2px 8px rgba(0,0,0,.1)}")
          .append("th{background:#2c3e50;color:#fff;padding:12px;text-align:left}")
          .append("td{padding:10px;border-bottom:1px solid #ddd}tr:hover{background:#f0f0f0}")
          .append(".t{color:green;font-weight:bold}.f{color:red;font-weight:bold}")
          .append("</style></head><body>")
          .append("<h1>Catalogo de la Biblioteca</h1>")
          .append("<p>Generado: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("</p>")
          .append("<table><thead><tr><th>ID</th><th>ISBN</th><th>Titulo</th><th>Autor</th>")
          .append("<th>Anio</th><th>Genero</th><th>Disponible</th><th>Prestamos</th></tr></thead><tbody>");

        for (Libro l : libros) {
            int np = prestamoDAO.getPrestamosDeLibro(l.getId()).size();
            String cls = "True".equalsIgnoreCase(l.getDisponible()) ? "t" : "f";
            sb.append("<tr><td>").append(l.getId()).append("</td><td>").append(l.getIsbn())
              .append("</td><td>").append(l.getTitulo()).append("</td><td>").append(l.getAutor())
              .append("</td><td>").append(l.getAnio()).append("</td><td>").append(l.getGenero())
              .append("</td><td class='").append(cls).append("'>").append(l.getDisponible())
              .append("</td><td>").append(np).append("</td></tr>");
        }

        long disp = libros.stream().filter(l -> "True".equalsIgnoreCase(l.getDisponible())).count();
        sb.append("</tbody></table><br><h2>Estadisticas</h2>")
          .append("<p>Total: ").append(libros.size()).append(" | Disponibles: ").append(disp)
          .append(" | No disponibles: ").append(libros.size() - disp).append("</p></body></html>");

        try (PrintWriter pw = new PrintWriter(new FileWriter(ruta))) {
            pw.print(sb);
        }
    }

    public void exportarPDF(String ruta) throws Exception {
        List<Libro> libros = libroDAO.getAllLibros();
        int totalPrestamos = prestamoDAO.getTotalPrestamos();
        long disp = libros.stream().filter(l -> "True".equalsIgnoreCase(l.getDisponible())).count();

        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html lang='es'><head><meta charset='UTF-8'>")
          .append("<title>Informe Biblioteca</title><style>")
          .append("@media print{@page{size:A4 landscape;margin:1cm}}")
          .append("body{font-family:'Times New Roman',serif;margin:20px;color:#000}")
          .append("h1{text-align:center;font-size:18pt;border-bottom:2px solid #000;padding-bottom:8px}")
          .append("h2{font-size:13pt;margin-top:20px}")
          .append("table{border-collapse:collapse;width:100%;font-size:9pt}")
          .append("th{border:1px solid #000;padding:6px;background:#ddd;font-weight:bold}")
          .append("td{border:1px solid #000;padding:5px}")
          .append(".footer{text-align:center;font-size:8pt;margin-top:30px;color:#555}")
          .append("</style></head><body>")
          .append("<h1>Informe de la Biblioteca</h1>")
          .append("<p>Fecha: <strong>")
          .append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
          .append("</strong></p><h2>Catalogo</h2>")
          .append("<table><thead><tr><th>ID</th><th>ISBN</th><th>Titulo</th><th>Autor</th>")
          .append("<th>Anio</th><th>Genero</th><th>Disponible</th><th>Prestamos</th></tr></thead><tbody>");

        for (Libro l : libros) {
            int np = prestamoDAO.getPrestamosDeLibro(l.getId()).size();
            sb.append("<tr><td>").append(l.getId()).append("</td><td>").append(l.getIsbn())
              .append("</td><td>").append(l.getTitulo()).append("</td><td>").append(l.getAutor())
              .append("</td><td>").append(l.getAnio()).append("</td><td>").append(l.getGenero())
              .append("</td><td>").append(l.getDisponible()).append("</td><td>").append(np).append("</td></tr>");
        }

        sb.append("</tbody></table><h2>Estadisticas</h2><table>")
          .append("<tr><th>Metrica</th><th>Valor</th></tr>")
          .append("<tr><td>Total libros</td><td>").append(libros.size()).append("</td></tr>")
          .append("<tr><td>Disponibles</td><td>").append(disp).append("</td></tr>")
          .append("<tr><td>No disponibles</td><td>").append(libros.size() - disp).append("</td></tr>")
          .append("<tr><td>Total prestamos</td><td>").append(totalPrestamos).append("</td></tr>");
        if (!libros.isEmpty()) {
            sb.append(String.format("<tr><td>%% Disponibles</td><td>%.1f%%</td></tr>",
                (disp * 100.0) / libros.size()));
        }
        sb.append("</table><div class='footer'>Sistema de Gestion Biblioteca</div></body></html>");

        try (PrintWriter pw = new PrintWriter(new FileWriter(ruta))) {
            pw.print(sb);
        }
    }
}
