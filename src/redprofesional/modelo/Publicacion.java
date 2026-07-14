package redprofesional.modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Publicacion {

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Usuario autor;
    private String contenido;
    private LocalDateTime fecha;
    private int likes;

    public Publicacion(Usuario autor, String contenido) {
        this.autor = autor;
        this.contenido = contenido;
        this.fecha = LocalDateTime.now();
        this.likes = 0;
    }

    public Usuario getAutor() { return autor; }
    public String getContenido() { return contenido; }
    public LocalDateTime getFecha() { return fecha; }
    public int getLikes() { return likes; }

    public void darLike() { this.likes++; }

    @Override
    public String toString() {
        return "[" + fecha.format(FORMATO) + "] " + autor.getUsername()
                + ": " + contenido + "  (" + likes + " likes)";
    }
}
