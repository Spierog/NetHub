package redprofesional.estructuras;

/**
 * TEMA: Arreglo bidimensional.
 * Matriz de adyacencia que representa la red de contactos:
 * matriz[i][j] = true  -> el usuario con id=i está conectado con el usuario id=j
 * Los índices corresponden al id de cada Usuario.
 */
public class MatrizConexiones {

    private boolean[][] matriz;
    private int capacidad;

    public MatrizConexiones(int capacidadInicial) {
        this.capacidad = capacidadInicial;
        this.matriz = new boolean[capacidadInicial][capacidadInicial];
    }

    public void asegurarCapacidad(int idMinimo) {
        if (idMinimo < capacidad) return;
        int nuevaCapacidad = Math.max(capacidad * 2, idMinimo + 1);
        boolean[][] nueva = new boolean[nuevaCapacidad][nuevaCapacidad];
        for (int i = 0; i < capacidad; i++) {
            for (int j = 0; j < capacidad; j++) {
                nueva[i][j] = matriz[i][j];
            }
        }
        matriz = nueva;
        capacidad = nuevaCapacidad;
    }

    public void conectar(int idA, int idB) {
        asegurarCapacidad(Math.max(idA, idB));
        matriz[idA][idB] = true;
        matriz[idB][idA] = true;
    }

    public void desconectar(int idA, int idB) {
        if (idA >= capacidad || idB >= capacidad) return;
        matriz[idA][idB] = false;
        matriz[idB][idA] = false;
    }

    public boolean estanConectados(int idA, int idB) {
        if (idA >= capacidad || idB >= capacidad) return false;
        return matriz[idA][idB];
    }

    public int[] obtenerConexiones(int id) {
        if (id >= capacidad) return new int[0];
        int contador = 0;
        for (int j = 0; j < capacidad; j++) {
            if (matriz[id][j]) contador++;
        }
        int[] resultado = new int[contador];
        int pos = 0;
        for (int j = 0; j < capacidad; j++) {
            if (matriz[id][j]) {
                resultado[pos] = j;
                pos++;
            }
        }
        return resultado;
    }

    public int[] amigosEnComun(int idA, int idB) {
        if (idA >= capacidad || idB >= capacidad) return new int[0];
        int contador = 0;
        for (int j = 0; j < capacidad; j++) {
            if (matriz[idA][j] && matriz[idB][j]) contador++;
        }
        int[] resultado = new int[contador];
        int pos = 0;
        for (int j = 0; j < capacidad; j++) {
            if (matriz[idA][j] && matriz[idB][j]) {
                resultado[pos] = j;
                pos++;
            }
        }
        return resultado;
    }
}
