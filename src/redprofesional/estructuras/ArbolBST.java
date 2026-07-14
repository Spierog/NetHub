package redprofesional.estructuras;

import redprofesional.modelo.Usuario;

/**
 * TEMA: Árbol (Árbol Binario de Búsqueda).
 * Indexa a los usuarios por username para búsqueda eficiente O(log n)
 * en el caso promedio. El recorrido in-order entrega el listado
 * alfabético de usuarios.
 */
public class ArbolBST {

    private class Nodo {
        Usuario dato;
        Nodo izquierda;
        Nodo derecha;
        Nodo(Usuario dato) { this.dato = dato; }
    }

    private Nodo raiz;
    private int tamaño;

    public void insertar(Usuario u) {
        raiz = insertarRec(raiz, u);
        tamaño++;
    }

    private Nodo insertarRec(Nodo nodo, Usuario u) {
        if (nodo == null) return new Nodo(u);
        int comparacion = u.compareTo(nodo.dato);
        if (comparacion < 0) {
            nodo.izquierda = insertarRec(nodo.izquierda, u);
        } else if (comparacion > 0) {
            nodo.derecha = insertarRec(nodo.derecha, u);
        }
        return nodo;
    }

    public Usuario buscar(String username) {
        return buscarRec(raiz, username);
    }

    private Usuario buscarRec(Nodo nodo, String username) {
        if (nodo == null) return null;
        int comparacion = username.compareToIgnoreCase(nodo.dato.getUsername());
        if (comparacion == 0) return nodo.dato;
        if (comparacion < 0) return buscarRec(nodo.izquierda, username);
        return buscarRec(nodo.derecha, username);
    }

    /** Recorrido in-order: entrega los usuarios en orden alfabético por username. */
    public Usuario[] listarInOrder() {
        Usuario[] resultado = new Usuario[tamaño];
        int[] indice = {0};
        inOrderRec(raiz, resultado, indice);
        return resultado;
    }

    private void inOrderRec(Nodo nodo, Usuario[] resultado, int[] indice) {
        if (nodo == null) return;
        inOrderRec(nodo.izquierda, resultado, indice);
        resultado[indice[0]] = nodo.dato;
        indice[0]++;
        inOrderRec(nodo.derecha, resultado, indice);
    }

    public int tamaño() {
        return tamaño;
    }
}
