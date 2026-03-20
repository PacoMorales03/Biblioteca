package org.example.db;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.basex.core.BaseXException;
import org.basex.core.Context;
import org.basex.core.cmd.CreateDB;
import org.basex.core.cmd.Open;

public class DatabaseConnection {

    private static DatabaseConnection instance;
    private final Context context;
    private static final String DB_NAME = "Biblioteca";

    private static final String[] XML_PATHS = {
        "src/main/java/resources/biblioteca.xml",
        "src/main/resources/biblioteca.xml",
        "resources/biblioteca.xml",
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
        try {
            new Open(DB_NAME).execute(context);
            System.out.println("[DB] Base de datos abierta.");
        } catch (BaseXException e) {
            String xmlPath = resolveXmlPath();
            try {
                new CreateDB(DB_NAME, xmlPath).execute(context);
                new Open(DB_NAME).execute(context);
                System.out.println("[DB] BD creada desde: " + xmlPath);
            } catch (BaseXException ex) {
                System.err.println("[DB] ERROR: " + ex.getMessage());
            }
        }
    }

    private String resolveXmlPath() {
        for (String path : XML_PATHS) {
            File f = new File(path);
            if (f.exists()) return f.getAbsolutePath();
        }
        try (InputStream is = getClass().getResourceAsStream("/resources/biblioteca.xml")) {
            if (is != null) {
                Path tmp = Files.createTempFile("biblioteca_", ".xml");
                Files.copy(is, tmp, StandardCopyOption.REPLACE_EXISTING);
                tmp.toFile().deleteOnExit();
                return tmp.toString();
            }
        } catch (Exception ex) {
            System.err.println("[DB] No se pudo extraer XML: " + ex.getMessage());
        }
        return XML_PATHS[0];
    }

    public Context getContext() { return context; }

    public void close() {
        if (context != null) context.close();
    }
}
