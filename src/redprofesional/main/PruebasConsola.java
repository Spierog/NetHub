package redprofesional.main;

import redprofesional.estructuras.ListaCircular;
import redprofesional.modelo.Notificacion;
import redprofesional.modelo.Publicacion;
import redprofesional.modelo.SolicitudConexion;
import redprofesional.modelo.Usuario;
import redprofesional.servicio.GestorConexiones;
import redprofesional.servicio.GestorNotificaciones;
import redprofesional.servicio.GestorPublicaciones;
import redprofesional.servicio.GestorUsuarios;

public class PruebasConsola {

    private static int aprobadas = 0;
    private static int fallidas = 0;

    public static void main(String[] args) {

        GestorUsuarios gestorUsuarios = new GestorUsuarios();
        GestorPublicaciones gestorPublicaciones =
                new GestorPublicaciones();
        GestorConexiones gestorConexiones =
                new GestorConexiones(10);
        GestorNotificaciones gestorNotificaciones =
                new GestorNotificaciones();

        // USUARIOS PARA LAS PRUEBAS
        Usuario jperez = gestorUsuarios.registrar(
                "jperez", "1234",
                "Juan Pérez", "Programador");

        Usuario mrios = gestorUsuarios.registrar(
                "mrios", "1234",
                "María Ríos", "Diseñadora");

        Usuario cgomez = gestorUsuarios.registrar(
                "cgomez", "1234",
                "Carlos Gómez", "Administrador");

        Usuario aflores = gestorUsuarios.registrar(
                "aflores", "1234",
                "Ana Flores", "Analista");

        probarRegistroDuplicado(gestorUsuarios);
        probarLoginIncorrecto(gestorUsuarios);
        probarListadoAlfabetico(gestorUsuarios);
        probarBusquedaInexistente(gestorUsuarios);

        probarCreacionPublicaciones(
                gestorPublicaciones, jperez);

        probarOrdenamientoPorLikes(
                gestorPublicaciones, jperez);

        probarArchivado(
                gestorPublicaciones, jperez);

        probarColaSolicitudes(
                gestorConexiones, jperez, mrios,
                cgomez, aflores);

        probarAmigosEnComun(
                jperez, mrios, cgomez);

        probarNotificaciones(
                gestorNotificaciones, jperez);

        probarListaCircular(
                mrios, cgomez, aflores);

    }

    // --------------------------------------------------
    // CP01: REGISTRO DUPLICADO
    // --------------------------------------------------

    private static void probarRegistroDuplicado(
            GestorUsuarios gestor) {

        titulo("CP01 - Registro duplicado");

        Usuario duplicado = gestor.registrar(
                "jperez", "otraClave",
                "Otro usuario", "Ingeniero");

        verificar(
                "El username duplicado debe ser rechazado",
                duplicado == null
        );
    }

    // --------------------------------------------------
    // CP02: LOGIN INCORRECTO
    // --------------------------------------------------

    private static void probarLoginIncorrecto(
            GestorUsuarios gestor) {

        titulo("CP02 - Login con contraseña incorrecta");

        Usuario resultado =
                gestor.login("jperez", "claveIncorrecta");

        verificar(
                "El acceso debe ser denegado",
                resultado == null
        );
    }

    // --------------------------------------------------
    // CP03: RECORRIDO IN-ORDER DEL BST
    // --------------------------------------------------

    private static void probarListadoAlfabetico(
            GestorUsuarios gestor) {

        titulo("CP03 - Listado alfabético del BST");

        Usuario[] usuarios = gestor.listarAlfabetico();

        System.out.println("Orden obtenido:");

        for (Usuario usuario : usuarios) {
            System.out.println("- " + usuario.getUsername());
        }

        boolean ordenCorrecto =
                usuarios[0].getUsername().equals("aflores")
                        && usuarios[1].getUsername().equals("cgomez")
                        && usuarios[2].getUsername().equals("jperez")
                        && usuarios[3].getUsername().equals("mrios");

        verificar(
                "Los usuarios deben aparecer de A a Z",
                ordenCorrecto
        );
    }

    // --------------------------------------------------
    // CP04: BÚSQUEDA INEXISTENTE
    // --------------------------------------------------

    private static void probarBusquedaInexistente(
            GestorUsuarios gestor) {

        titulo("CP04 - Búsqueda de usuario inexistente");

        Usuario resultado =
                gestor.buscarPorUsername("usuario999");

        verificar(
                "La búsqueda debe retornar null",
                resultado == null
        );
    }

    // --------------------------------------------------
    // CP05: CREACIÓN DE PUBLICACIONES
    // --------------------------------------------------

    private static void probarCreacionPublicaciones(
            GestorPublicaciones gestor,
            Usuario usuario) {

        titulo("CP05 - Creación de publicaciones");

        gestor.crearPublicacion(
                usuario, "Mi primera publicación");

        int cantidad = gestor.obtenerMuro(usuario).length;

        verificar(
                "El muro debe contener una publicación",
                cantidad == 1
        );
    }

    // --------------------------------------------------
    // CP06: QUICKSORT POR LIKES
    // --------------------------------------------------

    private static void probarOrdenamientoPorLikes(
            GestorPublicaciones gestor,
            Usuario usuario) {

        titulo("CP06 - Ordenamiento por popularidad");

        Publicacion p1 = gestor.crearPublicacion(
                usuario, "Buscando oportunidades");

        Publicacion p2 = gestor.crearPublicacion(
                usuario, "Terminando el proyecto");

        Publicacion p3 = gestor.crearPublicacion(
                usuario, "Compartiendo un artículo");

        agregarLikes(p1, 3);
        agregarLikes(p2, 7);
        agregarLikes(p3, 1);

        Publicacion[] ordenadas =
                gestor.obtenerMuroOrdenadoPorLikes(usuario);

        System.out.println("Publicaciones ordenadas:");

        for (Publicacion publicacion : ordenadas) {
            System.out.println(
                    publicacion.getContenido()
                            + " - "
                            + publicacion.getLikes()
                            + " likes"
            );
        }

        boolean ordenCorrecto = true;

        for (int i = 0; i < ordenadas.length - 1; i++) {
            if (ordenadas[i].getLikes()
                    < ordenadas[i + 1].getLikes()) {

                ordenCorrecto = false;
                break;
            }
        }

        verificar(
                "Las publicaciones deben ordenarse de mayor a menor",
                ordenCorrecto
        );
    }

    // --------------------------------------------------
    // CP07: PILA DE ARCHIVADO
    // --------------------------------------------------

    private static void probarArchivado(
            GestorPublicaciones gestor,
            Usuario usuario) {

        titulo("CP07 - Archivar y deshacer");

        Publicacion publicacion =
                gestor.obtenerMuro(usuario)[0];

        boolean archivada =
                gestor.archivarPublicacion(
                        usuario, publicacion);

        Publicacion recuperada =
                gestor.deshacerArchivado(usuario);

        verificar(
                "La publicación debe archivarse",
                archivada
        );

        verificar(
                "Debe recuperarse la última publicación archivada",
                recuperada == publicacion
        );
    }

    // --------------------------------------------------
    // CP08: COLA FIFO
    // --------------------------------------------------

    private static void probarColaSolicitudes(
            GestorConexiones gestor,
            Usuario jperez,
            Usuario mrios,
            Usuario cgomez,
            Usuario aflores) {

        titulo("CP08 - Solicitudes de conexión FIFO");

        gestor.enviarSolicitud(jperez, mrios);
        gestor.enviarSolicitud(cgomez, jperez);
        gestor.enviarSolicitud(aflores, jperez);

        SolicitudConexion primera =
                gestor.verSiguienteSolicitud();

        System.out.println(
                "Primera solicitud: "
                        + primera.getEmisor().getUsername()
                        + " -> "
                        + primera.getReceptor().getUsername()
        );

        SolicitudConexion procesada =
                gestor.procesarSiguienteSolicitud(true);

        boolean ordenCorrecto =
                procesada.getEmisor() == jperez
                        && procesada.getReceptor() == mrios;

        verificar(
                "Debe procesarse la solicitud más antigua",
                ordenCorrecto
        );

        verificar(
                "jperez y mrios deben quedar conectados",
                gestor.estanConectados(jperez, mrios)
        );
    }

    // --------------------------------------------------
    // CP09: AMIGOS EN COMÚN
    // --------------------------------------------------

    private static void probarAmigosEnComun(
            Usuario jperez,
            Usuario mrios,
            Usuario cgomez) {

        titulo("CP09 - Amigos en común");

        GestorConexiones gestor =
                new GestorConexiones(10);

        gestor.enviarSolicitud(jperez, cgomez);
        gestor.procesarSiguienteSolicitud(true);

        gestor.enviarSolicitud(mrios, cgomez);
        gestor.procesarSiguienteSolicitud(true);

        int[] comunes =
                gestor.amigosEnComun(jperez, mrios);

        boolean encontrado = false;

        for (int id : comunes) {
            System.out.println("ID en común: " + id);

            if (id == cgomez.getId()) {
                encontrado = true;
            }
        }

        verificar(
                "cgomez debe aparecer como amigo en común",
                encontrado
        );
    }

    // --------------------------------------------------
    // CP10 Y CP11: NOTIFICACIONES
    // --------------------------------------------------

    private static void probarNotificaciones(
            GestorNotificaciones gestor,
            Usuario usuario) {

        titulo("CP10 - Marcar notificación como leída");

        gestor.enviarNotificacion(
                usuario, "Nueva solicitud");

        gestor.enviarNotificacion(
                usuario, "Solicitud aceptada");

        gestor.enviarNotificacion(
                usuario, "Nueva conexión");

        int antes = gestor.contarNoLeidas(usuario);

        gestor.marcarLeida(usuario, 0);

        int despues = gestor.contarNoLeidas(usuario);

        System.out.println(
                "No leídas antes: " + antes);

        System.out.println(
                "No leídas después: " + despues);

        verificar(
                "El contador debe disminuir de 3 a 2",
                antes == 3 && despues == 2
        );

        titulo("CP11 - Eliminar notificación");

        int cantidadAntes =
                gestor.obtenerNotificaciones(usuario).length;

        gestor.eliminar(usuario, 0);

        int cantidadDespues =
                gestor.obtenerNotificaciones(usuario).length;

        verificar(
                "La cantidad debe disminuir después de eliminar",
                cantidadDespues == cantidadAntes - 1
        );
    }

    // --------------------------------------------------
    // CP12: LISTA CIRCULAR
    // --------------------------------------------------

    private static void probarListaCircular(
            Usuario usuario1,
            Usuario usuario2,
            Usuario usuario3) {

        titulo("CP12 - Carrusel circular");

        ListaCircular carrusel = new ListaCircular();

        carrusel.agregar(usuario1);
        carrusel.agregar(usuario2);
        carrusel.agregar(usuario3);

        String primero =
                carrusel.verActual().getUsername();

        System.out.println(
                "Recorrido del carrusel:");

        System.out.print(primero);

        for (int i = 0; i < 3; i++) {
            System.out.print(
                    " -> "
                            + carrusel.siguiente().getUsername()
            );
        }

        System.out.println();

        String despuesDeUnaVuelta =
                carrusel.verActual().getUsername();

        verificar(
                "Después de una vuelta debe regresar al primero",
                primero.equals(despuesDeUnaVuelta)
        );
    }

    private static void agregarLikes(
            Publicacion publicacion,
            int cantidad) {

        for (int i = 0; i < cantidad; i++) {
            publicacion.darLike();
        }
    }

    private static void titulo(String texto) {
        System.out.println();
        System.out.println("================================");
        System.out.println(texto);
        System.out.println("================================");
    }

    private static void verificar(
            String descripcion,
            boolean condicion) {

        if (condicion) {
            System.out.println(
                    "[APROBADA] " + descripcion);
            aprobadas++;
        } else {
            System.out.println(
                    "[FALLIDA] " + descripcion);
            fallidas++;
        }
    }
}
