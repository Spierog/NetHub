package redprofesional.servicio;

import redprofesional.estructuras.ArregloUsuarios;
import redprofesional.estructuras.ArbolBST;
import redprofesional.modelo.Usuario;

public class GestorUsuarios {

    private ArregloUsuarios usuarios;
    private ArbolBST arbolBusqueda;
    private int siguienteId;

    public GestorUsuarios() {
        this.usuarios = new ArregloUsuarios();
        this.arbolBusqueda = new ArbolBST();
        this.siguienteId = 1;
    }

    public Usuario registrar(String username, String password, String nombreCompleto, String profesion) {
        if (usuarios.buscarLineal(username) != null) {
            return null; // username ya existe
        }
        Usuario nuevo = new Usuario(siguienteId, username, password, nombreCompleto, profesion);
        siguienteId++;
        usuarios.agregar(nuevo);
        arbolBusqueda.insertar(nuevo);
        return nuevo;
    }

    /** Login usando el arbol BST en vez de busqueda lineal (mas eficiente). */
    public Usuario login(String username, String password) {
        Usuario u = arbolBusqueda.buscar(username);
        if (u != null && u.validarPassword(password)) {
            return u;
        }
        return null;
    }

    /** Busqueda eficiente usando el arbol (tema Arboles). */
    public Usuario buscarPorUsername(String username) {
        return arbolBusqueda.buscar(username);
    }

    public Usuario buscarPorId(int id) {
        return usuarios.buscarPorId(id);
    }

    /** Listado alfabetico usando el recorrido in-order del BST. */
    public Usuario[] listarAlfabetico() {
        return arbolBusqueda.listarInOrder();
    }

    public Usuario[] listarTodos() {
        return usuarios.obtenerTodos();
    }

    public int totalUsuarios() {
        return usuarios.tamaño();
    }
}
