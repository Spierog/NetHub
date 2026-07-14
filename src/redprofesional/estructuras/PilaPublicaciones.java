package redprofesional.estructuras;

import redprofesional.modelo.Publicacion;

/**
 * TEMA: Pila (LIFO), implementada con nodos enlazados.
 * Guarda, en orden, las publicaciones que un usuario ha ido archivando
 * desde su muro, para poder deshacer únicamente el archivado más
 * reciente (comportamiento LIFO: solo se puede deshacer el último paso).
 */
public class PilaPublicaciones {

    private class Nodo {
        Publicacion dato;
        Nodo siguiente;

        Nodo(Publicacion dato) {
            this.dato = dato;
        }
    }

    private Nodo tope;
    private int tamaño;

    public void apilar(Publicacion dato) {
        Nodo nuevo = new Nodo(dato);
        nuevo.siguiente = tope;
        tope = nuevo;
        tamaño++;
    }

    public Publicacion desapilar() {
        if (estaVacia()) {
            return null;
        }
        Publicacion dato = tope.dato;
        tope = tope.siguiente;
        tamaño--;
        return dato;
    }

    public Publicacion verTope() {
        if (estaVacia()) {
            return null;
        }
        return tope.dato;
    }

    public boolean estaVacia() {
        return tope == null;
    }

    public int tamaño() {
        return tamaño;
    }
}
