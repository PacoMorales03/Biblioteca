package org.example.model;

public class Libro {
    private String id;
    private String isbn;
    private String titulo;
    private String autor;
    private String anio;
    private String genero;
    private String disponible;

    public Libro() {}

    public Libro(String id, String isbn, String titulo, String autor,
                 String anio, String genero, String disponible) {
        this.id = id;
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.anio = anio;
        this.genero = genero;
        this.disponible = disponible;
    }

    public String getId()           { return id; }
    public void setId(String id)    { this.id = id; }

    public String getIsbn()             { return isbn; }
    public void setIsbn(String isbn)    { this.isbn = isbn; }

    public String getTitulo()               { return titulo; }
    public void setTitulo(String titulo)    { this.titulo = titulo; }

    public String getAutor()            { return autor; }
    public void setAutor(String autor)  { this.autor = autor; }

    public String getAnio()         { return anio; }
    public void setAnio(String anio){ this.anio = anio; }

    public String getGenero()               { return genero; }
    public void setGenero(String genero)    { this.genero = genero; }

    public String getDisponible()                   { return disponible; }
    public void setDisponible(String disponible)    { this.disponible = disponible; }

    @Override
    public String toString() {
        return "[" + id + "] " + titulo + " - " + autor + " (" + anio + ")";
    }
}
