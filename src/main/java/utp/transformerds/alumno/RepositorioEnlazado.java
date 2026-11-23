package utp.transformerds.alumno;

import utp.transformerds.data.Muestra;
import utp.transformerds.ds.Estructuras;

public final class RepositorioEnlazado implements Estructuras.Repositorio {

    private static final class Nodo {
        final Muestra muestra;
        Nodo siguiente;

        Nodo(Muestra muestra) {
            this.muestra = muestra;
        }
    }

    private Nodo cabeza;
    private Nodo cola;
    private int tamano;
    public int cantidad() {
        return tamano;
    }

    // Pasos siguientes (aún pendientes)
    public boolean insertar(Muestra muestra) { throw pendiente(); }
    public Muestra buscar(String id) { throw pendiente(); }
    public boolean eliminar(String id) { throw pendiente(); }
    public Muestra[] recorrer() { throw pendiente(); }

    private static UnsupportedOperationException pendiente() {
        return new UnsupportedOperationException("Completa RepositorioEnlazado.java");
    }
}