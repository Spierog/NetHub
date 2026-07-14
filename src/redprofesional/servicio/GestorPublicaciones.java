package redprofesional.servicio;

import redprofesional.estructuras.Ordenamiento;
import redprofesional.modelo.Publicacion;
import redprofesional.modelo.Usuario;

public class GestorPublicaciones {

    /** Inserta la publicación al inicio del muro del autor (lista enlazada simple). */
    public Publicacion crearPublicacion(Usuario autor, String contenido) {
        Publicacion nueva = new Publicacion(autor, contenido);
        autor.getPublicaciones().insertarAlInicio(nueva);
        return nueva;
    }

    public Publicacion[] obtenerMuro(Usuario u) {
        return u.getPublicaciones().listar();
    }

    /** Ordena las publicaciones de un usuario por cantidad de likes (tema Ordenamiento). */
    public Publicacion[] obtenerMuroOrdenadoPorLikes(Usuario u) {
        Publicacion[] muro = u.getPublicaciones().listar();
        Ordenamiento.ordenarPublicacionesPorLikes(muro);
        return muro;
    }

    /**
     * Archiva una publicación: la saca del muro, la guarda en la lista de
     * archivadas y apila el movimiento en el historial de archivado del
     * usuario (tema Pila), para poder deshacer el último archivado.
     */
    public boolean archivarPublicacion(Usuario u, Publicacion p) {
        boolean archivada = u.getPublicaciones().eliminar(p);
        if (archivada) {
            u.getPublicacionesArchivadas().insertarAlInicio(p);
            u.getHistorialArchivado().apilar(p);
        }
        return archivada;
    }

    /**
     * Devuelve una publicación archivada de vuelta al muro, elegida
     * libremente por el usuario desde la sección de Archivados (no
     * necesariamente la última que se archivó).
     */
    public boolean desarchivarPublicacion(Usuario u, Publicacion p) {
        boolean desarchivada = u.getPublicacionesArchivadas().eliminar(p);
        if (desarchivada) {
            u.getPublicaciones().insertarAlInicio(p);
        }
        return desarchivada;
    }

    /**
     * Deshace el archivado más reciente (tema Pila, LIFO): desapila el
     * último movimiento y, si esa publicación sigue archivada (no fue
     * desarchivada manualmente mientras tanto), la regresa al muro.
     * Si ya no estaba archivada, sigue buscando hacia atrás en la pila.
     */
    public Publicacion deshacerArchivado(Usuario u) {
        Publicacion candidata;
        while ((candidata = u.getHistorialArchivado().desapilar()) != null) {
            boolean seguiaArchivada = u.getPublicacionesArchivadas().eliminar(candidata);
            if (seguiaArchivada) {
                u.getPublicaciones().insertarAlInicio(candidata);
                return candidata;
            }
        }
        return null;
    }

    /**
     * Elimina una publicación del muro de forma definitiva: a diferencia de
     * archivarPublicacion, esta NO se guarda en ninguna estructura (ni en
     * archivadas ni en la pila), por lo que jamás se puede recuperar.
     */
    public boolean eliminarPublicacionDefinitivamente(Usuario u, Publicacion p) {
        return u.getPublicaciones().eliminar(p);
    }

    public Publicacion[] obtenerArchivadas(Usuario u) {
        return u.getPublicacionesArchivadas().listar();
    }
}
