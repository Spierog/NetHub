package redprofesional.estructuras;

import redprofesional.modelo.Notificacion;

/**
 * TEMA: Lista doblemente enlazada.
 * Bandeja de notificaciones de un usuario. Al ser doble, se puede recorrer
 * en ambos sentidos y eliminar un nodo específico en O(1) una vez ubicado.
 */
public class ListaNotificaciones {

    private class Nodo {
        Notificacion dato;
        Nodo anterior;
        Nodo siguiente;
        Nodo(Notificacion dato) { this.dato = dato; }
    }

    private Nodo cabeza;
    private Nodo cola;
    private int tamaño;

    public void insertarAlInicio(Notificacion n) {
        Nodo nuevo = new Nodo(n);
        if (cabeza == null) {
            cabeza = nuevo;
            cola = nuevo;
        } else {
            nuevo.siguiente = cabeza;
            cabeza.anterior = nuevo;
            cabeza = nuevo;
        }
        tamaño++;
    }

    public boolean marcarLeida(int indice) {
        Nodo nodo = obtenerNodo(indice);
        if (nodo == null) return false;
        nodo.dato.marcarLeida();
        return true;
    }

    public boolean eliminar(int indice) {
        Nodo nodo = obtenerNodo(indice);
        if (nodo == null) return false;

        if (nodo.anterior != null) {
            nodo.anterior.siguiente = nodo.siguiente;
        } else {
            cabeza = nodo.siguiente;
        }
        if (nodo.siguiente != null) {
            nodo.siguiente.anterior = nodo.anterior;
        } else {
            cola = nodo.anterior;
        }
        tamaño--;
        return true;
    }

    private Nodo obtenerNodo(int indice) {
        if (indice < 0 || indice >= tamaño) return null;
        Nodo actual = cabeza;
        for (int i = 0; i < indice; i++) {
            actual = actual.siguiente;
        }
        return actual;
    }

    public int tamaño() {
        return tamaño;
    }

    public int contarNoLeidas() {
        int contador = 0;
        Nodo actual = cabeza;
        while (actual != null) {
            if (!actual.dato.isLeida()) contador++;
            actual = actual.siguiente;
        }
        return contador;
    }

    /** Recorrido desde la más reciente (cabeza) hasta la más antigua. */
    public Notificacion[] listar() {
        Notificacion[] resultado = new Notificacion[tamaño];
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
