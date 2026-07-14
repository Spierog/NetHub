package redprofesional.estructuras;

import redprofesional.modelo.Usuario;

public class ArregloUsuarios {

    private Usuario[] datos;
    private int cantidad;

    public ArregloUsuarios() {
        this(10);
    }

    public ArregloUsuarios(int capacidadInicial) {
        this.datos = new Usuario[capacidadInicial];
        this.cantidad = 0;
    }

    public void agregar(Usuario u) {
        if (cantidad == datos.length) {
            ampliarCapacidad();
        }
        datos[cantidad] = u;
        cantidad++;
    }

    private void ampliarCapacidad() {
        Usuario[] nuevo = new Usuario[datos.length * 2];
        for (int i = 0; i < datos.length; i++) {
            nuevo[i] = datos[i];
        }
        datos = nuevo;
    }

    public Usuario buscarLineal(String username) {
        for (int i = 0; i < cantidad; i++) {
            if (datos[i].getUsername().equalsIgnoreCase(username)) {
                return datos[i];
            }
        }
        return null;
    }

    public Usuario buscarPorId(int id) {
        for (int i = 0; i < cantidad; i++) {
            if (datos[i].getId() == id) {
                return datos[i];
            }
        }
        return null;
    }

    public int tamaño() {
        return cantidad;
    }

    public Usuario[] obtenerTodos() {
        Usuario[] copia = new Usuario[cantidad];
        for (int i = 0; i < cantidad; i++) {
            copia[i] = datos[i];
        }
        return copia;
    }
}
