package redprofesional.modelo;

import redprofesional.estructuras.ListaPublicaciones;
import redprofesional.estructuras.ListaNotificaciones;
import redprofesional.estructuras.PilaPublicaciones;

/**
 * Representa a un usuario de la red profesional.
 * Cada usuario tiene su propio "muro" de publicaciones activas (lista
 * enlazada simple), una lista aparte de publicaciones archivadas (misma
 * estructura, otra instancia), un historial de archivado (pila, para poder
 * deshacer el último archivado) y su propia bandeja de notificaciones
 * (lista doblemente enlazada).
 */
public class Usuario implements Comparable<Usuario> {

    private int id;
    private String username;
    private String password;
    private String nombreCompleto;
    private String profesion;

    private ListaPublicaciones publicaciones;
    private ListaPublicaciones publicacionesArchivadas;
    private ListaNotificaciones notificaciones;
    private PilaPublicaciones historialArchivado;

    public Usuario(int id, String username, String password, String nombreCompleto, String profesion) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.nombreCompleto = nombreCompleto;
        this.profesion = profesion;
        this.publicaciones = new ListaPublicaciones();
        this.publicacionesArchivadas = new ListaPublicaciones();
        this.notificaciones = new ListaNotificaciones();
        this.historialArchivado = new PilaPublicaciones();
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getProfesion() { return profesion; }
    public ListaPublicaciones getPublicaciones() { return publicaciones; }
    public ListaPublicaciones getPublicacionesArchivadas() { return publicacionesArchivadas; }
    public ListaNotificaciones getNotificaciones() { return notificaciones; }
    public PilaPublicaciones getHistorialArchivado() { return historialArchivado; }

    public boolean validarPassword(String intento) {
        return this.password.equals(intento);
    }

    // Comparable por username, para que el BST pueda ordenar/buscar
    @Override
    public int compareTo(Usuario otro) {
        return this.username.compareToIgnoreCase(otro.username);
    }

    @Override
    public String toString() {
        return nombreCompleto + " (@" + username + ") - " + profesion;
    }
}
