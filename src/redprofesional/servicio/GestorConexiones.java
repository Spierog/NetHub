package redprofesional.servicio;

import redprofesional.estructuras.MatrizConexiones;
import redprofesional.estructuras.Cola;
import redprofesional.modelo.SolicitudConexion;
import redprofesional.modelo.Usuario;

public class GestorConexiones {

    private MatrizConexiones matriz;
    private Cola solicitudesPendientes;

    public GestorConexiones(int capacidadInicial) {
        this.matriz = new MatrizConexiones(capacidadInicial);
        this.solicitudesPendientes = new Cola();
    }

    /** Encola una nueva solicitud de conexión (tema Colas). */
    public void enviarSolicitud(Usuario emisor, Usuario receptor) {
        solicitudesPendientes.encolar(new SolicitudConexion(emisor, receptor));
    }

    public SolicitudConexion verSiguienteSolicitud() {
        return solicitudesPendientes.verFrente();
    }

    /** Procesa (desencola) la solicitud más antigua. */
    public SolicitudConexion procesarSiguienteSolicitud(boolean aceptar) {
        SolicitudConexion solicitud = solicitudesPendientes.desencolar();
        if (solicitud != null && aceptar) {
            matriz.conectar(solicitud.getEmisor().getId(), solicitud.getReceptor().getId());
        }
        return solicitud;
    }

    public SolicitudConexion[] listarSolicitudesPendientes() {
        return solicitudesPendientes.listar();
    }

    public boolean estanConectados(Usuario a, Usuario b) {
        return matriz.estanConectados(a.getId(), b.getId());
    }

    /** Elimina una conexión existente entre dos usuarios (tema arreglo bidimensional). */
    public void desconectar(Usuario a, Usuario b) {
        matriz.desconectar(a.getId(), b.getId());
    }

    public int[] obtenerConexiones(Usuario u) {
        return matriz.obtenerConexiones(u.getId());
    }

    /** Amigos en común usando la matriz de adyacencia (tema arreglo bidimensional). */
    public int[] amigosEnComun(Usuario a, Usuario b) {
        return matriz.amigosEnComun(a.getId(), b.getId());
    }
}