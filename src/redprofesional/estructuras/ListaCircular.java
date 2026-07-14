package redprofesional.estructuras;

import redprofesional.modelo.Usuario;

/**
 * TEMA: Lista enlazada circular.
 * Se usa para el carrusel de "perfiles sugeridos": el último nodo
 * apunta de vuelta al primero, así se puede rotar infinitamente
 * con los botones ◀ ▶ de la interfaz.
 */
public class ListaCircular {

    private class Nodo {
        Usuario dato;
        Nodo siguiente;
        Nodo(Usuario dato) { this.dato = dato; }
    }

    private Nodo actual; // puntero al elemento que se está mostrando
    private int tamaño;

    public void agregar(Usuario u) {
        Nodo nuevo = new Nodo(u);
        if (actual == null) {
            nuevo.siguiente = nuevo; // se apunta a sí mismo
            actual = nuevo;
        } else {
            // se inserta justo después del actual
            nuevo.siguiente = actual.siguiente;
            actual.siguiente = nuevo;
        }
        tamaño++;
    }

    public Usuario verActual() {
        return actual == null ? null : actual.dato;
    }

    public Usuario siguiente() {
        if (actual == null) return null;
        actual = actual.siguiente;
        return actual.dato;
    }

    /** Como es circular sin puntero "anterior", retroceder = avanzar (tamaño-1) veces. */
    public Usuario anterior() {
        if (actual == null || tamaño <= 1) return verActual();
        for (int i = 0; i < tamaño - 1; i++) {
            actual = actual.siguiente;
        }
        return actual.dato;
    }

    public int tamaño() {
        return tamaño;
    }

    public boolean estaVacia() {
        return tamaño == 0;
    }
}
