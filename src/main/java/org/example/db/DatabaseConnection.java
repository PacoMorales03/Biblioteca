package org.example.db;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.basex.core.BaseXException;
import org.basex.core.Context;
import org.basex.core.cmd.CreateDB;
import org.basex.core.cmd.DropDB;
import org.basex.core.cmd.Open;
import org.basex.core.cmd.XQuery;

public class DatabaseConnection {

    private static DatabaseConnection instance;
    private final Context context;
    private static final String DB_NAME = "Biblioteca";

    private static final String[] XML_FS_PATHS = {
        "src/main/java/resources/biblioteca.xml",
        "src/main/resources/biblioteca.xml",
        "resources/biblioteca.xml",
        "biblioteca.xml"
    };

    private static final String[] XML_CP_PATHS = {
        "/resources/biblioteca.xml",
        "resources/biblioteca.xml",
        "/biblioteca.xml",
        "biblioteca.xml"
    };

    private DatabaseConnection() {
        context = new Context();
        connect();
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) instance = new DatabaseConnection();
        return instance;
    }

    private void connect() {
        String xmlPath = resolveXmlPath();

        if (xmlPath != null) {
            // Siempre recrear la BD desde el XML para garantizar consistencia
            try { new DropDB(DB_NAME).execute(context); } catch (BaseXException ignored) {}
            try {
                new CreateDB(DB_NAME, xmlPath).execute(context);
                new Open(DB_NAME).execute(context);
                System.out.println("[DB] BD creada desde XML: " + xmlPath);
                verifyRoot();
                return;
            } catch (BaseXException ex) {
                System.err.println("[DB] ERROR creando BD desde XML: " + ex.getMessage());
            }
        }

        // Fallback: intentar abrir BD existente
        try {
            new Open(DB_NAME).execute(context);
            System.out.println("[DB] BD existente abierta.");
            verifyRoot();
            return;
        } catch (BaseXException ignored) {}

        // Ultimo recurso: BD con estructura minima
        createEmptyDatabase();
    }

    /**
     * Verifica que /biblioteca exista en la BD activa.
     * Si el documento esta vacio o no tiene el nodo raiz, lo reporta.
     */
    private void verifyRoot() {
        try {
            String count = new XQuery("count(/biblioteca)").execute(context).trim();
            System.out.println("[DB] Nodo /biblioteca count=" + count +
                " | Libros: " + new XQuery("count(/biblioteca/libro)").execute(context).trim());
        } catch (BaseXException ex) {
            System.err.println("[DB] Error verificando raiz: " + ex.getMessage());
        }
    }

    private void createEmptyDatabase() {
        try {
            String minXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><biblioteca/>";
            Path tmp = Files.createTempFile("biblioteca_empty_", ".xml");
            Files.writeString(tmp, minXml);
            tmp.toFile().deleteOnExit();
            try { new DropDB(DB_NAME).execute(context); } catch (BaseXException ignored) {}
            new CreateDB(DB_NAME, tmp.toString()).execute(context);
            new Open(DB_NAME).execute(context);
            System.out.println("[DB] BD minima creada como fallback.");
        } catch (IOException ex) {
            System.err.println("[DB] ERROR CRITICO fallback: " + ex.getMessage());
        }
    }

    private String resolveXmlPath() {
        // 1. Filesystem (IDE / ejecucion directa)
        for (String path : XML_FS_PATHS) {
            File f = new File(path);
            if (f.exists() && f.isFile()) {
                System.out.println("[DB] XML encontrado en filesystem: " + f.getAbsolutePath());
                return f.getAbsolutePath();
            }
        }

        // 2. Classpath / JAR
        for (String cp : XML_CP_PATHS) {
            InputStream is = getClass().getResourceAsStream(cp);
            if (is == null)
                is = Thread.currentThread().getContextClassLoader()
                        .getResourceAsStream(cp.startsWith("/") ? cp.substring(1) : cp);
            if (is != null) {
                try {
                    Path tmp = Files.createTempFile("biblioteca_", ".xml");
                    Files.copy(is, tmp, StandardCopyOption.REPLACE_EXISTING);
                    tmp.toFile().deleteOnExit();
                    is.close();
                    System.out.println("[DB] XML extraido del classpath (" + cp + ") a: " + tmp);
                    return tmp.toString();
                } catch (IOException ex) {
                    System.err.println("[DB] Error extrayendo XML: " + ex.getMessage());
                }
            }
        }

        System.err.println("[DB] biblioteca.xml NO encontrado en filesystem ni classpath.");
        return null;
    }

    public Context getContext() { return context; }

    public void close() {
        if (context != null) context.close();
    }
}