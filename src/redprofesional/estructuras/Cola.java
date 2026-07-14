package redprofesional.estructuras;

import redprofesional.modelo.SolicitudConexion;

/**
 * TEMA: Cola (FIFO), implementada con nodos enlazados.
 * Se usa para las solicitudes de conexion pendientes: se atienden
 * en el mismo orden en que llegaron.
 */
public class Cola {

    private class Nodo {
        SolicitudConexion dato;
        Nodo siguiente;

        Nodo(SolicitudConexion dato) {
            this.dato = dato;
        }
    }

    private Nodo frente;
    private Nodo final_;
    private int tamaño;

    public void encolar(SolicitudConexion dato) {
        Nodo nuevo = new Nodo(dato);
        if (frente == null) {
            frente = nuevo;
            final_ = nuevo;
        } else {
            final_.siguiente = nuevo;
            final_ = nuevo;
        }
        tamaño++;
    }

    public SolicitudConexion desencolar() {
        if (estaVacia()) {
            return null;
        }
        SolicitudConexion dato = frente.dato;
        frente = frente.siguiente;
        if (frente == null) {
            final_ = null;
        }
        tamaño--;
        return dato;
    }

    public SolicitudConexion verFrente() {
        if (estaVacia()) {
            return null;
        }
        return frente.dato;
    }

    public boolean estaVacia() {
        return frente == null;
    }

    public int tamaño() {
        return tamaño;
    }

    /** Recorrido sin desencolar, para mostrar todas las solicitudes pendientes en la GUI. */
    public SolicitudConexion[] listar() {
        SolicitudConexion[] resultado = new SolicitudConexion[tamaño];
        Nodo actual = frente;
        int i = 0;
        while (actual != null) {
            resultado[i] = actual.dato;
            actual = actual.siguiente;
            i++;
        }
        return resultado;
    }
}
