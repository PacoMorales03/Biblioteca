package org.example.service;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LogService {

    private static final String LOG_FILE = "log.xml";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    private static LogService instance;

    private LogService() {
        initLog();
    }

    public static synchronized LogService getInstance() {
        if (instance == null) instance = new LogService();
        return instance;
    }

    private void initLog() {
        if (!new java.io.File(LOG_FILE).exists()) {
            try (PrintWriter pw = new PrintWriter(new FileWriter(LOG_FILE))) {
                pw.println("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
                pw.println("<log>");
                pw.println("</log>");
            } catch (IOException e) {
                System.err.println("Error creando log.xml: " + e.getMessage());
            }
        }
    }

    public synchronized void log(String operacion, String detalle, String usuario) {
        String timestamp = LocalDateTime.now().format(FMT);
        String entrada = "  <operacion>\n"
            + "    <tipo>" + esc(operacion) + "</tipo>\n"
            + "    <detalle>" + esc(detalle) + "</detalle>\n"
            + "    <usuario>" + esc(usuario) + "</usuario>\n"
            + "    <fecha_hora>" + timestamp + "</fecha_hora>\n"
            + "  </operacion>";
        try {
            String content = Files.readString(Paths.get(LOG_FILE));
            content = content.replace("</log>", entrada + "\n</log>");
            Files.writeString(Paths.get(LOG_FILE), content);
        } catch (IOException e) {
            System.err.println("Error escribiendo log: " + e.getMessage());
        }
    }

    public String readLog() {
        try {
            return Files.readString(Paths.get(LOG_FILE));
        } catch (IOException e) {
            return "No se pudo leer el log: " + e.getMessage();
        }
    }

    private String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
