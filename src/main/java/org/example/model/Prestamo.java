package org.example.model;

public class Prestamo {
    private String id;
    private String usuario;
    private String fecha;
    private String dias;
    private String libroId;

    public Prestamo() {}

    public Prestamo(String id, String usuario, String fecha, String dias) {
        this.id = id;
        this.usuario = usuario;
        this.fecha = fecha;
        this.dias = dias;
    }

    public String getId()           { return id; }
    public void setId(String id)    { this.id = id; }

    public String getUsuario()              { return usuario; }
    public void setUsuario(String usuario)  { this.usuario = usuario; }

    public String getFecha()            { return fecha; }
    public void setFecha(String fecha)  { this.fecha = fecha; }

    public String getDias()         { return dias; }
    public void setDias(String dias){ this.dias = dias; }

    public String getLibroId()              { return libroId; }
    public void setLibroId(String libroId)  { this.libroId = libroId; }

    @Override
    public String toString() {
        return "Prestamo #" + id + " | " + usuario + " | " + fecha + " | " + dias + " dias";
    }
}
