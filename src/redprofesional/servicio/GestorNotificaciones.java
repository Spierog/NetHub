package redprofesional.servicio;

import redprofesional.modelo.Notificacion;
import redprofesional.modelo.Usuario;

public class GestorNotificaciones {

    public void enviarNotificacion(Usuario destinatario, String mensaje) {
        destinatario.getNotificaciones().insertarAlInicio(new Notificacion(mensaje));
    }

    public Notificacion[] obtenerNotificaciones(Usuario u) {
        return u.getNotificaciones().listar();
    }

    public int contarNoLeidas(Usuario u) {
        return u.getNotificaciones().contarNoLeidas();
    }

    public void marcarLeida(Usuario u, int indice) {
        u.getNotificaciones().marcarLeida(indice);
    }

    public void eliminar(Usuario u, int indice) {
        u.getNotificaciones().eliminar(indice);
    }
}
