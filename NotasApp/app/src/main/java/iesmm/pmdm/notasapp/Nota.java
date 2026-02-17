package iesmm.pmdm.notasapp;

import java.io.Serializable;

public class Nota implements Serializable {
    private String id;
    private String titulo;
    private String contenido;
    private Prioridad prioridad;
    private long fechaCreacion;

    public Nota(String id, String titulo, String contenido, Prioridad prioridad, long fechaCreacion) {
        this.id = id;
        this.titulo = titulo;
        this.contenido = contenido;
        this.prioridad = prioridad;
        this.fechaCreacion = fechaCreacion;
    }

    // Getters
    public String getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getContenido() { return contenido; }
    public Prioridad getPrioridad() { return prioridad; }
    public long getFechaCreacion() { return fechaCreacion; }

    // Método para convertir a línea CSV
    public String toCSV() {
        // Escapamos los punto y coma y los saltos de línea para no romper el formato
        String tituloClean = titulo.replace(";", ",").replace("\n", " ");
        String contenidoClean = contenido.replace(";", ",").replace("\n", "\\n");
        return id + ";" + tituloClean + ";" + contenidoClean + ";" + prioridad.name() + ";" + fechaCreacion;
    }

    // Método estático para crear objeto desde línea CSV
    public static Nota fromCSV(String csvLine) {
        String[] parts = csvLine.split(";");
        if (parts.length < 5) return null; // Validación básica

        return new Nota(
                parts[0],
                parts[1],
                parts[2].replace("\\n", "\n"), // Recuperamos saltos de línea
                Prioridad.valueOf(parts[3]),
                Long.parseLong(parts[4])
        );
    }
}
