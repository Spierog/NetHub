package redprofesional.estructuras;

import redprofesional.modelo.Publicacion;

/**
 * TEMA: Lista enlazada simple.
 * Representa el "muro" de publicaciones de un usuario.
 * Cada publicación nueva se inserta al inicio (más reciente primero).
 */
public class ListaPublicaciones {

    private class Nodo {
        Publicacion dato;
        Nodo siguiente;
        Nodo(Publicacion dato) { this.dato = dato; }
    }

    private Nodo cabeza;
    private int tamaño;

    public void insertarAlInicio(Publicacion p) {
        Nodo nuevo = new Nodo(p);
        nuevo.siguiente = cabeza;
        cabeza = nuevo;
        tamaño++;
    }

    public boolean eliminar(Publicacion p) {
        Nodo actual = cabeza;
        Nodo anterior = null;
        while (actual != null) {
            if (actual.dato == p) {
                if (anterior == null) {
                    cabeza = actual.siguiente;
                } else {
                    anterior.siguiente = actual.siguiente;
                }
                tamaño--;
                return true;
            }
            anterior = actual;
            actual = actual.siguiente;
        }
        return false;
    }

    public int tamaño() {
        return tamaño;
    }

    /** Recorrido completo de la lista, de la más reciente a la más antigua. */
    public Publicacion[] listar() {
        Publicacion[] resultado = new Publicacion[tamaño];
        Nodo actual = cabeza;
        int i = 0;
        while (actual != null) {
            resultado[i] = actual.dato;
            actual = actual.siguiente;
            i++;
        }
        return resultado;
    }
}
