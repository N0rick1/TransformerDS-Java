package utp.transformerds.alumno;

import utp.transformerds.data.Muestra;
import utp.transformerds.ds.Estructuras;

public final class RepositorioEnlazado implements Estructuras.Repositorio {
    // TODO: declara los nodos, los extremos y el contador. Conserva el orden de inserción.
    public boolean insertar(Muestra muestra) { throw pendiente(); }
    public Muestra buscar(String id) { throw pendiente(); }
    public boolean eliminar(String id) { throw pendiente(); }
    public int cantidad() { throw pendiente(); }
    public Muestra[] recorrer() { throw pendiente(); }

    private static UnsupportedOperationException pendiente() {
        return new UnsupportedOperationException("Completa RepositorioEnlazado.java");
    }
}
