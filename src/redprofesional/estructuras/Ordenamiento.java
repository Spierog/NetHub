package redprofesional.estructuras;

import redprofesional.modelo.Usuario;
import redprofesional.modelo.Publicacion;

/**
 * TEMA: Ordenamiento.
 * Algoritmos de ordenamiento implementados manualmente (sin Arrays.sort ni Collections.sort).
 */
public class Ordenamiento {

    /** Bubble sort: ordena usuarios alfabéticamente por username. */
    public static void ordenarUsuariosPorNombre(Usuario[] usuarios) {
        int n = usuarios.length;
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - 1 - i; j++) {
                if (usuarios[j].getUsername().compareToIgnoreCase(usuarios[j + 1].getUsername()) > 0) {
                    Usuario temp = usuarios[j];
                    usuarios[j] = usuarios[j + 1];
                    usuarios[j + 1] = temp;
                }
            }
        }
    }

    /** Quicksort: ordena publicaciones de mayor a menor número de likes. */
    public static void ordenarPublicacionesPorLikes(Publicacion[] publicaciones) {
        if (publicaciones.length > 1) {
            quicksort(publicaciones, 0, publicaciones.length - 1);
        }
    }

    private static void quicksort(Publicacion[] arr, int inicio, int fin) {
        if (inicio < fin) {
            int pivote = particionar(arr, inicio, fin);
            quicksort(arr, inicio, pivote - 1);
            quicksort(arr, pivote + 1, fin);
        }
    }

    private static int particionar(Publicacion[] arr, int inicio, int fin) {
        int pivoteLikes = arr[fin].getLikes();
        int i = inicio - 1;
        for (int j = inicio; j < fin; j++) {
            // orden descendente: los que tienen más likes que el pivote van primero
            if (arr[j].getLikes() > pivoteLikes) {
                i++;
                Publicacion temp = arr[i];
                arr[i] = arr[j];
                arr[j] = temp;
            }
        }
        Publicacion temp = arr[i + 1];
        arr[i + 1] = arr[fin];
        arr[fin] = temp;
        return i + 1;
    }
}
